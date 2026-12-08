package com.socialrating;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/**
 * KYIV CANON AIR RAID SYSTEM (v7.1.0):
 * - "🚨 ПОВІТРЯНА ТРИВОГА!" with live ServerBossBar & atmospheric siren
 * - "✈ Шахед-136" flying drone waves (players & Kyiv ППО can shoot them down in mid-air!)
 * - "🚀 БАЛІСТИЧНА ЗАГРОЗА!" high-speed sky streak with Patriot Air Defense mid-air interception!
 * - Underground Shelters ("УКРИТТЯ") & ALL 4 Metro Stations provide 100% safety!
 * - ZERO city block destruction (shockwaves & sky explosions never grief buildings!)
 * - "🟢 ВІДБІЙ ТРИВОГИ!" with rewards for sheltering & shooting down targets!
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
    private static int nextNaturalAlarmTick = 14400; // First natural alarm ~12 min in (smooth pacing!)
    private static final Set<UUID> SHELTERED_PLAYERS = new HashSet<>();
    private static final List<IncomingStrike> ACTIVE_STRIKES = new ArrayList<>();

    private static class IncomingStrike {
        final ServerWorld world;
        final double startX, startY, startZ;
        final double targetX, targetY, targetZ;
        final boolean ballistic;
        final boolean interceptedByPpo;
        int ticksElapsed;
        final int totalFlightTicks;

        IncomingStrike(ServerWorld world, double sx, double sy, double sz, double tx, double ty, double tz,
                       boolean ballistic, boolean interceptedByPpo, int flightTicks) {
            this.world = world;
            this.startX = sx; this.startY = sy; this.startZ = sz;
            this.targetX = tx; this.targetY = ty; this.targetZ = tz;
            this.ballistic = ballistic;
            this.interceptedByPpo = interceptedByPpo;
            this.totalFlightTicks = flightTicks;
            this.ticksElapsed = 0;
        }
    }

    private AirRaidSystem() {}

    public static void clear() {
        activeMode = MODE_NONE;
        ticksRemaining = 0;
        SHELTERED_PLAYERS.clear();
        ACTIVE_STRIKES.clear();
        ALARM_BAR.clearPlayers();
        nextNaturalAlarmTick = 14400;
    }

    public static boolean isAlarmActive() {
        return activeMode != MODE_NONE;
    }

    /**
     * Player is 100% safe inside ANY Underground Shelter ("УКРИТТЯ"), Metro Station, or Bunker (y <= cityY - 3)!
     */
    public static boolean isPlayerInShelter(ServerPlayerEntity sp) {
        BlockPos origin = SocialRatingManager.getCityOrigin();
        if (origin != null && sp.getBlockY() <= origin.getY() - 3) {
            return true;
        }
        // Also check solid thick overhead roof (at least 3 solid blocks directly above within 8 blocks)
        ServerWorld sw = sp.getServerWorld();
        int solidAbove = 0;
        for (int dy = 2; dy <= 10; dy++) {
            if (!sw.getBlockState(sp.getBlockPos().up(dy)).isAir()) {
                solidAbove++;
            }
        }
        return solidAbove >= 4;
    }

    public static void startAlarm(MinecraftServer server, int mode) {
        if (server.getPlayerManager().getPlayerList().isEmpty()) return;
        activeMode = (mode == MODE_BALLISTIC) ? MODE_BALLISTIC : MODE_SHAHED;
        totalTicks = (activeMode == MODE_BALLISTIC) ? 800 : 1200; // 40s Ballistic or 60s Shahed wave!
        ticksRemaining = totalTicks;
        SHELTERED_PLAYERS.clear();
        ACTIVE_STRIKES.clear();

        ALARM_BAR.clearPlayers();
        ALARM_BAR.setColor(BossBar.Color.RED);
        ALARM_BAR.setPercent(1.0f);

        String title = (activeMode == MODE_BALLISTIC)
                ? "§4§l🚀 ЗАГРОЗА БАЛІСТИКИ!"
                : "§c§l🚨 ПОВІТРЯНА ТРИВОГА!";
        String sub = (activeMode == MODE_BALLISTIC)
                ? "§eТЕРМІНОВО В УКРИТТЯ АБО МЕТРО! ППО НАПОГОТОВІ!"
                : "§fУ небі «Шахеди»! Пройдіть в §eУКРИТТЯ / МЕТРО §fабо збивайте їх!";

        for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
            ALARM_BAR.addPlayer(sp);
            DialogueManager.showBanner(sp, title, sub);
            sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 1.3f, 0.55f);
            sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 1.1f, 0.65f);
        }
    }

    public static void onDroneShotDown(ServerPlayerEntity killer, LivingEntity drone) {
        ServerWorld sw = killer.getServerWorld();
        sw.spawnParticles(ParticleTypes.EXPLOSION, drone.getX(), drone.getY(), drone.getZ(), 5, 0.8, 0.8, 0.8, 0.05);
        sw.spawnParticles(ParticleTypes.FLAME, drone.getX(), drone.getY(), drone.getZ(), 25, 0.8, 0.8, 0.8, 0.12);
        sw.playSound(null, drone.getX(), drone.getY(), drone.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.2f, 1.3f);
        RpSystem.addUah(killer, 250, "Збив Шахед у небі!");
        SocialRatingManager.addRating(killer, 60, "🎯 Ціль знищено! +60");
        DialogueManager.showBanner(killer, "§a§l🎯 ШАХЕД ЗБИТО!", "§6+250 ₴ §fта §e+60 Рейтингу! Слава ППО!");
    }

    public static void tick(MinecraftServer server, int globalTick) {
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) return;

        // Natural rare Air Raid every 14 - 20 minutes!
        if (activeMode == MODE_NONE && globalTick >= nextNaturalAlarmTick) {
            nextNaturalAlarmTick = globalTick + 16800 + RNG.nextInt(7200);
            int mode = (RNG.nextInt(100) < 38) ? MODE_BALLISTIC : MODE_SHAHED;
            startAlarm(server, mode);
            return;
        }

        if (activeMode == MODE_NONE) return;

        ticksRemaining--;
        int secLeft = Math.max(0, ticksRemaining / 20);
        String barLabel = (activeMode == MODE_BALLISTIC)
                ? ("§4§l🚀 БАЛІСТИЧНА ЗАГРОЗА! В УКРИТТЯ / МЕТРО! (" + secLeft + " с)")
                : ("§c§l🚨 ПОВІТРЯНА ТРИВОГА! ШАХЕДИ В НЕБІ! (" + secLeft + " с)");
        ALARM_BAR.setName(Text.literal(barLabel));
        ALARM_BAR.setPercent(Math.max(0.0f, Math.min(1.0f, (float) ticksRemaining / (float) totalTicks)));

        for (ServerPlayerEntity sp : players) {
            if (!ALARM_BAR.getPlayers().contains(sp)) {
                ALARM_BAR.addPlayer(sp);
            }
            // Track sheltered players & show clean status on ActionBar
            if (ticksRemaining % 20 == 0) {
                if (isPlayerInShelter(sp)) {
                    SHELTERED_PLAYERS.add(sp.getUuid());
                    sp.sendMessage(Text.literal("§a§l[🛡 УКРИТТЯ] §fТи у безпеці! Очікуй відбою тривоги… (" + secLeft + " с)"), true);
                } else {
                    sp.sendMessage(Text.literal("§c§l[⚠ НЕБЕЗПЕКА] §fЗнайди §eУКРИТТЯ ↓ §fабо спустись у §2МЕТРО§f!"), true);
                }
            }
            // Atmospheric rising/falling siren pulse every 5 seconds
            if (ticksRemaining % 100 == 0 && ticksRemaining > 60) {
                sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 0.7f, (ticksRemaining % 200 == 0) ? 0.6f : 0.85f);
            }
        }

        // Spawn Threat Waves!
        if (activeMode == MODE_SHAHED) {
            // Spawn flying shootable Shahed drones every 8 seconds!
            if (ticksRemaining % 160 == 80 && ticksRemaining > 140) {
                ServerPlayerEntity anchor = players.get(RNG.nextInt(players.size()));
                spawnShahedDrone(anchor);
            }
            // Also launch dramatic sky drone-interception streaks!
            if (ticksRemaining % 130 == 20 && ticksRemaining > 100) {
                ServerPlayerEntity anchor = players.get(RNG.nextInt(players.size()));
                launchSkyStrike(anchor, false);
            }
        } else if (activeMode == MODE_BALLISTIC) {
            // Give 12 seconds warning to run into Shelter/Metro, then 2 dramatic high-speed ballistic streaks!
            if (ticksRemaining == 540 || ticksRemaining == 300) {
                ServerPlayerEntity anchor = players.get(RNG.nextInt(players.size()));
                launchSkyStrike(anchor, true);
            }
        }

        // Tick active sky streaks & Patriot Air Defense interceptions!
        tickStrikes(server);

        // ALL CLEAR ("🟢 ВІДБІЙ ПОВІТРЯНОЇ ТРИВОГИ!")
        if (ticksRemaining <= 0) {
            endAlarm(server);
        }
    }

    private static void spawnShahedDrone(ServerPlayerEntity anchor) {
        ServerWorld sw = anchor.getServerWorld();
        PhantomEntity drone = EntityType.PHANTOM.create(sw);
        if (drone == null) return;

        double ang = RNG.nextDouble() * Math.PI * 2.0;
        double sx = anchor.getX() + Math.cos(ang) * 28.0;
        double sz = anchor.getZ() + Math.sin(ang) * 28.0;
        double sy = anchor.getY() + 20.0;

        drone.refreshPositionAndAngles(sx, sy, sz, RNG.nextFloat() * 360f, 0f);
        drone.setCustomName(Text.literal("§c§l✈ Шахед-136 [ЗБИЙ!]"));
        drone.setCustomNameVisible(true);
        drone.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 1200, 0, false, false));
        sw.spawnEntity(drone);
        sw.playSound(null, sx, sy, sz, SoundEvents.ENTITY_BEE_LOOP_AGGRESSIVE, SoundCategory.HOSTILE, 1.4f, 0.55f);
    }

    private static void launchSkyStrike(ServerPlayerEntity anchor, boolean ballistic) {
        ServerWorld sw = anchor.getServerWorld();
        double ox = (RNG.nextDouble() - 0.5) * 34.0;
        double oz = (RNG.nextDouble() - 0.5) * 34.0;
        double tx = anchor.getX() + ox;
        double tz = anchor.getZ() + oz;
        double ty = anchor.getY();

        double sx = tx + (RNG.nextBoolean() ? 45.0 : -45.0);
        double sz = tz + (RNG.nextBoolean() ? 45.0 : -45.0);
        double sy = ty + (ballistic ? 78.0 : 42.0);

        // Kyiv ППО Patriot intercepts ~68% of threats dramatically mid-air!
        boolean intercepted = RNG.nextInt(100) < 68;
        int flightTicks = ballistic ? 46 : 78;
        ACTIVE_STRIKES.add(new IncomingStrike(sw, sx, sy, sz, tx, ty, tz, ballistic, intercepted, flightTicks));

        if (ballistic) {
            for (ServerPlayerEntity sp : sw.getServer().getPlayerManager().getPlayerList()) {
                sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 0.9f, 1.4f);
            }
        }
    }

    private static void tickStrikes(MinecraftServer server) {
        Iterator<IncomingStrike> it = ACTIVE_STRIKES.iterator();
        while (it.hasNext()) {
            IncomingStrike st = it.next();
            st.ticksElapsed++;
            double p = Math.min(1.0, (double) st.ticksElapsed / (double) st.totalFlightTicks);

            double cx = st.startX + (st.targetX - st.startX) * p;
            double cy = st.startY + (st.targetY - st.startY) * p;
            double cz = st.startZ + (st.targetZ - st.startZ) * p;

            // Flaming smoke trail in the sky!
            st.world.spawnParticles(ParticleTypes.FLAME, cx, cy, cz, st.ballistic ? 8 : 3, 0.3, 0.3, 0.3, 0.03);
            st.world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, cy, cz, 4, 0.25, 0.25, 0.25, 0.02);

            // If intercepted by Kyiv ППО Patriot -> fire bright cyan/green Patriot interceptor beam at 62% flight!
            if (st.interceptedByPpo && p >= 0.62) {
                // Draw glowing Patriot interception beam rising from below!
                for (int i = 0; i < 14; i++) {
                    double frac = i / 14.0;
                    st.world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, cx, st.targetY + (cy - st.targetY) * frac, cz, 4, 0.2, 0.2, 0.2, 0.05);
                }
                st.world.spawnParticles(ParticleTypes.EXPLOSION, cx, cy, cz, 8, 1.8, 1.8, 1.8, 0.08);
                st.world.spawnParticles(ParticleTypes.FLASH, cx, cy, cz, 2, 0.5, 0.5, 0.5, 0.0);
                st.world.playSound(null, cx, cy, cz, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.WEATHER, 1.6f, 1.15f);

                for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
                    if (sp.squaredDistanceTo(cx, sp.getY(), cz) < 16000.0) {
                        sp.sendMessage(Text.literal(st.ballistic
                                ? "§b§l[🛡 ППО «ПАТРІОТ»] §aБАЛІСТИЧНУ ЦІЛЬ ЗБИТО В НЕБІ! Слава ППО!"
                                : "§a§l[🛡 ППО КИЄВА] §fВорожий дрон знищено в повітрі!"), false);
                    }
                }
                it.remove();
                continue;
            }

            // Reached ground (ZERO block griefing — protects the 1024x1024 city! Damages ONLY unsheltered players nearby!)
            if (st.ticksElapsed >= st.totalFlightTicks) {
                st.world.spawnParticles(ParticleTypes.EXPLOSION, st.targetX, st.targetY + 1.0, st.targetZ, 12, 2.8, 1.5, 2.8, 0.1);
                st.world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, st.targetX, st.targetY + 1.5, st.targetZ, 30, 3.0, 2.0, 3.0, 0.06);
                st.world.playSound(null, st.targetX, st.targetY, st.targetZ, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 2.0f, 0.65f);

                double blastRadiusSq = st.ballistic ? 324.0 : 196.0;
                for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
                    if (sp.isCreative() || isPlayerInShelter(sp)) continue;
                    double d2 = sp.squaredDistanceTo(st.targetX, st.targetY, st.targetZ);
                    if (d2 < blastRadiusSq) {
                        Vec3d push = sp.getPos().subtract(st.targetX, st.targetY, st.targetZ).normalize().multiply(1.3).add(0, 0.55, 0);
                        sp.setVelocity(push);
                        sp.velocityModified = true;
                        sp.damage(st.world.getDamageSources().magic(), st.ballistic ? 9.0f : 5.0f);
                        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 80, 0));
                        DialogueManager.showBanner(sp, "§c💥 ВИБУХОВА ХВИЛЯ!", "§fТи не встиг в Укриття! Швидше спускайся під землю!");
                    }
                }
                it.remove();
            }
        }
    }

    private static void endAlarm(MinecraftServer server) {
        activeMode = MODE_NONE;
        ticksRemaining = 0;
        ACTIVE_STRIKES.clear();
        ALARM_BAR.clearPlayers();

        for (ServerPlayerEntity sp : server.getPlayerManager().getPlayerList()) {
            sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.9f, 1.25f);
            boolean wasSafe = SHELTERED_PLAYERS.contains(sp.getUuid()) || isPlayerInShelter(sp);
            if (wasSafe) {
                RpSystem.addUah(sp, 150, "Пересидів тривогу в Укритті!");
                SocialRatingManager.addRating(sp, 40, "Відбій тривоги! +40");
                DialogueManager.showBanner(sp, "§a§l🟢 ВІДБІЙ ПОВІТРЯНОЇ ТРИВОГИ!", "§fДякуємо ППО! §6+150 ₴ §fза дотримання безпеки!");
            } else {
                DialogueManager.showBanner(sp, "§a§l🟢 ВІДБІЙ ПОВІТРЯНОЇ ТРИВОГИ!", "§fНебо чисте! Наступного разу обов'язково йди в Укриття або Метро!");
            }
        }
        SHELTERED_PLAYERS.clear();
    }
}
