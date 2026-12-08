package com.socialrating.entity;

import com.socialrating.AirRaidSystem;
import com.socialrating.DialogueManager;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * TRUE 3D DELTA-WINGED SHAHED-136 DRONE ENTITY (v8.0.0)!
 * - Circles and dives over the Kyiv skyline with buzzing engine hum & trailing exhaust smoke
 * - Shootable with Bows, Granny Slipper, Cyber Battery, Golden Seeds, etc. -> explodes mid-air (+250 ₴ + Quest!)
 * - Can be intercepted dramatically mid-air by Kyiv ППО Patriot!
 * - ZERO block griefing on ground impact!
 */
public class ShahedDroneEntity extends MobEntity {
    private double targetX, targetY, targetZ;
    private boolean hasTarget = false;
    private boolean ppoInterceptScheduled = false;
    private int lifeTicks = 0;

    public ShahedDroneEntity(EntityType<? extends MobEntity> entityType, World world) {
        super(entityType, world);
        this.setNoGravity(true);
        this.setCustomName(Text.literal("§c§l✈ Шахед-136 [ЗБИЙ!]"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createDroneAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 14.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35);
    }

    public void setFlightTarget(double tx, double ty, double tz, boolean ppoWillIntercept) {
        this.targetX = tx;
        this.targetY = ty;
        this.targetZ = tz;
        this.hasTarget = true;
        this.ppoInterceptScheduled = ppoWillIntercept;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        lifeTicks++;

        if (this.getWorld() instanceof ServerWorld sw) {
            // Trailing engine smoke & exhaust spark
            if (lifeTicks % 2 == 0) {
                sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.3, this.getZ(), 2, 0.15, 0.1, 0.15, 0.01);
            }
            // Iconic buzzing moped sound every 18 ticks!
            if (lifeTicks % 18 == 0) {
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_BEE_LOOP_AGGRESSIVE, SoundCategory.HOSTILE, 1.3f, 0.55f);
            }

            if (!hasTarget) {
                var p = sw.getClosestPlayer(this, 80.0);
                if (p != null) {
                    setFlightTarget(p.getX(), p.getY(), p.getZ(), this.random.nextInt(100) < 55);
                } else {
                    this.discard();
                    return;
                }
            }

            // Mid-air Kyiv ППО interception at ~5.5 seconds!
            if (ppoInterceptScheduled && lifeTicks >= 115) {
                for (int i = 0; i < 12; i++) {
                    double frac = i / 12.0;
                    sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), targetY + (this.getY() - targetY) * frac, this.getZ(), 4, 0.2, 0.2, 0.2, 0.05);
                }
                sw.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 7, 1.4, 1.2, 1.4, 0.08);
                sw.spawnParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 28, 1.0, 1.0, 1.0, 0.12);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 1.5f, 1.25f);
                for (ServerPlayerEntity sp : sw.getServer().getPlayerManager().getPlayerList()) {
                    if (sp.squaredDistanceTo(this) < 16000.0) {
                        sp.sendMessage(Text.literal("§a§l[🛡 ППО КИЄВА] §fВорожий «Шахед-136» знищено в небі!"), false);
                    }
                }
                this.discard();
                return;
            }

            // First 90 ticks: circle high in sky so players can spot & shoot it; then dive toward target!
            Vec3d desired;
            if (lifeTicks < 95) {
                double angle = lifeTicks * 0.055;
                double cx = targetX + Math.cos(angle) * 20.0;
                double cz = targetZ + Math.sin(angle) * 20.0;
                double cy = targetY + 17.5;
                desired = new Vec3d(cx - this.getX(), cy - this.getY(), cz - this.getZ());
            } else {
                desired = new Vec3d(targetX - this.getX(), targetY - this.getY(), targetZ - this.getZ());
            }

            double len = desired.length();
            if (len > 0.1) {
                double spd = (lifeTicks < 95) ? 0.42 : 0.62;
                Vec3d vel = desired.normalize().multiply(spd);
                this.setVelocity(vel);
                this.velocityModified = true;
                float yaw = (float) (Math.atan2(-vel.x, vel.z) * (180.0 / Math.PI));
                this.setYaw(yaw);
                this.bodyYaw = yaw;
                this.headYaw = yaw;
            }

            // Reached ground / timeout -> non-griefing shockwave burst!
            if ((lifeTicks >= 95 && len < 2.8) || lifeTicks > 260) {
                explodeWithoutGrief(sw);
                this.discard();
            }
        }
    }

    private void explodeWithoutGrief(ServerWorld sw) {
        sw.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 10, 2.2, 1.4, 2.2, 0.1);
        sw.spawnParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.8, this.getZ(), 32, 2.0, 1.5, 2.0, 0.12);
        sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 1.8f, 0.75f);

        for (ServerPlayerEntity sp : sw.getServer().getPlayerManager().getPlayerList()) {
            if (sp.isCreative() || AirRaidSystem.isPlayerInShelter(sp)) continue;
            if (sp.squaredDistanceTo(this) < 196.0) {
                Vec3d push = sp.getPos().subtract(this.getPos()).normalize().multiply(1.25).add(0, 0.5, 0);
                sp.setVelocity(push);
                sp.velocityModified = true;
                sp.damage(sw.getDamageSources().magic(), 5.0f);
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 70, 0));
                DialogueManager.showBanner(sp, "§c💥 ВИБУХОВА ХВИЛЯ!", "§fПройди в УКРИТТЯ або МЕТРО!");
            }
        }
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        super.onDeath(damageSource);
        if (!this.getWorld().isClient && damageSource.getAttacker() instanceof ServerPlayerEntity killer) {
            AirRaidSystem.onDroneShotDown(killer, this);
        }
    }
}
