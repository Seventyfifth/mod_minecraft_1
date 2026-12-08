package com.socialrating.entity;

import com.socialrating.QuestManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Rideable "Велосипед Голобородько" (Servant of the People Bicycle):
 * - Smooth WASD steering with 1-block auto step-up
 * - Triggers looping "Слуга Народа" soundtrack on client while riding
 * - Temporarily transforms the rider's player skin into Zelensky while seated!
 */
public class PresidentBikeEntity extends PathAwareEntity {
    private int rideRewardTicks = 0;

    public PresidentBikeEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("§e§lВелосипед «Слуга Народа»"));
        this.setCustomNameVisible(false);
    }

    public static DefaultAttributeContainer.Builder createBikeAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.42);
    }

    @Override
    protected void initGoals() {
        // Stays parked neatly like a real bicycle!
    }

    @Override
    public float getStepHeight() {
        return 1.1f;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof LivingEntity living ? living : null;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }

        // Shift + Right-Click picks the bicycle back up as an item!
        if (player.isSneaking() && !this.hasPassengers()) {
            player.getInventory().offerOrDrop(new ItemStack(MemeItems.PRESIDENT_BIKE));
            this.discard();
            player.sendMessage(Text.literal("§e§l[ВЕЛОСИПЕД] §fВелосипед припарковано в інвентар!"), true);
            return ActionResult.SUCCESS;
        }

        if (!this.hasPassengers()) {
            player.startRiding(this);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 0.6f, 1.85f);
            if (player instanceof ServerPlayerEntity sp) {
                sp.sendMessage(Text.literal("§e§l[СЛУГА НАРОДУ] §fТи сів на президентський велосипед! (Натисни F5, щоб побачити скін!)"), true);
                QuestManager.completeIfStage(sp, QuestManager.Q_RIDE_BIKE);
            }
            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }

    @Override
    public void travel(Vec3d movementInput) {
        if (this.isAlive() && this.hasPassengers() && this.getControllingPassenger() instanceof PlayerEntity rider) {
            this.setYaw(rider.getYaw());
            this.prevYaw = this.getYaw();
            this.setPitch(rider.getPitch() * 0.25f);
            this.setRotation(this.getYaw(), this.getPitch());
            this.bodyYaw = this.getYaw();
            this.headYaw = this.bodyYaw;

            float forward = rider.forwardSpeed;
            float sideways = rider.sidewaysSpeed * 0.45f;
            if (forward < 0.0f) {
                forward *= 0.45f;
            }

            if (this.isLogicalSideForUpdatingMovement()) {
                this.setMovementSpeed(0.38f);
                super.travel(new Vec3d(sideways, movementInput.y, forward));
            } else {
                this.setVelocity(Vec3d.ZERO);
            }

            // Note particles & Social Rating bonus while cruising!
            if (!this.getWorld().isClient && Math.abs(forward) > 0.05f) {
                rideRewardTicks++;
                if (rideRewardTicks % 10 == 0 && this.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 1.1, this.getZ(), 1, 0.35, 0.25, 0.35, 0.5);
                }
                if (rideRewardTicks >= 160 && rider instanceof ServerPlayerEntity sp) {
                    rideRewardTicks = 0;
                    int reward = SocialRatingManager.isBikeDay() ? 30 : 10;
                    SocialRatingManager.addRating(sp, reward, "Народний вибір — без кортежу! +" + reward);
                }
            }
            return;
        }

        // Parked idle
        this.setVelocity(this.getVelocity().multiply(0.5, 1.0, 0.5));
        super.travel(Vec3d.ZERO);
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, net.minecraft.entity.EntityDimensions dimensions, float scaleFactor) {
        return new Vec3d(0.0, 0.92 * scaleFactor, -0.08);
    }
}
