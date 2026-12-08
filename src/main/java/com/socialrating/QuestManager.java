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
 * Full 15-Chapter City Story Campaign: "ХРОНІКИ МІСТА НЕЗЛАМНОСТІ"
 * 100% playable inside the auto-generated city & underground Metro without vanilla mining!
 */
public final class QuestManager {
    public static final int Q_TALK_DIIA = 0;            // Ch.1: Talk to Diia Consultant at CNAP
    public static final int Q_DRINK_COFFEE = 1;         // Ch.2: Drink Privat Coffee from Kolomoysky
    public static final int Q_RIDE_METRO = 2;           // Ch.3: Pass through Metro Turnstile with Token
    public static final int Q_DRINK_UZ_TEA = 3;         // Ch.4: Drink UZ Tea from Railway Conductor
    public static final int Q_OPEN_PARCEL = 4;          // Ch.5: Open Nova Poshta Parcel
    public static final int Q_RIDE_BIKE = 5;            // Ch.6: Ride Servant of the People Bicycle
    public static final int Q_EAT_FOOD = 6;             // Ch.7: Eat Shawarma or Borscht
    public static final int Q_BLACKOUT = 7;             // Ch.8: Survive Blackout with Powerbank or Generator!
    public static final int Q_GET_EXEMPTION = 8;        // Ch.9: Buy Draft Exemption from VLK Doctor
    public static final int Q_PASS_TCK = 9;             // Ch.10: Pass TCK Check with Exemption in inventory
    public static final int Q_SPIN_CASINO = 10;         // Ch.11: Spin the 3-reel Casino 777
    public static final int Q_MEGAPHONE = 11;           // Ch.12: Campaign with Politician's Megaphone
    public static final int Q_SURVIVE_COURT = 12;       // Ch.13: Survive a verdict in Pechersk Court!
    public static final int Q_DEFEAT_BOSS = 13;         // Ch.14: Enter Metro-2 Bunker & defeat Tax Boss 3000!
    public static final int Q_FINALE_INAUGURATION = 14; // Ch.15: 1800+ Rating & raise President's Mace!
    public static final int Q_ALL_DONE = 15;

    private static final Map<UUID, Integer> PROGRESS = new HashMap<>();

    private QuestManager() {}

    public static void clear() {
        PROGRESS.clear();
    }

    public static int getStage(ServerPlayerEntity player) {
        return PROGRESS.getOrDefault(player.getUuid(), 0);
    }

    public static void setStage(UUID id, int stage) {
        PROGRESS.put(id, Math.max(0, Math.min(Q_ALL_DONE, stage)));
    }

    public static Map<UUID, Integer> allStages() {
        return PROGRESS;
    }

    public static String getQuestLabel(ServerPlayerEntity player) {
        return switch (getStage(player)) {
            case Q_TALK_DIIA -> "Гл.1/15: Поговори в Центрі «Дія»";
            case Q_DRINK_COFFEE -> "Гл.2/15: Випий Каву у Коломойського";
            case Q_RIDE_METRO -> "Гл.3/15: Пройди Турнікет у Метро";
            case Q_DRINK_UZ_TEA -> "Гл.4/15: Випий Чай УЗ на Вокзалі";
            case Q_OPEN_PARCEL -> "Гл.5/15: Відкрий Посилку Нової Пошти";
            case Q_RIDE_BIKE -> "Гл.6/15: Поїдь на Велосипеді";
            case Q_EAT_FOOD -> "Гл.7/15: З'їж Борщ або Шаурму";
            case Q_BLACKOUT -> "Гл.8/15: БЛЕКАУТ! Запусти Павербанк/Пункт";
            case Q_GET_EXEMPTION -> "Гл.9/15: Купи Бронь у Лікаря ВЛК";
            case Q_PASS_TCK -> "Гл.10/15: Пройди перевірку ТЦК з Бронню";
            case Q_SPIN_CASINO -> "Гл.11/15: Крутни слоти в Казино 777";
            case Q_MEGAPHONE -> "Гл.12/15: Агітація Мегафоном на площі";
            case Q_SURVIVE_COURT -> "Гл.13/15: Переживи Печерський Суд";
            case Q_DEFEAT_BOSS -> "Гл.14/15: Метро-2! Переможи Главу Податкової";
            case Q_FINALE_INAUGURATION -> "Гл.15/15: 1800+ Рейтингу + Булава!";
            default -> "ПРЕЗИДЕНТ НЕЗЛАМНОСТІ (Сюжет пройдено!)";
        };
    }

    public static String getStoryBriefing(ServerPlayerEntity player) {
        return switch (getStage(player)) {
            case Q_TALK_DIIA -> "§e[ГЛАВА 1/15: ДОКУМЕНТИ В ДІЇ] §fТи прибув у Місто Незламності! Зайди у будівлю з вивіскою «ДІЯ» й натисни ПКМ по Консультанту.";
            case Q_DRINK_COFFEE -> "§e[ГЛАВА 2/15: КАВА З ОЛІГАРХОМ] §fЗайди в ПриватБанк («ПР24»), натисни ПКМ по Коломойському й випий його фірмову Каву!";
            case Q_RIDE_METRO -> "§e[ГЛАВА 3/15: ПІДЗЕМКА] §fЗнайди зелений вхід «М» у Метро «Хрещатик» і пройди через Турнікет за допомогою Жетона Метро!";
            case Q_DRINK_UZ_TEA -> "§e[ГЛАВА 4/15: ВОКЗАЛ УЗ] §fДоїдь метро на ст. Контрактова, зайди на Вокзал «УЗ», візьми у Провідниці й випий Чай у підстаканнику!";
            case Q_OPEN_PARCEL -> "§e[ГЛАВА 5/15: ПОСИЛКА БЕЗ ЧЕРГИ] §fЗайди у відділення «НП» (Нова Пошта) й відкрий Посилку Нової Пошти!";
            case Q_RIDE_BIKE -> "§e[ГЛАВА 6/15: НАРОДНИЙ ВИБІР] §fСядь на Велосипед «Слуга Народа» біля ПриватБанку й проїдься проспектом (натисни F5)!";
            case Q_EAT_FOOD -> "§e[ГЛАВА 7/15: ОБІД У АШОТА] §fЗаглянь у «ШАУР» або «АТБ» — з'їж Шаурму з Вокзалу або Борщ із Пампушками!";
            case Q_BLACKOUT -> "§c[ГЛАВА 8/15: БЛЕКАУТ У МІСТІ!] §fСвітло зникло! Використай Павербанк або натисни ПКМ по Генератору в Пункті Незламності на площі!";
            case Q_GET_EXEMPTION -> "§e[ГЛАВА 9/15: КОМІСІЯ ВЛК] §fЗайди в Медпункт «+ ВЛК» і купи у Лікаря Бронь від призову (4 Смарагди або Пачка Хабарів).";
            case Q_PASS_TCK -> "§e[ГЛАВА 10/15: ПАТРУЛЬ ТЦК] §fЗ Бронню в інвентарі підійди до Патруля ТЦК на головному проспекті!";
            case Q_SPIN_CASINO -> "§e[ГЛАВА 11/15: НІЧ У ЛАС-ДНІПРО] §fЗайди в Казино «777» і крутни 3-барабанні слоти!";
            case Q_MEGAPHONE -> "§e[ГЛАВА 12/15: ПЕРЕДВИБОРЧА ПРОМОВА] §fВийди на Центральну Площу й проведи агітацію Мегафоном Депутата!";
            case Q_SURVIVE_COURT -> "§e[ГЛАВА 13/15: ПЕЧЕРСЬКИЙ СУД] §fВдар Коломойського — Поліція відвезе тебе в Печерський Суд. Переживи вирок Судді!";
            case Q_DEFEAT_BOSS -> "§4[ГЛАВА 14/15: ТАЄМНИЦЯ МЕТРО-2 (БОСС!)] §fНатисни ПКМ Ключ-Картою Метро-2, потрап у секретний бункер і переможи §cГлаву Податкової 3000§f!";
            case Q_FINALE_INAUGURATION -> "§6[ГЛАВА 15/15 — ФІНАЛ: ІНАВГУРАЦІЯ!] §fНабери §a1800+ Соціального Рейтингу§f й підніми §6Булаву Президента§f біля Офісу Президента!";
            default -> "§a[СЮЖЕТ ЗАВЕРШЕНО!] §fТи — Легендарний Президент Міста Незламності! Досліджуй метро, казино, місто й грай із друзями!";
        };
    }

    public static void completeIfStage(ServerPlayerEntity player, int requiredStage) {
        int current = getStage(player);
        if (current != requiredStage) return;

        // Smooth Act Progression Gating (so story unfolds naturally instead of all in 2 minutes!)
        if (requiredStage == Q_OPEN_PARCEL && RpSystem.getUah(player) + RpSystem.getBankUah(player) < 350) {
            DialogueManager.showBanner(player, "§eАКТ II ЗАБЛОКОВАНО", "§fЗароби 350+ ₴ (Смартфон → Робота/Кур'єр), щоб відкрити наступний акт!");
            return;
        }
        if (requiredStage == Q_GET_EXEMPTION && SocialRatingManager.getRating(player) < 1100) {
            DialogueManager.showBanner(player, "§eАКТ III ЗАБЛОКОВАНО", "§fПідніми Соціальний Рейтинг до 1100+, щоб перейти далі!");
            return;
        }
        if (requiredStage == Q_FINALE_INAUGURATION && RpSystem.countDefeatedBosses(player) < 2) {
            DialogueManager.showBanner(player, "§eФІНАЛ ЗАБЛОКОВАНО", "§fПотрібно здолати щонайменше 2 Босів міста (зараз: " + RpSystem.countDefeatedBosses(player) + "/4)!");
            return;
        }

        int next = current + 1;
        PROGRESS.put(player.getUuid(), next);

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.9f, 1.15f);
        DialogueManager.showBanner(player, "§a§l✓ ГЛАВУ " + (requiredStage + 1) + "/15 ПРОЙДЕНО!", "§eДалі: §f" + getQuestLabel(player));

        switch (requiredStage) {
            case Q_TALK_DIIA -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 4));
                player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 4));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 1/15 ПРОЙДЕНА!] §f«Дія» видала тобі 4 Жетони Метро + 4 Смарагди!"), false);
                SocialRatingManager.addRating(player, 80, "Глава 1: Документи в Дії! +80");
            }
            case Q_DRINK_COFFEE -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 3));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 2/15 ПРОЙДЕНА!] §fКоломойський схвалив! Нагорода: +3 Смарагди!"), false);
                SocialRatingManager.addRating(player, 90, "Глава 2: Кава з Олігархом! +90");
            }
            case Q_RIDE_METRO -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 2));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 3/15 ПРОЙДЕНА!] §fСпустись по сходах на платформу й сідай на експрес до Контрактової!"), false);
                SocialRatingManager.addRating(player, 90, "Глава 3: Метро Хрещатик! +90");
            }
            case Q_DRINK_UZ_TEA -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.NOVA_POSHTA_BOX, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.GOLDEN_SEEDS, 1));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 4/15 ПРОЙДЕНА!] §fТобі видано Посилку Нової Пошти та загадковий артефакт!"), false);
                SocialRatingManager.addRating(player, 100, "Глава 4: Чай Укрзалізниці! +100");
            }
            case Q_OPEN_PARCEL -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_BAG, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.SALO_CHOCOLATE, 1));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 5/15 ПРОЙДЕНА!] §fНагорода: Безрозмірний Пакет АТБ та загадковий бонус!"), false);
                SocialRatingManager.addRating(player, 100, "Глава 5: Посилка без черги! +100");
            }
            case Q_RIDE_BIKE -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.BORSCHT_BOWL, 2));
                player.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 2));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.TRAFFIC_CONE, 1));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 6/15 ПРОЙДЕНА!] §fНагорода: 2 Алмази, 2 Борщі й таємний сувенір з дороги!"), false);
                SocialRatingManager.addRating(player, 120, "Глава 6: Народний Велосипед! +120");
            }
            case Q_EAT_FOOD -> {
                // Trigger Story Blackout!
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.POWERBANK, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.GRANDMA_COMPOTE, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 600, 0));
                player.sendMessage(Text.literal("§c§l[⚡ АВАРІЙНИЙ БЛЕКАУТ!] §fУ місті зникло світло! Швидко використай §eПавербанк§f або Генератор на площі!"), false);
                SocialRatingManager.addRating(player, 100, "Глава 7: Ситний обід! +100");
            }
            case Q_BLACKOUT -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 5));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.NOKIA_3310, 1));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 8/15 ПРОЙДЕНА!] §fСвітло повернулося! Нагорода: 5 Смарагдів та легенда 2000-х!"), false);
                SocialRatingManager.addRating(player, 120, "Глава 8: Пережили Блекаут! +120");
            }
            case Q_GET_EXEMPTION -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.BRIBE_STACK, 2));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.CURSED_COUPON, 1));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 9/15 ПРОЙДЕНА!] §fНагорода: 2 Пачки Хабарів та дивний документ з ВЛК!"), false);
                SocialRatingManager.addRating(player, 140, "Глава 9: Бронь ВЛК! +140");
            }
            case Q_PASS_TCK -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 6));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.BANDURA, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.VYSHYVANKA_AMULET, 1));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 10/15 ПРОЙДЕНА!] §fНагорода: §eБандура Незламності§f, 6 Смарагдів та Оберіг!"), false);
                SocialRatingManager.addRating(player, 150, "Глава 10: ТЦК відпустили! +150");
            }
            case Q_SPIN_CASINO -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.MEGAPHONE, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.UNO_REVERSE, 1));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 11/15 ПРОЙДЕНА!] §fНагорода: Мегафон Депутата та секретна картка Казино!"), false);
                SocialRatingManager.addRating(player, 120, "Глава 11: Фарт у Лас-Дніпро! +120");
            }
            case Q_MEGAPHONE -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.MONO_CARD, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.QUANTUM_DUMPLING, 2));
                player.sendMessage(Text.literal("§a§l[ГЛАВА 12/15 ПРОЙДЕНА!] §fНагорода: Чорна Картка Monobank та загадкові вареники!"), false);
                SocialRatingManager.addRating(player, 150, "Глава 12: Агітація! +150");
            }
            case Q_SURVIVE_COURT -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO2_KEY, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.SLAP_GLOVE, 1));
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.GRANNY_SLIPPER, 1));
                player.sendMessage(Text.literal("§4§l[ГЛАВА 13/15 ПРОЙДЕНА!] §eТи знайшов §cКлюч-Карту Метро-2§e! Натисни нею ПКМ, щоб увійти в Бункер Босса (видано Лапу Ляпаса + Тапок Бабусі)!"), false);
                SocialRatingManager.addRating(player, 180, "Глава 13: Загартований Судом! +180");
            }
            case Q_DEFEAT_BOSS -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.PRESIDENT_MACE, 1));
                player.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 8));
                player.sendMessage(Text.literal("§6§l[ГЛАВА 14/15 — БОСС ПОВАЛЕНИЙ!!] §eТи переміг Главу Податкової 3000 і здобув §6БУЛАВУ ПРЕЗИДЕНТА§e!"), false);
                SocialRatingManager.addRating(player, 350, "ПЕРЕМОГА В МЕТРО-2! +350");
            }
            case Q_FINALE_INAUGURATION -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 16));
                player.getInventory().offerOrDrop(new ItemStack(Items.NETHERITE_INGOT, 3));
                if (player.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.8, player.getZ(), 100, 2.5, 1.5, 2.5, 0.28);
                    for (ServerPlayerEntity p : sw.getServer().getPlayerManager().getPlayerList()) {
                        p.sendMessage(Text.literal("§6§l[🇺🇦 ІНАВГУРАЦІЯ!] §eГравець " + player.getName().getString() + " пройшов усі 15 глав і став ПРЕЗИДЕНТОМ МІСТА НЕЗЛАМНОСТІ!"), false);
                    }
                }
                SocialRatingManager.addRating(player, 1000, "ІНАВГУРАЦІЯ ПРЕЗИДЕНТА! +1000");
            }
            default -> {}
        }

        player.sendMessage(Text.literal(getStoryBriefing(player)), false);
        if (player.getServer() != null) {
            SocialRatingManager.save(player.getServer());
        }
    }
}
