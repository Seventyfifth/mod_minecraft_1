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

    public static final EntityType<PoliceEntity> POLICE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "police"),
            EntityType.Builder.create(PoliceEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f)
                    .build()
    );

    public static final EntityType<DoctorEntity> DOCTOR = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "doctor"),
            EntityType.Builder.create(DoctorEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f)
                    .build()
    );

    public static final EntityType<TckOfficerEntity> TCK_OFFICER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "tck_officer"),
            EntityType.Builder.create(TckOfficerEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f)
                    .build()
    );

    public static final EntityType<BouncerEntity> BOUNCER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "bouncer"),
            EntityType.Builder.create(BouncerEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f)
                    .build()
    );

    public static final EntityType<MemeBossEntity> MEME_BOSS = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "meme_boss"),
            EntityType.Builder.create(MemeBossEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.75f, 2.35f)
                    .build()
    );

    public static final EntityType<ShahedDroneEntity> SHAHED_DRONE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "shahed_drone"),
            EntityType.Builder.create(ShahedDroneEntity::new, SpawnGroup.MONSTER)
                    .dimensions(2.0f, 1.1f)
                    .build()
    );

    public static final EntityType<BallisticMissileEntity> BALLISTIC_MISSILE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SocialRatingMod.MOD_ID, "ballistic_missile"),
            EntityType.Builder.create(BallisticMissileEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.4f, 3.2f)
                    .build()
    );

    private MemeEntities() {}

    public static void init() {
        FabricDefaultAttributeRegistry.register(KOLOMOYSKY, KolomoyskyEntity.createKolomoyskyAttributes());
        FabricDefaultAttributeRegistry.register(PRESIDENT_BIKE, PresidentBikeEntity.createBikeAttributes());
        FabricDefaultAttributeRegistry.register(POLICE, PoliceEntity.createPoliceAttributes());
        FabricDefaultAttributeRegistry.register(DOCTOR, DoctorEntity.createDoctorAttributes());
        FabricDefaultAttributeRegistry.register(TCK_OFFICER, TckOfficerEntity.createTckAttributes());
        FabricDefaultAttributeRegistry.register(BOUNCER, BouncerEntity.createBouncerAttributes());
        FabricDefaultAttributeRegistry.register(MEME_BOSS, MemeBossEntity.createBossAttributes());
        FabricDefaultAttributeRegistry.register(SHAHED_DRONE, ShahedDroneEntity.createDroneAttributes());
        FabricDefaultAttributeRegistry.register(BALLISTIC_MISSILE, BallisticMissileEntity.createMissileAttributes());
    }
}
