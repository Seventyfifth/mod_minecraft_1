package com.socialrating.mob;

import com.socialrating.core.Econ;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * City car with variants: taxi "Ланос", police, ambulance, Nova Poshta van, the IT guy's black car and a personal "Жигулі".
 * The driver steers by looking where to go (W/S – gas/reverse), a friend can sit next to them,
 * NPC passengers (taxi clients) take the back seat.
 */
public class TaxiEntity extends PathAwareEntity {
    public static final String[] VARIANTS = {"taxi", "police", "ambulance", "post", "black", "zhiguli"};
    private static final net.minecraft.entity.data.TrackedData<String> VARIANT =
            net.minecraft.entity.data.DataTracker.registerData(TaxiEntity.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.STRING);

    private static final net.minecraft.entity.data.TrackedData<Boolean> SIREN =
            net.minecraft.entity.data.DataTracker.registerData(TaxiEntity.class, net.minecraft.entity.data.TrackedDataHandlerRegistry.BOOLEAN);

    @Nullable
    private UUID owner;
    private int driveTicks = 0;

    @Override
    protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VARIANT, "taxi");
        builder.add(SIREN, false);
    }

    public String variant() { return dataTracker.get(VARIANT); }

    public void setVariant(String v) { dataTracker.set(VARIANT, v); }

    public static String title(String v) {
        return switch (v) {
            case "police" -> "Поліцейський «Пріус»";
            case "ambulance" -> "Швидка допомога";
            case "post" -> "Бус «Нової Пошти»";
            case "black" -> "Чорний «Бумер»";
            case "zhiguli" -> "«Жигулі» 2107";
            default -> "Таксі «Ланос»";
        };
    }

    /** Police and ambulance can toggle the siren (right-click the car with their keys while driving). */
    public boolean hasSiren() { return variant().equals("police") || variant().equals("ambulance"); }

    public void toggleSiren() { dataTracker.set(SIREN, !sirenOn() && hasSiren()); }

    public boolean sirenOn() { return dataTracker.get(SIREN); }

    public TaxiEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.45)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.1);
    }

    public void setOwner(UUID id) { this.owner = id; }

    public boolean ownedBy(PlayerEntity p) { return owner != null && owner.equals(p.getUuid()); }

    @Override
    protected void initGoals() {}

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean canImmediatelyDespawn(double d) { return false; }

    @Override
    public boolean cannotDespawn() { return true; }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.getAttacker() instanceof PlayerEntity p && p.isSneaking() && !hasPassengers() && (owner == null || ownedBy(p))) {
            if (!getWorld().isClient) {
                p.sendMessage(Text.literal("§eМашину поставлено в гараж. Ключі у тебе — ПКМ по дорозі, щоб викликати знову."), true);
                discard();
            }
            return true;
        }
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengerList().size() < 3;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof PlayerEntity p ? p : null;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (getWorld().isClient) return ActionResult.SUCCESS;
        if (!canAddPassenger(player)) return ActionResult.PASS;
        // a player always takes the wheel if it is free: NPC passengers move to the back
        List<Entity> npcs = new ArrayList<>();
        if (!(getFirstPassenger() instanceof PlayerEntity)) {
            for (Entity e : new ArrayList<>(getPassengerList())) { npcs.add(e); e.stopRiding(); }
        }
        player.startRiding(this);
        for (Entity e : npcs) e.startRiding(this, true);
        getWorld().playSound(null, getBlockPos(), SoundEvents.BLOCK_IRON_DOOR_CLOSE, SoundCategory.NEUTRAL, 0.7f, 1.3f);
        if (player instanceof ServerPlayerEntity sp) Quests.progressNearby(sp, "event", "ride_taxi", 1);
        return ActionResult.SUCCESS;
    }

    @Override
    public void travel(Vec3d input) {
        if (isAlive() && getControllingPassenger() instanceof PlayerEntity rider) {
            float fwd = rider.forwardSpeed;
            if (fwd < 0) fwd *= 0.45f;
            if (Math.abs(fwd) > 0.05f) {
                float diff = MathHelper.wrapDegrees(rider.getYaw() - getYaw());
                float turn = MathHelper.clamp(diff, -6f, 6f);
                setYaw(getYaw() + turn);
            }
            setPitch(0);
            bodyYaw = getYaw();
            headYaw = bodyYaw;
            if (isLogicalSideForUpdatingMovement()) {
                float speed = (float) getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
                if (variant().equals("zhiguli")) speed *= 0.85f;
                if (sirenOn()) speed *= 1.12f;
                setMovementSpeed(speed);
                super.travel(new Vec3d(0, input.y, fwd));
            } else setVelocity(Vec3d.ZERO);
            if (!getWorld().isClient && Math.abs(fwd) > 0.05f) {
                driveTicks++;
                if (driveTicks % 6 == 0 && getWorld() instanceof ServerWorld sw) {
                    Vec3d back = Vec3d.fromPolar(0, getYaw()).multiply(-1.6);
                    sw.spawnParticles(ParticleTypes.SMOKE, getX() + back.x, getY() + 0.3, getZ() + back.z, 1, 0.05, 0.02, 0.05, 0.01);
                }
                if (driveTicks % 50 == 0) getWorld().playSound(null, getBlockPos(), SoundEvents.ENTITY_MINECART_RIDING, SoundCategory.NEUTRAL, 0.25f, 0.6f);
                if (sirenOn() && driveTicks % 16 == 0)
                    getWorld().playSound(null, getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BIT.value(), SoundCategory.NEUTRAL, 0.9f, driveTicks % 32 == 0 ? 1.6f : 1.2f);
                if (driveTicks % 1200 == 0 && rider instanceof ServerPlayerEntity sp) Econ.addRating(sp, 2, "Водій без ДТП");
            }
            return;
        }
        setVelocity(getVelocity().multiply(0.5, 1, 0.5));
        super.travel(Vec3d.ZERO);
    }

    @Override
    protected Vec3d getPassengerAttachmentPos(Entity passenger, EntityDimensions dimensions, float scaleFactor) {
        int i = getPassengerList().indexOf(passenger);
        if (i <= 0) return new Vec3d(0.34, 0.12, 0.05);             // driver (left)
        if (passenger instanceof PlayerEntity) return new Vec3d(-0.34, 0.12, 0.05); // front passenger
        return new Vec3d(-0.34, 0.12, -0.75);                         // back seat
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (owner != null) nbt.putUuid("Owner", owner);
        nbt.putString("Variant", variant());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.containsUuid("Owner")) owner = nbt.getUuid("Owner");
        if (nbt.contains("Variant")) setVariant(nbt.getString("Variant"));
    }
}
