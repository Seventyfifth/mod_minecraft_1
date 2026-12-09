package com.socialrating.mob;

import com.socialrating.core.Ui;
import com.socialrating.event.AirRaids;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Ballistic missile: falls from the sky towards a point (with a visible warning) and explodes, never breaking blocks. */
public class MissileEntity extends MobEntity {
    private Vec3d target = null;
    private int life = 0;
    private boolean intercepted = false;

    public MissileEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 4.0);
    }

    public MissileEntity aim(Vec3d t, boolean intercept) {
        this.target = t;
        this.intercepted = intercept;
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);
        if (!(getWorld() instanceof ServerWorld sw)) return;
        life++;
        if (target == null) { discard(); return; }
        sw.spawnParticles(ParticleTypes.FLAME, getX(), getY() + 2.5, getZ(), 3, 0.1, 0.3, 0.1, 0.02);
        sw.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 3, getZ(), 2, 0.2, 0.3, 0.2, 0.01);
        // warning circle on the ground
        if (life % 4 == 0) {
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                sw.spawnParticles(ParticleTypes.FLAME, target.x + Math.cos(a) * 6, target.y + 0.2, target.z + Math.sin(a) * 6, 1, 0, 0, 0, 0);
            }
        }
        if (intercepted && getY() < target.y + 60) {
            sw.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            sw.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.HOSTILE, 6f, 0.6f);
            for (ServerPlayerEntity p : sw.getPlayers()) if (p.squaredDistanceTo(this) < 200 * 200) Ui.toast(p, "ППО", "Ракету збито над містом!", 0x55FF55);
            discard();
            return;
        }
        Vec3d d = target.subtract(getPos());
        if (d.lengthSquared() < 4 || life > 400 || verticalCollision) {
            sw.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 2, 1, 1, 1, 0);
            sw.spawnParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 60, 3, 1, 3, 0.15);
            sw.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.HOSTILE, 8f, 0.5f);
            for (ServerPlayerEntity p : sw.getPlayers()) {
                if (p.isCreative() || p.isSpectator() || AirRaids.sheltered(p)) continue;
                double dist = Math.sqrt(p.squaredDistanceTo(this));
                if (dist < 12) p.damage(sw.getDamageSources().explosion(this, this), (float) Math.max(3, 16 * (1 - dist / 12)));
            }
            discard();
            return;
        }
        setVelocity(d.normalize().multiply(1.3));
        velocityModified = true;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return super.damage(source, amount);
    }

    @Override
    public boolean shouldSave() { return false; }

    @Override
    public boolean isPushable() { return false; }
}
