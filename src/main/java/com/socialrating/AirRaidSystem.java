package com.socialrating;

import com.socialrating.entity.BallisticMissileEntity;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.ShahedDroneEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * KYIV CANON AIR RAID SYSTEM (v8.0.0 — WITH TRUE 3D SHAHED-136 & BALLISTIC MISSILE ENTITIES!):
 * - Spawns real 3D delta-winged ShahedDroneEntity & plunging 3D BallisticMissileEntity!
 * - Kyiv ППО Patriot intercepts threats in mid-air with bright cyan interceptor beams!
 * - Underground Shelters ("УКРИТТЯ") & ALL Metro Stations grant 100% safety + Survival Bonus!
 * - Awards Quest progress for both surviving Air Raid in Shelter AND shooting down a Shahed-136!
 */
public final class AirRaidSystem {
    public static final int MODE_NONE = 0;
    public static final int MODE_SHAHED = 1;
    public static final int MODE_BALLISTIC = 2;

    private static final Random RNG = new Random();
    private static final ServerBossBar ALARM_BAR = new ServerBossBar(
            Text.literal("🚨 ПОВІТРЯНА ТРИВОГА! ПРОЙДІТЬ В УКРИТТЯ!"),
            BossBar.Color.RED,
            BossBar.Style.PROGRESS
    );

    private static int activeMode = MODE_NONE;
    private static int ticksRemaining = 0;
    private static int totalTicks = 1;
    private static int nextNaturalAlarmTick = 14400; // ~12 min
    private static final Set<UUID> SHELTERED_PLAYERS = new HashSet<>();

    private AirRaidSystem() {}

    public static void clear() {
        activeMode = MODE_NONE;
        ticksRemaining = 0;
        SHELTERED_PLAYERS.clear();
        ALARM_BAR.clearPlayers();
        nextNaturalAlarmTick = 14400;
    }

    public static boolean isAlarmActive() { return activeMode != MODE_NONE; }

    public static boolean isPlayerInShelter(ServerPlayerEntity sp) {
        BlockPos origin = SocialRatingManager.getCityOrigin();
        if (origin != null && sp.getBlockY() <= origin.getY() - 3) return true;
        ServerWorld sw = sp.getServerWorld();
        int solidAbove = 0;
        for (int dy = 2; dy <= 10; dy++) {
            if (!sw.getBlockState(sp.getBlockPos().up(dy)).isAir()) solidAbove++;
        }
        return solidAbove >= 4;
    }

    public static void startAlarm(MinecraftServer server, int mode) {
        if (server.getPlayerManager().getPlayerList().isEmpty()) return;
        activeMode = (mode == MODE_BALLISTIC) ? MODE_BALLISTIC : MODE_SHAHED;
        totalTicks = (activeMode == MODE_BALLISTIC) ? 800 : 1200;
        ticksRemaining = totalTicks;
        SHELTERED_PLAYERS.clear();

        ALARM_BAR.clearPlayers();
        ALARM_BAR.setColor(BossBar.Color.RED);
        ALARM_BAR.setPercent(1.0f);

        String title = (activeMode == MODE_BALLISTIC) ? "§4§l🚀 ЗАГРОЗА БАЛІСТИКИ!" : "§c§l🚨 ПОВІТРЯНА ТРИВОГА!";
        String sub = (activeMode == MODE_BALLISTIC)
                ? "§eТЕРМІНОВО В УКРИТТЯ АБО МЕТРО! ППО НАПОГОТОВІ!"
                : "§fУ небі «Шахеди-136»! Пройдіть в §eУКРИТТЯ / МЕТРО §fабо збивайте їх!";

        for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
            ALARM_BAR.addPlayer(sp);
            DialogueManager.showBanner(sp, title, sub);
            sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 1.3f, 0.55f);
            sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 1.1f, 0.65f);
        }
    }

    public static void onDroneShotDown(ServerPlayerEntity killer, LivingEntity drone) {
        ServerWorld sw = killer.getServerWorld();
        sw.spawnParticles(ParticleTypes.EXPLOSION, drone.getX(), drone.getY(), drone.getZ(), 7, 1.0, 1.0, 1.0, 0.06);
        sw.spawnParticles(ParticleTypes.FLAME, drone.getX(), drone.getY(), drone.getZ(), 30, 1.0, 1.0, 1.0, 0.12);
        sw.playSound(null, drone.getX(), drone.getY(), drone.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.2f, 1.3f);
        RpSystem.addUah(killer, 280, "Збив Шахед-136 у небі!");
        SocialRatingManager.addRating(killer, 70, "🎯 Ціль знищено! +70");
        DialogueManager.showBanner(killer, "§a§l🎯 ШАХЕД-136 ЗБИТО!", "§6+280 ₴ §fта §e+70 Рейтингу! Слава ППО!");
        QuestManager.completeIfStage(killer, QuestManager.Q_SHOOT_SHAHED);
    }

    public static void tick(MinecraftServer server, int globalTick) {
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) return;

        if (activeMode == MODE_NONE && globalTick >= nextNaturalAlarmTick) {
            nextNaturalAlarmTick = globalTick + 16800 + RNG.nextInt(7200);
            startAlarm(server, (RNG.nextInt(100) < 38) ? MODE_BALLISTIC : MODE_SHAHED);
            return;
        }
        if (activeMode == MODE_NONE) return;

        ticksRemaining--;
        int secLeft = Math.max(0, ticksRemaining / 20);
        String barLabel = (activeMode == MODE_BALLISTIC)
                ? ("§4§l🚀 БАЛІСТИЧНА ЗАГРОЗА! В УКРИТТЯ / МЕТРО! (" + secLeft + " с)")
                : ("§c§l🚨 ПОВІТРЯНА ТРИВОГА! ШАХЕДИ-136 В НЕБІ! (" + secLeft + " с)");
        ALARM_BAR.setName(Text.literal(barLabel));
        ALARM_BAR.setPercent(Math.max(0.0f, Math.min(1.0f, (float) ticksRemaining / (float) totalTicks)));

        for (ServerPlayerEntity sp : players) {
            if (!ALARM_BAR.getPlayers().contains(sp)) ALARM_BAR.addPlayer(sp);
            if (ticksRemaining % 20 == 0) {
                if (isPlayerInShelter(sp)) {
                    SHELTERED_PLAYERS.add(sp.getUuid());
                    sp.sendMessage(Text.literal("§a§l[🛡 УКРИТТЯ] §fТи у безпеці! Очікуй відбою тривоги… (" + secLeft + " с)"), true);
                } else {
                    sp.sendMessage(Text.literal("§c§l[⚠ НЕБЕЗПЕКА] §fЗнайди §eУКРИТТЯ ↓ §fабо спустись у §2МЕТРО§f!"), true);
                }
            }
            if (ticksRemaining % 100 == 0 && ticksRemaining > 60) {
                sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 0.7f, (ticksRemaining % 200 == 0) ? 0.6f : 0.85f);
            }
        }

        // Spawn REAL 3D Shahed-136 Drones or Plunging 3D Ballistic Missiles!
        if (activeMode == MODE_SHAHED) {
            if (ticksRemaining % 150 == 70 && ticksRemaining > 140) {
                spawn3DShahed(players.get(RNG.nextInt(players.size())));
            }
        } else if (activeMode == MODE_BALLISTIC) {
            if (ticksRemaining == 540 || ticksRemaining == 280) {
                spawn3DBallistic(players.get(RNG.nextInt(players.size())));
            }
        }

        if (ticksRemaining <= 0) {
            endAlarm(server);
        }
    }

    private static void spawn3DShahed(ServerPlayerEntity anchor) {
        ServerWorld sw = anchor.getServerWorld();
        ShahedDroneEntity drone = MemeEntities.SHAHED_DRONE.create(sw);
        if (drone == null) return;

        double ang = RNG.nextDouble() * Math.PI * 2.0;
        double sx = anchor.getX() + Math.cos(ang) * 32.0;
        double sz = anchor.getZ() + Math.sin(ang) * 32.0;
        double sy = anchor.getY() + 20.0;

        drone.refreshPositionAndAngles(sx, sy, sz, RNG.nextFloat() * 360f, 0f);
        drone.setFlightTarget(anchor.getX() + (RNG.nextDouble() - 0.5) * 18.0, anchor.getY(), anchor.getZ() + (RNG.nextDouble() - 0.5) * 18.0, RNG.nextInt(100) < 55);
        drone.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 1200, 0, false, false));
        sw.spawnEntity(drone);
    }

    private static void spawn3DBallistic(ServerPlayerEntity anchor) {
        ServerWorld sw = anchor.getServerWorld();
        BallisticMissileEntity missile = MemeEntities.BALLISTIC_MISSILE.create(sw);
        if (missile == null) return;

        double tx = anchor.getX() + (RNG.nextDouble() - 0.5) * 28.0;
        double tz = anchor.getZ() + (RNG.nextDouble() - 0.5) * 28.0;
        double sx = tx + (RNG.nextBoolean() ? 42.0 : -42.0);
        double sz = tz + (RNG.nextBoolean() ? 42.0 : -42.0);
        double sy = anchor.getY() + 82.0;

        missile.launch(sx, sy, sz, tx, anchor.getY(), tz, RNG.nextInt(100) < 72);
        sw.spawnEntity(missile);
        for (ServerPlayerEntity sp : sw.getServer().getPlayerManager().getPlayerList()) {
            sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 0.95f, 1.35f);
        }
    }

    private static void endAlarm(MinecraftServer server) {
        activeMode = MODE_NONE;
        ticksRemaining = 0;
        ALARM_BAR.clearPlayers();

        for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
            sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.9f, 1.25f);
            boolean wasSafe = SHELTERED_PLAYERS.contains(sp.getUuid()) || isPlayerInShelter(sp);
            if (wasSafe) {
                RpSystem.addUah(sp, 180, "Пересидів тривогу в Укритті!");
                SocialRatingManager.addRating(sp, 45, "Відбій тривоги! +45");
                DialogueManager.showBanner(sp, "§a§l🟢 ВІДБІЙ ПОВІТРЯНОЇ ТРИВОГИ!", "§fДякуємо ППО! §6+180 ₴ §fза безпеку в Укритті!");
                QuestManager.completeIfStage(sp, QuestManager.Q_SURVIVE_ALARM);
            } else {
                DialogueManager.showBanner(sp, "§a§l🟢 ВІДБІЙ ПОВІТРЯНОЇ ТРИВОГИ!", "§fНебо чисте! Наступного разу спускайся в Укриття!");
            }
        }
        SHELTERED_PLAYERS.clear();
    }
}
