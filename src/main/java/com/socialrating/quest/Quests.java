package com.socialrating.quest;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Hud;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.npc.NpcDefs;
import com.socialrating.world.CityLayout;
import com.socialrating.world.Landmarks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Quest engine. Quests are linear lists of steps; the current step is either completed by gameplay
 * events ({@link #progress}), by periodic checks ({@link #checkPassive}) or explicitly from dialogue
 * ({@link #advance}).
 */
public final class Quests {
    private Quests() {}

    public static final Map<String, QuestDef> ALL = new LinkedHashMap<>();
    public static final String FIRST = "main_01";

    public static QuestDef get(String id) { return ALL.get(id); }

    // ------------------------------------------------------------------ state queries

    public static boolean active(ServerPlayerEntity p, String id) { return CityState.of(p).questStep.containsKey(id); }

    public static boolean done(ServerPlayerEntity p, String id) { return CityState.of(p).questsDone.contains(id); }

    public static int step(ServerPlayerEntity p, String id) {
        Integer s = CityState.of(p).questStep.get(id);
        return s == null ? -1 : s;
    }

    public static boolean available(ServerPlayerEntity p, String id) {
        QuestDef q = ALL.get(id);
        if (q == null) return false;
        PlayerData d = CityState.of(p);
        if (d.questStep.containsKey(id)) return false;
        if (d.questsDone.contains(id) && !q.repeatable) return false;
        for (String r : q.requires) if (!d.questsDone.contains(r)) return false;
        return d.rating >= q.minRating;
    }

    public static QuestDef.Step currentStep(ServerPlayerEntity p, String id) {
        QuestDef q = ALL.get(id);
        int s = step(p, id);
        if (q == null || s < 0 || s >= q.steps.size()) return null;
        return q.steps.get(s);
    }

    // ------------------------------------------------------------------ transitions

    public static boolean start(ServerPlayerEntity p, String id) {
        QuestDef q = ALL.get(id);
        if (q == null || !available(p, id)) return false;
        PlayerData d = CityState.of(p);
        d.questStep.put(id, 0);
        d.questCount.put(id, 0);
        if (q.main || d.tracked.isEmpty() || !d.questStep.containsKey(d.tracked)) d.tracked = id;
        Ui.toast(p, q.main ? "Сюжет: " + q.title : "Новий квест: " + q.title, q.steps.isEmpty() ? "" : q.steps.get(0).text, q.main ? 0xFFD34E : 0x55D6FF);
        p.playSoundToPlayer(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.PLAYERS, 0.8f, 1.2f);
        checkPassive(p);
        Hud.sync(p);
        return true;
    }

    /** Complete the current step of a quest (used by dialogue and events). */
    public static void advance(ServerPlayerEntity p, String id) {
        QuestDef q = ALL.get(id);
        PlayerData d = CityState.of(p);
        if (q == null || !d.questStep.containsKey(id)) return;
        int s = d.questStep.get(id) + 1;
        if (s >= q.steps.size()) {
            complete(p, q);
            return;
        }
        d.questStep.put(id, s);
        d.questCount.put(id, 0);
        p.playSoundToPlayer(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.7f, 1.0f);
        Ui.toast(p, q.title, "✔ Далі: " + q.steps.get(s).text, 0x7CFC7C);
        checkPassive(p);
        Hud.sync(p);
    }

    /** Advance only if the quest is currently on the given step. */
    public static void advanceIf(ServerPlayerEntity p, String id, int stepIndex) {
        if (step(p, id) == stepIndex) advance(p, id);
    }

    private static void complete(ServerPlayerEntity p, QuestDef q) {
        PlayerData d = CityState.of(p);
        d.questStep.remove(q.id);
        d.questCount.remove(q.id);
        d.questsDone.add(q.id);
        if (q.rewardMoney != 0) Econ.addMoney(p, q.rewardMoney, q.title);
        if (q.rewardRating != 0) Econ.addRating(p, q.rewardRating, q.title);
        for (String it : q.rewardItems) {
            ItemStack st = parseStack(it);
            if (!st.isEmpty()) Econ.give(p, st);
        }
        d.flags.addAll(q.rewardFlags);
        Ui.banner(p, q.main ? "§6§l✔ " + q.title : "§a✔ " + q.title, q.completeText.isEmpty() ? "§7Квест виконано" : "§f" + q.completeText);
        p.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.9f, 1.1f);
        p.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 25, 0.6, 0.8, 0.6, 0.1);
        if (d.tracked.equals(q.id)) d.tracked = "";
        for (String s : q.rewardStart) start(p, s);
        if (!q.next.isEmpty()) start(p, q.next);
        if (d.tracked.isEmpty()) d.tracked = d.questStep.keySet().stream().findFirst().orElse("");
        Hud.sync(p);
    }

    public static ItemStack parseStack(String spec) {
        String[] parts = spec.split("\\*");
        Identifier id = Identifier.tryParse(parts[0]);
        if (id == null || !Registries.ITEM.containsId(id)) return ItemStack.EMPTY;
        int n = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
        return new ItemStack(Registries.ITEM.get(id), n);
    }

    // ------------------------------------------------------------------ progress from gameplay

    /**
     * Report a gameplay event. {@code type} is the step type (kill / boss / event / talk), {@code key}
     * the target id. Every active quest whose current step matches gets +amount.
     */
    public static void progress(ServerPlayerEntity p, String type, String key, int amount) {
        PlayerData d = CityState.of(p);
        for (String id : new ArrayList<>(d.questStep.keySet())) {
            QuestDef.Step s = currentStep(p, id);
            if (s == null || !s.type.equals(type)) continue;
            if (!matches(s, type, key)) continue;
            int c = d.questCount.getOrDefault(id, 0) + amount;
            d.questCount.put(id, c);
            if (c >= Math.max(1, s.count)) advance(p, id);
            else {
                Econ.actionBar(p, "§e" + ALL.get(id).title + ": §f" + s.text + " §7(" + c + "/" + s.count + ")");
                Hud.sync(p);
            }
        }
    }

    /** Same as {@link #progress} but also credits co-op partners within 48 blocks. */
    public static void progressNearby(ServerPlayerEntity p, String type, String key, int amount) {
        for (ServerPlayerEntity o : p.getServerWorld().getPlayers()) {
            if (o == p || o.squaredDistanceTo(p) < 48 * 48) progress(o, type, key, amount);
        }
    }

    private static boolean matches(QuestDef.Step s, String type, String key) {
        return switch (type) {
            case "talk" -> s.npc.equals(key);
            case "event" -> s.event.equals(key);
            case "boss" -> s.target.equals(key);
            case "kill" -> s.target.isEmpty() || s.target.equals(key) || (s.target.endsWith(":*") && key.startsWith(s.target.substring(0, s.target.length() - 1)));
            default -> false;
        };
    }

    /** Periodic checks for visit / item / money / rating / wear / flag steps. */
    public static void checkPassive(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        for (String id : new ArrayList<>(d.questStep.keySet())) {
            QuestDef.Step s = currentStep(p, id);
            if (s == null) continue;
            boolean ok = switch (s.type) {
                case "visit" -> {
                    BlockPos t = target(s);
                    yield t != null && p.getBlockPos().isWithinDistance(t, s.radius);
                }
                case "item" -> {
                    Identifier iid = Identifier.tryParse(s.item);
                    yield iid != null && Registries.ITEM.containsId(iid) && Econ.count(p, Registries.ITEM.get(iid)) >= Math.max(1, s.count);
                }
                case "money" -> d.uah + d.bank >= s.amount;
                case "rating" -> d.rating >= s.amount;
                case "flag" -> d.flags.contains(s.event);
                case "wear" -> wearing(p, s.target) >= Math.max(1, s.count);
                case "profession" -> s.target.isEmpty() ? !d.profession.equals("none") : d.profession.equals(s.target);
                default -> false;
            };
            if (ok) advance(p, id);
        }
    }

    /** How many armour pieces of a set (item id prefix, e.g. "socialrating:atb_") the player wears. */
    public static int wearing(ServerPlayerEntity p, String prefix) {
        int n = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack st = p.getEquippedStack(slot);
            if (!st.isEmpty() && Registries.ITEM.getId(st.getItem()).toString().startsWith(prefix)) n++;
        }
        return n;
    }

    // ------------------------------------------------------------------ targets for the HUD

    /** World position the current step points at, or null. */
    public static BlockPos target(QuestDef.Step s) {
        if (!s.anchor.isEmpty()) {
            if (Landmarks.hasAnchor(s.anchor)) return Landmarks.anchor(s.anchor);
            CityLayout.Landmark lm = CityLayout.landmark(s.anchor);
            if (lm != null) return lm.toWorld(lm.sizeX() / 2, 1, lm.sizeZ() / 2);
        }
        if (!s.npc.isEmpty()) return NpcDefs.home(s.npc);
        return null;
    }

    public static List<String> activeIds(ServerPlayerEntity p) {
        return new ArrayList<>(CityState.of(p).questStep.keySet());
    }
}
