package com.socialrating.client.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/** "Лас-Дніпро 777" slot machine with spinning reels. */
public class SlotScreen extends SrScreen {
    private static final String[] SYMBOLS = {"7", "★", "♥", "♦", "♣", "₴"};
    private static final int[] COLORS = {0xFFFF4040, 0xFFFFD34E, 0xFFFF6FA0, 0xFF55D6FF, 0xFF7CFC7C, 0xFFFFB040};
    private int money;
    private int[] reels = {0, 1, 2};
    private long spinStart = 0;
    private int win = -1;
    private boolean waiting = false;

    public SlotScreen(NbtCompound data) {
        super("Слоти");
        this.money = data.getInt("money");
    }

    public void result(NbtCompound n) {
        reels = n.getIntArray("reels");
        win = n.getInt("win");
        money = n.getInt("money");
        spinStart = System.currentTimeMillis();
        waiting = false;
    }

    @Override
    protected void init() {
        int x = width / 2 - 90, y = height / 2 + 30;
        int[] bets = {10, 50, 200};
        for (int i = 0; i < 3; i++) {
            int bet = bets[i];
            button("Ставка " + bet + " ₴", x + i * 62, y, 58, 20, b -> spin(bet));
        }
    }

    private void spin(int bet) {
        if (waiting || System.currentTimeMillis() - spinStart < 1600) return;
        waiting = true;
        win = -1;
        NbtCompound n = new NbtCompound();
        n.putInt("bet", bet);
        send("slot_spin", n);
        MinecraftClient.getInstance().player.playSound(SoundEvents.BLOCK_LEVER_CLICK, 0.6f, 1.2f);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int x = width / 2 - 100, y = height / 2 - 80;
        ctx.fill(x - 6, y - 6, x + 206, y + 146, 0xFFFFD34E);
        ctx.fill(x - 4, y - 4, x + 204, y + 144, 0xFF2B0B3A);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("ЛАС-ДНІПРО 777"), width / 2, y + 2, 0xFFFFD34E);
        long dt = System.currentTimeMillis() - spinStart;
        for (int i = 0; i < 3; i++) {
            int rx = x + 18 + i * 60, ry = y + 22;
            ctx.fill(rx, ry, rx + 50, ry + 56, 0xFFF5F0E6);
            boolean rolling = waiting || dt < 600 + i * 400L;
            int sym = rolling ? (int) ((System.currentTimeMillis() / 70 + i * 3) % SYMBOLS.length) : reels[i];
            ctx.getMatrices().push();
            ctx.getMatrices().translate(rx + 25, ry + 16, 0);
            ctx.getMatrices().scale(3f, 3f, 1f);
            ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(SYMBOLS[sym]), 0, 0, COLORS[sym]);
            ctx.getMatrices().pop();
        }
        boolean settled = !waiting && dt > 1500 && win >= 0;
        String msg = settled ? (win > 0 ? "ВИГРАШ: +" + win + " ₴" : "Не пощастило...") : "Крути барабани!";
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(msg), width / 2, y + 88, settled && win > 0 ? 0xFF7CFC7C : 0xFFE8ECF0);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Готівка: " + money + " ₴  ·  777 = ×25, три однакові = ×8, дві = ×2"), width / 2, y + 128, 0xFF8FA0B0);
    }
}
