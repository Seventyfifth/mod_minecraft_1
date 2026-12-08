package com.socialrating.entity;

import com.socialrating.DialogueManager;
import com.socialrating.QuestManager;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Interactive City RPG NPCs (v7.0.0) — ALL open crisp Zero-Blur RPG Dialogue Windows with choices!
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

        String name = this.getCustomName() != null ? this.getCustomName().getString() : "";

        if (name.contains("Барига") || name.contains("Тінь")) {
            DialogueManager.open(sp, "blackmarket_npc", "§8§l☠ БАРИГА «ТІНЬ» [ЧОРНИЙ РИНОК]", 0xFFEF4444,
                    "Тсс… тихо. Потрібні серйозні інструменти для справ у місті? Обирай товар, зайвих питань не став.",
                    "🐬 Фліппер-Зеро (650 ₴ — злом сейфів і банкоматів)",
                    "🪪 Підробний Паспорт (450 ₴ — знімає весь розшук)",
                    "💵 Пачка Хабарів (400 ₴ — вирішує питання)",
                    "⛓ Кайданки (350 ₴)");
            return ActionResult.SUCCESS;
        }

        if (name.contains("Дія")) {
            DialogueManager.open(sp, "diia_npc", "§f§l📱 КОНСУЛЬТАНТ ЦЕНТРУ «ДІЯ»", 0xFF38BDF8,
                    "Вітаємо у Мегаполісі Незламності! Твоя поточна ціль: " + QuestManager.getQuestLabel(sp),
                    "📋 Оформити документи / Перевірити сюжет",
                    "🚇 Купити 2 Жетони Метро (60 ₴)",
                    "📱 Відкрити Смартфон «Дія» (Робота, Банк, Карта)",
                    "До зустрічі");
            return ActionResult.SUCCESS;
        }

        if (name.contains("Сержант")) {
            DialogueManager.open(sp, "sergeant_poligon", "§2§l🪖 СЕРЖАНТ ПОЛІГОНУ «ДЕСНА-3000»", 0xFF22C55E,
                    "Рівняйсь, струнко! Проходь вправи й стріляй по мішенях — кожна вправа скорочує термін і приносить ₴! Також можу видати Тактичну Броню «ММ-14 Піксель».",
                    "🏹 Отримати Лук / Здати норматив (-15 сек + 50 ₴)",
                    "🪖 Купити Повну Броню «ММ-14 Піксель» (950 ₴)",
                    "⏱ Скільки залишилось до дембеля?",
                    "Слухаюсь!");
            return ActionResult.SUCCESS;
        }

        if (name.contains("УЗ") || name.contains("Провідниця")) {
            DialogueManager.open(sp, "shop_uz", "§9§l🚂 ПРОВІДНИЦЯ УКРЗАЛІЗНИЦІ", 0xFF3B82F6,
                    "Чайок у фірмовому підстаканнику брати будете? Потяг до перемоги відправляється за розкладом!",
                    "🫖 Чай Укрзалізниці (75 ₴ — +50% Енергії)",
                    "🌯 Вокзальна Шаурма (95 ₴)",
                    "🎸 Бандура Незламності (850 ₴)",
                    "Не зараз");
            return ActionResult.SUCCESS;
        }

        if (name.contains("АТБ")) {
            DialogueManager.open(sp, "shop_atb", "§9§l🛒 КАСИР ГІПЕРМАРКЕТУ АТБ", 0xFF2563EB,
                    "Добрий день! Пакет брати будете? Сьогодні акція на енергетики, павербанки та нову Броню «АТБ-Тактікал»!",
                    "⚡ Енергетик Non-Stop (130 ₴ — +80% Енергії)",
                    "🛍 Безрозмірний Пакет АТБ (300 ₴)",
                    "🔋 Павербанк від Блекауту (350 ₴)",
                    "👕 Повний комплект Броні «АТБ-Тактікал» (450 ₴)");
            return ActionResult.SUCCESS;
        }

        if (name.contains("Нова Пошта")) {
            DialogueManager.open(sp, "shop_np", "§c§l📦 ОПЕРАТОР НОВОЇ ПОШТИ", 0xFFEF4444,
                    "Завтра буде вчора! Отримайте посилку-сюрприз або візьміть платне замовлення кур'єра по місту!",
                    "📦 Купити Посилку-сюрприз (220 ₴)",
                    "🚴 Взяти замовлення на доставку (+260–550 ₴)",
                    "Закрити");
            return ActionResult.SUCCESS;
        }

        if (name.contains("Ашот")) {
            DialogueManager.open(sp, "shop_ashot", "§6§l🌯 АШОТ — ШАУРМА 24/7", 0xFFF59E0B,
                    "Брат, заходь! Найсоковитіша шаурма та справжній борщ із пампушками у всьому мегаполісі!",
                    "🌯 Шаурма з Вокзалу (95 ₴)",
                    "🍲 Борщ із Пампушками (140 ₴ — +60% Енергії)",
                    "☕ Гаряча Кава (80 ₴)",
                    "Зайду пізніше");
            return ActionResult.SUCCESS;
        }

        if (name.contains("Секретар")) {
            DialogueManager.open(sp, "president_office", "§e§l🏛 СЕКРЕТАР ОФІСУ ПРЕЗИДЕНТА", 0xFFFACC15,
                    "Ласкаво просимо на Банкову! Коли здолаєте босів міста та пройдете сюжет, на вас чекає Інавгурація!",
                    "📜 Перевірити поточну главу сюжету",
                    "🧭 Отримати / Перевірити Босс-Радар (4 Боси)",
                    "Закрити");
            return ActionResult.SUCCESS;
        }

        if (name.contains("Метро")) {
            DialogueManager.showBanner(sp, "§2Ⓜ ОХОРОНЕЦЬ МЕТРО", "§fПриклади Жетон до турнікета, спускайся сходами — внизу Табло всіх 4 станцій!");
            return ActionResult.SUCCESS;
        }

        DialogueManager.showBanner(sp, "§5🎰 ОХОРОНЕЦЬ КАЗИНО", "§fУдачі на слотах! Але в підвал під казино краще без підготовки не спускатися…");
        return ActionResult.SUCCESS;
    }
}
