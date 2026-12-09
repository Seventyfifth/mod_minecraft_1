package com.socialrating.npc;

import com.socialrating.core.Econ;
import com.socialrating.dialogue.DialogueEngine;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A talking city resident. Story NPCs (id from {@link NpcDefs}) stand at their posts; citizens
 * ("citizen_N") stroll along the streets. None of them are saved to disk – {@link NpcManager}
 * recreates them around players – so they can never get lost or duplicated.
 */
public class CityNpcEntity extends PathAwareEntity implements SkinHolder {
    private static final TrackedData<String> NPC_ID = DataTracker.registerData(CityNpcEntity.class, TrackedDataHandlerRegistry.STRING);
    private BlockPos home = null;
    private float homeYaw = 0f;
    private int talkCooldown = 0;

    public CityNpcEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(NPC_ID, "citizen_0");
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(5, new WanderAroundGoal(this, 0.6, 60) {
            @Override
            public boolean canStart() {
                return wanders() && super.canStart();
            }
        });
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));
    }

    public String npcId() { return this.dataTracker.get(NPC_ID); }

    public boolean isCitizen() { return npcId().startsWith("citizen"); }

    private boolean wanders() {
        if (isCitizen()) return true;
        NpcDefs.Def d = NpcDefs.get(npcId());
        return d != null && d.wander() > 0;
    }

    /** Configure as a story NPC or citizen and place at home. */
    public void setup(String id, BlockPos home, float yaw) {
        this.dataTracker.set(NPC_ID, id);
        this.home = home;
        this.homeYaw = yaw;
        NpcDefs.Def d = NpcDefs.get(id);
        int radius = isCitizen() ? 24 : (d == null ? 0 : d.wander());
        if (radius > 0) this.setPositionTarget(home, radius);
        this.setCustomName(Text.literal(NpcDefs.name(id)));
        this.setCustomNameVisible(!isCitizen());
        if (d != null && !d.held().isEmpty()) {
            Identifier iid = Identifier.tryParse(d.held());
            if (iid != null && Registries.ITEM.containsId(iid)) this.equipStack(net.minecraft.entity.EquipmentSlot.MAINHAND, new ItemStack(Registries.ITEM.get(iid)));
        }
        this.refreshPositionAndAngles(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, yaw, 0f);
        this.setHeadYaw(yaw);
        this.setBodyYaw(yaw);
    }

    public BlockPos home() { return home; }

    @Override
    public String skinName() { return NpcDefs.skin(npcId()); }

    @Override
    public boolean slimSkin() { return NpcDefs.slim(npcId()); }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (talkCooldown > 0) talkCooldown--;
        // story NPCs that got pushed away walk / snap back to their post
        if (home != null && !isCitizen()) {
            NpcDefs.Def d = NpcDefs.get(npcId());
            int r = d == null ? 0 : d.wander();
            double dist = this.getBlockPos().getSquaredDistance(home);
            if (dist > (r + 8) * (r + 8)) {
                this.refreshPositionAndAngles(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, homeYaw, 0f);
            } else if (r == 0 && dist > 2.5 && this.getNavigation().isIdle()) {
                this.getNavigation().startMovingTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.6);
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!getWorld().isClient && player instanceof ServerPlayerEntity sp && talkCooldown == 0) {
            talkCooldown = 6;
            this.getNavigation().stop();
            this.lookAtEntity(player, 180f, 180f);
            DialogueEngine.talk(sp, npcId());
        }
        return ActionResult.success(getWorld().isClient);
    }

    // ------------------------------------------------------------------ immortal & unsaved

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL) || source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD)) {
            return super.damage(source, amount);
        }
        if (!getWorld().isClient && source.getAttacker() instanceof ServerPlayerEntity sp) {
            if (talkCooldown == 0) {
                talkCooldown = 20;
                Econ.addRating(sp, -25, "Напад на " + NpcDefs.name(npcId()));
                Econ.addWanted(sp, 1, "Напад на мирного жителя");
                this.playSound(SoundEvents.ENTITY_VILLAGER_HURT, 1f, 1f);
            }
        }
        return false;
    }

    @Override
    public boolean isPushable() { return isCitizen(); }

    @Override
    public boolean shouldSave() { return false; }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) { return false; }

    @Override
    public boolean cannotDespawn() { return true; }

    @Override
    protected SoundEvent getAmbientSound() { return null; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_VILLAGER_HURT; }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("NpcId", npcId());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("NpcId")) this.dataTracker.set(NPC_ID, nbt.getString("NpcId"));
    }
}
