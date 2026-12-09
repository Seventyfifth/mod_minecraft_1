package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.dialogue.DialogueEngine;
import com.socialrating.item.ModItems;
import com.socialrating.mob.ModEntities;
import com.socialrating.mob.ThugEntity;
import com.socialrating.quest.Quests;
import com.socialrating.world.Landmarks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * ТЦК patrols and the "Десна-3000" training ground. Being caught is a short mini-game, not a timeout:
 * run the obstacle course and win a sparring round, then you are free (and +money, +rating).
 */
public final class Poligon {
    private Poligon() {}

    private record Drill(int stage, long started, List<UUID> dummies) {}

    private static final Map<UUID, Drill> DRILLS = new HashMap<>();

    public static boolean tckWants(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        if (Econ.count(p, ModItems.DRAFT_EXEMPTION) > 0) return false;
        if (!Quests.done(p, "main_06")) return false;
        if (DRILLS.containsKey(p.getUuid())) return false;
        return p.getServerWorld().getTime() - d.lastTck > 20L * 60 * 15;
    }

    public static void caughtByTck(ServerPlayerEntity p, Entity patrol) {
        CityState.of(p).lastTck = p.getServerWorld().getTime();
        DialogueEngine.talk(p, "tck_patrol");
    }

    /** Dialogue actions: poligon:train / poligon:bribe / poligon:run / poligon:start. */
    public static void handle(ServerPlayerEntity p, String arg) {
        switch (arg) {
            case "train", "start" -> start(p);
            case "bribe" -> {
                Econ.addRating(p, -60, "відкупився від ТЦК");
                Ui.toast(p, "ТЦК", "«Ми тебе не бачили»", 0xAAAAAA);
            }
            case "run" -> {
                Econ.addWanted(p, 1, "втеча від ТЦК");
                Ui.toast(p, "ТЦК", "Біжи! Патруль за тобою...", 0xFF5555);
                CityEvents.spawnNear(p.getServerWorld(), p, "tck", 1);
            }
            default -> {}
        }
    }

    private static void start(ServerPlayerEntity p) {
        BlockPos s = Landmarks.anchor("poligon.course_start");
        if (s == null) return;
        Travel.teleport(p, s, 0);
        DRILLS.put(p.getUuid(), new Drill(0, p.getServerWorld().getTime(), new ArrayList<>()));
        Ui.banner(p, "§2§lПОЛІГОН «ДЕСНА-3000»", "§fКрок 1: пробіжи смугу перешкод до ФІНІШУ");
        Econ.give(p, new ItemStack(Items.WOODEN_SWORD));
    }

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 10 != 0) return;
        ServerWorld w = server.getOverworld();
        for (ServerPlayerEntity p : w.getPlayers()) {
            Drill d = DRILLS.get(p.getUuid());
            if (d == null) continue;
            long t = (w.getTime() - d.started()) / 20;
            if (d.stage() == 0) {
                BlockPos end = Landmarks.anchor("poligon.course_end");
                Econ.actionBar(p, "§2Смуга перешкод: §f" + t + " с");
                if (end != null && p.getBlockPos().isWithinDistance(end, 3)) {
                    Ui.banner(p, "§aСМУГУ ПРОЙДЕНО за " + t + " с", "§fКрок 2: спаринг — переможи 3 «диверсантів»");
                    List<UUID> ids = new ArrayList<>();
                    BlockPos range = Landmarks.anchor("poligon.range");
                    for (int i = 0; i < 3 && range != null; i++) {
                        ThugEntity dummy = ModEntities.THUG.create(w);
                        if (dummy == null) continue;
                        dummy.setVariant("saboteur");
                        dummy.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(14);
                        dummy.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(2);
                        dummy.setHealth(14);
                        dummy.setCustomName(net.minecraft.text.Text.literal("Інструктор-«диверсант»"));
                        dummy.refreshPositionAndAngles(range.getX() - 6 + i * 6, range.getY(), range.getZ() + 6, 180, 0);
                        w.spawnEntity(dummy);
                        ids.add(dummy.getUuid());
                    }
                    Travel.teleport(p, range, 0);
                    DRILLS.put(p.getUuid(), new Drill(1, d.started(), ids));
                }
            } else {
                boolean alive = false;
                for (UUID u : d.dummies()) { Entity e = w.getEntity(u); if (e != null && e.isAlive()) alive = true; }
                if (!alive) {
                    DRILLS.remove(p.getUuid());
                    Ui.banner(p, "§a§lДЕМБЕЛЬ!", "§fНавчання пройдено. Свобода, гроші й повага.");
                    Econ.addMoney(p, 250, "полігон");
                    Econ.addRating(p, 60, "полігон");
                    CityState.of(p).lastTck = w.getTime();
                    Quests.progressNearby(p, "event", "poligon_done", 1);
                    Econ.take(p, Items.WOODEN_SWORD, 1);
                } else Econ.actionBar(p, "§2Спаринг: §fпереможи інструкторів");
            }
        }
    }
}
