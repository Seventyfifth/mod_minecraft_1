package com.socialrating.client.screen;

import com.socialrating.net.SrNet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

/** Base for the mod's screens: no blur, no pause, small helpers. */
public abstract class SrScreen extends Screen {
    protected SrScreen(String title) {
        super(Text.literal(title));
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, this.width, this.height, 0x70000000, 0x90000000);
    }

    protected ButtonWidget button(String label, int x, int y, int w, int h, ButtonWidget.PressAction onPress) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(label), onPress).dimensions(x, y, w, h).build());
    }

    public static void send(String type, NbtCompound data) {
        ClientPlayNetworking.send(new SrNet.C2S(type, data));
    }

    public static void send(String type, String key, String value) {
        NbtCompound n = new NbtCompound();
        n.putString(key, value);
        send(type, n);
    }

    /** Rounded-ish panel with a coloured top accent. */
    protected static void panel(DrawContext ctx, int x1, int y1, int x2, int y2, int accent) {
        ctx.fill(x1 + 1, y1, x2 - 1, y2, 0xE8141A20);
        ctx.fill(x1, y1 + 1, x2, y2 - 1, 0xE8141A20);
        ctx.fill(x1 + 1, y1, x2 - 1, y1 + 2, accent);
        ctx.drawBorder(x1, y1, x2 - x1, y2 - y1, 0x40FFFFFF);
    }
}
