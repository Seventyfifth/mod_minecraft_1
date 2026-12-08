package com.socialrating.item;

import com.socialrating.SocialRatingMod;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 3 Custom Ukrainian RPG Armor Materials (Minecraft 1.21.1 Fabric Yarn RegistryEntry<ArmorMaterial>):
 * 1. ATB_TACTICAL   — Street starter/mid tactical set (Iron+ grade, courier & speed set bonus!)
 * 2. ZSU_PIXEL      — High-tier MM-14 Pixel tactical plate armor (Diamond+ grade, NVG + Resistance + Air-Raid protection!)
 * 3. OLIGARCH_CYBER — Endgame Black & Gold luxury cyber armor (Netherite+ grade, Strength II + Resistance II + passive ₴!)
 */
public final class MemeArmorMaterials {
    public static final RegistryEntry<ArmorMaterial> ATB_TACTICAL = register(
            "atb_tactical",
            defenseMap(2, 5, 6, 2, 4),
            12,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            () -> Ingredient.ofItems(Items.IRON_INGOT),
            0.5f,
            0.0f
    );

    public static final RegistryEntry<ArmorMaterial> ZSU_PIXEL = register(
            "zsu_pixel",
            defenseMap(3, 6, 8, 3, 10),
            15,
            SoundEvents.ITEM_ARMOR_EQUIP_IRON,
            () -> Ingredient.ofItems(Items.DIAMOND),
            2.5f,
            0.15f
    );

    public static final RegistryEntry<ArmorMaterial> OLIGARCH_CYBER = register(
            "oligarch_cyber",
            defenseMap(4, 7, 9, 4, 12),
            20,
            SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
            () -> Ingredient.ofItems(Items.NETHERITE_INGOT),
            4.0f,
            0.25f
    );

    private MemeArmorMaterials() {}

    private static Map<ArmorItem.Type, Integer> defenseMap(int boots, int leggings, int chest, int helmet, int body) {
        EnumMap<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.BOOTS, boots);
        map.put(ArmorItem.Type.LEGGINGS, leggings);
        map.put(ArmorItem.Type.CHESTPLATE, chest);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.BODY, body);
        return map;
    }

    private static RegistryEntry<ArmorMaterial> register(
            String id,
            Map<ArmorItem.Type, Integer> defense,
            int enchantability,
            RegistryEntry<SoundEvent> equipSound,
            Supplier<Ingredient> repairIngredient,
            float toughness,
            float knockbackResistance
    ) {
        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(Identifier.of(SocialRatingMod.MOD_ID, id)));
        ArmorMaterial mat = new ArmorMaterial(defense, enchantability, equipSound, repairIngredient, layers, toughness, knockbackResistance);
        return Registry.registerReference(Registries.ARMOR_MATERIAL, Identifier.of(SocialRatingMod.MOD_ID, id), mat);
    }

    public static void init() {
        // Trigger static registration
    }
}
