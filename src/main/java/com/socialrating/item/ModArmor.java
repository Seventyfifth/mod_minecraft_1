package com.socialrating.item;

import com.socialrating.SocialRatingMod;
import com.socialrating.core.CityState;
import com.socialrating.quest.Quests;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Six armour sets, from early-game to endgame. Wearing a full set gives a set bonus (see {@link #tickBonuses}).
 * <pre>
 *  atb         АТБ-Тактікал       cheap starter, speed
 *  builder     Будівельник         hard hat & hi-vis, resistance
 *  vyshyvanka  Вишиванка           light, +rating over time, luck
 *  pixel       ММ-14 «Піксель»     military, strength + night vision
 *  oligarch    Олігарх             gold suit, absorption, shop discounts
 *  cossack     Кібер-Козак         endgame, fire resistance + regen + strength
 * </pre>
 */
public final class ModArmor {
    private ModArmor() {}

    public record SetInfo(String id, String title, int[] defense, int durability, float toughness, float kb, Rarity rarity, String bonus) {}

    public static final Map<String, SetInfo> SETS = new HashMap<>();
    private static final Map<String, RegistryEntry<ArmorMaterial>> MATERIALS = new HashMap<>();

    private static void set(String id, String title, int boots, int legs, int chest, int helm, int durability, float tough, float kb, Rarity r, String bonus) {
        SETS.put(id, new SetInfo(id, title, new int[]{boots, legs, chest, helm}, durability, tough, kb, r, bonus));
        EnumMap<ArmorItem.Type, Integer> def = new EnumMap<>(ArmorItem.Type.class);
        def.put(ArmorItem.Type.BOOTS, boots);
        def.put(ArmorItem.Type.LEGGINGS, legs);
        def.put(ArmorItem.Type.CHESTPLATE, chest);
        def.put(ArmorItem.Type.HELMET, helm);
        def.put(ArmorItem.Type.BODY, chest);
        ArmorMaterial m = new ArmorMaterial(def, 15, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, () -> Ingredient.ofItems(Items.IRON_INGOT),
                List.of(new ArmorMaterial.Layer(SocialRatingMod.id(id))), tough, kb);
        MATERIALS.put(id, Registry.registerReference(Registries.ARMOR_MATERIAL, SocialRatingMod.id(id), m));
    }

    static {
        set("atb", "АТБ-Тактікал", 1, 3, 4, 1, 12, 0f, 0f, Rarity.COMMON, "Швидкість I — тікати від акцій");
        set("builder", "Будівельник", 2, 4, 5, 2, 18, 0.5f, 0.05f, Rarity.COMMON, "Опір I — каска рятує");
        set("vyshyvanka", "Вишиванка", 2, 4, 5, 2, 16, 0f, 0f, Rarity.UNCOMMON, "Удача + рейтинг з часом");
        set("pixel", "ММ-14 «Піксель»", 3, 6, 7, 3, 28, 1.5f, 0.1f, Rarity.RARE, "Сила I + нічне бачення");
        set("oligarch", "Олігарх", 3, 6, 8, 3, 32, 2.5f, 0.1f, Rarity.EPIC, "Поглинання + знижки в магазинах");
        set("cossack", "Кібер-Козак", 4, 7, 9, 4, 40, 3.5f, 0.15f, Rarity.EPIC, "Сила, регенерація, вогнестійкість");
    }

    public static class SetPiece extends ArmorItem {
        private final String setId;

        public SetPiece(String setId, RegistryEntry<ArmorMaterial> mat, Type type, Settings s) {
            super(mat, type, s);
            this.setId = setId;
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            SetInfo i = SETS.get(setId);
            tooltip.add(Text.literal("Комплект «" + i.title() + "»").formatted(Formatting.GOLD));
            tooltip.add(Text.literal("Повний сет: " + i.bonus()).formatted(Formatting.GRAY));
        }
    }

    static Item piece(String set, String slot) {
        SetInfo i = SETS.get(set);
        ArmorItem.Type t = switch (slot) {
            case "helmet" -> ArmorItem.Type.HELMET;
            case "chestplate" -> ArmorItem.Type.CHESTPLATE;
            case "leggings" -> ArmorItem.Type.LEGGINGS;
            default -> ArmorItem.Type.BOOTS;
        };
        Item it = new SetPiece(set, MATERIALS.get(set), t, new Item.Settings().maxDamage(t.getMaxDamage(i.durability())).rarity(i.rarity()));
        return ModItems.regArmor(set + "_" + slot, it);
    }

    static void init() {}

    /** Called every 40 ticks for each player. */
    public static void tickBonuses(ServerPlayerEntity p, long time) {
        for (String id : SETS.keySet()) {
            if (Quests.wearing(p, SocialRatingMod.MOD_ID + ":" + id + "_") < 4) continue;
            switch (id) {
                case "atb" -> p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0, true, false));
                case "builder" -> p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0, true, false));
                case "vyshyvanka" -> {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 60, 0, true, false));
                    if (time % 1200 == 0 && CityState.of(p).rating < 2000) com.socialrating.core.Econ.addRating(p, 3, "Вишиванка");
                }
                case "pixel" -> {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, 0, true, false));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false));
                }
                case "oligarch" -> p.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 60, 0, true, false));
                case "cossack" -> {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, 1, true, false));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 60, 0, true, false));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 60, 0, true, false));
                }
                default -> {}
            }
            Quests.progress(p, "event", "fullset:" + id, 1);
        }
    }
}
