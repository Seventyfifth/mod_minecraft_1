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
 * TRUE 3D BALLISTIC MISSILE ENTITY (v8.0.0)!
 * - Massive glowing 3D rocket plunging steeply out of the sky leaving a massive flame/smoke contrail
 * - 72% intercepted dramatically mid-air by Kyiv Patriot Air Defense ("ППО «Патріот»") with cyan beam!
 * - ZERO city block destruction!
 */
public class BallisticMissileEntity extends MobEntity {
    private double startX, startY, startZ;
    private double targetX, targetY, targetZ;
    private boolean interceptedByPpo = true;
    private int elapsed = 0;
    private int totalFlight = 56;
    private boolean initialized = false;

    public BallisticMissileEntity(EntityType<? extends MobEntity> entityType, World world) {
        super(entityType, world);
        this.setNoGravity(true);
        this.setCustomName(Text.literal("§4§l🚀 БАЛІСТИЧНА ЦІЛЬ"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createMissileAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.5);
    }

    public void launch(double sx, double sy, double sz, double tx, double ty, double tz, boolean intercepted) {
        this.startX = sx; this.startY = sy; this.startZ = sz;
        this.targetX = tx; this.targetY = ty; this.targetZ = tz;
        this.interceptedByPpo = intercepted;
        this.elapsed = 0;
        this.totalFlight = 54;
        this.initialized = true;
        this.refreshPositionAndAngles(sx, sy, sz, 0f, 0f);
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);

        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        if (!initialized) {
            this.discard();
            return;
        }

        elapsed++;
        double p = Math.min(1.0, (double) elapsed / (double) totalFlight);
        double nx = startX + (targetX - startX) * p;
        double ny = startY + (targetY - startY) * p;
        double nz = startZ + (targetZ - startZ) * p;

        float yaw = (float) (Math.atan2(-(targetX - startX), (targetZ - startZ)) * (180.0 / Math.PI));
        this.refreshPositionAndAngles(nx, ny, nz, yaw, 0f);
        this.bodyYaw = yaw;
        this.headYaw = yaw;

        // Intense supersonic rocket trail!
        sw.spawnParticles(ParticleTypes.FLAME, nx, ny + 1.2, nz, 10, 0.35, 0.35, 0.35, 0.04);
        sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, nx, ny + 1.8, nz, 6, 0.3, 0.3, 0.3, 0.02);

        // Patriot Air Defense Mid-Air Interception!
        if (interceptedByPpo && p >= 0.60) {
            for (int i = 0; i < 18; i++) {
                double frac = i / 18.0;
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, nx, targetY + (ny - targetY) * frac, nz, 5, 0.25, 0.25, 0.25, 0.06);
            }
            sw.spawnParticles(ParticleTypes.EXPLOSION, nx, ny, nz, 12, 2.2, 2.2, 2.2, 0.1);
            sw.spawnParticles(ParticleTypes.FLASH, nx, ny, nz, 3, 0.5, 0.5, 0.5, 0.0);
            sw.playSound(null, nx, ny, nz, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 2.0f, 1.15f);

            for (ServerPlayerEntity sp : sw.getServer().getPlayerManager().getPlayerList()) {
                if (sp.squaredDistanceTo(nx, sp.getY(), nz) < 25000.0) {
                    DialogueManager.showBanner(sp, "§b§l🛡 ППО «ПАТРІОТ»", "§aБАЛІСТИЧНУ РАКЕТУ ЗБИТО В НЕБІ!");
                }
            }
            this.discard();
            return;
        }

        // Ground Shockwave (ZERO block griefing — protects 1024x1024 city!)
        if (elapsed >= totalFlight) {
            sw.spawnParticles(ParticleTypes.EXPLOSION, targetX, targetY + 1.2, targetZ, 16, 3.2, 1.8, 3.2, 0.12);
            sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, targetX, targetY + 2.0, targetZ, 38, 3.5, 2.2, 3.5, 0.07);
            sw.playSound(null, targetX, targetY, targetZ, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 2.4f, 0.55f);

            for (ServerPlayerEntity sp : sw.getServer().getPlayerManager().getPlayerList()) {
                if (sp.isCreative() || AirRaidSystem.isPlayerInShelter(sp)) continue;
                if (sp.squaredDistanceTo(targetX, targetY, targetZ) < 361.0) {
                    Vec3d push = sp.getPos().subtract(targetX, targetY, targetZ).normalize().multiply(1.45).add(0, 0.6, 0);
                    sp.setVelocity(push);
                    sp.velocityModified = true;
                    sp.damage(sw.getDamageSources().magic(), 9.0f);
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 90, 0));
                    DialogueManager.showBanner(sp, "§4💥 УДАРНА ХВИЛЯ!", "§fТи не встиг спуститися в Укриття!");
                }
            }
            this.discard();
        }
    }
}
