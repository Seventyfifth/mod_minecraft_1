package com.socialrating.mob;

import com.socialrating.core.Ui;
import com.socialrating.event.Bosses;
import com.socialrating.npc.SkinHolder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Story boss. The behaviour (abilities per phase) lives in {@link Bosses}; this class handles the
 * boss bar, phases, telegraphed specials and immunity while minions shield it.
 */
public class BossEntity extends HostileEntity implements SkinHolder {
    private static final TrackedData<String> BOSS_ID = DataTracker.registerData(BossEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> SHIELDED = DataTracker.registerData(BossEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public final ServerBossBar bar = new ServerBossBar(Text.literal("Бос"), BossBar.Color.RED, BossBar.Style.NOTCHED_10);
    public int phase = 1;
    public int specialCooldown = 80;
    public int telegraph = 0;
    public String pending = "";
    public BlockPos arena = BlockPos.ORIGIN;
    public int idleTicks = 0;

    public BossEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 120;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 300.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(BOSS_ID, "tax_chief");
        builder.add(SHIELDED, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 16f));
        this.goalSelector.add(8, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public String bossId() { return this.dataTracker.get(BOSS_ID); }

    public Bosses.BossDef def() { return Bosses.def(bossId()); }

    public boolean shielded() { return this.dataTracker.get(SHIELDED); }

    public void setShielded(boolean s) { this.dataTracker.set(SHIELDED, s); }

    public BossEntity setup(String id, BlockPos arena, int players) {
        this.dataTracker.set(BOSS_ID, id);
        this.arena = arena;
        Bosses.BossDef d = def();
        double hp = d.hp() * (1.0 + 0.6 * Math.max(0, players - 1));
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(hp);
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(d.damage());
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(d.speed());
        this.setHealth((float) hp);
        this.setCustomName(Text.literal(d.name()));
        this.bar.setName(Text.literal("§l" + d.name()));
        this.bar.setColor(d.color());
        if (!d.weapon().isEmpty()) {
            ItemStack w = com.socialrating.quest.Quests.parseStack(d.weapon());
            this.equipStack(EquipmentSlot.MAINHAND, w);
            this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
        }
        this.setPersistent();
        return this;
    }

    @Override
    public String skinName() { return "boss_" + bossId(); }

    @Override
    public boolean slimSkin() { return false; }

    @Override
    public float renderScale() { return def() == null ? 1.3f : def().scale(); }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld sw)) return;
        bar.setPercent(getHealth() / getMaxHealth());
        // keep the bar list in sync with nearby players
        for (ServerPlayerEntity p : sw.getPlayers()) {
            boolean near = p.squaredDistanceTo(this) < 48 * 48;
            if (near && !bar.getPlayers().contains(p)) bar.addPlayer(p);
            if (!near && bar.getPlayers().contains(p)) bar.removePlayer(p);
        }
        // phase changes at 66% and 33%
        float hpFrac = getHealth() / getMaxHealth();
        int newPhase = hpFrac > 0.66f ? 1 : hpFrac > 0.33f ? 2 : 3;
        if (newPhase > phase) {
            phase = newPhase;
            Bosses.onPhase(this, sw, phase);
        }
        // telegraphed special attacks
        if (telegraph > 0) {
            telegraph--;
            sw.spawnParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getY() + getHeight() + 0.5, getZ(), 1, 0.3, 0.1, 0.3, 0);
            Bosses.telegraphTick(this, sw);
            if (telegraph == 0) Bosses.special(this, sw, pending);
        } else if (--specialCooldown <= 0) {
            pending = Bosses.pickSpecial(this);
            telegraph = 30;
            specialCooldown = Math.max(70, 150 - phase * 25);
            for (ServerPlayerEntity p : bar.getPlayers()) Ui.toast(p, def().name(), "§c⚠ " + Bosses.specialName(pending), 0xFF5555);
            sw.playSound(null, getBlockPos(), SoundEvents.BLOCK_BEACON_POWER_SELECT, net.minecraft.sound.SoundCategory.HOSTILE, 1.2f, 0.6f);
        }
        // leash to the arena
        if (arena != BlockPos.ORIGIN && getBlockPos().getSquaredDistance(arena) > 30 * 30) {
            refreshPositionAndAngles(arena.getX() + 0.5, arena.getY(), arena.getZ() + 0.5, getYaw(), 0);
        }
        // reset if nobody fights
        boolean anyone = false;
        for (ServerPlayerEntity p : sw.getPlayers()) if (p.isAlive() && !p.isSpectator() && p.squaredDistanceTo(this) < 40 * 40) anyone = true;
        idleTicks = anyone ? 0 : idleTicks + 1;
        if (idleTicks > 20 * 30) {
            Bosses.reset(this);
            discard();
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (shielded() && !source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            if (source.getAttacker() instanceof ServerPlayerEntity p) Ui.toast(p, def().name(), "Щит! Спершу розберись із поплічниками", 0x55D6FF);
            playSound(SoundEvents.ITEM_SHIELD_BLOCK, 1f, 1f);
            return false;
        }
        return super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (getWorld() instanceof ServerWorld sw) Bosses.onDefeated(this, sw);
        bar.clearPlayers();
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.clearPlayers();
        super.remove(reason);
    }

    @Override
    public boolean shouldSave() { return false; }

    @Override
    public boolean canImmediatelyDespawn(double d) { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_EVOKER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_EVOKER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_EVOKER_DEATH; }

    public Vec3d facing() { return getRotationVector(); }

    public LivingEntity target() { return getTarget(); }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("BossId", bossId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("BossId")) this.dataTracker.set(BOSS_ID, nbt.getString("BossId"));
    }
}
