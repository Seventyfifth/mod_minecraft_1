package com.socialrating.event;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Ui;
import com.socialrating.net.SrNet;
import com.socialrating.quest.Quests;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Shops from data/socialrating/shops/*.json: what they sell and what they buy (lombard). */
public final class Shops {
    private Shops() {}

    public record Entry(String item, int count, int price) {}

    public record Shop(String title, List<Entry> buy, List<Entry> sell) {}

    public static final Map<String, Shop> ALL = new HashMap<>();

    public static void init() {
        SrNet.on("shop_buy", (p, n) -> buy(p, n.getString("shop"), n.getInt("i")));
        SrNet.on("shop_sell", (p, n) -> sell(p, n.getString("shop"), n.getInt("i")));
    }

    public static Shop parse(JsonObject o) {
        List<Entry> buy = new ArrayList<>(), sell = new ArrayList<>();
        if (o.has("buy")) for (JsonElement e : o.getAsJsonArray("buy")) buy.add(entry(e.getAsJsonObject()));
        if (o.has("sell")) for (JsonElement e : o.getAsJsonArray("sell")) sell.add(entry(e.getAsJsonObject()));
        return new Shop(o.has("title") ? o.get("title").getAsString() : "Магазин", buy, sell);
    }

    private static Entry entry(JsonObject o) {
        return new Entry(o.get("item").getAsString(), o.has("count") ? o.get("count").getAsInt() : 1, o.get("price").getAsInt());
    }

    private static int price(ServerPlayerEntity p, Entry e) {
        float f = Econ.priceFactor(p);
        if (CityEvents.law(p.getServer()) == 1) f *= 0.9f;
        return Math.max(1, Math.round(e.price() * f));
    }

    public static void open(ServerPlayerEntity p, String id) {
        Shop s = ALL.get(id);
        if (s == null) {
            Ui.toast(p, "Зачинено", "Магазин «" + id + "» не знайдено", 0xFF5555);
            return;
        }
        NbtCompound n = new NbtCompound();
        n.putString("id", id);
        n.putString("title", s.title());
        n.putInt("money", CityState.of(p).uah);
        NbtList buy = new NbtList();
        for (Entry e : s.buy()) {
            NbtCompound c = new NbtCompound();
            c.putString("item", e.item());
            c.putInt("count", e.count());
            c.putInt("price", price(p, e));
            buy.add(c);
        }
        NbtList sell = new NbtList();
        for (Entry e : s.sell()) {
            NbtCompound c = new NbtCompound();
            c.putString("item", e.item());
            c.putInt("count", 1);
            c.putInt("price", e.price());
            ItemStack st = Quests.parseStack(e.item());
            c.putInt("have", st.isEmpty() ? 0 : Econ.count(p, st.getItem()));
            sell.add(c);
        }
        n.put("buy", buy);
        n.put("sell", sell);
        SrNet.send(p, "shop", n);
    }

    private static void buy(ServerPlayerEntity p, String id, int i) {
        Shop s = ALL.get(id);
        if (s == null || i < 0 || i >= s.buy().size()) return;
        Entry e = s.buy().get(i);
        int cost = price(p, e);
        ItemStack st = Quests.parseStack(e.item() + "*" + e.count());
        if (st.isEmpty()) return;
        if (!Econ.spend(p, cost)) {
            Ui.toast(p, s.title(), "Не вистачає " + cost + " ₴", 0xFF5555);
            return;
        }
        Econ.give(p, st);
        p.playSoundToPlayer(SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.PLAYERS, 0.7f, 1.2f);
        Quests.progress(p, "event", "buy:" + Registries.ITEM.getId(st.getItem()).getPath(), 1);
        Quests.progress(p, "event", "shop:" + id, 1);
        open(p, id);
    }

    private static void sell(ServerPlayerEntity p, String id, int i) {
        Shop s = ALL.get(id);
        if (s == null || i < 0 || i >= s.sell().size()) return;
        Entry e = s.sell().get(i);
        ItemStack st = Quests.parseStack(e.item());
        if (st.isEmpty() || !Econ.take(p, st.getItem(), 1)) return;
        Econ.addMoney(p, e.price(), s.title());
        open(p, id);
    }
}
