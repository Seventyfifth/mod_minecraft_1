package com.socialrating;

import com.socialrating.block.MemeBlocks;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.network.RatingSyncPayload;
import com.socialrating.world.MemeStructures;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.WorldSavePath;
import net.minecraft.util.math.BlockPos;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;

public final class SocialRatingManager {
    public static final int DEFAULT_RATING = 1000;
    private static final Map<UUID, Integer> RATINGS = new HashMap<>();
    private static final Map<UUID, Integer> JUMP_COUNTER = new HashMap<>();
    private static final Map<UUID, Boolean> WAS_ON_GROUND = new HashMap<>();
    private static final Map<UUID, Integer> PENDING_COLLECTORS = new HashMap<>();
    private static final Map<UUID, Integer> IMMUNITY_TICKS = new HashMap<>();
    private static final Map<UUID, Integer> RADAR_COOLDOWN = new HashMap<>();
    private static final Random RNG = new Random();
    private static int globalTick = 0;

    // Absurd Server-Wide "Закон Дня" (rotates every 3 minutes or via /rating law)
    public static final String[] LAWS = {
            "СВОБОДА (Без штрафів)",
            "НЕ СТРИБАТИ! (-10 за стрибок)",
            "БЕЗ БІГУ! (-5 за спринт)",
            "ВЕЛО-ДЕНЬ! (x3 рейтинг на велику)",
            "ДЕНЬ ХАБАРІВ! (x2 кешбек і угоди)"
    };
    private static int activeLawIndex = 0;

    private SocialRatingManager() {}

    public static String getActiveLawName() {
        return LAWS[activeLawIndex];
    }

    public static boolean isBikeDay() {
        return activeLawIndex == 3;
    }

    public static boolean isBribeDay() {
        return activeLawIndex == 4;
    }

    public static void cycleLaw(MinecraftServer server) {
        activeLawIndex = (activeLawIndex + 1) % LAWS.length;
        String law = getActiveLawName();
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.sendMessage(Text.literal("§6§l[НОВИЙ ЗАКОН ДНЯ] §e" + law), false);
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
                    SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 0.9f, 1.2f);
            sync(p, getRating(p), 0, "Закон: " + law, 0);
        }
    }

    public static void triggerTaxRaid(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            p.sendMessage(Text.literal("§4§l[🚨 РЕЙД ПОДАТКОВОЇ!] §fПеревірка всіх громадян сервера!"), false);
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
                    SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.0f, 0.85f);

            int r = getRating(p);
            int imm = IMMUNITY_TICKS.getOrDefault(p.getUuid(), 0);
            if (r >= 1200) {
                p.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 3));
                p.sendMessage(Text.literal("§a§l[РЕЙД] §fВи зразковий громадянин (" + r + ")! Премія: +3 Смарагди!"), false);
                addRating(p, 50, "Пройшов перевірку Податкової! +50");
            } else if (r < 600 && imm <= 0 && !p.isCreative()) {
                p.sendMessage(Text.literal("§c§l[РЕЙД] §fВиявлено ухилення від податків (" + r + ")! Головний Ревізор уже поруч!"), false);
                spawnCollector(p, "§4§lГоловний Ревізор");
            } else {
                p.sendMessage(Text.literal("§e§l[РЕЙД] §fПоки що без порушень (" + r + "), але ми стежимо за тобою!"), false);
            }
        }
    }

    public static void load(MinecraftServer server) {
        RATINGS.clear();
        JUMP_COUNTER.clear();
        WAS_ON_GROUND.clear();
        PENDING_COLLECTORS.clear();
        IMMUNITY_TICKS.clear();
        RADAR_COOLDOWN.clear();
        MemeStructures.clearCache();
        CourtSystem.clear();
        QuestManager.clear();
        activeLawIndex = 0;

        Path file = server.getSavePath(WorldSavePath.ROOT).resolve("social_rating_3000.properties");
        if (Files.exists(file)) {
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
                for (String key : props.stringPropertyNames()) {
                    try {
                        RATINGS.put(UUID.fromString(key), Integer.parseInt(props.getProperty(key)));
                    } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
        }
    }

    public static void save(MinecraftServer server) {
        Path file = server.getSavePath(WorldSavePath.ROOT).resolve("social_rating_3000.properties");
        Properties props = new Properties();
        for (Map.Entry<UUID, Integer> e : RATINGS.entrySet()) {
            props.setProperty(e.getKey().toString(), String.valueOf(e.getValue()));
        }
        try (OutputStream out = Files.newOutputStream(file)) {
            props.store(out, "Social Rating 3000 Data");
        } catch (Exception ignored) {}
    }

    public static int getRating(ServerPlayerEntity player) {
        return RATINGS.computeIfAbsent(player.getUuid(), id -> DEFAULT_RATING);
    }

    public static void setRating(ServerPlayerEntity player, int value, String reason) {
        int oldVal = getRating(player);
        int clamped = Math.max(-9999, Math.min(99999, value));
        RATINGS.put(player.getUuid(), clamped);
        sync(player, clamped, clamped - oldVal, reason, 0);
        if (player.getServer() != null) {
            save(player.getServer());
        }
    }

    public static void addRating(ServerPlayerEntity player, int delta, String reason) {
        addRating(player, delta, reason, 0);
    }

    public static void addRating(ServerPlayerEntity player, int delta, String reason, int animId) {
        int current = getRating(player);
        int updated = Math.max(-9999, Math.min(99999, current + delta));
        RATINGS.put(player.getUuid(), updated);
        sync(player, updated, delta, reason, animId);

        if (delta > 0) {
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.9f, 1.35f);
        } else if (delta < 0) {
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 1.0f, 0.55f);
        }

        if (player.getServer() != null) {
            save(player.getServer());
        }
    }

    public static void triggerClientAnim(ServerPlayerEntity player, int animId) {
        sync(player, getRating(player), 0, "", animId);
    }

    public static void syncOnJoin(ServerPlayerEntity player) {
        int r = getRating(player);
        sync(player, r, 0, "Ласкаво просимо! Твій рейтинг: " + r, 0);
    }

    private static void sync(ServerPlayerEntity player, int rating, int delta, String reason, int animId) {
        ServerPlayNetworking.send(player, new RatingSyncPayload(
                rating, delta, reason == null ? "" : reason, animId, getActiveLawName(), QuestManager.getQuestLabel(player)
        ));
    }

    public static void scheduleCollectors(ServerPlayerEntity player, int delayTicks) {
        PENDING_COLLECTORS.put(player.getUuid(), delayTicks);
    }

    public static void cancelCollectors(ServerPlayerEntity player) {
        PENDING_COLLECTORS.remove(player.getUuid());
    }

    public static void grantImmunity(ServerPlayerEntity player, int ticks) {
        IMMUNITY_TICKS.put(player.getUuid(), ticks);
    }

    public static void onServerTick(MinecraftServer server) {
        globalTick++;
        CourtSystem.tick(server);

        // Rotate absurd "Закон Дня" every 3 minutes (3600 ticks)
        if (globalTick % 3600 == 0 && !server.getPlayerManager().getPlayerList().isEmpty()) {
            cycleLaw(server);
        }
        // Automatic Server-Wide Tax Raid every 9 minutes (10800 ticks)
        if (globalTick % 10800 == 0 && !server.getPlayerManager().getPlayerList().isEmpty()) {
            triggerTaxRaid(server);
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();

            int imm = IMMUNITY_TICKS.getOrDefault(id, 0);
            if (imm > 0) IMMUNITY_TICKS.put(id, imm - 1);

            int rCd = RADAR_COOLDOWN.getOrDefault(id, 0);
            if (rCd > 0) RADAR_COOLDOWN.put(id, rCd - 1);

            // Scheduled Micro-Loan Collectors ambush!
            Integer pending = PENDING_COLLECTORS.get(id);
            if (pending != null) {
                if (pending <= 1) {
                    PENDING_COLLECTORS.remove(id);
                    spawnCollector(player, "§c§lКолектор Ігор (Борг 1000%)");
                    spawnCollector(player, "§c§lКолектор Толік (Вибивач)");
                    player.sendMessage(Text.literal("§c§l[КОЛЕКТОРИ] §fЧас вийшов! Віддавай алмази або нирку!"), false);
                } else {
                    PENDING_COLLECTORS.put(id, pending - 1);
                }
            }

            // Law 1 ("НЕ СТРИБАТИ!") or normal Jump Tax
            boolean onGround = player.isOnGround();
            boolean prevGround = WAS_ON_GROUND.getOrDefault(id, true);
            if (prevGround && !onGround && player.getVelocity().y > 0.25 && !player.isCreative()) {
                if (activeLawIndex == 1 && imm <= 0) {
                    addRating(player, -10, "ПОРУШЕННЯ ЗАКОНУ: Заборонено стрибати!");
                } else {
                    int jumps = JUMP_COUNTER.getOrDefault(id, 0) + 1;
                    if (jumps >= 12) {
                        JUMP_COUNTER.put(id, 0);
                        if (imm <= 0 && activeLawIndex != 0) {
                            addRating(player, -15, "Податок на стрибки! Не скачи!");
                        }
                    } else {
                        JUMP_COUNTER.put(id, jumps);
                    }
                }
            }
            WAS_ON_GROUND.put(id, onGround);

            // Law 2 ("БЕЗ БІГУ!"): Sprinting check every 2 seconds
            if (globalTick % 40 == 0 && activeLawIndex == 2 && player.isSprinting() && !player.isCreative() && imm <= 0) {
                addRating(player, -5, "ПОРУШЕННЯ ЗАКОНУ: Біг заборонено!");
            }

            // Natural World Exploration Structure Spawner (checks every 2 seconds)
            if (globalTick % 40 == 0) {
                MemeStructures.tryNaturalExploreSpawn(player);
            }

            // Speed-Trap Radar Camera Check (every 10 ticks when speeding/sprinting/biking!)
            if (globalTick % 10 == 0 && rCd <= 0 && imm <= 0) {
                boolean speeding = player.isSprinting() || player.isFallFlying()
                        || (player.getVehicle() instanceof PresidentBikeEntity bike && bike.getVelocity().horizontalLengthSquared() > 0.02);
                if (speeding) {
                    checkNearbyRadarCamera(player);
                }
            }

            // Periodic Tier Chaos Events (every 25 seconds = 500 ticks)
            if (globalTick % 500 == 0 && !player.isCreative()) {
                int rating = getRating(player);
                if (rating >= 1500) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 260, 0, true, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 120, 0, true, false));
                    if (RNG.nextInt(3) == 0) {
                        player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 2));
                        player.sendMessage(Text.literal("§a§l[ДЕРЖАВА] §fКешбек для Почесного Сігми: +2 Смарагди!"), false);
                        if (player.getWorld() instanceof ServerWorld sw) {
                            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.5, player.getZ(), 18, 0.7, 0.7, 0.7, 0.1);
                        }
                    }
                } else if (rating < 200 && imm <= 0 && activeLawIndex != 0) {
                    if (player.getWorld() instanceof ServerWorld sw) {
                        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
                        if (bolt != null) {
                            bolt.refreshPositionAfterTeleport(player.getX() + (RNG.nextDouble() - 0.5) * 10.0, player.getY(), player.getZ() + (RNG.nextDouble() - 0.5) * 10.0);
                            bolt.setCosmetic(true);
                            sw.spawnEntity(bolt);
                        }
                    }
                    player.sendMessage(Text.literal("§4§l[ВОРОГ НАРОДУ] §cТвій рейтинг критично низький (" + rating + ")! За тобою виїхали!"), false);
                    if (RNG.nextInt(2) == 0) {
                        spawnCollector(player, "§4§lПодатковий Спецназ");
                    }
                } else if (rating < 500 && imm <= 0 && activeLawIndex != 0) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 0, true, false));
                    player.sendMessage(Text.literal("§e§l[ПОДАТКОВА] §fСплачено податок на повітря! Підніми рейтинг вище 500."), false);
                    if (RNG.nextInt(4) == 0) {
                        spawnCollector(player, "§c§lПодатковий Інспектор");
                    }
                }
            }
        }
    }

    private static void checkNearbyRadarCamera(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        BlockPos center = player.getBlockPos();
        for (int dx = -7; dx <= 7; dx++) {
            for (int dy = -2; dy <= 4; dy++) {
                for (int dz = -7; dz <= 7; dz++) {
                    BlockPos p = center.add(dx, dy, dz);
                    if (sw.getBlockState(p).isOf(MemeBlocks.RADAR_CAMERA)) {
                        RADAR_COOLDOWN.put(player.getUuid(), 110); // 5.5s cooldown
                        sw.spawnParticles(ParticleTypes.FLASH, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 1, 0, 0, 0, 0);
                        sw.playSound(null, p, SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.BLOCKS, 1.2f, 2.0f);
                        player.sendMessage(Text.literal("§c§l[📸 КАМЕРА ШТРАФІВ] §fСпалах! Перевищення швидкості! -35 Рейтингу!"), false);
                        addRating(player, -35, "📸 Штраф з камери швидкості!");
                        return;
                    }
                }
            }
        }
    }

    public static void spawnCollector(ServerPlayerEntity target, String displayName) {
        if (!(target.getWorld() instanceof ServerWorld sw)) return;
        VindicatorEntity collector = EntityType.VINDICATOR.create(sw);
        if (collector == null) return;

        double angle = RNG.nextDouble() * Math.PI * 2.0;
        double sx = target.getX() + Math.cos(angle) * 7.0;
        double sz = target.getZ() + Math.sin(angle) * 7.0;
        BlockPos safePos = BlockPos.ofFloored(sx, target.getY() + 1.0, sz);

        collector.refreshPositionAndAngles(safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5, RNG.nextFloat() * 360f, 0f);
        collector.setCustomName(Text.literal(displayName));
        collector.setCustomNameVisible(true);
        collector.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        collector.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
        collector.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 600, 0, false, false));
        collector.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 0, false, false));
        collector.setTarget(target);
        sw.spawnEntity(collector);
        sw.spawnParticles(ParticleTypes.ANGRY_VILLAGER, collector.getX(), collector.getY() + 1.5, collector.getZ(), 12, 0.5, 0.5, 0.5, 0.1);
        sw.playSound(null, collector.getX(), collector.getY(), collector.getZ(),
                SoundEvents.ENTITY_VINDICATOR_CELEBRATE, SoundCategory.HOSTILE, 1.2f, 0.85f);
    }

    public static String rankName(int rating) {
        if (rating >= 1500) return "СІГМА-ОЛІГАРХ";
        if (rating >= 1000) return "ПОЧЕСНИЙ ГРОМАДЯНИН";
        if (rating >= 500)  return "ЗВИЧАЙНИЙ СМЕРТНИЙ";
        if (rating >= 200)  return "ПІДОЗРІЛИЙ ТИП";
        return "ВОРОГ НАРОДУ";
    }

    public static int rankColor(int rating) {
        if (rating >= 1500) return 0xFF10B981;
        if (rating >= 1000) return 0xFF38BDF8;
        if (rating >= 500)  return 0xFFF59E0B;
        if (rating >= 200)  return 0xFFF97316;
        return 0xFFEF4444;
    }
}
