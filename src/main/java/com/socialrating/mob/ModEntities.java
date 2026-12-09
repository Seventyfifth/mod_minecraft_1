package com.socialrating.mob;

import com.socialrating.SocialRatingMod;
import com.socialrating.npc.CityNpcEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEntities {
    private ModEntities() {}

    public static final EntityType<CityNpcEntity> CITY_NPC = reg("city_npc",
            EntityType.Builder.create(CityNpcEntity::new, SpawnGroup.MISC).dimensions(0.6f, 1.8f).maxTrackingRange(10));
    public static final EntityType<ThugEntity> THUG = reg("thug",
            EntityType.Builder.create(ThugEntity::new, SpawnGroup.MONSTER).dimensions(0.6f, 1.8f).maxTrackingRange(10));
    public static final EntityType<BossEntity> BOSS = reg("boss",
            EntityType.Builder.create(BossEntity::new, SpawnGroup.MONSTER).dimensions(0.9f, 2.6f).maxTrackingRange(12));
    public static final EntityType<ShahedEntity> SHAHED = reg("shahed",
            EntityType.Builder.create(ShahedEntity::new, SpawnGroup.MONSTER).dimensions(2.2f, 0.8f).maxTrackingRange(16));
    public static final EntityType<MissileEntity> MISSILE = reg("missile",
            EntityType.Builder.create(MissileEntity::new, SpawnGroup.MISC).dimensions(0.8f, 3.0f).maxTrackingRange(16));
    public static final EntityType<BikeEntity> BIKE = reg("president_bike",
            EntityType.Builder.create(BikeEntity::new, SpawnGroup.MISC).dimensions(0.8f, 1.2f).maxTrackingRange(10));
    public static final EntityType<TaxiEntity> TAXI = reg("taxi",
            EntityType.Builder.create(TaxiEntity::new, SpawnGroup.MISC).dimensions(2.0f, 1.5f).makeFireImmune().maxTrackingRange(12));

    private static <T extends Entity> EntityType<T> reg(String name, EntityType.Builder<T> b) {
        return Registry.register(Registries.ENTITY_TYPE, SocialRatingMod.id(name), b.build(name));
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(CITY_NPC, CityNpcEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(THUG, ThugEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BOSS, BossEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(SHAHED, ShahedEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MISSILE, MissileEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BIKE, BikeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(TAXI, TaxiEntity.createAttributes());
    }
}
