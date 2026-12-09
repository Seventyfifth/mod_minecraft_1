package com.socialrating;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.PlayerData;
import com.socialrating.dialogue.DialogueEngine;
import com.socialrating.event.Bosses;
import com.socialrating.event.Jobs;
import com.socialrating.mob.BossEntity;
import com.socialrating.mob.ModEntities;
import com.socialrating.mob.ShahedEntity;
import com.socialrating.mob.TaxiEntity;
import com.socialrating.npc.NpcDefs;
import com.socialrating.quest.QuestDef;
import com.socialrating.quest.Quests;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * CI-only automated playthrough with a fake player: completes every main and side quest step by step,
 * opens every NPC dialogue and clicks every choice, fights every boss (including specials).
 * Any exception is logged with SR_PLAY_FAIL so the build log shows exactly what broke.
 */
final class Playthrough {
    private Playthrough() {}

    static int failures = 0;

    static void run(ServerWorld w) {
        FakePlayer fp = FakePlayer.get(w);
        PlayerData d = CityState.of(fp);
        d.uah = 100000;
        d.rating = 2000;
        try {
            Quests.start(fp, Quests.FIRST);
        } catch (Exception e) { fail("start", e); }
        int guard = 0;
        // main chain
        while (guard++ < 400) {
            String main = null;
            for (String id : Quests.activeIds(fp)) if (Quests.get(id).main) { main = id; break; }
            if (main == null) break;
            completeStep(w, fp, main);
        }
        SocialRatingMod.LOGGER.info("SR_PLAY main chain done: {} quests completed, finale={}", d.questsDone.size(), d.questsDone.contains("main_21"));
        if (!d.questsDone.contains("main_21")) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL main chain did not reach the finale; active={}", d.questStep); }
        // side quests
        for (QuestDef q : Quests.ALL.values()) {
            if (q.main) continue;
            try {
                if (!Quests.available(fp, q.id)) d.questsDone.addAll(q.requires);
                if (!Quests.start(fp, q.id)) { SocialRatingMod.LOGGER.warn("SR_PLAY cannot start {}", q.id); continue; }
                int g = 0;
                while (Quests.active(fp, q.id) && g++ < 30) completeStep(w, fp, q.id);
                if (!Quests.done(fp, q.id)) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL side quest {} stuck at {}", q.id, Quests.step(fp, q.id)); }
            } catch (Exception e) { fail("side " + q.id, e); }
        }
        // every dialogue, every choice
        int clicks = 0;
        for (String npc : DialogueEngine.DIALOGUES.keySet()) {
            for (int i = 0; i < 6; i++) {
                try {
                    DialogueEngine.talk(fp, npc);
                    int n = DialogueEngine.testChoices(fp);
                    if (i >= n) break;
                    DialogueEngine.testChoose(fp, i);
                    clicks++;
                } catch (Exception e) { fail("dialogue " + npc + " #" + i, e); }
            }
        }
        // jobs: every profession takes and finishes a real order (taxi: pickup → passenger → drop-off)
        for (String job : Jobs.TITLES.keySet()) {
            if (job.equals("none")) continue;
            try {
                if (fp.hasVehicle()) fp.stopRiding();
                fp.getInventory().clear();
                Jobs.setProfession(fp, job);
                net.minecraft.item.Item kitItem = switch (job) {
                    case "courier" -> com.socialrating.item.ModItems.POST_KEYS;
                    case "taxi" -> com.socialrating.item.ModItems.TAXI_KEYS;
                    case "police" -> com.socialrating.item.ModItems.POLICE_BATON;
                    case "medic" -> com.socialrating.item.ModItems.AMBULANCE_KEYS;
                    default -> com.socialrating.item.ModItems.FLIPPER_ZERO;
                };
                if (fp.getInventory().count(kitItem) == 0) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL job {} kit missing {}", job, kitItem); }
                Jobs.takeOrder(fp, "");
                if (d.orderType.isEmpty()) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL job {} gave no order", job); continue; }
                switch (job) {
                    case "taxi" -> {
                        TaxiEntity car = ModEntities.TAXI.create(w);
                        BlockPos start = Jobs.orderTarget(d);
                        car.refreshPositionAndAngles(start.getX() + 0.5, start.getY(), start.getZ() + 0.5, 0, 0);
                        car.setOwner(fp.getUuid());
                        w.spawnEntity(car);
                        boolean rode = fp.startRiding(car, true);
                        SocialRatingMod.LOGGER.info("SR_PLAY taxi: fake player can ride = {}", rode);
                        for (int leg = 0; leg < 2 && !d.orderType.isEmpty(); leg++) {
                            BlockPos t = Jobs.orderTarget(d);
                            car.refreshPositionAndAngles(t.getX() + 0.5, t.getY(), t.getZ() + 0.5, 0, 0);
                            fp.refreshPositionAndAngles(t.getX() + 0.5, t.getY(), t.getZ() + 0.5, 0, 0);
                            if (rode) Jobs.checkOrder(fp); else Jobs.taxiArrived(fp, car);
                            int npcs = (int) car.getPassengerList().stream().filter(e -> e instanceof com.socialrating.npc.CityNpcEntity).count();
                            if (leg == 0 && npcs != 1) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL taxi passenger did not get in"); }
                            if (leg == 1 && npcs != 0) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL taxi passenger did not get out"); }
                        }
                        fp.stopRiding();
                        car.discard();
                    }
                    case "police" -> {
                        BlockPos t = Jobs.orderTarget(d);
                        fp.refreshPositionAndAngles(t.getX() + 0.5, t.getY(), t.getZ() + 0.5, 0, 0);
                        Jobs.checkOrder(fp);
                        Jobs.onThugKilled(fp);
                    }
                    case "hacker" -> Jobs.completeOrder(fp);
                    default -> {
                        BlockPos t = Jobs.orderTarget(d);
                        fp.refreshPositionAndAngles(t.getX() + 0.5, t.getY(), t.getZ() + 0.5, 0, 0);
                        Jobs.checkOrder(fp);
                    }
                }
                if (!d.orderType.isEmpty()) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL job {} order not completed: {}", job, Jobs.step(d)); d.orderType = ""; }
                else SocialRatingMod.LOGGER.info("SR_PLAY job {} ok", job);
                Jobs.salary(fp);
            } catch (Exception e) { fail("job " + job, e); }
        }
        SocialRatingMod.LOGGER.info("SR_PLAY dialogues clicked: {}, failures: {}", clicks, failures);
    }

    private static void completeStep(ServerWorld w, FakePlayer fp, String qid) {
        QuestDef.Step s = Quests.currentStep(fp, qid);
        int before = Quests.step(fp, qid);
        if (s == null) return;
        try {
            switch (s.type) {
                case "talk" -> DialogueEngine.talk(fp, s.npc);
                case "visit" -> {
                    BlockPos t = Quests.target(s);
                    fp.refreshPositionAndAngles(t.getX() + 0.5, t.getY(), t.getZ() + 0.5, 0, 0);
                    Quests.checkPassive(fp);
                }
                case "kill", "event" -> Quests.progress(fp, s.type, s.type.equals("kill") ? s.target : s.event, s.count);
                case "boss" -> fightBoss(w, fp, s.target);
                case "item" -> {
                    Identifier id = Identifier.of(s.item);
                    Econ.give(fp, new ItemStack(Registries.ITEM.get(id), s.count));
                    Quests.checkPassive(fp);
                }
                case "money", "rating", "flag", "wear" -> Quests.checkPassive(fp);
                case "profession" -> { Jobs.setProfession(fp, "courier"); Quests.checkPassive(fp); }
                default -> SocialRatingMod.LOGGER.warn("SR_PLAY unknown step type {}", s.type);
            }
        } catch (Exception e) { fail(qid + " step " + before + " (" + s.type + ")", e); }
        if (Quests.active(fp, qid) && Quests.step(fp, qid) == before) {
            failures++;
            SocialRatingMod.LOGGER.error("SR_PLAY_FAIL {} stuck on step {} ({}: {})", qid, before, s.type, s.text);
            Quests.advance(fp, qid);
        }
    }

    private static void fightBoss(ServerWorld w, FakePlayer fp, String id) {
        Bosses.startFight(fp, id);
        net.minecraft.entity.Entity e = Bosses.active(id);
        if (e instanceof ShahedEntity m) {
            m.damage(w.getDamageSources().playerAttack(fp), 100000f);
        } else if (e instanceof BossEntity b) {
            for (String sp : b.def().specials()) {
                b.pending = Bosses.pickSpecial(b);
                Bosses.special(b, w, sp);
            }
            Bosses.onPhase(b, w, 2);
            Bosses.onPhase(b, w, 3);
            b.setShielded(false);
            DamageSource src = w.getDamageSources().playerAttack(fp);
            b.damage(src, 100000f);
            if (b.isAlive()) { failures++; SocialRatingMod.LOGGER.error("SR_PLAY_FAIL boss {} survived", id); b.discard(); }
        } else {
            failures++;
            SocialRatingMod.LOGGER.error("SR_PLAY_FAIL boss {} did not spawn", id);
        }
        Quests.progress(fp, "boss", id, 1);
    }

    private static void fail(String what, Exception e) {
        failures++;
        SocialRatingMod.LOGGER.error("SR_PLAY_FAIL {}", what, e);
    }

    @SuppressWarnings("unused")
    private static String n(String id) { return NpcDefs.name(id); }
}
