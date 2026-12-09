package com.socialrating.core;

import com.socialrating.quest.Quests;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Money (₴), social rating and wanted level, with player feedback. */
public final class Econ {
    private Econ() {}

    public static final int RATING_MAX = 3000;

    // ------------------------------------------------------------------ money

    public static int money(ServerPlayerEntity p) { return CityState.of(p).uah; }

    public static void addMoney(ServerPlayerEntity p, int amount, String reason) {
        if (amount == 0) return;
        PlayerData d = CityState.of(p);
        d.uah = Math.max(0, d.uah + amount);
        actionBar(p, (amount > 0 ? "§a+" : "§c") + amount + " ₴" + (reason == null || reason.isEmpty() ? "" : " §7(" + reason + ")"));
        if (amount > 0) p.playSoundToPlayer(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.6f, 1.6f);
        Hud.sync(p);
    }

    /** Takes money from the wallet; returns false (and takes nothing) if there is not enough. */
    public static boolean spend(ServerPlayerEntity p, int amount) {
        PlayerData d = CityState.of(p);
        if (d.uah < amount) return false;
        d.uah -= amount;
        Hud.sync(p);
        return true;
    }

    public static int netWorth(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        return d.uah + d.bank - d.debt;
    }

    // ------------------------------------------------------------------ rating

    public static int rating(ServerPlayerEntity p) { return CityState.of(p).rating; }

    public static void addRating(ServerPlayerEntity p, int delta, String reason) {
        if (delta == 0) return;
        PlayerData d = CityState.of(p);
        String before = tier(d.rating);
        d.rating = Math.max(0, Math.min(RATING_MAX, d.rating + delta));
        actionBar(p, (delta > 0 ? "§b+" : "§c") + delta + " рейтингу" + (reason == null || reason.isEmpty() ? "" : " §7(" + reason + ")"));
        String after = tier(d.rating);
        if (!before.equals(after)) {
            boolean up = delta > 0;
            Ui.banner(p, (up ? "§a▲ " : "§c▼ ") + after, up ? "§fНовий статус у місті" : "§7Статус знижено");
            p.playSoundToPlayer(up ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.PLAYERS, 0.8f, 1f);
            if (d.rating < 300) p.addStatusEffect(new StatusEffectInstance(StatusEffects.UNLUCK, 20 * 120, 0));
        }
        Quests.checkPassive(p);
        Hud.sync(p);
    }

    public static String tier(int r) {
        if (r < 300) return "Ворог народу";
        if (r < 700) return "Підозрілий тип";
        if (r < 1200) return "Громадянин";
        if (r < 1700) return "Шанований киянин";
        if (r < 2300) return "Еліта міста";
        if (r < 2800) return "Легенда Києва";
        return "Сігма-олігарх";
    }

    public static int tierColor(int r) {
        if (r < 300) return 0xFF4040;
        if (r < 700) return 0xFF9A3C;
        if (r < 1200) return 0xFFFFFF;
        if (r < 1700) return 0x7CFC7C;
        if (r < 2300) return 0x55D6FF;
        if (r < 2800) return 0xC77DFF;
        return 0xFFD34E;
    }

    /** Shop price modifier from rating: elites get discounts, enemies of the people pay extra. */
    public static float priceFactor(ServerPlayerEntity p) {
        int r = rating(p);
        if (r < 300) return 1.5f;
        if (r < 700) return 1.2f;
        if (r < 1700) return 1.0f;
        if (r < 2300) return 0.9f;
        return 0.8f;
    }

    // ------------------------------------------------------------------ wanted level

    public static void addWanted(ServerPlayerEntity p, int stars, String crime) {
        PlayerData d = CityState.of(p);
        int before = d.wanted;
        d.wanted = Math.min(5, d.wanted + stars);
        d.wantedDecayAt = p.getServerWorld().getTime() + 20 * 90;
        if (d.wanted > before) {
            Ui.banner(p, "§c" + "★".repeat(d.wanted) + "§8" + "★".repeat(5 - d.wanted), "§fРозшук: " + crime);
            p.playSoundToPlayer(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.PLAYERS, 1f, 0.6f);
        }
        Hud.sync(p);
    }

    public static void clearWanted(ServerPlayerEntity p, String reason) {
        PlayerData d = CityState.of(p);
        if (d.wanted == 0) return;
        d.wanted = 0;
        actionBar(p, "§aРозшук знято §7(" + reason + ")");
        Hud.sync(p);
    }

    // ------------------------------------------------------------------ items

    public static int count(ServerPlayerEntity p, Item item) {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    public static boolean take(ServerPlayerEntity p, Item item, int count) {
        if (count(p, item) < count) return false;
        int left = count;
        for (int i = 0; i < p.getInventory().size() && left > 0; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isOf(item)) {
                int t = Math.min(left, s.getCount());
                s.decrement(t);
                left -= t;
            }
        }
        return true;
    }

    public static void give(ServerPlayerEntity p, ItemStack stack) {
        if (!p.getInventory().insertStack(stack.copy())) p.dropItem(stack.copy(), false);
    }

    public static void actionBar(ServerPlayerEntity p, String msg) {
        p.sendMessage(Text.literal(msg), true);
    }

    public static void chat(ServerPlayerEntity p, String msg) {
        p.sendMessage(Text.literal(msg).formatted(Formatting.RESET), false);
    }
}
