package com.socialrating.client;

import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.sound.MemeSounds;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;

/**
 * Looping "Слуга Народа" soundtrack that plays automatically while riding PresidentBikeEntity
 * and stops immediately when the player dismounts!
 */
public class BikeMusicSoundInstance extends MovingSoundInstance {
    private final ClientPlayerEntity player;

    public BikeMusicSoundInstance(ClientPlayerEntity player) {
        super(MemeSounds.SLUGA_NARODA_THEME, SoundCategory.RECORDS, SoundInstance.createRandom());
        this.player = player;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.85f;
        this.pitch = 1.0f;
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }

    @Override
    public boolean canPlay() {
        return !this.player.isRemoved() && this.player.getVehicle() instanceof PresidentBikeEntity;
    }

    @Override
    public void tick() {
        if (this.player.isRemoved() || !this.player.isAlive() || !(this.player.getVehicle() instanceof PresidentBikeEntity)) {
            this.setDone();
            return;
        }
        this.x = this.player.getX();
        this.y = this.player.getY();
        this.z = this.player.getZ();
    }
}
