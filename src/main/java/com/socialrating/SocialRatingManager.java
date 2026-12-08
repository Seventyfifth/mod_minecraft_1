package com.socialrating;

import com.socialrating.network.RatingSyncPayload;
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
import net.minecraft.util.Formatting;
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
    private static final Random RNG = new Random();
    private static int globalTick = 0;

    private SocialRatingManager() {}

    public static void load(MinecraftServer server) {
        RATINGS.clear();
        JUMP_COUNTER.clear();
        WAS_ON_GROUND.clear();
        PENDING_COLLECTORS.clear();
        IMMUNITY_TICKS.clear();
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
        ServerPlayNetworking.send(player, new RatingSyncPayload(rating, delta, reason == null ? "" : reason, animId));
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
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();

            // Decrement pill immunity
            int imm = IMMUNITY_TICKS.getOrDefault(id, 0);
            if (imm > 0) {
                IMMUNITY_TICKS.put(id, imm - 1);
            }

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

            // Absurd Gravity / Jump Tax (every 12 jumps = -15 rating!)
            boolean onGround = player.isOnGround();
            boolean prevGround = WAS_ON_GROUND.getOrDefault(id, true);
            if (prevGround && !onGround && player.getVelocity().y > 0.25 && !player.isCreative()) {
                int jumps = JUMP_COUNTER.getOrDefault(id, 0) + 1;
                if (jumps >= 12) {
                    JUMP_COUNTER.put(id, 0);
                    if (imm <= 0) {
                        addRating(player, -15, "Податок на стрибки! Не скачи!");
                    }
                } else {
                    JUMP_COUNTER.put(id, jumps);
                }
            }
            WAS_ON_GROUND.put(id, onGround);

            // Periodic Tier Chaos Events (every 25 seconds = 500 ticks)
            if (globalTick % 500 == 0 && !player.isCreative()) {
                int rating = getRating(player);
                if (rating >= 1500) {
                    // SIGMA OLIGARCH CASHBACK!
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 260, 0, true, false));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 120, 0, true, false));
                    if (RNG.nextInt(3) == 0) {
                        player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 2));
                        player.sendMessage(Text.literal("§a§l[ДЕРЖАВА] §fКешбек для Почесного Сігми: +2 Смарагди!"), false);
                        if (player.getWorld() instanceof ServerWorld sw) {
                            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.5, player.getZ(), 18, 0.7, 0.7, 0.7, 0.1);
                        }
                    }
                } else if (rating < 200 && imm <= 0) {
                    // ENEMY OF THE STATE: warning lightning + collector!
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
                } else if (rating < 500 && imm <= 0) {
                    // SUSPICIOUS CITIZEN: Air Tax!
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 0, true, false));
                    player.sendMessage(Text.literal("§e§l[ПОДАТКОВА] §fСплачено податок на повітря! Підніми рейтинг вище 500."), false);
                    if (RNG.nextInt(4) == 0) {
                        spawnCollector(player, "§c§lПодатковий Інспектор");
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
