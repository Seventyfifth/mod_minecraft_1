package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Hud;
import com.socialrating.core.PlayerData;
import com.socialrating.net.SrNet;
import com.socialrating.quest.QuestDef;
import com.socialrating.quest.Quests;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;

/** The "Дія" smartphone: profile, quest journal, job, bank, taxi. */
public final class Phone {
    private Phone() {}

    public static void init() {
        SrNet.on("phone", (p, n) -> action(p, n.getString("a"), n.getString("v")));
        SrNet.on("open_phone", (p, n) -> open(p, n.getString("tab")));
    }

    public static void open(ServerPlayerEntity p, String tab) {
        PlayerData d = CityState.of(p);
        NbtCompound n = new NbtCompound();
        n.putString("tab", tab);
        n.putInt("rating", d.rating);
        n.putString("tier", Econ.tier(d.rating));
        n.putInt("tierColor", Econ.tierColor(d.rating));
        n.putInt("uah", d.uah);
        n.putInt("bank", d.bank);
        n.putInt("debt", d.debt);
        n.putInt("wanted", d.wanted);
        n.putString("job", d.profession);
        n.putString("jobTitle", Jobs.title(d.profession));
        n.putInt("jobLevel", Jobs.level(d));
        n.putString("order", Jobs.describe(d));
        n.putBoolean("hasOrder", !d.orderType.isEmpty());
        long wait = 20L * 60 * 10 - (p.getServerWorld().getTime() - d.lastSalary);
        n.putInt("salaryIn", (int) Math.max(0, wait / 20));
        n.putBoolean("registered", d.has("diia_registered"));
        n.putString("tracked", d.tracked);
        n.putString("law", CityEvents.lawName(p.getServer()));
        n.putInt("doneCount", d.questsDone.size());
        n.putInt("bosses", (int) d.flags.stream().filter(f -> f.startsWith("boss:")).count());
        n.putInt("places", (int) d.flags.stream().filter(f -> f.startsWith("visit:")).count());
        NbtList quests = new NbtList();
        for (String id : d.questStep.keySet()) {
            QuestDef q = Quests.get(id);
            if (q == null) continue;
            QuestDef.Step s = Quests.currentStep(p, id);
            NbtCompound e = new NbtCompound();
            e.putString("id", id);
            e.putString("title", q.title);
            e.putString("desc", q.description);
            e.putString("step", s == null ? "" : s.text);
            e.putBoolean("main", q.main);
            e.putInt("act", q.act);
            e.putInt("stepN", d.questStep.get(id) + 1);
            e.putInt("steps", q.steps.size());
            quests.add(e);
        }
        n.put("quests", quests);
        NbtList done = new NbtList();
        for (QuestDef q : Quests.ALL.values()) {
            if (!d.questsDone.contains(q.id)) continue;
            NbtCompound e = new NbtCompound();
            e.putString("title", q.title);
            e.putBoolean("main", q.main);
            done.add(e);
        }
        n.put("done", done);
        NbtList jobs = new NbtList();
        for (var e : Jobs.TITLES.entrySet()) {
            if (e.getKey().equals("none")) continue;
            NbtCompound j = new NbtCompound();
            j.putString("id", e.getKey());
            j.putString("title", e.getValue());
            jobs.add(j);
        }
        n.put("jobs", jobs);
        SrNet.send(p, "phone", n);
    }

    private static void action(ServerPlayerEntity p, String a, String v) {
        PlayerData d = CityState.of(p);
        switch (a) {
            case "track" -> { if (d.questStep.containsKey(v)) d.tracked = v; }
            case "job" -> {
                if (!d.has("diia_registered")) return;
                Jobs.setProfession(p, v);
            }
            case "order" -> Jobs.takeOrder(p, "");
            case "cancel" -> Jobs.cancelOrder(p);
            case "salary" -> Jobs.salary(p);
            case "deposit" -> Jobs.deposit(p, parse(v, d.uah));
            case "withdraw" -> Jobs.withdraw(p, parse(v, d.bank));
            case "repay" -> Jobs.repayLoan(p);
            case "taxi" -> { Travel.openTaxi(p); return; }
            default -> {}
        }
        Hud.sync(p);
        open(p, a.equals("track") ? "quests" : (a.equals("deposit") || a.equals("withdraw") || a.equals("repay")) ? "bank" : "job");
    }

    private static int parse(String v, int all) {
        if (v.equals("all")) return all;
        try { return Integer.parseInt(v); } catch (Exception e) { return 0; }
    }
}
