package com.socialrating.core;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Everything the mod remembers about one player. Saved inside the world via {@link CityState}. */
public final class PlayerData {
    public int rating = 1000;
    public int uah = 300;
    public int bank = 0;
    public int debt = 0;
    public int wanted = 0;
    public String profession = "none";
    public int jobXp = 0;

    /** Active quests: id → current step index. */
    public final Map<String, Integer> questStep = new LinkedHashMap<>();
    /** Progress counter for the current step of each active quest. */
    public final Map<String, Integer> questCount = new HashMap<>();
    public final Set<String> questsDone = new HashSet<>();
    public String tracked = "";

    public final Set<String> flags = new HashSet<>();
    public final Map<String, Integer> counters = new HashMap<>();

    public long lastSalary = 0;
    public long lastInterest = 0;
    public long immunityUntil = 0;
    public long collectorsAt = 0;
    public long wantedDecayAt = 0;
    public long lastTck = 0;

    // current job order
    public String orderType = "";
    public String orderTarget = "";
    public long orderDeadline = 0;
    public int orderPay = 0;
    public int orderStage = 0;
    public String orderDest = "";

    public boolean has(String flag) { return flags.contains(flag); }

    public int counter(String k) { return counters.getOrDefault(k, 0); }

    public int addCounter(String k, int d) {
        int v = counter(k) + d;
        counters.put(k, v);
        return v;
    }

    public NbtCompound write() {
        NbtCompound n = new NbtCompound();
        n.putInt("rating", rating);
        n.putInt("uah", uah);
        n.putInt("bank", bank);
        n.putInt("debt", debt);
        n.putInt("wanted", wanted);
        n.putString("profession", profession);
        n.putInt("jobXp", jobXp);
        NbtCompound qs = new NbtCompound();
        questStep.forEach(qs::putInt);
        n.put("questStep", qs);
        NbtCompound qc = new NbtCompound();
        questCount.forEach(qc::putInt);
        n.put("questCount", qc);
        n.put("questsDone", strings(questsDone));
        n.putString("tracked", tracked);
        n.put("flags", strings(flags));
        NbtCompound cs = new NbtCompound();
        counters.forEach(cs::putInt);
        n.put("counters", cs);
        n.putLong("lastSalary", lastSalary);
        n.putLong("lastInterest", lastInterest);
        n.putLong("immunityUntil", immunityUntil);
        n.putLong("collectorsAt", collectorsAt);
        n.putLong("lastTck", lastTck);
        n.putString("orderType", orderType);
        n.putString("orderTarget", orderTarget);
        n.putLong("orderDeadline", orderDeadline);
        n.putInt("orderPay", orderPay);
        n.putInt("orderStage", orderStage);
        n.putString("orderDest", orderDest);
        return n;
    }

    public static PlayerData read(NbtCompound n) {
        PlayerData d = new PlayerData();
        d.rating = n.getInt("rating");
        d.uah = n.getInt("uah");
        d.bank = n.getInt("bank");
        d.debt = n.getInt("debt");
        d.wanted = n.getInt("wanted");
        d.profession = n.contains("profession") ? n.getString("profession") : "none";
        d.jobXp = n.getInt("jobXp");
        NbtCompound qs = n.getCompound("questStep");
        for (String k : qs.getKeys()) d.questStep.put(k, qs.getInt(k));
        NbtCompound qc = n.getCompound("questCount");
        for (String k : qc.getKeys()) d.questCount.put(k, qc.getInt(k));
        readStrings(n.getList("questsDone", NbtElement.STRING_TYPE), d.questsDone);
        d.tracked = n.getString("tracked");
        readStrings(n.getList("flags", NbtElement.STRING_TYPE), d.flags);
        NbtCompound cs = n.getCompound("counters");
        for (String k : cs.getKeys()) d.counters.put(k, cs.getInt(k));
        d.lastSalary = n.getLong("lastSalary");
        d.lastInterest = n.getLong("lastInterest");
        d.immunityUntil = n.getLong("immunityUntil");
        d.collectorsAt = n.getLong("collectorsAt");
        d.lastTck = n.getLong("lastTck");
        d.orderType = n.getString("orderType");
        d.orderTarget = n.getString("orderTarget");
        d.orderDeadline = n.getLong("orderDeadline");
        d.orderPay = n.getInt("orderPay");
        d.orderStage = n.getInt("orderStage");
        d.orderDest = n.getString("orderDest");
        return d;
    }

    private static NbtList strings(Set<String> s) {
        NbtList l = new NbtList();
        for (String v : s) l.add(NbtString.of(v));
        return l;
    }

    private static void readStrings(NbtList l, Set<String> into) {
        for (int i = 0; i < l.size(); i++) into.add(l.getString(i));
    }
}
