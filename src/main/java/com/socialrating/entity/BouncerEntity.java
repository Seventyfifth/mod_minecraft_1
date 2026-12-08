package com.socialrating.entity;

import com.socialrating.QuestManager;
import com.socialrating.RpSystem;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Peaceful Interactive City NPCs, Shopkeepers & Black Market Dealer (v6.0.0 Economy — UAH ₴ & Emeralds!):
 * - Барига «Тінь» (Чорний Ринок: sells Flipper Zero, Fake Passport, Handcuffs, Bribe Stack, Turbo Vape, Non-Stop!)
 * - Консультант «Дії», Провідниця УЗ, Касир АТБ, Оператор НП, Ашот, Охоронець Метро, Секретар, Охоронець Казино
 */
public class BouncerEntity extends PathAwareEntity {
    public BouncerEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("§5§lОхоронець Казино «777»"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createBouncerAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
        this.goalSelector.add(2, new LookAroundGoal(this));
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (this.getWorld().isClient || !(player instanceof ServerPlayerEntity sp)) return ActionResult.SUCCESS;

        ItemStack held = player.getStackInHand(hand);
        String name = this.getCustomName() != null ? this.getCustomName().getString() : "";
        boolean hasEmerald = held.isOf(Items.EMERALD);

        // 0. БАРИГА «ТІНЬ» — ЧОРНИЙ РИНОК (Sells illegal RP gear for ₴!)
        if (name.contains("Барига") || name.contains("Тінь")) {
            if (player.isSneaking()) {
                // Sneak + Right-Click buys Fake Passport (450 ₴)
                if (RpSystem.spendUah(sp, 450)) {
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.FAKE_PASSPORT, 1));
                    playDealSound();
                    sp.sendMessage(Text.literal("§8§l[☠ БАРИГА «ТІНЬ»] §fТихо… тримай §bПідробний Паспорт §7(-450 ₴)§f! Знімає будь-який розшук!"), false);
                } else {
                    sp.sendMessage(Text.literal("§8§l[☠ БАРИГА] §cПідробний Паспорт коштує 450 ₴! (Тримай Смарагд = Пачка Хабарів, Залізо = Кайданки, Золото = Турбо-Вейп)"), false);
                }
            } else if (hasEmerald) {
                if (!player.isCreative()) held.decrement(1);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BRIBE_STACK, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§8§l[☠ БАРИГА «ТІНЬ»] §fЗа Смарагд тримай §aПачку Хабарів§f! Колектори й судді її обожнюють."), false);
            } else if (held.isOf(Items.IRON_INGOT)) {
                if (!player.isCreative()) held.decrement(1);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.HANDCUFFS, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§8§l[☠ БАРИГА «ТІНЬ»] §fЗа Залізо тримай §9Кайданки§f!"), false);
            } else if (held.isOf(Items.GOLD_INGOT)) {
                if (!player.isCreative()) held.decrement(1);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.TURBO_VAPE, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§8§l[☠ БАРИГА «ТІНЬ»] §fЗа Золото тримай §7Турбо-Вейп 9000§f!"), false);
            } else if (RpSystem.spendUah(sp, 600)) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.FLIPPER_ZERO, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§8§l[☠ БАРИГА «ТІНЬ»] §fКуплено §6Фліппер-Зеро §7(-600 ₴)§f! Зламує Банкомати, Метро і Сейф ПриватБанку!"), false);
            } else {
                sp.sendMessage(Text.literal("§8§l[☠ ЧОРНИЙ РИНОК] §fПрайс Бариги: §6ПКМ (600₴) = Фліппер-Зеро§f | §bShift+ПКМ (450₴) = Підробний Паспорт§f | §aСмарагд = Хабар§f | §fЗалізо = Кайданки | Золото = Вейп!"), false);
            }
            return ActionResult.SUCCESS;
        }

        // 1. ЦНАП / Центр «Дія»
        if (name.contains("Дія")) {
            if (QuestManager.getStage(sp) == QuestManager.Q_TALK_DIIA) {
                QuestManager.completeIfStage(sp, QuestManager.Q_TALK_DIIA);
                return ActionResult.SUCCESS;
            }
            if (hasEmerald) {
                if (!player.isCreative()) held.decrement(1);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 4));
                playDealSound();
                sp.sendMessage(Text.literal("§f§l[📱 ЦЕНТР «ДІЯ»] §aОплачено! §fОсь твої §a4 Жетони Метро§f!"), false);
            } else if (RpSystem.spendUah(sp, 60)) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 2));
                playDealSound();
                sp.sendMessage(Text.literal("§f§l[📱 ЦЕНТР «ДІЯ»] §aКуплено 2 Жетони Метро за 60 ₴! §7(Відкривай Смартфон ПКМ для Роботи, Банку й Магазину!)"), false);
            } else {
                sp.sendMessage(Text.literal("§f§l[📱 ЦЕНТР «ДІЯ»] §f2 Жетони Метро = 60 ₴ (або 1 Смарагд = 4 шт). Твоя ціль: " + QuestManager.getQuestLabel(sp)), false);
            }
            return ActionResult.SUCCESS;
        }

        // 2. Провідниця Укрзалізниці (Вокзал УЗ)
        if (name.contains("УЗ") || name.contains("Провідниця")) {
            if (hasEmerald) {
                if (!player.isCreative()) held.decrement(1);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.UZ_TEA, 2));
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.STATION_SHAWARMA, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§9§l[🚂 ПРОВІДНИЦЯ УЗ] §fТримай §e2 Чаї у підстаканнику§f та свіжу Шаурму!"), false);
            } else if (RpSystem.spendUah(sp, 75)) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.UZ_TEA, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§9§l[🚂 ПРОВІДНИЦЯ УЗ] §fГарячий §eЧай у підстаканнику§f за 75 ₴! (+50% Енергії!)"), false);
            } else {
                sp.sendMessage(Text.literal("§9§l[🚂 ПРОВІДНИЦЯ УЗ] §fЧай у підстаканнику коштує §675 ₴ §fабо §a1 Смарагд§f!"), false);
            }
            return ActionResult.SUCCESS;
        }

        // 3. Касир АТБ
        if (name.contains("АТБ")) {
            if (hasEmerald) {
                if (!player.isCreative()) held.decrement(1);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_BAG, 1));
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ENERGY_DRINK, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§9§l[🛒 КАСИР АТБ] §fТримай §9Пакет АТБ§f і §bЕнергетик Non-Stop§f!"), false);
            } else if (RpSystem.spendUah(sp, 120)) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ENERGY_DRINK, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§9§l[🛒 КАСИР АТБ] §fКуплено §bЕнергетик Non-Stop§f за 120 ₴! (За 1 Смарагд дам Пакет АТБ!)"), false);
            } else {
                sp.sendMessage(Text.literal("§9§l[🛒 КАСИР АТБ] §fПакет брати будете? Non-Stop = §6120 ₴§f, Пакет АТБ + Non-Stop = §a1 Смарагд§f!"), false);
            }
            return ActionResult.SUCCESS;
        }

        // 4. Оператор Нової Пошти
        if (name.contains("Нова Пошта")) {
            if (hasEmerald && held.getCount() >= 2) {
                if (!player.isCreative()) held.decrement(2);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.NOVA_POSHTA_BOX, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§c§l[📦 НОВА ПОШТА] §fВаша посилка видана без черги! Відкрий її на ПКМ!"), false);
            } else if (RpSystem.spendUah(sp, 220)) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.NOVA_POSHTA_BOX, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§c§l[📦 НОВА ПОШТА] §fПосилка-сюрприз оплачена за 220 ₴!"), false);
            } else {
                sp.sendMessage(Text.literal("§c§l[📦 НОВА ПОШТА] §fПосилка-сюрприз коштує §6220 ₴ §fабо §a2 Смарагди§f!"), false);
            }
            return ActionResult.SUCCESS;
        }

        // 5. Ашот — Шаурма 24/7
        if (name.contains("Ашот")) {
            if (hasEmerald) {
                if (!player.isCreative()) held.decrement(1);
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.STATION_SHAWARMA, 2));
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BORSCHT_BOWL, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§6§l[🌯 АШОТ] §fБрат, тримай 2 гарячі Шаурми і тарілку Борщу з пампушками!"), false);
            } else if (RpSystem.spendUah(sp, 95)) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.STATION_SHAWARMA, 1));
                playDealSound();
                sp.sendMessage(Text.literal("§6§l[🌯 АШОТ] §fСоковита Шаурма за 95 ₴! Смачного, брат!"), false);
            } else {
                sp.sendMessage(Text.literal("§6§l[🌯 АШОТ] §fШаурма = §695 ₴§f, або за §a1 Смарагд§f нагодую Шаурмою + Борщем!"), false);
            }
            return ActionResult.SUCCESS;
        }

        // 6. Охоронець Метро
        if (name.contains("Метро")) {
            sp.sendMessage(Text.literal("§2§l[🚇 ОХОРОНЕЦЬ МЕТРО] §fПриклади Жетон (60₴ в Дії) або Картку Monobank до Турнікета! Стрибати зайцем = штраф + Розшук!"), false);
            return ActionResult.SUCCESS;
        }

        // 7. Секретар Офісу Президента
        if (name.contains("Секретар")) {
            if (!sp.getInventory().contains(new ItemStack(MemeItems.BOSS_COMPASS))) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BOSS_COMPASS, 1));
                sp.sendMessage(Text.literal("§e§l[🏛 ОФІС ПРЕЗИДЕНТА] §fТримай §6Босс-Радар§f! Знайди й здолай усіх 4 Босів міста!"), false);
            } else {
                sp.sendMessage(Text.literal("§e§l[🏛 ОФІС ПРЕЗИДЕНТА] §fПереможено Босів: §6" + RpSystem.countDefeatedBosses(sp) + "/4§f. " + QuestManager.getStoryBriefing(sp)), false);
            }
            return ActionResult.SUCCESS;
        }

        // 8. Peaceful Casino Bouncer
        sp.sendMessage(Text.literal("§5§l[🎰 ОХОРОНЕЦЬ КАЗИНО] §fДобрий вечір! Крути «Три Сімки»… але в §cпідвал під казино§f не спускайся — там засів §5Барон 90-х§f!"), false);
        return ActionResult.SUCCESS;
    }

    private void playDealSound() {
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1.0f, 1.15f);
    }
}
