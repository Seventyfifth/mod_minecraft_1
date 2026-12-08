package com.socialrating.entity;

import com.socialrating.SocialRatingMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class MemeEntities {
    public static final EntityType<KolomoyskyEntity> KOLOMOYSKY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "kolomoysky"),
            EntityType.Builder.create(KolomoyskyEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f)
                    .build()
    );

    public static final EntityType<PresidentBikeEntity> PRESIDENT_BIKE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "president_bike"),
            EntityType.Builder.create(PresidentBikeEntity::new, SpawnGroup.MISC)
                    .dimensions(0.9f, 1.15f)
                    .build()
    );

    private MemeEntities() {}

    public static void init() {
        FabricDefaultAttributeRegistry.register(KOLOMOYSKY, KolomoyskyEntity.createKolomoyskyAttributes());
        FabricDefaultAttributeRegistry.register(PRESIDENT_BIKE, PresidentBikeEntity.createBikeAttributes());
    }
}
