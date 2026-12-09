package com.socialrating.event;

import com.socialrating.SocialRatingMod;
import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Hud;
import com.socialrating.core.Ui;
import com.socialrating.mob.MissileEntity;
import com.socialrating.mob.ModEntities;
import com.socialrating.mob.ShahedEntity;
import com.socialrating.quest.Quests;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Air-raid alerts: a siren, then Shahed drones and the occasional missile over the players. Being
 * underground (metro, basements, shelters) keeps you safe. Raids also run during the final battle.
 */
public final class AirRaids {
    private AirRaids() {}

    private static boolean active = false;
    private static boolean finale = false;
    private static long endsAt = 0;
    private static final Set<UUID> SHELTERED_AT_END = new HashSet<>();

    public static boolean active() { return active; }

    /** Underground = safe. The city surface is at y 64, metro halls are ~y 48. */
    public static boolean sheltered(ServerPlayerEntity p) {
        return p.getY() < 60;
    }

    public static void start(MinecraftServer server, boolean isFinale) {
        if (active && !isFinale) return;
        active = true;
        finale = isFinale;
        ServerWorld w = server.getOverworld();
        endsAt = w.getTime() + (isFinale ? 20L * 60 * 20 : 20L * 150);
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (!isFinale) Ui.banner(p, "§c§lПОВІТРЯНА ТРИВОГА", "§fПрямуй в укриття або метро!");
            p.playSoundToPlayer(SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.MASTER, 2f, 0.5f);
            Hud.sync(p);
        }
    }

    public static void stop(MinecraftServer server) {
        if (!active) return;
        active = false;
        ServerWorld w = server.getOverworld();
        for (ServerPlayerEntity p : w.getPlayers()) {
            Ui.banner(p, "§a§lВІДБІЙ ТРИВОГИ", "§fМожна виходити");
            if (!finale && sheltered(p)) {
                Econ.addRating(p, 15, "дисципліна під час тривоги");
                Quests.progress(p, "event", "alarm_survived", 1);
            }
            Hud.sync(p);
        }
        finale = false;
        CityState.get(server).nextRaid = w.getTime() + 20L * 60 * (22 + w.random.nextInt(14));
    }

    public static void tick(MinecraftServer server) {
        if (!SocialRatingMod.isCityWorld(server)) return;
        ServerWorld w = server.getOverworld();
        long now = w.getTime();
        CityState cs = CityState.get(server);
        if (cs.nextRaid == 0) cs.nextRaid = now + 20L * 60 * 25;
        if (!active) {
            boolean storyReady = false;
            for (ServerPlayerEntity p : w.getPlayers()) if (Quests.done(p, "main_05")) storyReady = true;
            if (storyReady && now >= cs.nextRaid) start(server, false);
            return;
        }
        if (now >= endsAt) { stop(server); return; }
        if (finale) return; // the mother spawns her own drones
        if (now % 140 == 0) {
            for (ServerPlayerEntity p : w.getPlayers()) {
                if (sheltered(p) || p.isSpectator()) continue;
                if (w.random.nextInt(5) == 0) {
                    MissileEntity m = ModEntities.MISSILE.create(w);
                    if (m == null) continue;
                    Vec3d t = p.getPos().add(w.random.nextInt(30) - 15, 0, w.random.nextInt(30) - 15);
                    m.refreshPositionAndAngles(t.x + 40, 260, t.z + 40, 0, 0);
                    m.aim(new Vec3d(t.x, 65, t.z), w.random.nextInt(100) < 70);
                    w.spawnEntity(m);
                } else {
                    ShahedEntity s = ModEntities.SHAHED.create(w);
                    if (s == null) continue;
                    double a = w.random.nextDouble() * Math.PI * 2;
                    s.refreshPositionAndAngles(p.getX() + Math.cos(a) * 60, p.getY() + 30, p.getZ() + Math.sin(a) * 60, 0, 0);
                    s.aimAt(p.getPos(), w.random.nextInt(100) < 45);
                    w.spawnEntity(s);
                }
            }
        }
        if (now % 40 == 0) for (ServerPlayerEntity p : w.getPlayers()) if (!sheltered(p)) Econ.actionBar(p, "§c⚠ ТРИВОГА §f— у метро чи укриття безпечно");
    }

    public static void onDroneDown(ServerPlayerEntity killer) {
        Econ.addMoney(killer, 150, "збитий шахед");
        Econ.addRating(killer, 20, "ППО");
        Quests.progressNearby(killer, "event", "shahed_down", 1);
    }
}
