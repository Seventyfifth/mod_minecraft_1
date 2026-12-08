package com.socialrating;

import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PoliceEntity;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.item.MemeItems;
import com.socialrating.network.RpPayloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;

/**
 * GLOBAL RP SYSTEM v6.0.0:
 * - Real UAH (₴) Economy + Monobank Interest Deposit
 * - 7 RP Professions (Unemployed, Courier, Bike-Taxi, Police, Medic, Deputy, Hacker)
 * - Active Timed Courier Delivery Orders across the City!
 * - GTA-Style Wanted Level (0 to 5 Stars) with Police Waves & Court Arrest!
 * - Energy / Stamina (0-100%) restored by Ukrainian food, drinks & resting in Apartment
 * - Boss Trophy Tracker (4 Multi-Phase Bosses)
 * - Interactive Smartphone "Дія / Моно" Server Action Handler
 */
public final class RpSystem {
    public static final int PROF_UNEMPLOYED = 0;
    public static final int PROF_COURIER = 1;
    public static final int PROF_TAXI = 2;
    public static final int PROF_POLICE = 3;
    public static final int PROF_MEDIC = 4;
    public static final int PROF_DEPUTY = 5;
    public static final int PROF_HACKER = 6;

    public static final String[] PROF_NAMES = {
            "Безробітний",
            "Кур'єр Glovo/НП",
            "Вело-Таксист",
            "Поліцейський",
            "Медик ВЛК",
            "Депутат",
            "Хакер / Контрабандист"
    };

    public static final int[] PROF_SALARY = {0, 150, 220, 360, 320, 600, 260};

    // Action IDs sent from DiiaPhoneScreen!
    public static final int ACT_BANK_DEPOSIT = 1;
    public static final int ACT_BANK_WITHDRAW = 2;
    public static final int ACT_BUY_EMERALD = 3;
    public static final int ACT_SELL_EMERALD = 4;
    public static final int ACT_SET_PROFESSION = 5;
    public static final int ACT_CLAIM_SALARY = 6;
    public static final int ACT_START_DELIVERY = 7;
    public static final int ACT_BUY_SHOP_ITEM = 8;
    public static final int ACT_TAXI_PLAZA = 9;
    public static final int ACT_TAXI_APARTMENT = 10;
    public static final int ACT_CLEAR_WANTED_LAWYER = 11;
    public static final int ACT_SPIN_TIKTOK = 12;

    private static final Random RNG = new Random();

    private static final Map<UUID, Integer> UAH = new HashMap<>();
    private static final Map<UUID, Integer> BANK_UAH = new HashMap<>();
    private static final Map<UUID, Integer> WANTED = new HashMap<>();
    private static final Map<UUID, Integer> ENERGY = new HashMap<>();
    private static final Map<UUID, Integer> PROFESSION = new HashMap<>();
    private static final Map<UUID, Integer> BOSSES_MASK = new HashMap<>();
    private static final Map<UUID, Long> LAST_SALARY_MS = new HashMap<>();
    private static final Map<UUID, Long> LAST_WANTED_DECAY_MS = new HashMap<>();
    private static final Map<UUID, DeliveryOrder> ACTIVE_DELIVERIES = new HashMap<>();
    private static final Map<UUID, Long> TIKTOK_COOLDOWN = new HashMap<>();

    public static class DeliveryOrder {
        public final String targetName;
        public final BlockPos targetPos;
        public final int rewardUah;
        public final long expireMs;

        public DeliveryOrder(String targetName, BlockPos targetPos, int rewardUah, long expireMs) {
            this.targetName = targetName;
            this.targetPos = targetPos;
            this.rewardUah = rewardUah;
            this.expireMs = expireMs;
        }
    }

    private RpSystem() {}

    public static void clear() {
        UAH.clear();
        BANK_UAH.clear();
        WANTED.clear();
        ENERGY.clear();
        PROFESSION.clear();
        BOSSES_MASK.clear();
        LAST_SALARY_MS.clear();
        LAST_WANTED_DECAY_MS.clear();
        ACTIVE_DELIVERIES.clear();
        TIKTOK_COOLDOWN.clear();
    }

    public static void loadFromProps(Properties props) {
        clear();
        for (String key : props.stringPropertyNames()) {
            try {
                if (key.startsWith("uah_")) {
                    UAH.put(UUID.fromString(key.substring(4)), Integer.parseInt(props.getProperty(key)));
                } else if (key.startsWith("bank_")) {
                    BANK_UAH.put(UUID.fromString(key.substring(5)), Integer.parseInt(props.getProperty(key)));
                } else if (key.startsWith("wanted_")) {
                    WANTED.put(UUID.fromString(key.substring(7)), Integer.parseInt(props.getProperty(key)));
                } else if (key.startsWith("energy_")) {
                    ENERGY.put(UUID.fromString(key.substring(7)), Integer.parseInt(props.getProperty(key)));
                } else if (key.startsWith("prof_")) {
                    PROFESSION.put(UUID.fromString(key.substring(5)), Integer.parseInt(props.getProperty(key)));
                } else if (key.startsWith("bosses_")) {
                    BOSSES_MASK.put(UUID.fromString(key.substring(7)), Integer.parseInt(props.getProperty(key)));
                }
            } catch (Exception ignored) {}
        }
    }

    public static void saveToProps(Properties props) {
        for (var e : UAH.entrySet()) props.setProperty("uah_" + e.getKey(), String.valueOf(e.getValue()));
        for (var e : BANK_UAH.entrySet()) props.setProperty("bank_" + e.getKey(), String.valueOf(e.getValue()));
        for (var e : WANTED.entrySet()) props.setProperty("wanted_" + e.getKey(), String.valueOf(e.getValue()));
        for (var e : ENERGY.entrySet()) props.setProperty("energy_" + e.getKey(), String.valueOf(e.getValue()));
        for (var e : PROFESSION.entrySet()) props.setProperty("prof_" + e.getKey(), String.valueOf(e.getValue()));
        for (var e : BOSSES_MASK.entrySet()) props.setProperty("bosses_" + e.getKey(), String.valueOf(e.getValue()));
    }

    public static int getUah(ServerPlayerEntity p) {
        return UAH.computeIfAbsent(p.getUuid(), id -> 200);
    }

    public static int getBankUah(ServerPlayerEntity p) {
        return BANK_UAH.getOrDefault(p.getUuid(), 0);
    }

    public static int getWanted(ServerPlayerEntity p) {
        return WANTED.getOrDefault(p.getUuid(), 0);
    }

    public static int getEnergy(ServerPlayerEntity p) {
        return ENERGY.computeIfAbsent(p.getUuid(), id -> 100);
    }

    public static int getProfession(ServerPlayerEntity p) {
        return PROFESSION.getOrDefault(p.getUuid(), PROF_UNEMPLOYED);
    }

    public static int getBossesMask(ServerPlayerEntity p) {
        return BOSSES_MASK.getOrDefault(p.getUuid(), 0);
    }

    public static int countDefeatedBosses(ServerPlayerEntity p) {
        return Integer.bitCount(getBossesMask(p) & 0xF);
    }

    public static void markBossDefeated(ServerPlayerEntity p, int bossType) {
        if (bossType < 0 || bossType > 3) return;
        int cur = getBossesMask(p);
        BOSSES_MASK.put(p.getUuid(), cur | (1 << bossType));
        sync(p);
        if (p.getServer() != null) SocialRatingManager.save(p.getServer());
    }

    public static void addUah(ServerPlayerEntity p, int delta, String reason) {
        int cur = getUah(p);
        int next = Math.max(0, Math.min(9_999_999, cur + delta));
        UAH.put(p.getUuid(), next);
        sync(p);
        if (reason != null && !reason.isEmpty()) {
            String sign = delta >= 0 ? ("§a+" + delta + " ₴") : ("§c" + delta + " ₴");
            p.sendMessage(Text.literal("§e§l[₴ ГАМАНЕЦЬ] " + sign + " §7(" + reason + ") §fБаланс: §6" + next + " ₴"), true);
        }
        if (p.getServer() != null) SocialRatingManager.save(p.getServer());
    }

    public static boolean spendUah(ServerPlayerEntity p, int cost) {
        int cur = getUah(p);
        if (cur < cost) return false;
        UAH.put(p.getUuid(), cur - cost);
        sync(p);
        if (p.getServer() != null) SocialRatingManager.save(p.getServer());
        return true;
    }

    public static void addEnergy(ServerPlayerEntity p, int delta) {
        int cur = getEnergy(p);
        int next = Math.max(0, Math.min(100, cur + delta));
        ENERGY.put(p.getUuid(), next);
        sync(p);
    }

    public static void addWanted(ServerPlayerEntity p, int delta, String crimeReason) {
        if (p.isCreative()) return;
        int cur = getWanted(p);
        // Deputies are immune to minor 1-star offenses if currently at 0 stars!
        if (delta == 1 && cur == 0 && getProfession(p) == PROF_DEPUTY) {
            p.sendMessage(Text.literal("§6§l[ДЕПУТАТСЬКА НЕДОТОРКАННІСТЬ] §fДрібне порушення («" + crimeReason + "») зам'ято!"), true);
            return;
        }
        int next = Math.max(0, Math.min(5, cur + delta));
        WANTED.put(p.getUuid(), next);
        LAST_WANTED_DECAY_MS.put(p.getUuid(), System.currentTimeMillis());
        sync(p);

        if (delta > 0 && next > cur) {
            String stars = "★".repeat(next) + "☆".repeat(5 - next);
            p.sendMessage(Text.literal("§4§l[🚨 РОЗШУК " + stars + "] §c" + crimeReason + " §7(Скинути: Паспорт, Хабар або Адвокат у телефоні!)"), false);
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
                    SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 1.0f, 1.85f);
            if (next >= 3) {
                spawnWantedPoliceSquad(p, next >= 5 ? 3 : 2);
            }
        }
    }

    public static void clearWanted(ServerPlayerEntity p, String reason) {
        int prev = getWanted(p);
        WANTED.put(p.getUuid(), 0);
        sync(p);
        if (prev > 0) {
            QuestManager.completeIfStage(p, QuestManager.Q_CLEAR_WANTED);
        }
        if (reason != null && !reason.isEmpty()) {
            DialogueManager.showBanner(p, "§a§lРОЗШУК ЗНЯТО!", "§f" + reason);
        }
    }

    public static void sync(ServerPlayerEntity p) {
        ServerPlayNetworking.send(p, new RpPayloads.RpStateSyncPayload(
                getUah(p),
                getBankUah(p),
                getWanted(p),
                getEnergy(p),
                getProfession(p),
                getBossesMask(p)
        ));
    }

    public static void openPhoneGui(ServerPlayerEntity p) {
        sync(p);
        DeliveryOrder ord = ACTIVE_DELIVERIES.get(p.getUuid());
        String delText = (ord == null)
                ? "Немає активного замовлення"
                : ("Доставка → " + ord.targetName + " (" + ord.targetPos.getX() + ", " + ord.targetPos.getZ() + ") +" + ord.rewardUah + " ₴");
        BlockPos o = SocialRatingManager.getCityOrigin();
        String coords = (o == null)
                ? "Місто не знайдено"
                : ("Майдан:" + o.getX() + "," + o.getZ()
                + " | Приват:" + (o.getX() - 21) + "," + (o.getZ() - 20)
                + " | ТЕЦ-5:" + (o.getX() + 48) + "," + (o.getZ() - 48)
                + " | Суд:" + (o.getX() + 30) + "," + (o.getZ() + 20));
        ServerPlayNetworking.send(p, new RpPayloads.OpenPhoneScreenPayload(delText, coords));
    }

    public static void handlePhoneAction(ServerPlayerEntity p, int action, int param) {
        switch (action) {
            case ACT_BANK_DEPOSIT -> {
                int amt = Math.min(200, getUah(p));
                if (amt <= 0) {
                    p.sendMessage(Text.literal("§c§l[МОНОБАНК] §fУ гаманці недостатньо ₴ для депозиту!"), true);
                    return;
                }
                spendUah(p, amt);
                BANK_UAH.put(p.getUuid(), getBankUah(p) + amt);
                p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_CAT_PURREOW, SoundCategory.PLAYERS, 0.9f, 1.2f);
                p.sendMessage(Text.literal("§8§l[💳 МОНОБАНК] §aПокладено +" + amt + " ₴ на депозит (+5% кожні 4 хв)!"), true);
                QuestManager.completeIfStage(p, QuestManager.Q_MONO_DEPOSIT);
                sync(p);
            }
            case ACT_BANK_WITHDRAW -> {
                int curBank = getBankUah(p);
                int amt = Math.min(200, curBank);
                if (amt <= 0) {
                    p.sendMessage(Text.literal("§c§l[МОНОБАНК] §fНа депозиті 0 ₴!"), true);
                    return;
                }
                BANK_UAH.put(p.getUuid(), curBank - amt);
                addUah(p, amt, "Зняття з Монобанку");
                p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.3f);
            }
            case ACT_BUY_EMERALD -> {
                if (spendUah(p, 250)) {
                    p.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 1));
                    p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.PLAYERS, 0.9f, 1.2f);
                    p.sendMessage(Text.literal("§a§l[ОБМІННИК] §fКуплено 1 Смарагд за 250 ₴!"), true);
                } else {
                    p.sendMessage(Text.literal("§c§l[ОБМІННИК] §fПотрібно 250 ₴!"), true);
                }
            }
            case ACT_SELL_EMERALD -> {
                if (consumeItem(p, Items.EMERALD, 1)) {
                    addUah(p, 200, "Продаж Смарагда");
                    p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.4f);
                } else {
                    p.sendMessage(Text.literal("§c§l[ОБМІННИК] §fУ тебе немає Смарагда в інвентарі!"), true);
                }
            }
            case ACT_SET_PROFESSION -> {
                if (param < 0 || param >= PROF_NAMES.length) return;
                if (param == PROF_DEPUTY && SocialRatingManager.getRating(p) < 1300) {
                    p.sendMessage(Text.literal("§c§l[ВІДМОВА] §fЩоб стати Депутатом, потрібен Рейтинг §e1300+§f!"), false);
                    return;
                }
                PROFESSION.put(p.getUuid(), param);
                if (param == PROF_POLICE && !p.getInventory().contains(new ItemStack(MemeItems.HANDCUFFS))) {
                    p.getInventory().offerOrDrop(new ItemStack(MemeItems.HANDCUFFS, 1));
                    p.sendMessage(Text.literal("§9§l[ПОЛІЦІЯ] §fТобі видано службові §bКайданки§f! Можеш затримувати злочинців і друзів!"), false);
                }
                p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.8f, 1.25f);
                p.sendMessage(Text.literal("§b§l[💼 РОБОТА] §fТвоя нова професія: §e" + PROF_NAMES[param] + " §7(Зарплата: " + PROF_SALARY[param] + " ₴)!"), false);
                sync(p);
            }
            case ACT_CLAIM_SALARY -> {
                int prof = getProfession(p);
                if (prof == PROF_UNEMPLOYED) {
                    p.sendMessage(Text.literal("§e§l[БІРЖА ПРАЦІ] §fСпочатку обери професію у вкладці «Робота»!"), false);
                    return;
                }
                long now = System.currentTimeMillis();
                long last = LAST_SALARY_MS.getOrDefault(p.getUuid(), 0L);
                long waitMs = 150_000L; // 2.5 minutes between paydays
                if (now - last < waitMs) {
                    long leftSec = (waitMs - (now - last)) / 1000L;
                    p.sendMessage(Text.literal("§e§l[ЗАРПЛАТА] §fДо наступного авансу залишилося §c" + leftSec + " сек§f!"), true);
                    return;
                }
                if (getEnergy(p) < 15) {
                    p.sendMessage(Text.literal("§c§l[ВТОМА] §fЗамало енергії (" + getEnergy(p) + "%)! Поїж борщу/кави або відпочинь у квартирі!"), false);
                    return;
                }
                LAST_SALARY_MS.put(p.getUuid(), now);
                addEnergy(p, -20);
                int pay = PROF_SALARY[prof];
                addUah(p, pay, "Зарплата: " + PROF_NAMES[prof]);
                SocialRatingManager.addRating(p, 20, "Чесна праця! +20");
                QuestManager.completeIfStage(p, QuestManager.Q_FIRST_JOB);
                p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.9f, 1.35f);
            }
            case ACT_START_DELIVERY -> startCourierDelivery(p);
            case ACT_BUY_SHOP_ITEM -> handlePhoneShopPurchase(p, param);
            case ACT_TAXI_PLAZA -> {
                BlockPos plaza = SocialRatingManager.getCityPlazaPos();
                if (plaza == null) return;
                if (spendUah(p, 100)) {
                    p.dismountVehicle();
                    p.teleport(p.getServerWorld(), plaza.getX() + 0.5, plaza.getY() + 0.2, plaza.getZ() + 0.5, 0f, 0f);
                    p.sendMessage(Text.literal("§e§l[🚕 UKLON ТАКСІ] §fДоставлено на Центральну Площу! (-100 ₴)"), true);
                } else {
                    p.sendMessage(Text.literal("§c§l[🚕 ТАКСІ] §fПотрібно 100 ₴!"), true);
                }
            }
            case ACT_TAXI_APARTMENT -> {
                BlockPos o = SocialRatingManager.getCityOrigin();
                if (o == null) return;
                if (spendUah(p, 100)) {
                    BlockPos apt = o.add(-22, 1, -48);
                    p.dismountVehicle();
                    p.teleport(p.getServerWorld(), apt.getX() + 0.5, apt.getY() + 0.2, apt.getZ() + 0.5, 0f, 0f);
                    DialogueManager.showBanner(p, "§e🚕 UKLON ТАКСІ", "§fДоставлено до твоєї Квартири! (-100 ₴)");
                } else {
                    p.sendMessage(Text.literal("§c§l[🚕 ТАКСІ] §fПотрібно 100 ₴!"), true);
                }
            }
            case ACT_CLEAR_WANTED_LAWYER -> {
                if (getWanted(p) <= 0) {
                    p.sendMessage(Text.literal("§a§l[АДВОКАТ] §fТи не в розшуку!"), true);
                    return;
                }
                int cost = getWanted(p) * 200;
                if (spendUah(p, cost)) {
                    clearWanted(p, "Адвокат закрив справу за " + cost + " ₴!");
                    p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.PLAYERS, 1.0f, 1.1f);
                } else {
                    p.sendMessage(Text.literal("§c§l[АДВОКАТ] §fПотрібно " + cost + " ₴ для зняття " + getWanted(p) + "★!"), false);
                }
            }
            case ACT_SPIN_TIKTOK -> spinTikTokFromPhone(p);
            default -> {}
        }
    }

    private static void handlePhoneShopPurchase(ServerPlayerEntity p, int itemId) {
        ItemStack stack;
        int price;
        String label;
        switch (itemId) {
            case 0 -> { stack = new ItemStack(MemeItems.METRO_TOKEN, 2); price = 80; label = "2 Жетони Метро"; }
            case 1 -> { stack = new ItemStack(MemeItems.ENERGY_DRINK, 1); price = 140; label = "Енергетик Non-Stop"; }
            case 2 -> { stack = new ItemStack(MemeItems.POWERBANK, 1); price = 350; label = "Павербанк"; }
            case 3 -> { stack = new ItemStack(MemeItems.SLAP_GLOVE, 1); price = 800; label = "Лапа Ляпаса"; }
            case 4 -> { stack = new ItemStack(MemeItems.GRANNY_SLIPPER, 1); price = 950; label = "Тапок Бабусі"; }
            case 5 -> { stack = new ItemStack(MemeItems.PRESIDENT_BIKE, 1); price = 1200; label = "Велосипед «Слуга Народа»"; }
            case 6 -> { stack = new ItemStack(MemeItems.MEGAPHONE, 1); price = 1100; label = "Мегафон Депутата"; }
            case 7 -> { stack = new ItemStack(MemeItems.METRO2_KEY, 1); price = 1500; label = "Ключ-Карта Метро-2"; }
            default -> { return; }
        }
        if (spendUah(p, price)) {
            p.getInventory().offerOrDrop(stack);
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.4f);
            p.sendMessage(Text.literal("§a§l[🛒 ROZETKA / ДІЯ] §fКуплено: §e" + label + " §fза §6" + price + " ₴§f!"), false);
        } else {
            p.sendMessage(Text.literal("§c§l[🛒 МАГАЗИН] §fНедостатньо коштів! Потрібно §6" + price + " ₴ §f(у тебе: " + getUah(p) + " ₴)."), false);
        }
    }

    public static void startCourierDelivery(ServerPlayerEntity p) {
        BlockPos o = SocialRatingManager.getCityOrigin();
        if (o == null) {
            p.sendMessage(Text.literal("§cМісто ще не згенеровано!"), false);
            return;
        }
        if (ACTIVE_DELIVERIES.containsKey(p.getUuid())) {
            DeliveryOrder cur = ACTIVE_DELIVERIES.get(p.getUuid());
            p.sendMessage(Text.literal("§e§l[📦 КУР'ЄР] §fУ тебе вже є доставка → §b" + cur.targetName + " §f(X:" + cur.targetPos.getX() + ", Z:" + cur.targetPos.getZ() + ")!"), false);
            return;
        }
        String[] names = {"ПриватБанк", "АТБ-Маркет", "Нова Пошта", "Шаурма 24/7", "Медпункт ВЛК", "Казино 777", "Вокзал УЗ", "Печерський Суд", "Підстанція ТЕЦ-5", "Чорний Ринок"};
        BlockPos[] targets = {
                o.add(-21, 1, -20), o.add(-41, 1, -20), o.add(30, 1, -48), o.add(14, 1, -48),
                o.add(-42, 1, 17), o.add(-21, 1, 18), o.add(50, 1, 18), o.add(30, 1, 20),
                o.add(48, 1, -48), o.add(-43, 1, 43)
        };
        int idx = RNG.nextInt(names.length);
        int bonus = (getProfession(p) == PROF_COURIER) ? 180 : 0;
        int reward = 260 + RNG.nextInt(140) + bonus;
        DeliveryOrder order = new DeliveryOrder(names[idx], targets[idx], reward, System.currentTimeMillis() + 180_000L);
        ACTIVE_DELIVERIES.put(p.getUuid(), order);
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.5f);
        p.sendMessage(Text.literal("§a§l[📦 GLOVO ЗАМОВЛЕННЯ!] §fДостав замовлення в §e" + order.targetName
                + " §7(X: " + order.targetPos.getX() + ", Z: " + order.targetPos.getZ() + ")§f! Нагорода: §6+" + order.rewardUah + " ₴§f!"), false);
    }

    public static void spinTikTokFromPhone(ServerPlayerEntity sp) {
        long now = System.currentTimeMillis();
        if (now < TIKTOK_COOLDOWN.getOrDefault(sp.getUuid(), 0L)) {
            sp.sendMessage(Text.literal("§e§l[ТІКТОК] §fЗачекай кілька секунд перед наступним рілсом!"), true);
            return;
        }
        TIKTOK_COOLDOWN.put(sp.getUuid(), now + 12_000L);
        sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.8f);
        int roll = RNG.nextInt(4);
        switch (roll) {
            case 0 -> {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 2));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 300, 1));
                sp.sendMessage(Text.literal("§b§l[ТІКТОК] §fПопався Сігма-Едіт! Мотивація +30 ₴!"), false);
                addUah(sp, 30, "Донат у ТікТоці");
                SocialRatingManager.addRating(sp, 30, "Сігма-мотивація +30!", MemeItems.ANIM_PHONE_SWIPE);
            }
            case 1 -> {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 1));
                sp.sendMessage(Text.literal("§d§l[ТІКТОК] §fЗалип у брейнрот… -10% Енергії!"), false);
                addEnergy(sp, -10);
                SocialRatingManager.addRating(sp, -25, "Брейнрот у ТікТоці!", MemeItems.ANIM_PHONE_SWIPE);
            }
            case 2 -> {
                addUah(sp, 180, "Вірусний рілс 1M!");
                sp.sendMessage(Text.literal("§a§l[ТІКТОК] §fВідос залетів на мільйон! Монетизація: §6+180 ₴§f!"), false);
                SocialRatingManager.addRating(sp, 45, "Вірусний рілс +45!", MemeItems.ANIM_PHONE_SWIPE);
            }
            default -> {
                sp.getInventory().offerOrDrop(new ItemStack(Items.POISONOUS_POTATO, 1));
                sp.sendMessage(Text.literal("§e§l[ТІКТОК] §fСкам-реклама: ти замовив гнилу картоплю…"), false);
                SocialRatingManager.addRating(sp, -15, "Повівся на скам!", MemeItems.ANIM_PHONE_SWIPE);
            }
        }
    }

    public static void tick(MinecraftServer server, int globalTick) {
        long now = System.currentTimeMillis();
        BlockPos origin = SocialRatingManager.getCityOrigin();

        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            UUID id = p.getUuid();

            // 1. Check active Courier Delivery arrival!
            DeliveryOrder ord = ACTIVE_DELIVERIES.get(id);
            if (ord != null && globalTick % 10 == 0) {
                if (now > ord.expireMs) {
                    ACTIVE_DELIVERIES.remove(id);
                    p.sendMessage(Text.literal("§c§l[📦 КУР'ЄР] §fЧас доставки в " + ord.targetName + " вийшов! Замовлення скасовано."), false);
                } else if (p.getBlockPos().getSquaredDistance(ord.targetPos) <= 25.0) {
                    ACTIVE_DELIVERIES.remove(id);
                    addUah(p, ord.rewardUah, "Доставка в " + ord.targetName);
                    addEnergy(p, -10);
                    SocialRatingManager.addRating(p, 35, "Вчасна доставка! +35");
                    QuestManager.completeIfStage(p, QuestManager.Q_FIRST_DELIVERY);
                    p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8f, 1.3f);
                    if (p.getWorld() instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.5, p.getZ(), 20, 0.7, 0.7, 0.7, 0.1);
                    }
                    p.sendMessage(Text.literal("§a§l[📦 ДОСТАВЛЕНО!] §fЗамовлення в §e" + ord.targetName + " §fвиконано! Отримано §6+" + ord.rewardUah + " ₴§f!"), false);
                }
            }

            // 2. Monobank +5% Deposit Interest every 4 minutes (4800 ticks)!
            if (globalTick % 4800 == 0 && globalTick > 0) {
                int bank = getBankUah(p);
                if (bank >= 20) {
                    int interest = Math.max(5, bank / 20);
                    BANK_UAH.put(id, bank + interest);
                    p.sendMessage(Text.literal("§8§l[💳 МОНОБАНК] §aНараховано відсотки по депозиту: §6+" + interest + " ₴ §7(Разом у банку: " + (bank + interest) + " ₴)!"), false);
                    sync(p);
                }
            }

            // 3. Bike-Taxi passive bonus when riding President Bike!
            if (globalTick % 120 == 0 && getProfession(p) == PROF_TAXI
                    && p.getVehicle() instanceof PresidentBikeEntity bike
                    && bike.getVelocity().horizontalLengthSquared() > 0.01) {
                addUah(p, 35, "Вело-Таксі пасажир");
            }

            // 4. Medic passive aura heals nearby friends in multiplayer!
            if (globalTick % 80 == 0 && getProfession(p) == PROF_MEDIC) {
                for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
                    if (other != p && other.getWorld() == p.getWorld() && other.squaredDistanceTo(p) < 36.0 && other.getHealth() < other.getMaxHealth()) {
                        other.heal(2.0f);
                    }
                }
            }

            // 5. Energy drain (slow & fair) + Apartment rest recovery!
            if (globalTick % 160 == 0 && !p.isCreative()) {
                if (origin != null && p.getBlockPos().getSquaredDistance(origin.add(-22, 1, -48)) < 49.0) {
                    if (getEnergy(p) < 100) {
                        addEnergy(p, 15);
                        p.sendMessage(Text.literal("§a§l[🏠 КВАРТИРА] §fВідпочинок вдома… Енергія: §e" + getEnergy(p) + "%"), true);
                    }
                } else if (p.isSprinting()) {
                    addEnergy(p, -2);
                }
                if (getEnergy(p) <= 12) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 0, true, false));
                    p.sendMessage(Text.literal("§c§l[⚡ ВТОМА] §fЕнергія критично низька (" + getEnergy(p) + "%)! Випий каву, чай, енергетик або зайди в Квартиру!"), true);
                }
            }

            // 6. Wanted Level Decay (1 star every 60s) & Active Police Pursuit!
            int stars = getWanted(p);
            if (stars > 0 && !p.isCreative()) {
                long lastDecay = LAST_WANTED_DECAY_MS.getOrDefault(id, now);
                if (now - lastDecay >= 60_000L) {
                    LAST_WANTED_DECAY_MS.put(id, now);
                    WANTED.put(id, stars - 1);
                    sync(p);
                    p.sendMessage(Text.literal("§a§l[РОЗШУК] §fЗірка розшуку згасла! Залишилось: " + (stars - 1) + "★"), true);
                } else if (stars >= 4 && globalTick % 300 == 0 && !CourtSystem.isInTrial(id)) {
                    spawnWantedPoliceSquad(p, 1);
                }
            }

            // 7. v8.0.0 Custom Ukrainian Armor Set Bonuses + Story Progression Checks (every 2 sec)!
            if (globalTick % 40 == 0) {
                tickArmorSetBonusesAndQuests(p, globalTick);
            }
        }
    }

    private static void tickArmorSetBonusesAndQuests(ServerPlayerEntity p, int globalTick) {
        if (getUah(p) + getBankUah(p) >= 2000) {
            QuestManager.completeIfStage(p, QuestManager.Q_REACH_CAPITAL);
        }

        int atbCount = 0, pixelCount = 0, oliCount = 0;
        for (ItemStack armor : p.getArmorItems()) {
            if (armor.isOf(MemeItems.ATB_HELMET) || armor.isOf(MemeItems.ATB_CHESTPLATE)
                    || armor.isOf(MemeItems.ATB_LEGGINGS) || armor.isOf(MemeItems.ATB_BOOTS)) atbCount++;
            if (armor.isOf(MemeItems.PIXEL_HELMET) || armor.isOf(MemeItems.PIXEL_CHESTPLATE)
                    || armor.isOf(MemeItems.PIXEL_LEGGINGS) || armor.isOf(MemeItems.PIXEL_BOOTS)) pixelCount++;
            if (armor.isOf(MemeItems.OLIGARCH_HELMET) || armor.isOf(MemeItems.OLIGARCH_CHESTPLATE)
                    || armor.isOf(MemeItems.OLIGARCH_LEGGINGS) || armor.isOf(MemeItems.OLIGARCH_BOOTS)) oliCount++;
        }

        if (atbCount >= 1) QuestManager.completeIfStage(p, QuestManager.Q_EQUIP_ATB_ARMOR);
        if (pixelCount >= 1) QuestManager.completeIfStage(p, QuestManager.Q_EQUIP_PIXEL_ARMOR);
        if (oliCount >= 1) QuestManager.completeIfStage(p, QuestManager.Q_EQUIP_OLIGARCH_ARMOR);

        if (atbCount == 4) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 70, 0, true, false));
        } else if (pixelCount == 4) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 70, 0, true, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 70, 0, true, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false));
        } else if (oliCount == 4) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 70, 1, true, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 70, 1, true, false));
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 70, 0, true, false));
            if (globalTick % 600 == 0) {
                addUah(p, 25, "Дивіденди Броні Олігарха!");
            }
        }
    }

    private static void spawnWantedPoliceSquad(ServerPlayerEntity target, int count) {
        ServerWorld sw = target.getServerWorld();
        for (int i = 0; i < count; i++) {
            double ang = RNG.nextDouble() * Math.PI * 2.0;
            double sx = target.getX() + Math.cos(ang) * 9.0;
            double sz = target.getZ() + Math.sin(ang) * 9.0;
            PoliceEntity cop = MemeEntities.POLICE.create(sw);
            if (cop != null) {
                cop.refreshPositionAndAngles(sx, target.getY() + 0.5, sz, RNG.nextFloat() * 360f, 0f);
                cop.setCustomName(Text.literal("§9§lСПЕЦНАЗ ПОЛІЦІЇ"));
                cop.setCustomNameVisible(true);
                sw.spawnEntity(cop);
            }
        }
        SocialRatingManager.spawnCollector(target, "§9§lОперативник КОРД");
    }

    public static boolean consumeItem(ServerPlayerEntity player, net.minecraft.item.Item item, int count) {
        int found = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack st = player.getInventory().getStack(i);
            if (st.isOf(item)) found += st.getCount();
        }
        if (found < count) return false;
        int left = count;
        for (int i = 0; i < player.getInventory().size() && left > 0; i++) {
            ItemStack st = player.getInventory().getStack(i);
            if (st.isOf(item)) {
                int take = Math.min(left, st.getCount());
                st.decrement(take);
                left -= take;
            }
        }
        return true;
    }
}
