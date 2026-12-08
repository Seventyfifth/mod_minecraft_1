package com.socialrating;

import com.socialrating.entity.KolomoyskyEntity;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.item.MemeItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.passive.VillagerEntity;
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
import net.minecraft.util.math.Box;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Unannounced Random Funny City Events & Hidden Easter Eggs Engine!
 * Runs silently in the background so friends constantly discover hilarious surprises!
 */
public final class SecretChaosManager {
    private static final Random RNG = new Random();
    private static final Map<UUID, Integer> FAKE_CREEPER_TIMER = new HashMap<>();
    private static final Map<UUID, Integer> DISCO_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> ATB_RAIN_TICKS = new HashMap<>();
    private static final Map<UUID, Long> FOUNTAIN_REWARD_CD = new HashMap<>();
    private static final Map<UUID, Integer> FOUNTAIN_JUMPS = new HashMap<>();
    private static int nextEventTick = 7200; // First surprise ~6 minutes in (smooth chill pacing!)

    private static final String[] SCAM_MESSAGES = {
            "§e§l[📱 СМС — «Служба Безпеки Банку»] §fВашу картку заблоковано! Терміново продиктуйте 3 цифри на звороті та пароль від Wi-Fi!",
            "§e§l[📱 ДЗВІНОК] §fВітаємо! Ви виграли 1 000 000 ₴! Скиньте 50 ₴ на комісію, щоб забрати приз!",
            "§e§l[📱 СМС — «Укрпошта»] §fВаша посилка з AliExpress за 2019 рік нарешті прибула в місто!",
            "§e§l[📱 СМС — «Сусід зверху»] §fЯ купив новий перфоратор, починаю завтра о 06:15. Не дякуй!",
            "§e§l[📱 СМС — «Податкова»] §fМи бачили, як ти підняв 1 смарагд. Заповни декларацію у 47 примірниках!",
            "§e§l[📱 СМС — «OLX Доставка»] §fДобрий день, обміняю ваш велосипед на 2 кг картоплі й старий пульт?",
            "§e§l[📱 СМС — «АТБ Клуб»] §fСьогодні акція: купи 1 пакет АТБ за ціною двох і отримай усмішку касира!",
            "§e§l[📱 СМС — «Синоптик»] §fУвага! Очікується магнітна буря, дощ із пельменів та легкий туман у голові!"
    };

    private SecretChaosManager() {}

    public static void clear() {
        FAKE_CREEPER_TIMER.clear();
        DISCO_TICKS.clear();
        ATB_RAIN_TICKS.clear();
        FOUNTAIN_REWARD_CD.clear();
        FOUNTAIN_JUMPS.clear();
        nextEventTick = 2200;
    }

    public static void tick(MinecraftServer server, int globalTick) {
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) return;

        // Process active short-duration prank timers for each player
        for (ServerPlayerEntity p : players) {
            UUID id = p.getUuid();
            ServerWorld sw = p.getServerWorld();

            // 1. Fake Creeper punchline timer
            Integer creeperT = FAKE_CREEPER_TIMER.get(id);
            if (creeperT != null) {
                if (creeperT <= 1) {
                    FAKE_CREEPER_TIMER.remove(id);
                    sw.spawnParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.4, p.getZ(), 14, 0.7, 0.5, 0.7, 0.08);
                    sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_CAT_PURREOW, SoundCategory.PLAYERS, 1.0f, 1.4f);
                    p.sendMessage(Text.literal("§a§l[😂 ПРАНК!] §fТа не бійся, за спиною нікого не було! Пульс перевірено :)"), false);
                } else {
                    FAKE_CREEPER_TIMER.put(id, creeperT - 1);
                }
            }

            // 2. Sudden Disco Fever ticks!
            Integer discoT = DISCO_TICKS.get(id);
            if (discoT != null) {
                if (discoT <= 1) {
                    DISCO_TICKS.remove(id);
                } else {
                    DISCO_TICKS.put(id, discoT - 1);
                    if (discoT % 10 == 0) {
                        sw.spawnParticles(ParticleTypes.NOTE, p.getX(), p.getY() + 1.8, p.getZ(), 10, 1.0, 0.5, 1.0, 1.0);
                        if (p.isOnGround()) {
                            p.setVelocity(p.getVelocity().x, 0.34, p.getVelocity().z);
                            p.velocityModified = true;
                        }
                    }
                }
            }

            // 3. ATB Sky Grocery Lottery Rain!
            Integer rainT = ATB_RAIN_TICKS.get(id);
            if (rainT != null) {
                if (rainT <= 1) {
                    ATB_RAIN_TICKS.remove(id);
                } else {
                    ATB_RAIN_TICKS.put(id, rainT - 1);
                    if (rainT % 18 == 0) {
                        ItemStack[] rainLoot = {
                                new ItemStack(Items.APPLE),
                                new ItemStack(Items.BREAD),
                                new ItemStack(Items.COOKIE),
                                new ItemStack(Items.BAKED_POTATO),
                                new ItemStack(Items.EMERALD)
                        };
                        ItemStack drop = rainLoot[RNG.nextInt(rainLoot.length)];
                        double rx = p.getX() + (RNG.nextDouble() - 0.5) * 6.0;
                        double rz = p.getZ() + (RNG.nextDouble() - 0.5) * 6.0;
                        p.dropItem(drop, false, false);
                        sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, rx, p.getY() + 3.0, rz, 6, 0.4, 0.4, 0.4, 0.05);
                    }
                }
            }

            // 4. Night Bike Cruise bonus!
            if (globalTick % 400 == 0 && sw.isNight() && p.getVehicle() instanceof PresidentBikeEntity) {
                RpSystem.addUah(p, 25, "Нічний велопробіг!");
                sw.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.2, p.getZ(), 10, 0.6, 0.4, 0.6, 0.04);
                p.sendMessage(Text.literal("§e§l[🌙 НІЧНИЙ ХРЕЩАТИК] §fРомантичний заїзд на велосипеді! +25 ₴"), true);
            }

            // 5. Secret Fountain Wish Easter Egg (jump inside Central Maidan Fountain!)
            if (globalTick % 12 == 0) {
                BlockPos o = SocialRatingManager.getCityOrigin();
                if (o != null && p.isTouchingWater() && p.getBlockPos().getSquaredDistance(o.add(0, 1, 0)) < 12.0) {
                    long now = System.currentTimeMillis();
                    if (now > FOUNTAIN_REWARD_CD.getOrDefault(id, 0L)) {
                        int c = FOUNTAIN_JUMPS.getOrDefault(id, 0) + 1;
                        if (c >= 4) {
                            FOUNTAIN_JUMPS.put(id, 0);
                            FOUNTAIN_REWARD_CD.put(id, now + 300_000L);
                            RpSystem.addUah(p, 120, "Монетки з Фонтану!");
                            sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.9f, 1.5f);
                            p.sendMessage(Text.literal("§b§l[⛲ ФОНТАН БАЖАНЬ] §fТи наловив монеток із дна фонтану! §6+120 ₴§f! (А під фонтаном щось є…)"), false);
                        } else {
                            FOUNTAIN_JUMPS.put(id, c);
                        }
                    }
                }
            }
        }

        // Trigger a random unannounced funny city event every 7 - 11 minutes (smooth, never spammy!)
        if (globalTick >= nextEventTick) {
            nextEventTick = globalTick + 8400 + RNG.nextInt(4800);
            ServerPlayerEntity victim = players.get(RNG.nextInt(players.size()));
            if (!CourtSystem.isInTrial(victim.getUuid()) && !TrainingGroundSystem.isOnTrainingGround(victim.getUuid())) {
                triggerRandomSecretEvent(server, victim);
            }
        }
    }

    private static void triggerRandomSecretEvent(MinecraftServer server, ServerPlayerEntity p) {
        ServerWorld sw = p.getServerWorld();
        int roll = RNG.nextInt(12);
        switch (roll) {
            case 0 -> {
                // Funny Scam SMS
                String msg = SCAM_MESSAGES[RNG.nextInt(SCAM_MESSAGES.length)];
                p.sendMessage(Text.literal(msg), false);
                sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.9f);
            }
            case 1 -> {
                // Fake Creeper Hiss Prank!
                sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_CREEPER_PRIMED, SoundCategory.HOSTILE, 1.1f, 0.5f);
                FAKE_CREEPER_TIMER.put(p.getUuid(), 28);
            }
            case 2 -> {
                // Gas Meter Inspector spawns right behind you!
                VillagerEntity insp = EntityType.VILLAGER.create(sw);
                if (insp != null) {
                    var behind = p.getPos().subtract(p.getRotationVector().multiply(2.3));
                    insp.refreshPositionAndAngles(behind.x, p.getY() + 0.2, behind.z, p.getYaw(), 0f);
                    insp.setCustomName(Text.literal("§e§lКонтролер Лічильників Газу"));
                    insp.setCustomNameVisible(true);
                    sw.spawnEntity(insp);
                    sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1.2f, 0.9f);
                    p.sendMessage(Text.literal("§e§l[🔥 ОБЛГАЗ] §fТук-тук! Відкривайте! Перевірка лічильників газу! Показання передали?!"), false);
                }
            }
            case 3 -> {
                // Sudden Server-Wide Moon Gravity Anomaly (12 seconds)!
                for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 240, 3));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 240, 0));
                    sp.sendMessage(Text.literal("§d§l[🌌 АНОМАЛІЯ ГРАВІТАЦІЇ!] §fУ місті на 12 секунд вимкнули земне тяжіння! Полетіли!"), false);
                    sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.9f, 1.6f);
                }
            }
            case 4 -> {
                // Sudden City Disco Fever!
                for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
                    DISCO_TICKS.put(sp.getUuid(), 160);
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 160, 1));
                    sp.sendMessage(Text.literal("§d§l[🕺 РАПТОВА ДИСКОТЕКА!] §fХтось увімкнув колонку JBL на максимум — ноги самі танцюють!"), false);
                    sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.2f, 1.3f);
                }
            }
            case 5 -> {
                // ATB Sky Lottery Rain!
                ATB_RAIN_TICKS.put(p.getUuid(), 140);
                p.sendMessage(Text.literal("§9§l[🛒 ПОВІТРЯНА ЛОТЕРЕЯ АТБ!] §fДрон АТБ загубив кошик прямо над тобою — лови продукти з неба!"), false);
                sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 1.35f);
            }
            case 6 -> {
                // Flock of City Pigeons (Parrots with funny names!)
                String[] names = {"§7Голуб Вася", "§7Голуб-Рекетир", "§fЧайка з АТБ"};
                for (String n : names) {
                    ParrotEntity bird = EntityType.PARROT.create(sw);
                    if (bird != null) {
                        bird.refreshPositionAndAngles(p.getX() + (RNG.nextDouble() - 0.5) * 4.0, p.getY() + 2.5, p.getZ() + (RNG.nextDouble() - 0.5) * 4.0, RNG.nextFloat() * 360f, 0f);
                        bird.setCustomName(Text.literal(n));
                        bird.setCustomNameVisible(true);
                        sw.spawnEntity(bird);
                    }
                }
                p.sendMessage(Text.literal("§7§l[🐦 МІСЬКІ ГОЛУБИ] §fКурлик-курлик! Зграя голубів вирішила, що в тебе є насіння!"), false);
            }
            case 7 -> {
                // NBU Dollar Exchange Rate Rollercoaster!
                if (RNG.nextBoolean()) {
                    RpSystem.addUah(p, 88, "Курс долара потішив!");
                    p.sendMessage(Text.literal("§a§l[💱 НБУ] §fСьогодні вигідний курс! Твої заощадження виросли на §6+88 ₴§f!"), false);
                } else {
                    RpSystem.spendUah(p, 35);
                    p.sendMessage(Text.literal("§c§l[💱 ІНФЛЯЦІЯ] §fКурс підскочив, поки ти моргнув — ти втратив §c-35 ₴§f!"), false);
                }
            }
            case 8 -> {
                // Neighbor with a Hammer Drill!
                for (int i = 0; i < 4; i++) {
                    sw.playSound(null, p.getX(), p.getY() + 2.5, p.getZ(), SoundEvents.BLOCK_STONE_BREAK, SoundCategory.BLOCKS, 1.2f, 0.7f + i * 0.15f);
                }
                p.sendMessage(Text.literal("§7§l[🛠 СУСІД ЗВЕРХУ] §fТРРРРР-ТРРРРР!! Вибач, я тільки одну дірочку під картину просвердлю!"), false);
            }
            case 9 -> {
                // Mysterious OLX / Nova Poshta Misdelivered Parcel!
                if (RNG.nextInt(3) == 0) {
                    p.getInventory().offerOrDrop(new ItemStack(MemeItems.NOVA_POSHTA_BOX, 1));
                    p.sendMessage(Text.literal("§c§l[📦 ПОМИЛКОВА ДОСТАВКА] §fКур'єр переплутав адресу й кинув тобі чужу Посилку Нової Пошти!"), false);
                } else {
                    ItemStack brick = new ItemStack(Items.BRICK);
                    brick.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, Text.literal("§c«Айфон 16 Про Макс» з OLX"));
                    p.getInventory().offerOrDrop(brick);
                    p.sendMessage(Text.literal("§e§l[📦 ПОМИЛКА OLX] §fТобі підкинули «Айфон 16»… але на дотик це цеглина!"), false);
                }
            }
            case 10 -> {
                // VIP Monobank Cat appears purring with cashback!
                CatEntity cat = EntityType.CAT.create(sw);
                if (cat != null) {
                    cat.refreshPositionAndAngles(p.getX() + 1.8, p.getY() + 0.2, p.getZ() + 1.8, 0f, 0f);
                    cat.setCustomName(Text.literal("§8§lКіт Monobank (+150₴)"));
                    cat.setCustomNameVisible(true);
                    sw.spawnEntity(cat);
                    RpSystem.addUah(p, 150, "Кешбек від Кота Monobank!");
                    sw.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_CAT_PURREOW, SoundCategory.NEUTRAL, 1.2f, 1.1f);
                    p.sendMessage(Text.literal("§8§l[🐱 КІТ MONOBANK] §fМяу! Прибіг просто помурчати й подарувати §6+150 ₴§f кешбеку!"), false);
                }
            }
            default -> {
                // Magnetic Storm Level 8!
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 90, 0));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0));
                p.sendMessage(Text.literal("§5§l[🧲 МАГНІТНА БУРЯ 8 БАЛІВ!] §fГолова гуде, а ти світишся в темряві! Випий кави або борщу!"), false);
            }
        }
    }

    /**
     * Secret Combo: Playing Bandura near Kolomoysky makes him dance & tip you!
     */
    public static void onBanduraPlayed(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        List<KolomoyskyEntity> kolos = sw.getEntitiesByClass(KolomoyskyEntity.class, player.getBoundingBox().expand(9.0), e -> e.isAlive());
        if (!kolos.isEmpty()) {
            KolomoyskyEntity k = kolos.get(0);
            k.setVelocity(0, 0.52, 0);
            k.velocityModified = true;
            sw.spawnParticles(ParticleTypes.HEART, k.getX(), k.getY() + 2.0, k.getZ(), 12, 0.5, 0.4, 0.5, 0.08);
            RpSystem.addUah(player, 180, "Чайові від Коломойського за Бандуру!");
            player.sendMessage(Text.literal("§2§l[Коломойский] §fО, душевно играешь на бандуре! Держи §6+180 ₴§f на кофе!"), false);
        }
    }

    /**
     * Secret Combo: Sending a funny prank scare to a friend in multiplayer via /rp prank <player>!
     */
    public static void triggerFriendPrank(ServerPlayerEntity sender, ServerPlayerEntity target) {
        ServerWorld sw = target.getServerWorld();
        sw.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ENTITY_CREEPER_PRIMED, SoundCategory.HOSTILE, 1.2f, 0.5f);
        FAKE_CREEPER_TIMER.put(target.getUuid(), 26);
        sender.sendMessage(Text.literal("§a§l[ПРАНК] §fТи надіслав фейковий сюрприз гравцю §e" + target.getName().getString() + "§f!"), true);
    }
}
