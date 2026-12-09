package com.socialrating.client;

import com.socialrating.SocialRatingMod;
import com.socialrating.dialogue.DialogueEngine;
import com.socialrating.event.Phone;
import com.socialrating.world.CityLayout;
import com.socialrating.world.Landmarks;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * CI-only: flies the camera through a list of shots and saves screenshots, then quits.
 * Shot file lines: {@code name target dx dy dz yaw pitch time [flags]} where target is
 * {@code lm:<landmark>}, {@code a:<anchor>} or {@code x,y,z}. Flags: hud, dialog:&lt;npc&gt;, phone.
 */
public final class ClientShots {
    private ClientShots() {}

    private record Shot(String name, double x, double y, double z, float yaw, float pitch, long time, String flags) {}

    private static final List<Shot> SHOTS = new ArrayList<>();
    private static int tick = 0, idx = -1, wait = 0;

    public static void install() {
        try {
            for (String line : Files.readAllLines(Path.of(System.getenv("SR_SHOTS")))) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] a = line.split("\\s+");
                BlockPos base;
                if (a[1].startsWith("lm:")) {
                    CityLayout.Landmark lm = CityLayout.landmark(a[1].substring(3));
                    base = lm.toWorld(lm.sizeX() / 2, 0, lm.sizeZ() / 2);
                } else if (a[1].startsWith("a:")) base = Landmarks.anchor(a[1].substring(2));
                else {
                    String[] c = a[1].split(",");
                    base = new BlockPos(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2]));
                }
                SHOTS.add(new Shot(a[0], base.getX() + Double.parseDouble(a[2]), base.getY() + Double.parseDouble(a[3]), base.getZ() + Double.parseDouble(a[4]),
                        Float.parseFloat(a[5]), Float.parseFloat(a[6]), Long.parseLong(a[7]), a.length > 8 ? a[8] : ""));
            }
        } catch (Exception e) {
            SocialRatingMod.LOGGER.error("SR_SHOTS: cannot read shot list", e);
        }
        ClientTickEvents.END_CLIENT_TICK.register(ClientShots::tick);
    }

    private static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        IntegratedServer server = mc.getServer();
        if (server == null) return;
        tick++;
        if (idx == -1) {
            if (tick < 120) return;
            idx = 0;
            move(mc, server);
            return;
        }
        if (idx >= SHOTS.size()) return;
        wait++;
        Shot s = SHOTS.get(idx);
        if (wait == 150 && !s.flags().isEmpty()) {
            if (s.flags().startsWith("dialog:")) server.execute(() -> DialogueEngine.talk(player(server, mc), s.flags().substring(7)));
            if (s.flags().equals("phone")) server.execute(() -> Phone.open(player(server, mc), "profile"));
            if (s.flags().contains("job:")) server.execute(() -> {
                ServerPlayerEntity sp = player(server, mc);
                String job = s.flags().substring(s.flags().indexOf("job:") + 4).split(",")[0];
                com.socialrating.event.Jobs.setProfession(sp, job);
                com.socialrating.event.Jobs.takeOrder(sp, "");
            });
            if (s.flags().contains("taxi")) server.execute(() -> {
                ServerPlayerEntity sp = player(server, mc);
                var w = server.getOverworld();
                var car = com.socialrating.mob.ModEntities.TAXI.create(w);
                if (car == null) return;
                net.minecraft.util.math.Vec3d at = sp.getPos().add(sp.getRotationVector().multiply(9));
                int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(at.x), (int) Math.floor(at.z));
                car.refreshPositionAndAngles(at.x, y, at.z, sp.getYaw() + 120, 0);
                w.spawnEntity(car);
            });
            if (s.flags().contains("cars")) server.execute(() -> {
                ServerPlayerEntity sp = player(server, mc);
                var w = server.getOverworld();
                net.minecraft.util.math.Vec3d f = sp.getRotationVector().multiply(1, 0, 1).normalize();
                net.minecraft.util.math.Vec3d side = new net.minecraft.util.math.Vec3d(-f.z, 0, f.x);
                String[] vs = com.socialrating.mob.TaxiEntity.VARIANTS;
                for (int i = 0; i < vs.length; i++) {
                    var car = com.socialrating.mob.ModEntities.TAXI.create(w);
                    if (car == null) continue;
                    net.minecraft.util.math.Vec3d at = sp.getPos().add(f.multiply(10)).add(side.multiply((i - 2.5) * 3.4));
                    int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(at.x), (int) Math.floor(at.z));
                    car.setVariant(vs[i]);
                    car.refreshPositionAndAngles(at.x, y, at.z, sp.getYaw() + 150, 0);
                    w.spawnEntity(car);
                }
            });
            if (s.flags().contains("map")) server.execute(() -> Phone.open(player(server, mc), "map"));
        }
        if (wait == 190) {
            mc.options.hudHidden = !s.flags().contains("hud") && !s.flags().contains("dialog") && !s.flags().equals("phone") && !s.flags().contains("map");
        }
        if (wait == 200) {
            ScreenshotRecorder.saveScreenshot(mc.runDirectory, s.name() + ".png", mc.getFramebuffer(), t -> {});
            SocialRatingMod.LOGGER.info("SR_SHOT {}", s.name());
        }
        if (wait > 206) {
            if (mc.currentScreen != null) mc.setScreen(null);
            idx++;
            if (idx >= SHOTS.size()) {
                SocialRatingMod.LOGGER.info("SR_SHOTS_DONE");
                mc.scheduleStop();
                return;
            }
            move(mc, server);
        }
    }

    private static ServerPlayerEntity player(IntegratedServer server, MinecraftClient mc) {
        return server.getPlayerManager().getPlayer(mc.player.getUuid());
    }

    private static void move(MinecraftClient mc, IntegratedServer server) {
        wait = 0;
        Shot s = SHOTS.get(idx);
        server.execute(() -> {
            ServerPlayerEntity sp = player(server, mc);
            if (sp == null) return;
            boolean hud = s.flags().contains("hud") || s.flags().contains("dialog") || s.flags().equals("phone") || s.flags().contains("map");
            sp.changeGameMode(hud ? GameMode.CREATIVE : GameMode.SPECTATOR);
            sp.getAbilities().flying = true;
            sp.sendAbilitiesUpdate();
            sp.teleport(server.getOverworld(), s.x(), s.y(), s.z(), s.yaw(), s.pitch());
            server.getOverworld().setTimeOfDay(s.time());
            server.getOverworld().setWeather(99999, 0, false, false);
        });
    }
}
