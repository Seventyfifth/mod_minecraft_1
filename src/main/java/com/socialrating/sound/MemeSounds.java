package com.socialrating.sound;

import com.socialrating.SocialRatingMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class MemeSounds {
    public static final SoundEvent KOLOMOYSKY_COFFEE = register("kolomoysky_coffee");
    public static final SoundEvent KOLOMOYSKY_DEAL = register("kolomoysky_deal");
    public static final SoundEvent KOLOMOYSKY_ANGRY = register("kolomoysky_angry");
    public static final SoundEvent KOLOMOYSKY_IDLE = register("kolomoysky_idle");
    public static final SoundEvent SLUGA_NARODA_THEME = register("sluga_naroda_theme");

    private MemeSounds() {}

    private static SoundEvent register(String name) {
        Identifier id = Identifier.of(SocialRatingMod.MOD_ID, name);
        return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
    }

    public static void init() {
        // Static fields register sounds when loaded
    }
}
