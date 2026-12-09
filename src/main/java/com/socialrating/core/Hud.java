package com.socialrating.core;

import com.socialrating.event.AirRaids;
import com.socialrating.event.CityEvents;
import com.socialrating.event.Jobs;
import com.socialrating.net.SrNet;
import com.socialrating.quest.QuestDef;
import com.socialrating.quest.Quests;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

/** Sends the HUD state (rating, money, wanted, tracked quest, NPC markers) to a player. */
public final class Hud {
    private Hud() {}

    public static void sync(ServerPlayerEntity p) {
        if (p.networkHandler == null) return;
        PlayerData d = CityState.of(p);
        NbtCompound n = new NbtCompound();
        n.putInt("rating", d.rating);
        n.putString("tier", Econ.tier(d.rating));
        n.putInt("tierColor", Econ.tierColor(d.rating));
        n.putInt("uah", d.uah);
        n.putInt("bank", d.bank);
        n.putInt("debt", d.debt);
        n.putInt("wanted", d.wanted);
        n.putString("job", Jobs.title(d.profession));
        n.putString("law", CityEvents.lawName(p.getServer()));
        n.putBoolean("alarm", AirRaids.active());
        n.putBoolean("blackout", CityEvents.blackout());

        String tracked = d.tracked;
        if (tracked.isEmpty() || !d.questStep.containsKey(tracked)) tracked = d.questStep.keySet().stream().findFirst().orElse("");
        QuestDef q = Quests.get(tracked);
        if (q != null) {
            QuestDef.Step s = Quests.currentStep(p, tracked);
            n.putString("qTitle", q.title);
            n.putBoolean("qMain", q.main);
            n.putString("qStep", s == null ? "" : s.text);
            if (s != null && s.count > 1 && (s.type.equals("kill") || s.type.equals("event")))
                n.putString("qProg", d.questCount.getOrDefault(tracked, 0) + "/" + s.count);
            BlockPos t = s == null ? null : Quests.target(s);
            if (t != null) {
                n.putInt("tx", t.getX());
                n.putInt("ty", t.getY());
                n.putInt("tz", t.getZ());
            }
        }
        // active job order
        if (!d.orderType.isEmpty()) {
            n.putString("oTitle", Jobs.title(d.orderType) + " · " + d.orderPay + " ₴");
            n.putString("oStep", Jobs.step(d));
            n.putInt("oLeft", (int) ((d.orderDeadline - p.getServerWorld().getTime()) / 20));
            BlockPos ot = Jobs.orderTarget(d);
            if (ot != null) {
                n.putInt("ox", ot.getX());
                n.putInt("oy", ot.getY());
                n.putInt("oz", ot.getZ());
            }
        }
        // markers above NPC heads: '?' = talk now, '!' = has a quest for you
        NbtList talk = new NbtList(), offer = new NbtList();
        for (String id : d.questStep.keySet()) {
            QuestDef.Step s = Quests.currentStep(p, id);
            if (s != null && s.type.equals("talk")) talk.add(NbtString.of(s.npc));
        }
        for (QuestDef qd : Quests.ALL.values()) {
            if (!qd.main && !qd.giver.isEmpty() && Quests.available(p, qd.id)) offer.add(NbtString.of(qd.giver));
        }
        n.put("talk", talk);
        n.put("offer", offer);
        SrNet.send(p, "hud", n);
    }
}
