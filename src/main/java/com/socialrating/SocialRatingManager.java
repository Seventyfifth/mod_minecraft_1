package com.socialrating;

import com.socialrating.block.MemeBlocks;
import com.socialrating.entity.MemeBossEntity;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.network.RatingSyncPayload;
import com.socialrating.world.CityDistrictStreamer;
import com.socialrating.world.MemeStructures;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.passive.PigEntity;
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
import net.minecraft.util.math.Box;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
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
    private static final Map<UUID, Integer> FARE_COOLDOWN = new HashMap<>();
    private static final Random RNG = new Random();
    private static int globalTick = 0;

    // 1024x1024 Metropolis Anchors (persisted per world!)
    private static BlockPos cityOrigin = null;
    private static final BlockPos[] METRO_STATIONS = new BlockPos[4];
    private static BlockPos metro2ArenaPos = null;
    private static BlockPos courtPos = null;
    private static BlockPos trainingGroundPos = null;

    // Smooth-Paced "Закон Дня" (rotates every 8 minutes — chill & immersive!)
    public static final String[] LAWS = {
            "СВОБОДА (Без штрафів)",
            "ВЕЛО-ДЕНЬ! (x3 рейтинг на велику)",
            "ДЕНЬ ХАБАРІВ! (x2 кешбек і угоди)",
            "БЕЗ БІГУ! (-5 за спринт)",
            "НЕ СТРИБАТИ! (-10 за стрибок)"
    };
    private static int activeLawIndex = 0;

    private SocialRatingManager() {}

    public static String getActiveLawName() { return LAWS[activeLawIndex]; }
    public static boolean isBikeDay() { return activeLawIndex == 1; }
    public static boolean isBribeDay() { return activeLawIndex == 2; }

    public static void cycleLaw(MinecraftServer server) {
        activeLawIndex = (activeLawIndex + 1) % LAWS.length;
        String law = getActiveLawName();
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            DialogueManager.showBanner(p, "§6§lНОВИЙ ЗАКОН ДНЯ", "§e" + law);
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 0.8f, 1.2f);
            sync(p, getRating(p), 0, "Закон: " + law, 0);
        }
    }

    public static void triggerTaxRaid(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            DialogueManager.showBanner(p, "§4§l🚨 РЕЙД ПОДАТКОВОЇ!", "§fПеревірка всіх громадян мегаполісу!");
            p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 0.9f, 0.85f);

            int r = getRating(p);
            int imm = IMMUNITY_TICKS.getOrDefault(p.getUuid(), 0);
            if (r >= 1250) {
                RpSystem.addUah(p, 250, "Премія зразкового громадянина!");
                addRating(p, 50, "Пройшов перевірку Податкової! +50");
            } else if (r < 550 && imm <= 0 && !p.isCreative()) {
                spawnCollector(p, "§4§lГоловний Ревізор");
            }
        }
    }

    public static void setCityAnchorsV7(BlockPos center, BlockPos m0, BlockPos m1, BlockPos m2, BlockPos m3,
                                        BlockPos metro2, BlockPos court, BlockPos poligon) {
        cityOrigin = center;
        METRO_STATIONS[0] = m0;
        METRO_STATIONS[1] = m1;
        METRO_STATIONS[2] = m2;
        METRO_STATIONS[3] = m3;
        metro2ArenaPos = metro2;
        courtPos = court;
        trainingGroundPos = poligon;
    }

    public static BlockPos getCityOrigin() { return cityOrigin; }
    public static BlockPos getCityPlazaPos() { return cityOrigin == null ? null : cityOrigin.add(0, 1, 5); }
    public static BlockPos getCourtPos() { return courtPos; }
    public static BlockPos getTrainingGroundPos() { return trainingGroundPos; }

    public static BlockPos getMetroStationPos(int idx) {
        if (idx < 0 || idx >= METRO_STATIONS.length) return METRO_STATIONS[0];
        return METRO_STATIONS[idx];
    }

    public static void ensureCityBuiltOnFirstJoin(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        MinecraftServer srv = player.getServer();
        if (srv != null) {
            // DISABLE ALL NON-STORY VANILLA MOB SPAWNING WORLD-WIDE!
            srv.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, srv);
        }

        if (cityOrigin == null && sw.getRegistryKey() == World.OVERWORLD) {
            int cx = player.getBlockX();
            int cz = player.getBlockZ();
            int cy = Math.max(66, sw.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, cx, cz));
            BlockPos center = new BlockPos(cx, cy, cz);
            MemeStructures.buildUkrainianCity(sw, center);
            BlockPos plaza = center.add(0, 1, 5);
            sw.setSpawnPos(plaza, 0f);
            player.teleport(sw, plaza.getX() + 0.5, plaza.getY() + 0.3, plaza.getZ() + 0.5, 180f, 0f);
            if (srv != null) save(srv);
        }

        if (!RATINGS.containsKey(player.getUuid())) {
            RATINGS.put(player.getUuid(), DEFAULT_RATING);
            player.getInventory().offerOrDrop(new ItemStack(com.socialrating.item.MemeItems.MEME_PHONE, 1));
            player.getInventory().offerOrDrop(new ItemStack(com.socialrating.item.MemeItems.METRO_TOKEN, 1));
            player.getInventory().offerOrDrop(new ItemStack(Items.BREAD, 2));
            if (cityOrigin != null && player.getWorld().getRegistryKey() == World.OVERWORLD) {
                BlockPos plaza = cityOrigin.add(0, 1, 5);
                player.teleport(sw, plaza.getX() + 0.5, plaza.getY() + 0.3, plaza.getZ() + 0.5, 180f, 0f);
            }
            if (srv != null) save(srv);
        }
    }

    public static void enterMetro2BossArena(ServerPlayerEntity player) {
        ServerWorld sw = player.getServerWorld();
        BlockPos arena = metro2ArenaPos;
        if (arena == null) {
            arena = player.getBlockPos().down(13);
            MemeStructures.buildMetro2BossBunker(sw, arena);
            metro2ArenaPos = arena;
        }
        player.dismountVehicle();
        player.teleport(sw, arena.getX() + 7.5, arena.getY() + 1.2, arena.getZ() + 3.0, 0f, 0f);

        var existing = sw.getEntitiesByClass(MemeBossEntity.class, Box.of(arena.toCenterPos(), 26, 14, 26), e -> e.isAlive());
        if (existing.isEmpty()) {
            MemeBossEntity boss = MemeEntities.MEME_BOSS.create(sw);
            if (boss != null) {
                boss.configureBoss(MemeBossEntity.BOSS_TAX);
                boss.refreshPositionAndAngles(arena.getX() + 7.5, arena.getY() + 1.2, arena.getZ() + 11.0, 180f, 0f);
                boss.setTarget(player);
                sw.spawnEntity(boss);
            }
        }
        sw.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.3f, 0.75f);
        DialogueManager.showBanner(player, "§4§l🚇 СЕКРЕТНЕ МЕТРО-2", "§cПереможи Главу Податкової 3000!");
    }

    public static void load(MinecraftServer server) {
        RATINGS.clear();
        JUMP_COUNTER.clear();
        WAS_ON_GROUND.clear();
        PENDING_COLLECTORS.clear();
        IMMUNITY_TICKS.clear();
        RADAR_COOLDOWN.clear();
        FARE_COOLDOWN.clear();
        cityOrigin = null;
        for (int i = 0; i < METRO_STATIONS.length; i++) METRO_STATIONS[i] = null;
        metro2ArenaPos = null;
        courtPos = null;
        trainingGroundPos = null;
        MemeStructures.clearCache();
        CourtSystem.clear();
        TrainingGroundSystem.clear();
        AirRaidSystem.clear();
        QuestManager.clear();
        RpSystem.clear();
        SecretChaosManager.clear();
        activeLawIndex = 0;

        // Disable vanilla mob spawning right on server start!
        server.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);

        Path file = server.getSavePath(WorldSavePath.ROOT).resolve("social_rating_3000.properties");
        if (Files.exists(file)) {
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
                RpSystem.loadFromProps(props);
                CityDistrictStreamer.loadFromProps(props);
                if (props.containsKey("city_x")) {
                    BlockPos c = new BlockPos(
                            Integer.parseInt(props.getProperty("city_x")),
                            Integer.parseInt(props.getProperty("city_y")),
                            Integer.parseInt(props.getProperty("city_z"))
                    );
                    setCityAnchorsV7(
                            c,
                            c.add(15, -7, -19),
                            c.add(15, -7, 17),
                            c.add(-49, -7, -19),
                            c.add(47, -7, -19),
                            c.add(-25, -13, -25),
                            c.add(22, 0, 12),
                            c.add(540, 0, -16)
                    );
                    CityDistrictStreamer.markCoreGenerated();
                }
                for (String key : props.stringPropertyNames()) {
                    if (key.startsWith("city_") || key.startsWith("uah_") || key.startsWith("bank_")
                            || key.startsWith("wanted_") || key.startsWith("energy_")
                            || key.startsWith("prof_") || key.startsWith("bosses_")) continue;
                    try {
                        if (key.startsWith("quest_")) {
                            QuestManager.setStage(UUID.fromString(key.substring(6)), Integer.parseInt(props.getProperty(key)));
                        } else {
                            RATINGS.put(UUID.fromString(key), Integer.parseInt(props.getProperty(key)));
                        }
                    } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
        }
    }

    public static void save(MinecraftServer server) {
        Path file = server.getSavePath(WorldSavePath.ROOT).resolve("social_rating_3000.properties");
        Properties props = new Properties();
        if (cityOrigin != null) {
            props.setProperty("city_x", String.valueOf(cityOrigin.getX()));
            props.setProperty("city_y", String.valueOf(cityOrigin.getY()));
            props.setProperty("city_z", String.valueOf(cityOrigin.getZ()));
        }
        for (Map.Entry<UUID, Integer> e : RATINGS.entrySet()) {
            props.setProperty(e.getKey().toString(), String.valueOf(e.getValue()));
        }
        for (Map.Entry<UUID, Integer> q : QuestManager.allStages().entrySet()) {
            props.setProperty("quest_" + q.getKey().toString(), String.valueOf(q.getValue()));
        }
        RpSystem.saveToProps(props);
        CityDistrictStreamer.saveToProps(props);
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
        if (player.getServer() != null) save(player.getServer());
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
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.85f, 1.35f);
        } else if (delta < 0) {
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 0.9f, 0.55f);
        }
        if (player.getServer() != null) save(player.getServer());
    }

    public static void triggerClientAnim(ServerPlayerEntity player, int animId) {
        sync(player, getRating(player), 0, "", animId);
    }

    public static void syncOnJoin(ServerPlayerEntity player) {
        int r = getRating(player);
        sync(player, r, 0, "Місто Незламності 1024x1024", 0);
        RpSystem.sync(player);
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
        TrainingGroundSystem.tick(server);
        AirRaidSystem.tick(server, globalTick);
        RpSystem.tick(server, globalTick);
        SecretChaosManager.tick(server, globalTick);
        CityDistrictStreamer.tick(server, globalTick);

        // Smooth, unhurried city pacing! Law rotates every 8 minutes (9600t), Tax Raid every 20 minutes (24000t)
        if (globalTick % 9600 == 0 && !server.getPlayerManager().getPlayerList().isEmpty()) {
            cycleLaw(server);
        }
        if (globalTick % 24000 == 0 && !server.getPlayerManager().getPlayerList().isEmpty()) {
            triggerTaxRaid(server);
        }

        // Remove any stray non-story vanilla mobs near players (keeps 1024x1024 metropolis 100% story-only!)
        if (globalTick % 60 == 0) {
            cleanNonStoryVanillaMobs(server);
        }

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();

            int imm = IMMUNITY_TICKS.getOrDefault(id, 0);
            if (imm > 0) IMMUNITY_TICKS.put(id, imm - 1);

            int rCd = RADAR_COOLDOWN.getOrDefault(id, 0);
            if (rCd > 0) RADAR_COOLDOWN.put(id, rCd - 1);

            int fCd = FARE_COOLDOWN.getOrDefault(id, 0);
            if (fCd > 0) FARE_COOLDOWN.put(id, fCd - 1);

            // Jumping over Metro Turnstile
            if (fCd <= 0 && !player.isCreative() && player.getServerWorld().getBlockState(player.getBlockPos().down()).isOf(MemeBlocks.METRO_TURNSTILE)) {
                FARE_COOLDOWN.put(id, 100);
                DialogueManager.showBanner(player, "§c🚨 ПРОЇЗД ЗАЙЦЕМ!", "§fОхорона Метро виписала штраф -50 Рейтингу + 1★");
                addRating(player, -50, "Проїзд зайцем у метро! -50");
                RpSystem.addWanted(player, 1, "Проїзд зайцем у метро!");
            }

            // Scheduled Micro-Loan Collectors ambush
            Integer pending = PENDING_COLLECTORS.get(id);
            if (pending != null) {
                if (pending <= 1) {
                    PENDING_COLLECTORS.remove(id);
                    spawnCollector(player, "§c§lКолектор Ігор (Борг 1000%)");
                    spawnCollector(player, "§c§lКолектор Толік (Вибивач)");
                    DialogueManager.showBanner(player, "§c§lКОЛЕКТОРИ ПРИБУЛИ!", "§fЧас мікрозайму вийшов!");
                } else {
                    PENDING_COLLECTORS.put(id, pending - 1);
                }
            }

            // Law 4 ("НЕ СТРИБАТИ!")
            boolean onGround = player.isOnGround();
            boolean prevGround = WAS_ON_GROUND.getOrDefault(id, true);
            if (prevGround && !onGround && player.getVelocity().y > 0.25 && !player.isCreative()) {
                if (activeLawIndex == 4 && imm <= 0) {
                    addRating(player, -10, "ПОРУШЕННЯ ЗАКОНУ: Заборонено стрибати!");
                }
            }
            WAS_ON_GROUND.put(id, onGround);

            // Law 3 ("БЕЗ БІГУ!")
            if (globalTick % 60 == 0 && activeLawIndex == 3 && player.isSprinting() && !player.isCreative() && imm <= 0) {
                addRating(player, -5, "ПОРУШЕННЯ ЗАКОНУ: Біг заборонено!");
            }

            // Speed-Trap Radar Camera Check
            if (globalTick % 12 == 0 && rCd <= 0 && imm <= 0) {
                boolean speeding = player.isSprinting() || player.isFallFlying()
                        || (player.getVehicle() instanceof PresidentBikeEntity bike && bike.getVelocity().horizontalLengthSquared() > 0.02);
                if (speeding) {
                    checkNearbyRadarCamera(player);
                }
            }

            // Gentle periodic tier feedback (every 60s = 1200 ticks)
            if (globalTick % 1200 == 0 && !player.isCreative()) {
                int rating = getRating(player);
                if (rating >= 1500) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 260, 0, true, false));
                    if (RNG.nextInt(3) == 0) {
                        RpSystem.addUah(player, 120, "Премія Сігми-Олігарха!");
                    }
                } else if (rating < 250 && imm <= 0 && activeLawIndex != 0) {
                    if (RNG.nextInt(3) == 0) {
                        spawnCollector(player, "§4§lПодатковий Спецназ");
                    }
                }
            }
        }
    }

    /**
     * Removes stray non-story vanilla mobs (Zombies, Creepers, Skeletons, Spiders, Cows, Sheep, Bats, etc.)
     * while strictly preserving ALL named story NPCs, Bosses, Collectors, Police, TCK, Parrots, Cats & Pigs with custom names!
     */
    private static void cleanNonStoryVanillaMobs(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            ServerWorld sw = p.getServerWorld();
            Box box = p.getBoundingBox().expand(64.0);
            List<Entity> nearby = sw.getOtherEntities(p, box, e -> {
                if (e.hasCustomName()) return false; // NEVER touch story NPCs, named pets, or bosses!
                if (e instanceof MemeBossEntity) return false;
                if (e instanceof CatEntity || e instanceof ParrotEntity || e instanceof PigEntity) return false;
                return (e instanceof HostileEntity) || (e instanceof AnimalEntity) || (e instanceof BatEntity);
            });
            for (Entity stray : nearby) {
                stray.discard();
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
                        RADAR_COOLDOWN.put(player.getUuid(), 140);
                        sw.spawnParticles(ParticleTypes.FLASH, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 1, 0, 0, 0, 0);
                        sw.playSound(null, p, SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.BLOCKS, 1.2f, 2.0f);
                        DialogueManager.showBanner(player, "§c📸 КАМЕРА ШТРАФІВ!", "§fПеревищення швидкості! -35 Рейтингу + 1★");
                        addRating(player, -35, "📸 Штраф з камери швидкості!");
                        RpSystem.addWanted(player, 1, "Перевищення швидкості на камеру!");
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
        double sx = target.getX() + Math.cos(angle) * 8.0;
        double sz = target.getZ() + Math.sin(angle) * 8.0;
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
        sw.playSound(null, collector.getX(), collector.getY(), collector.getZ(), SoundEvents.ENTITY_VINDICATOR_CELEBRATE, SoundCategory.HOSTILE, 1.2f, 0.85f);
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
