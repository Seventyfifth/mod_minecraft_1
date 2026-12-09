package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.dialogue.DialogueEngine;
import com.socialrating.item.ModItems;
import com.socialrating.quest.Quests;
import com.socialrating.world.Landmarks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Arrest → Pechersk court. The judge's dialogue ("court" npc) offers: lawyer, bribe, own speech, escape.
 * A guilty verdict means a fine and a short stay in the police cell.
 */
public final class Court {
    private Court() {}

    private static final Map<UUID, Long> JAIL = new HashMap<>();
    private static final Map<UUID, Long> ARRESTED = new HashMap<>();

    public static void arrest(ServerPlayerEntity p) {
        long now = p.getServerWorld().getTime();
        Long last = ARRESTED.get(p.getUuid());
        if (last != null && now - last < 200) return;
        ARRESTED.put(p.getUuid(), now);
        p.setHealth(Math.max(p.getHealth(), 8f));
        BlockPos dock = Landmarks.anchor("court.dock");
        if (dock != null) Travel.teleport(p, dock, Landmarks.anchorYaw("court.dock"));
        Ui.banner(p, "§c§lЗАТРИМАНО", "§fТебе доставлено до Печерського суду");
        Quests.progress(p, "event", "arrested", 1);
        p.getServer().execute(() -> DialogueEngine.talk(p, "court"));
    }

    public static void choice(ServerPlayerEntity p, String arg) {
        PlayerData d = CityState.of(p);
        var r = p.getRandom();
        boolean acquit;
        switch (arg) {
            case "lawyer" -> acquit = r.nextInt(100) < 80;
            case "bribe" -> {
                acquit = r.nextInt(100) < 85;
                Econ.addRating(p, CityEvents.law(p.getServer()) == 2 ? -80 : -40, "хабар судді");
            }
            case "speech" -> acquit = r.nextInt(100) < Math.min(85, d.rating / 25);
            case "escape" -> {
                if (r.nextInt(100) < 35) {
                    Ui.banner(p, "§e§lВТЕЧА!", "§fТи вирвався. Але тепер тебе шукають ще сильніше.");
                    Econ.addWanted(p, 2, "втеча з суду");
                    BlockPos out = Landmarks.anchor("motherland.plaza");
                    if (out != null) Travel.teleport(p, out, 0);
                    return;
                }
                acquit = false;
            }
            default -> acquit = false;
        }
        if (acquit) {
            Ui.banner(p, "§a§lВИПРАВДАНО", "§fСуд не знайшов складу злочину");
            Econ.clearWanted(p, "рішення суду");
            Quests.progress(p, "event", "court_acquitted", 1);
            BlockPos out = Landmarks.anchor("court.lawyer");
            if (out != null) Travel.teleport(p, out.north(14), 180);
        } else {
            int fine = Math.max(100, d.uah * 30 / 100);
            Ui.banner(p, "§4§lВИННИЙ", "§fШтраф " + fine + " ₴ та 60 секунд у камері");
            Econ.addMoney(p, -fine, "штраф суду");
            Econ.addRating(p, -80, "вирок");
            Econ.clearWanted(p, "відбув покарання");
            BlockPos cell = Landmarks.anchor("police.cell");
            if (cell != null) Travel.teleport(p, cell, 0);
            JAIL.put(p.getUuid(), p.getServerWorld().getTime() + 20 * 60);
        }
        Quests.progress(p, "event", "court", 1);
    }

    public static boolean jailed(ServerPlayerEntity p) {
        Long t = JAIL.get(p.getUuid());
        return t != null && p.getServerWorld().getTime() < t;
    }

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) return;
        for (ServerPlayerEntity p : server.getOverworld().getPlayers()) {
            Long t = JAIL.get(p.getUuid());
            if (t == null) continue;
            long left = t - p.getServerWorld().getTime();
            BlockPos cell = Landmarks.anchor("police.cell");
            if (left <= 0) {
                JAIL.remove(p.getUuid());
                Ui.banner(p, "§aНА ВОЛІ", "§fБільше не порушуй");
                BlockPos out = Landmarks.anchor("police.officer");
                if (out != null) Travel.teleport(p, out.north(10), 180);
            } else {
                Econ.actionBar(p, "§cКамера: " + left / 20 + " с §7(Хабар у руці — ПКМ, щоб вийти раніше)");
                if (cell != null && !p.getBlockPos().isWithinDistance(cell, 4)) Travel.teleport(p, cell, 0);
                if (p.getMainHandStack().isOf(ModItems.BRIBE) && p.isSneaking()) {
                    p.getMainHandStack().decrement(1);
                    JAIL.put(p.getUuid(), 0L);
                }
            }
        }
    }
}
