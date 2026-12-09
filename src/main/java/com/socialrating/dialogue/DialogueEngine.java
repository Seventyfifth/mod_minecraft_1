package com.socialrating.dialogue;

import com.socialrating.SocialRatingMod;
import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Hud;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.event.AirRaids;
import com.socialrating.event.Bosses;
import com.socialrating.event.Court;
import com.socialrating.event.Jobs;
import com.socialrating.event.Metro;
import com.socialrating.event.Phone;
import com.socialrating.event.Poligon;
import com.socialrating.event.Shops;
import com.socialrating.event.Travel;
import com.socialrating.net.SrNet;
import com.socialrating.npc.NpcDefs;
import com.socialrating.quest.QuestDef;
import com.socialrating.quest.Quests;
import com.socialrating.world.Landmarks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Runs NPC conversations on the server and streams them to the client dialogue screen. */
public final class DialogueEngine {
    private DialogueEngine() {}

    public static final Map<String, Dialogue> DIALOGUES = new HashMap<>();

    private record Session(String npc, String node, List<Dialogue.Choice> shown) {}

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    public static void init() {
        SrNet.on("dialogue_choice", (p, n) -> choose(p, n.getInt("i")));
        SrNet.on("dialogue_close", (p, n) -> SESSIONS.remove(p.getUuid()));
    }

    // ------------------------------------------------------------------ opening

    /** Player right-clicked an NPC. Picks the right node: quest talk step → quest offer → entries → hub. */
    public static void talk(ServerPlayerEntity p, String npc) {
        Dialogue d = DIALOGUES.get(npc);
        PlayerData pd = CityState.of(p);

        // 1) quest steps that require talking to this NPC
        for (String qid : Quests.activeIds(p)) {
            QuestDef.Step s = Quests.currentStep(p, qid);
            if (s == null || !s.type.equals("talk") || !s.npc.equals(npc)) continue;
            int stepIdx = Quests.step(p, qid);
            String nodeId = "q:" + qid + ":" + stepIdx;
            advanceTalk(p, qid, stepIdx);
            if (d != null && d.nodes.containsKey(nodeId)) show(p, npc, d, nodeId);
            else simple(p, npc, s.text.isEmpty() ? "..." : s.text);
            return;
        }
        if (d == null) {
            simple(p, npc, NpcDefs.idleLine(npc, p.getRandom()));
            return;
        }
        // 2) quests this NPC can offer
        for (QuestDef q : Quests.ALL.values()) {
            if (!q.giver.equals(npc) || q.main) continue;
            if (Quests.available(p, q.id) && d.nodes.containsKey("offer:" + q.id)) {
                show(p, npc, d, "offer:" + q.id);
                return;
            }
        }
        // 3) scripted entries
        for (Dialogue.Entry e : d.entries) {
            if (Conditions.all(p, e.conditions()) && d.nodes.containsKey(e.node())) {
                show(p, npc, d, e.node());
                return;
            }
        }
        // 4) hub
        show(p, npc, d, d.nodes.containsKey(d.hub) ? d.hub : d.nodes.keySet().iterator().next());
    }

    /** Complete a talk step for the player and for co-op partners standing next to them. */
    private static void advanceTalk(ServerPlayerEntity p, String qid, int stepIdx) {
        for (ServerPlayerEntity o : p.getServerWorld().getPlayers()) {
            if (o == p) continue;
            if (o.squaredDistanceTo(p) < 16 * 16 && Quests.step(o, qid) == stepIdx) Quests.advance(o, qid);
        }
        Quests.advance(p, qid);
    }

    private static void simple(ServerPlayerEntity p, String npc, String text) {
        Dialogue tmp = new Dialogue();
        Dialogue.Node n = new Dialogue.Node();
        n.texts.add(text);
        tmp.nodes.put("x", n);
        show(p, npc, tmp, "x");
    }

    private static void show(ServerPlayerEntity p, String npc, Dialogue d, String nodeId) {
        Dialogue.Node node = d.nodes.get(nodeId);
        if (node == null) {
            close(p);
            return;
        }
        for (String a : node.actions) Actions.run(p, npc, a);
        if (!p.isAlive() || p.isRemoved()) return;
        List<Dialogue.Choice> shown = new ArrayList<>();
        for (Dialogue.Choice c : node.choices) if (Conditions.all(p, c.conditions)) shown.add(c);
        if (shown.isEmpty()) {
            Dialogue.Choice bye = new Dialogue.Choice();
            bye.text = "[Далі]";
            shown.add(bye);
        }
        SESSIONS.put(p.getUuid(), new Session(npc, nodeId, shown));
        String text = node.texts.isEmpty() ? "..." : node.texts.get(p.getRandom().nextInt(node.texts.size()));
        NbtCompound n = new NbtCompound();
        n.putString("npc", npc);
        n.putString("name", node.speaker.isEmpty() ? NpcDefs.name(npc) : node.speaker);
        n.putString("role", NpcDefs.role(npc));
        n.putString("skin", NpcDefs.skin(npc));
        n.putBoolean("slim", NpcDefs.slim(npc));
        n.putString("text", fill(p, text));
        NbtList cl = new NbtList();
        for (Dialogue.Choice c : shown) cl.add(NbtString.of(fill(p, c.text)));
        n.put("choices", cl);
        SrNet.send(p, "dialogue", n);
    }

    private static String fill(ServerPlayerEntity p, String t) {
        PlayerData d = CityState.of(p);
        return t.replace("{name}", p.getName().getString())
                .replace("{money}", String.valueOf(d.uah))
                .replace("{rating}", String.valueOf(d.rating))
                .replace("{tier}", Econ.tier(d.rating));
    }

    public static void close(ServerPlayerEntity p) {
        SESSIONS.remove(p.getUuid());
        SrNet.send(p, "dialogue_close", new NbtCompound());
    }

    // ------------------------------------------------------------------ choosing

    /** Test hook used by the CI playthrough. */
    public static int testChoices(ServerPlayerEntity p) {
        Session s = SESSIONS.get(p.getUuid());
        return s == null ? 0 : s.shown.size();
    }

    public static void testChoose(ServerPlayerEntity p, int i) { choose(p, i); }

    private static void choose(ServerPlayerEntity p, int index) {
        Session s = SESSIONS.get(p.getUuid());
        if (s == null || index < 0 || index >= s.shown.size()) {
            close(p);
            return;
        }
        Dialogue.Choice c = s.shown.get(index);
        Dialogue d = DIALOGUES.get(s.npc);
        // validate costs first (pay / take) so nothing half-happens
        for (String a : c.actions) {
            if (!Actions.affordable(p, a)) {
                if (!c.elseNode.isEmpty() && d != null && d.nodes.containsKey(c.elseNode)) show(p, s.npc, d, c.elseNode);
                else {
                    Ui.toast(p, "Не вистачає", Actions.costText(a), 0xFF5555);
                    close(p);
                }
                return;
            }
        }
        boolean keepOpen = !c.gotoNode.isEmpty();
        boolean uiOpened = false;
        for (String a : c.actions) uiOpened |= Actions.run(p, s.npc, a);
        if (keepOpen && d != null && d.nodes.containsKey(c.gotoNode)) show(p, s.npc, d, c.gotoNode);
        else if (!uiOpened) close(p);
        else SESSIONS.remove(p.getUuid());
        Hud.sync(p);
    }

    // ================================================================== conditions

    public static final class Conditions {
        public static boolean all(ServerPlayerEntity p, List<String> conds) {
            for (String c : conds) if (!test(p, c)) return false;
            return true;
        }

        public static boolean test(ServerPlayerEntity p, String raw) {
            boolean neg = raw.startsWith("!");
            String c = neg ? raw.substring(1) : raw;
            boolean r = eval(p, c);
            return neg != r;
        }

        private static boolean eval(ServerPlayerEntity p, String c) {
            String[] a = c.split(":");
            PlayerData d = CityState.of(p);
            try {
                return switch (a[0]) {
                    case "active" -> Quests.active(p, a[1]);
                    case "done" -> Quests.done(p, a[1]);
                    case "available" -> Quests.available(p, a[1]);
                    case "step" -> Quests.step(p, a[1]) == Integer.parseInt(a[2]);
                    case "flag" -> d.flags.contains(a[1]);
                    case "money" -> d.uah >= Integer.parseInt(a[1]);
                    case "rating" -> d.rating >= Integer.parseInt(a[1]);
                    case "item" -> {
                        ItemStack st = Quests.parseStack(c.substring(5));
                        yield !st.isEmpty() && Econ.count(p, st.getItem()) >= st.getCount();
                    }
                    case "prof" -> d.profession.equals(a[1]);
                    case "wanted" -> d.wanted >= Integer.parseInt(a[1]);
                    case "night" -> { long t = p.getServerWorld().getTimeOfDay() % 24000; yield t > 13000 && t < 23000; }
                    case "alarm" -> AirRaids.active();
                    case "debt" -> d.debt > 0;
                    case "counter" -> d.counter(a[1]) >= Integer.parseInt(a[2]);
                    default -> {
                        SocialRatingMod.LOGGER.warn("Unknown dialogue condition {}", c);
                        yield false;
                    }
                };
            } catch (Exception e) {
                SocialRatingMod.LOGGER.warn("Bad dialogue condition {}", c);
                return false;
            }
        }
    }

    // ================================================================== actions

    public static final class Actions {
        /** Returns false if the action is a cost the player cannot pay. */
        static boolean affordable(ServerPlayerEntity p, String a) {
            if (a.startsWith("pay:")) return CityState.of(p).uah >= Integer.parseInt(a.substring(4));
            if (a.startsWith("take:")) {
                ItemStack st = Quests.parseStack(a.substring(5));
                return !st.isEmpty() && Econ.count(p, st.getItem()) >= st.getCount();
            }
            return true;
        }

        static String costText(String a) {
            if (a.startsWith("pay:")) return "Потрібно " + a.substring(4) + " ₴";
            if (a.startsWith("take:")) {
                ItemStack st = Quests.parseStack(a.substring(5));
                return "Потрібно: " + st.getName().getString() + " ×" + st.getCount();
            }
            return "";
        }

        /** Runs one action. Returns true if it opened another screen (so the dialogue should not send a close). */
        public static boolean run(ServerPlayerEntity p, String npc, String raw) {
            int i = raw.indexOf(':');
            String op = i < 0 ? raw : raw.substring(0, i);
            String arg = i < 0 ? "" : raw.substring(i + 1);
            PlayerData d = CityState.of(p);
            try {
                switch (op) {
                    case "start" -> Quests.start(p, arg);
                    case "advance" -> Quests.advance(p, arg);
                    case "pay" -> Econ.spend(p, Integer.parseInt(arg));
                    case "money" -> Econ.addMoney(p, Integer.parseInt(arg), NpcDefs.name(npc));
                    case "rating" -> Econ.addRating(p, Integer.parseInt(arg), NpcDefs.name(npc));
                    case "give" -> {
                        ItemStack st = Quests.parseStack(arg);
                        if (!st.isEmpty()) {
                            Econ.give(p, st);
                            Econ.actionBar(p, "§a+ " + st.getName().getString() + (st.getCount() > 1 ? " ×" + st.getCount() : ""));
                        }
                    }
                    case "take" -> {
                        ItemStack st = Quests.parseStack(arg);
                        if (!st.isEmpty()) Econ.take(p, st.getItem(), st.getCount());
                    }
                    case "flag" -> d.flags.add(arg);
                    case "unflag" -> d.flags.remove(arg);
                    case "counter" -> {
                        String[] a = arg.split(":");
                        d.addCounter(a[0], a.length > 1 ? Integer.parseInt(a[1]) : 1);
                    }
                    case "event" -> Quests.progressNearby(p, "event", arg, 1);
                    case "shop" -> { Shops.open(p, arg); return true; }
                    case "phone" -> { Phone.open(p, arg.isEmpty() ? "profile" : arg); return true; }
                    case "metro" -> { Metro.openMap(p, npc); return true; }
                    case "taxi" -> { Travel.openTaxi(p); return true; }
                    case "heal" -> {
                        p.setHealth(p.getMaxHealth());
                        p.getHungerManager().setFoodLevel(20);
                    }
                    case "effect" -> {
                        String[] a = arg.split(":");
                        Identifier id = Identifier.tryParse(a[0].contains(".") || a[0].contains("/") ? a[0] : "minecraft:" + a[0]);
                        var eff = Registries.STATUS_EFFECT.getEntry(id);
                        eff.ifPresent(e -> p.addStatusEffect(new StatusEffectInstance(e, 20 * Integer.parseInt(a[1]), a.length > 2 ? Integer.parseInt(a[2]) : 0)));
                    }
                    case "wanted" -> {
                        if (arg.equals("clear")) Econ.clearWanted(p, NpcDefs.name(npc));
                        else Econ.addWanted(p, Integer.parseInt(arg), NpcDefs.name(npc));
                    }
                    case "profession" -> Jobs.setProfession(p, arg);
                    case "job" -> Jobs.takeOrder(p, arg);
                    case "salary" -> Jobs.salary(p);
                    case "teleport" -> {
                        BlockPos t = Landmarks.anchor(arg);
                        if (t != null) Travel.teleport(p, t, Landmarks.anchorYaw(arg));
                    }
                    case "boss" -> Bosses.startFight(p, arg);
                    case "court" -> Court.choice(p, arg);
                    case "poligon" -> Poligon.handle(p, arg);
                    case "loan" -> Jobs.takeLoan(p, Integer.parseInt(arg));
                    case "repay" -> Jobs.repayLoan(p);
                    case "sound" -> {
                        Identifier id = Identifier.tryParse(arg.contains(":") ? arg : SocialRatingMod.MOD_ID + ":" + arg);
                        SoundEvent se = id == null ? null : Registries.SOUND_EVENT.get(id);
                        if (se != null) p.getServerWorld().playSound(null, p.getBlockPos(), se, SoundCategory.NEUTRAL, 1f, 1f);
                    }
                    case "banner" -> {
                        String[] a = arg.split("\\|", 2);
                        Ui.banner(p, a[0], a.length > 1 ? a[1] : "");
                    }
                    case "toast" -> {
                        String[] a = arg.split("\\|", 2);
                        Ui.toast(p, a[0], a.length > 1 ? a[1] : "", 0xFFD34E);
                    }
                    case "spawnpoint" -> {
                        BlockPos t = Landmarks.anchor(arg);
                        if (t != null) p.setSpawnPoint(p.getServerWorld().getRegistryKey(), t, 0f, true, false);
                    }
                    case "raid" -> AirRaids.start(p.getServer(), false);
                    case "blackout" -> com.socialrating.event.CityEvents.startBlackout(p.getServer(), 600);
                    case "close" -> {}
                    default -> SocialRatingMod.LOGGER.warn("Unknown dialogue action {}", raw);
                }
            } catch (Exception e) {
                SocialRatingMod.LOGGER.warn("Dialogue action failed: {}", raw, e);
            }
            return false;
        }
    }

}
