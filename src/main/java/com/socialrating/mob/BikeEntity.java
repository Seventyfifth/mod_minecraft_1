package com.socialrating.mob;

import com.socialrating.core.Econ;
import com.socialrating.item.ModItems;
import com.socialrating.quest.Quests;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/** Rideable "Слуга Народу" bicycle. While riding, the client plays the theme and shows the rider's suit. */
public class BikeEntity extends PathAwareEntity {
    private int rideTicks = 0;

    public BikeEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.42)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.1);
    }

    @Override
    protected void initGoals() {}

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean canImmediatelyDespawn(double d) { return false; }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity p && p.isSneaking() && !hasPassengers()) {
            if (!getWorld().isClient) {
                dropStack(new ItemStack(ModItems.PRESIDENT_BIKE));
                discard();
            }
            return true;
        }
        return false;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity l ? l : null;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (getWorld().isClient) return ActionResult.SUCCESS;
        if (player.isSneaking() && !hasPassengers()) {
            player.getInventory().offerOrDrop(new ItemStack(ModItems.PRESIDENT_BIKE));
            discard();
            return ActionResult.SUCCESS;
        }
        if (!hasPassengers()) {
            player.startRiding(this);
            getWorld().playSound(null, getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 0.6f, 1.9f);
            if (player instanceof ServerPlayerEntity sp) Quests.progressNearby(sp, "event", "ride_bike", 1);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public void travel(Vec3d input) {
        if (isAlive() && getControllingPassenger() instanceof PlayerEntity rider) {
            setYaw(rider.getYaw());
            prevYaw = getYaw();
            setPitch(0);
            bodyYaw = getYaw();
            headYaw = bodyYaw;
            float fwd = rider.forwardSpeed;
            float side = rider.sidewaysSpeed * 0.4f;
            if (fwd < 0) fwd *= 0.4f;
            if (isLogicalSideForUpdatingMovement()) {
                setMovementSpeed(0.36f);
                super.travel(new Vec3d(side, input.y, fwd));
            } else setVelocity(Vec3d.ZERO);
            if (!getWorld().isClient && Math.abs(fwd) > 0.05f) {
                rideTicks++;
                if (rideTicks % 12 == 0 && getWorld() instanceof ServerWorld sw) sw.spawnParticles(ParticleTypes.NOTE, getX(), getY() + 1.3, getZ(), 1, 0.3, 0.2, 0.3, 0.5);
                if (rideTicks % 400 == 0 && rider instanceof ServerPlayerEntity sp) Econ.addRating(sp, 5, "Без кортежу!");
            }
            return;
        }
        setVelocity(getVelocity().multiply(0.5, 1, 0.5));
        super.travel(Vec3d.ZERO);
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        return new Vec3d(0, 0.85 * scaleFactor, -0.1);
    }
}
