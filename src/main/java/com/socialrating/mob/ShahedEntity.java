package com.socialrating.mob;

import com.socialrating.event.AirRaids;
import com.socialrating.event.Bosses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Shahed-136 kamikaze drone (circles, then dives at a target, explodes without griefing blocks) and
 * the final boss "Матка Шахедів" (mother = true): a huge drone that circles the Motherland statue,
 * launches small drones and is shot down with anti-air turrets.
 */
public class ShahedEntity extends MobEntity {
    private static final TrackedData<Boolean> MOTHER = DataTracker.registerData(ShahedEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private Vec3d target = null;
    private int life = 0;
    private boolean ppo = false;
    public BlockPos center = BlockPos.ORIGIN;
    public final ServerBossBar bar = new ServerBossBar(Text.literal("§l✈ МАТКА ШАХЕДІВ"), BossBar.Color.RED, BossBar.Style.NOTCHED_20);

    public ShahedEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = false;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 10.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.4);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(MOTHER, false);
    }

    public boolean isMother() { return this.dataTracker.get(MOTHER); }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (MOTHER.equals(data)) this.calculateDimensions();
    }

    public ShahedEntity asMother(BlockPos center, int players) {
        this.dataTracker.set(MOTHER, true);
        this.center = center;
        double hp = 420 * (1 + 0.6 * Math.max(0, players - 1));
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(hp);
        this.setHealth((float) hp);
        this.setCustomName(Text.literal("§4§lМатка Шахедів"));
        this.calculateDimensions();
        return this;
    }

    public ShahedEntity aimAt(Vec3d t, boolean interceptedByPpo) {
        this.target = t;
        this.ppo = interceptedByPpo;
        this.setCustomName(Text.literal("§c✈ Шахед-136"));
        return this;
    }

    @Override
    public net.minecraft.entity.EntityDimensions getBaseDimensions(net.minecraft.entity.EntityPose pose) {
        return isMother() ? super.getBaseDimensions(pose).scaled(4.0f) : super.getBaseDimensions(pose);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource source) { return false; }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (!(getWorld() instanceof ServerWorld sw)) return;
        life++;
        if (life % 2 == 0) sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.2, getZ(), 1, 0.1, 0.05, 0.1, 0.005);
        if (life % 16 == 0) sw.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_BEE_LOOP_AGGRESSIVE, SoundCategory.HOSTILE, isMother() ? 4f : 1.6f, isMother() ? 0.3f : 0.55f);
        if (isMother()) { motherTick(sw); return; }

        if (target == null) {
            var p = sw.getClosestPlayer(this, 96);
            if (p == null) { discard(); return; }
            aimAt(p.getPos(), random.nextInt(100) < 45);
        }
        if (ppo && life == 90) {
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 40, 0.6, 0.6, 0.6, 0.2);
            boom(sw, false);
            return;
        }
        Vec3d desired;
        if (life < 100) {
            double a = life * 0.05;
            desired = new Vec3d(target.x + Math.cos(a) * 22 - getX(), target.y + 22 - getY(), target.z + Math.sin(a) * 22 - getZ());
        } else desired = target.subtract(getPos());
        double len = desired.length();
        if (len > 0.1) {
            Vec3d v = desired.normalize().multiply(life < 100 ? 0.45 : 0.75);
            setVelocity(v);
            velocityModified = true;
            float yaw = (float) (Math.atan2(-v.x, v.z) * 180 / Math.PI);
            setYaw(yaw);
            bodyYaw = yaw;
            headYaw = yaw;
            setPitch((float) (-Math.atan2(v.y, Math.hypot(v.x, v.z)) * 180 / Math.PI));
        }
        if ((life >= 100 && len < 2.5) || life > 320 || (life > 100 && horizontalCollision)) boom(sw, true);
    }

    private void motherTick(ServerWorld sw) {
        bar.setPercent(getHealth() / getMaxHealth());
        for (ServerPlayerEntity p : sw.getPlayers()) {
            boolean near = p.squaredDistanceTo(this) < 120 * 120;
            if (near && !bar.getPlayers().contains(p)) bar.addPlayer(p);
            if (!near && bar.getPlayers().contains(p)) bar.removePlayer(p);
        }
        double a = life * 0.012;
        double r = 34;
        Vec3d goal = new Vec3d(center.getX() + Math.cos(a) * r, center.getY() + 38 + Math.sin(life * 0.03) * 6, center.getZ() + Math.sin(a) * r);
        Vec3d d = goal.subtract(getPos());
        setVelocity(d.multiply(0.08));
        velocityModified = true;
        float yaw = (float) (Math.atan2(-(goal.x - getX()), goal.z - getZ()) * 180 / Math.PI);
        setYaw(yaw);
        bodyYaw = yaw;
        headYaw = yaw;
        float frac = getHealth() / getMaxHealth();
        int every = frac > 0.5f ? 120 : 70;
        if (life % every == 0) {
            for (int i = 0; i < (frac > 0.5f ? 2 : 3); i++) {
                ShahedEntity s = ModEntities.SHAHED.create(sw);
                if (s == null) continue;
                s.refreshPositionAndAngles(getX(), getY() - 2, getZ(), getYaw(), 0);
                sw.spawnEntity(s);
            }
        }
        boolean anyone = false;
        for (ServerPlayerEntity p : sw.getPlayers()) if (p.isAlive() && p.squaredDistanceTo(center.toCenterPos()) < 100 * 100) anyone = true;
        if (!anyone && life > 200) { bar.clearPlayers(); discard(); }
    }

    private void boom(ServerWorld sw, boolean hurt) {
        sw.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        sw.spawnParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 30, 1.5, 1.2, 1.5, 0.1);
        sw.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.HOSTILE, 3f, 0.8f);
        if (hurt) {
            for (ServerPlayerEntity p : sw.getPlayers()) {
                if (p.isCreative() || p.isSpectator() || AirRaids.sheltered(p)) continue;
                double d2 = p.squaredDistanceTo(this);
                if (d2 < 9 * 9) {
                    float dmg = (float) (10 * (1 - Math.sqrt(d2) / 9));
                    p.damage(sw.getDamageSources().explosion(this, this), Math.max(2f, dmg));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 80, 0));
                }
            }
        }
        discard();
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (getWorld() instanceof ServerWorld sw) {
            if (isMother()) {
                bar.clearPlayers();
                Bosses.onMotherDefeated(this, sw);
            } else if (source.getAttacker() instanceof ServerPlayerEntity killer) {
                AirRaids.onDroneDown(killer);
            }
            sw.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), isMother() ? 20 : 3, 1, 1, 1, 0.1);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.clearPlayers();
        super.remove(reason);
    }

    @Override
    public boolean shouldSave() { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("Mother", isMother());
    }
}
