package com.socialrating.core;

import com.socialrating.net.SrNet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Small helpers for on-screen feedback. */
public final class Ui {
    private Ui() {}

    public static void banner(ServerPlayerEntity p, String title, String subtitle) {
        if (p instanceof net.fabricmc.fabric.api.entity.FakePlayer) return;
        p.networkHandler.sendPacket(new TitleFadeS2CPacket(6, 50, 14));
        p.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(subtitle)));
        p.networkHandler.sendPacket(new TitleS2CPacket(Text.literal(title)));
    }

    /** A toast-style notification in the corner (rendered by the client HUD). */
    public static void toast(ServerPlayerEntity p, String title, String body, int color) {
        NbtCompound n = new NbtCompound();
        n.putString("title", title);
        n.putString("body", body);
        n.putInt("color", color);
        SrNet.send(p, "toast", n);
    }

    /** Ask the client to play one of the first-person item animations. */
    public static void anim(ServerPlayerEntity p, int animId) {
        NbtCompound n = new NbtCompound();
        n.putInt("id", animId);
        SrNet.send(p, "anim", n);
    }

    /** Short screen effect: "fade" (black fade, used for travel) or "shake". */
    public static void screenFx(ServerPlayerEntity p, String kind, int ticks) {
        NbtCompound n = new NbtCompound();
        n.putString("kind", kind);
        n.putInt("ticks", ticks);
        SrNet.send(p, "fx", n);
    }
}
