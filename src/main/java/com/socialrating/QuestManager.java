package com.socialrating;

import com.socialrating.item.MemeItems;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * EPIC 30-CHAPTER, 6-ACT KYIV RPG CAMPAIGN (v8.0.0):
 * Long, smooth, progressive RPG campaign spanning jobs, armor crafting/progression, Metro, Air Raids,
 * Bank Heists, Pechersk Court, Poligon, all 4 Multi-Phase Bosses, and Grand Presidential Inauguration!
 */
public final class QuestManager {
    // ACT I (1-5): Прибуття в Мегаполіс
    public static final int Q_TALK_DIIA = 0;
    public static final int Q_DRINK_COFFEE = 1;
    public static final int Q_FIRST_JOB = 2;
    public static final int Q_FIRST_DELIVERY = 3;
    public static final int Q_RIDE_METRO = 4;

    // ACT II (6-10): Повсякдення Києва
    public static final int Q_DRINK_UZ_TEA = 5;
    public static final int Q_OPEN_PARCEL = 6;
    public static final int Q_RIDE_BIKE = 7;
    public static final int Q_EAT_FOOD = 8;
    public static final int Q_EQUIP_ATB_ARMOR = 9;

    // ACT III (11-15): Випробування Незламності
    public static final int Q_BLACKOUT = 10;
    public static final int Q_MONO_DEPOSIT = 11;
    public static final int Q_SURVIVE_ALARM = 12;
    public static final int Q_GET_EXEMPTION = 13;
    public static final int Q_PASS_TCK = 14;

    // ACT IV (16-20): Тіньовий Київ
    public static final int Q_SPIN_CASINO = 15;
    public static final int Q_BUY_FLIPPER = 16;
    public static final int Q_HEIST_VAULT = 17;
    public static final int Q_CLEAR_WANTED = 18;
    public static final int Q_SURVIVE_COURT = 19;

    // ACT V (21-26): Оборона Неба та Полювання на Босів
    public static final int Q_SHOOT_SHAHED = 20;
    public static final int Q_EQUIP_PIXEL_ARMOR = 21;
    public static final int Q_DEFEAT_BOSS = 22;
    public static final int Q_DEFEAT_BARON = 23;
    public static final int Q_DEFEAT_BLACKOUT = 24;
    public static final int Q_MEGAPHONE = 25;

    // ACT VI (27-30): Шлях на Банкову (ФІНАЛ)
    public static final int Q_REACH_CAPITAL = 26;
    public static final int Q_DEFEAT_BUREAUCRAT = 27;
    public static final int Q_EQUIP_OLIGARCH_ARMOR = 28;
    public static final int Q_FINALE_INAUGURATION = 29;
    public static final int Q_ALL_DONE = 30;

    private static final Map<UUID, Integer> PROGRESS = new HashMap<>();

    private QuestManager() {}

    public static void clear() { PROGRESS.clear(); }

    public static int getStage(ServerPlayerEntity player) {
        return PROGRESS.getOrDefault(player.getUuid(), 0);
    }

    public static void setStage(UUID id, int stage) {
        PROGRESS.put(id, Math.max(0, Math.min(Q_ALL_DONE, stage)));
    }

    public static Map<UUID, Integer> allStages() { return PROGRESS; }

    public static String getQuestLabel(ServerPlayerEntity player) {
        return switch (getStage(player)) {
            case Q_TALK_DIIA -> "Акт I [1/30]: Поговори в Центрі «Дія»";
            case Q_DRINK_COFFEE -> "Акт I [2/30]: Випий Каву у Коломойського";
            case Q_FIRST_JOB -> "Акт I [3/30]: Обери Роботу й візьми Зарплату";
            case Q_FIRST_DELIVERY -> "Акт I [4/30]: Виконай Доставку Кур'єра";
            case Q_RIDE_METRO -> "Акт I [5/30]: Пройди Турнікет і проїдь у Метро";
            case Q_DRINK_UZ_TEA -> "Акт II [6/30]: Випий Чай УЗ на Вокзалі";
            case Q_OPEN_PARCEL -> "Акт II [7/30]: Відкрий Посилку Нової Пошти";
            case Q_RIDE_BIKE -> "Акт II [8/30]: Проїдься на Велосипеді «Слуга Народа»";
            case Q_EAT_FOOD -> "Акт II [9/30]: З'їж Борщ або Шаурму у Ашота";
            case Q_EQUIP_ATB_ARMOR -> "Акт II [10/30]: Вдягни елемент Броні «АТБ-Тактікал»";
            case Q_BLACKOUT -> "Акт III [11/30]: БЛЕКАУТ! Запусти Павербанк/Генератор";
            case Q_MONO_DEPOSIT -> "Акт III [12/30]: Поклади депозит у Монобанку";
            case Q_SURVIVE_ALARM -> "Акт III [13/30]: Переживи Тривогу в Укритті/Метро";
            case Q_GET_EXEMPTION -> "Акт III [14/30]: Купи Бронь у Лікаря ВЛК (1100+ Рейт.)";
            case Q_PASS_TCK -> "Акт III [15/30]: Пройди ТЦК або відслужи на Полігоні";
            case Q_SPIN_CASINO -> "Акт IV [16/30]: Крутни слоти в Казино 777";
            case Q_BUY_FLIPPER -> "Акт IV [17/30]: Купи Фліппер-Зеро на Чорному Ринку";
            case Q_HEIST_VAULT -> "Акт IV [18/30]: Зламай Сейф ПриватБанку!";
            case Q_CLEAR_WANTED -> "Акт IV [19/30]: Зніми Розшук (Адвокат/Паспорт)";
            case Q_SURVIVE_COURT -> "Акт IV [20/30]: Пройди Суд у Палаці Правосуддя";
            case Q_SHOOT_SHAHED -> "Акт V [21/30]: Збий 3D «Шахед-136» у небі!";
            case Q_EQUIP_PIXEL_ARMOR -> "Акт V [22/30]: Вдягни Тактичну Броню «ММ-14 Піксель»";
            case Q_DEFEAT_BOSS -> "Акт V [23/30]: БОСС I — Глава Податкової (Метро-2)";
            case Q_DEFEAT_BARON -> "Акт V [24/30]: БОСС II — Барон 90-х (Підвал Казино)";
            case Q_DEFEAT_BLACKOUT -> "Акт V [25/30]: БОСС III — Фантом Блекауту (ТЕЦ-5)";
            case Q_MEGAPHONE -> "Акт V [26/30]: Агітація Мегафоном на Майдані";
            case Q_REACH_CAPITAL -> "Акт VI [27/30]: Накопич 2000+ ₴ капіталу";
            case Q_DEFEAT_BUREAUCRAT -> "Акт VI [28/30]: БОСС IV — Кібер-Бюрократ (Під Судом)";
            case Q_EQUIP_OLIGARCH_ARMOR -> "Акт VI [29/30]: Вдягни Кібер-Броню «Олігарх»";
            case Q_FINALE_INAUGURATION -> "Акт VI [30/30]: 2000+ Рейтингу + Булава Президента!";
            default -> "🏆 ПРЕЗИДЕНТ КИЄВА (Усі 30 глав пройдено!)";
        };
    }

    public static String getStoryBriefing(ServerPlayerEntity player) {
        return switch (getStage(player)) {
            case Q_TALK_DIIA -> "§e[АКТ I • 1/30] §fЗайди в будівлю «ДІЯ» біля Майдану й поговори з Консультантом.";
            case Q_DRINK_COFFEE -> "§e[АКТ I • 2/30] §fЗайди у ПриватБанк, поговори з Коломойським і випий його Каву!";
            case Q_FIRST_JOB -> "§e[АКТ I • 3/30] §fВідкрий Смартфон (ПКМ) → вкладка «Робота», обери професію та забери першу Зарплату!";
            case Q_FIRST_DELIVERY -> "§e[АКТ I • 4/30] §fУ Смартфоні → «Робота» натисни «Взяти Замовлення» й достав його по місту!";
            case Q_RIDE_METRO -> "§e[АКТ I • 5/30] §fПройди турнікет у Метро «Хрещатик», спустись ескалатором і поїдь на іншу станцію через Табло!";
            case Q_DRINK_UZ_TEA -> "§e[АКТ II • 6/30] §fНа Вокзалі «УЗ» купи у Провідниці й випий легендарний Чай у підстаканнику!";
            case Q_OPEN_PARCEL -> "§e[АКТ II • 7/30] §fУ відділенні «Нова Пошта» купи й відкрий Посилку-сюрприз!";
            case Q_RIDE_BIKE -> "§e[АКТ II • 8/30] §fСядь на Велосипед «Слуга Народа» біля ПриватБанку (або купи у Смартфоні) й проїдься!";
            case Q_EAT_FOOD -> "§e[АКТ II • 9/30] §fЗаглянь у «Шаурма 24/7» до Ашота — з'їж Шаурму або Борщ із пампушками!";
            case Q_EQUIP_ATB_ARMOR -> "§e[АКТ II • 10/30] §fКупи в АТБ (або скрафти) та вдягни будь-який елемент Броні «АТБ-Тактікал»!";
            case Q_BLACKOUT -> "§c[АКТ III • 11/30] §fАварійний Блекаут! Запусти Павербанк або натисни ПКМ по Генератору на Майдані!";
            case Q_MONO_DEPOSIT -> "§e[АКТ III • 12/30] §fВідкрий Смартфон → «Моно» й поклади 200 ₴ на Депозит під відсотки!";
            case Q_SURVIVE_ALARM -> "§c[АКТ III • 13/30] §fПід час Повітряної Тривоги (або /rp alarm) спустись в «УКРИТТЯ ↓» чи Метро до відбою!";
            case Q_GET_EXEMPTION -> "§e[АКТ III • 14/30] §fНабери 1100+ Рейтингу й оформи Бронь від ТЦК у Лікаря ВЛК!";
            case Q_PASS_TCK -> "§e[АКТ III • 15/30] §fПройди перевірку Патруля ТЦК із Бронню або пройди службу на Полігоні «Десна-3000»!";
            case Q_SPIN_CASINO -> "§e[АКТ IV • 16/30] §fЗайди в Казино «Лас-Дніпро 777» і крутни 3-барабанні слоти!";
            case Q_BUY_FLIPPER -> "§e[АКТ IV • 17/30] §fЗнайди «Чорний Ринок» у південному провулку й купи Фліппер-Зеро у Бариги «Тінь»!";
            case Q_HEIST_VAULT -> "§c[АКТ IV • 18/30] §fЗа допомогою Фліппера-Зеро зламай Броньований Сейф ПриватБанку!";
            case Q_CLEAR_WANTED -> "§e[АКТ IV • 19/30] §fЗніми Розшук через Адвоката в Смартфоні, Підробний Паспорт або Хабар!";
            case Q_SURVIVE_COURT -> "§e[АКТ IV • 20/30] §fПотрап у Палац Печерського Суду (вдар Коломойського) та обери лінію захисту!";
            case Q_SHOOT_SHAHED -> "§c[АКТ V • 21/30] §fПід час тривоги збий у небі справжній 3D «Шахед-136» (луком / тапком / батареєю)!";
            case Q_EQUIP_PIXEL_ARMOR -> "§e[АКТ V • 22/30] §fВдягни Тактичну Броню «ММ-14 Піксель» (продається у Сержанта на Полігоні або в Смартфоні)!";
            case Q_DEFEAT_BOSS -> "§4[АКТ V • 23/30] §fВикористай Ключ-Карту Метро-2 і здолай БОССА I — Главу Податкової 3000!";
            case Q_DEFEAT_BARON -> "§5[АКТ V • 24/30] §fСпустись у підвал під Казино 777 і здолай БОССА II — Барона 90-х!";
            case Q_DEFEAT_BLACKOUT -> "§b[АКТ V • 25/30] §fЗайди на Підстанцію «ТЕЦ-5» і здолай БОССА III — Фантома Блекауту!";
            case Q_MEGAPHONE -> "§e[АКТ V • 26/30] §fВийди на Майдан Незалежності й проведи потужну агітацію Мегафоном!";
            case Q_REACH_CAPITAL -> "§6[АКТ VI • 27/30] §fСтань справжнім магнатом — накопич 2000+ ₴ (гаманець + банк)!";
            case Q_DEFEAT_BUREAUCRAT -> "§4[АКТ VI • 28/30] §fСпустись у секретний бункер під Печерським Судом і переможи ФІНАЛЬНОГО БОССА IV!";
            case Q_EQUIP_OLIGARCH_ARMOR -> "§6[АКТ VI • 29/30] §fВдягни легендарну Кібер-Броню «Олігарх / Президент»!";
            case Q_FINALE_INAUGURATION -> "§6[АКТ VI • 30/30 — ФІНАЛ] §fНабери 2000+ Рейтингу й підніми Булаву Президента на Майдані!";
            default -> "§a[УСІ 30 ГЛАВ ПРОЙДЕНО!] §fТи — Президент Мегаполісу Незламності!";
        };
    }

    public static void completeIfStage(ServerPlayerEntity player, int requiredStage) {
        int current = getStage(player);
        if (current != requiredStage) return;

        // Smooth Act Gating Checks
        if (requiredStage == Q_GET_EXEMPTION && SocialRatingManager.getRating(player) < 1100) {
            DialogueManager.showBanner(player, "§eПОТРІБНО 1100+ РЕЙТИНГУ", "§fПідніми рейтинг, щоб завершити главу 14/30!");
            return;
        }
        if (requiredStage == Q_FINALE_INAUGURATION && SocialRatingManager.getRating(player) < 2000) {
            DialogueManager.showBanner(player, "§eПОТРІБНО 2000+ РЕЙТИНГУ", "§fДля Інавгурації потрібно 2000+ Соціального Рейтингу!");
            return;
        }

        int next = current + 1;
        PROGRESS.put(player.getUuid(), next);

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.95f, 1.15f);
        DialogueManager.showBanner(player, "§a§l✓ ГЛАВУ " + (requiredStage + 1) + "/30 ПРОЙДЕНО!", "§eДалі: §f" + getQuestLabel(player));

        switch (requiredStage) {
            case Q_TALK_DIIA -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 3));
                RpSystem.addUah(player, 150, "Глава 1/30");
                SocialRatingManager.addRating(player, 50, "Глава 1/30! +50");
            }
            case Q_DRINK_COFFEE -> {
                RpSystem.addUah(player, 150, "Глава 2/30");
                SocialRatingManager.addRating(player, 50, "Глава 2/30! +50");
            }
            case Q_FIRST_JOB -> {
                RpSystem.addUah(player, 180, "Глава 3/30");
                SocialRatingManager.addRating(player, 60, "Перша робота! +60");
            }
            case Q_FIRST_DELIVERY -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 4));
                RpSystem.addUah(player, 200, "Глава 4/30");
                SocialRatingManager.addRating(player, 60, "Перша доставка! +60");
            }
            case Q_RIDE_METRO -> {
                RpSystem.addUah(player, 200, "Акт I завершено!");
                SocialRatingManager.addRating(player, 80, "АКТ I ЗАВЕРШЕНО! +80");
            }
            case Q_DRINK_UZ_TEA -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.GOLDEN_SEEDS, 1));
                SocialRatingManager.addRating(player, 70, "Глава 6/30! +70");
            }
            case Q_OPEN_PARCEL -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.SALO_CHOCOLATE, 1));
                SocialRatingManager.addRating(player, 70, "Глава 7/30! +70");
            }
            case Q_RIDE_BIKE -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.TRAFFIC_CONE, 1));
                RpSystem.addUah(player, 250, "Глава 8/30");
                SocialRatingManager.addRating(player, 80, "Глава 8/30! +80");
            }
            case Q_EAT_FOOD -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_HELMET, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.GRANDMA_COMPOTE, 1));
                SocialRatingManager.addRating(player, 80, "Глава 9/30! +80");
            }
            case Q_EQUIP_ATB_ARMOR -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.POWERBANK, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 500, 0));
                SocialRatingManager.addRating(player, 90, "АКТ II ЗАВЕРШЕНО! +90");
            }
            case Q_BLACKOUT -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.NOKIA_3310, 1));
                RpSystem.addUah(player, 300, "Глава 11/30");
                SocialRatingManager.addRating(player, 90, "Пережили Блекаут! +90");
            }
            case Q_MONO_DEPOSIT -> {
                RpSystem.addUah(player, 250, "Глава 12/30");
                SocialRatingManager.addRating(player, 80, "Інвестор Монобанку! +80");
            }
            case Q_SURVIVE_ALARM -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.BOW, 1));
                player.getInventory().offerOrDrop(new ItemStack(Items.ARROW, 24));
                RpSystem.addUah(player, 300, "Глава 13/30");
                SocialRatingManager.addRating(player, 100, "Безпека в Укритті! +100");
            }
            case Q_GET_EXEMPTION -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.CURSED_COUPON, 1));
                SocialRatingManager.addRating(player, 100, "Офіційна Бронь! +100");
            }
            case Q_PASS_TCK -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.VYSHYVANKA_AMULET, 1));
                RpSystem.addUah(player, 400, "Акт III завершено!");
                SocialRatingManager.addRating(player, 120, "АКТ III ЗАВЕРШЕНО! +120");
            }
            case Q_SPIN_CASINO -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.UNO_REVERSE, 1));
                SocialRatingManager.addRating(player, 90, "Глава 16/30! +90");
            }
            case Q_BUY_FLIPPER -> {
                RpSystem.addUah(player, 300, "Глава 17/30");
                SocialRatingManager.addRating(player, 90, "Хакерський арсенал! +90");
            }
            case Q_HEIST_VAULT -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.FAKE_PASSPORT, 1));
                SocialRatingManager.addRating(player, 120, "Пограбування Століття! +120");
            }
            case Q_CLEAR_WANTED -> {
                RpSystem.addUah(player, 350, "Глава 19/30");
                SocialRatingManager.addRating(player, 90, "Чистий перед законом! +90");
            }
            case Q_SURVIVE_COURT -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO2_KEY, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.PIXEL_HELMET, 1));
                SocialRatingManager.addRating(player, 140, "АКТ IV ЗАВЕРШЕНО! +140");
            }
            case Q_SHOOT_SHAHED -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.PIXEL_CHESTPLATE, 1));
                RpSystem.addUah(player, 500, "Глава 21/30");
                SocialRatingManager.addRating(player, 150, "Герой ППО! +150");
            }
            case Q_EQUIP_PIXEL_ARMOR -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.SLAP_GLOVE, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.GRANNY_SLIPPER, 1));
                SocialRatingManager.addRating(player, 120, "Бойова готовність! +120");
            }
            case Q_DEFEAT_BOSS -> {
                RpSystem.addUah(player, 600, "Глава 23/30");
                SocialRatingManager.addRating(player, 180, "БОСС I ЗДОЛАНИЙ! +180");
            }
            case Q_DEFEAT_BARON -> {
                RpSystem.addUah(player, 800, "Глава 24/30");
                SocialRatingManager.addRating(player, 200, "БОСС II ЗДОЛАНИЙ! +200");
            }
            case Q_DEFEAT_BLACKOUT -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.MEGAPHONE, 1));
                SocialRatingManager.addRating(player, 220, "БОСС III ЗДОЛАНИЙ! +220");
            }
            case Q_MEGAPHONE -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.QUANTUM_DUMPLING, 2));
                SocialRatingManager.addRating(player, 160, "АКТ V ЗАВЕРШЕНО! +160");
            }
            case Q_REACH_CAPITAL -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.OLIGARCH_HELMET, 1));
                SocialRatingManager.addRating(player, 180, "Фінансовий магнат! +180");
            }
            case Q_DEFEAT_BUREAUCRAT -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.OLIGARCH_CHESTPLATE, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.OLIGARCH_LEGGINGS, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.OLIGARCH_BOOTS, 1));
                SocialRatingManager.addRating(player, 350, "ФІНАЛЬНИЙ БОСС ПОВАЛЕНИЙ! +350");
            }
            case Q_EQUIP_OLIGARCH_ARMOR -> {
                RpSystem.addUah(player, 1500, "Глава 29/30");
                SocialRatingManager.addRating(player, 250, "Королівська Кібер-Броня! +250");
            }
            case Q_FINALE_INAUGURATION -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 24));
                player.getInventory().offerOrDrop(new ItemStack(Items.NETHERITE_INGOT, 4));
                if (player.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.8, player.getZ(), 120, 2.8, 1.8, 2.8, 0.3);
                    for (ServerPlayerEntity p : sw.getServer().getPlayerManager().getPlayerList()) {
                        DialogueManager.showBanner(p, "§6§l🇺🇦 ВЕЛИКА ІНАВГУРАЦІЯ!", "§e" + player.getName().getString() + " пройшов усі 30 глав!");
                    }
                }
                SocialRatingManager.addRating(player, 1000, "ІНАВГУРАЦІЯ ПРЕЗИДЕНТА! +1000");
            }
            default -> {}
        }

        if (player.getServer() != null) {
            SocialRatingManager.save(player.getServer());
        }
    }
}
