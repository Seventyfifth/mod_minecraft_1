package com.socialrating.client;

import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.sound.MemeSounds;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;

/**
 * Looping 3D "Слуга Народа" soundtrack attached directly to any ridden PresidentBikeEntity!
 * Both the rider AND all nearby players in multiplayer hear it following the bike in real time,
 * and it stops immediately the instant the rider dismounts!
 */
public class BikeMusicSoundInstance extends MovingSoundInstance {
    private final PresidentBikeEntity bike;

    public BikeMusicSoundInstance(PresidentBikeEntity bike) {
        super(MemeSounds.SLUGA_NARODA_THEME, SoundCategory.RECORDS, SoundInstance.createRandom());
        this.bike = bike;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 1.0f;
        this.pitch = 1.0f;
        this.x = bike.getX();
        this.y = bike.getY();
        this.z = bike.getZ();
    }

    @Override
    public boolean canPlay() {
        return !this.bike.isRemoved() && this.bike.isAlive() && this.bike.hasPassengers();
    }

    @Override
    public void tick() {
        if (this.bike.isRemoved() || !this.bike.isAlive() || !this.bike.hasPassengers()) {
            this.setDone();
            return;
        }
        this.x = this.bike.getX();
        this.y = this.bike.getY();
        this.z = this.bike.getZ();
    }
}
