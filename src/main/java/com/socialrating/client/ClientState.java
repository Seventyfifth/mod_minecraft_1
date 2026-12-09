package com.socialrating.client;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/** Client copy of the HUD data plus transient UI state (toasts, animations, screen fades). */
public final class ClientState {
    private ClientState() {}

    public static NbtCompound hud = new NbtCompound();
    public static final Set<String> TALK = new HashSet<>();
    public static final Set<String> OFFER = new HashSet<>();

    public record Toast(String title, String body, int color, long start) {}

    public static final Deque<Toast> TOASTS = new ArrayDeque<>();

    // first-person item animation
    public static int animId = 0;
    public static long animStart = 0;
    public static final int ANIM_MS = 900;

    // screen effects
    public static String fx = "";
    public static long fxStart = 0;
    public static int fxTicks = 0;

    // displayed money animates towards the real value
    public static float shownMoney = -1;

    public static long hudAt = 0;

    public static void onHud(NbtCompound n) {
        hud = n;
        hudAt = System.currentTimeMillis();
        TALK.clear();
        OFFER.clear();
        NbtList t = n.getList("talk", NbtElement.STRING_TYPE);
        for (int i = 0; i < t.size(); i++) TALK.add(t.getString(i));
        NbtList o = n.getList("offer", NbtElement.STRING_TYPE);
        for (int i = 0; i < o.size(); i++) OFFER.add(o.getString(i));
        if (shownMoney < 0) shownMoney = n.getInt("uah");
    }

    public static void toast(NbtCompound n) {
        TOASTS.addLast(new Toast(n.getString("title"), n.getString("body"), n.getInt("color"), System.currentTimeMillis()));
        while (TOASTS.size() > 4) TOASTS.removeFirst();
    }

    public static void anim(int id) {
        animId = id;
        animStart = System.currentTimeMillis();
    }

    /** 0..1 progress of the current first-person animation, or -1 when idle. */
    public static float animProgress() {
        long dt = System.currentTimeMillis() - animStart;
        if (animId == 0 || dt > ANIM_MS) return -1f;
        return dt / (float) ANIM_MS;
    }

    public static void fx(NbtCompound n) {
        fx = n.getString("kind");
        fxTicks = n.getInt("ticks");
        fxStart = System.currentTimeMillis();
    }

    public static char marker(String npcId) {
        if (TALK.contains(npcId)) return '?';
        if (OFFER.contains(npcId)) return '!';
        return 0;
    }
}
