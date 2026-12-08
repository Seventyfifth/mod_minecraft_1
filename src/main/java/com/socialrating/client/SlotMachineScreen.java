package com.socialrating.client;

import com.socialrating.network.SlotPayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * Razor-Sharp (ZERO BLUR!) Interactive Animated 3-Reel Casino "Три Сімки" GUI!
 * Overrides renderBackground() cleanly so Minecraft 1.21.1's menu blur shader NEVER blurs the slot cabinet!
 */
public class SlotMachineScreen extends Screen {
    private static final String[] SYMBOLS = {"7", "◆", "♣", "U", "X", "O"};
    private static final String[] NAMES = {"СІМКА", "АЛМАЗ", "ФАРТ", "КАВА", "ЧЕРЕП", "КЛОУН"};
    private static final int[] BG_COLORS = {
            0xFF7F1D1D, // 7 -> Crimson
            0xFF0C4A6E, // Diamond -> Cyan Blue
            0xFF064E3B, // Clover -> Emerald
            0xFF451A03, // Coffee -> Warm Espresso
            0xFF1F2937, // Skull -> Dark Slate
            0xFF581C87  // Clown -> Purple
    };
    private static final int[] ACCENT_COLORS = {
            0xFFFACC15,
            0xFF38BDF8,
            0xFF34D399,
            0xFFF59E0B,
            0xFFCBD5E1,
            0xFFF472B6
    };

    private final BlockPos blockPos;
    private ButtonWidget spinButton;

    private boolean spinning = false;
    private long spinStartMs = 0L;
    private int[] targetReels = {0, 0, 0};
    private int[] shownReels = {0, 1, 2};
    private boolean[] stoppedSoundPlayed = {false, false, false};

    private int pendingTier = 0;
    private String pendingMessage = "Ставка: 1 Смарагд або 1 Золото";
    private int displayedTier = 0;
    private String displayedMessage = "Ставка: 1 Смарагд або 1 Золото";

    public SlotMachineScreen(BlockPos pos) {
        super(Text.literal("Казино «Три Сімки»"));
        this.blockPos = pos;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.spinButton = ButtonWidget.builder(Text.literal("★ КРУТИТИ (1 Смарагд / Золото) ★"), btn -> {
            if (this.spinning) return;
            this.spinning = true;
            this.spinStartMs = System.currentTimeMillis();
            this.stoppedSoundPlayed = new boolean[]{false, false, false};
            this.displayedTier = 0;
            this.displayedMessage = "Барабани крутяться…";
            btn.active = false;
            ClientPlayNetworking.send(new SlotPayloads.SpinSlotRequestPayload(this.blockPos));
        }).dimensions(cx - 110, cy + 56, 220, 24).build();

        ButtonWidget closeButton = ButtonWidget.builder(Text.literal("Закрити"), btn -> this.close())
                .dimensions(cx - 50, cy + 86, 100, 20).build();

        this.addDrawableChild(this.spinButton);
        this.addDrawableChild(closeButton);
    }

    public void onServerResult(int r1, int r2, int r3, int tier, String msg) {
        if (tier == 0) {
            this.spinning = false;
            this.displayedTier = 0;
            this.displayedMessage = msg;
            if (this.spinButton != null) this.spinButton.active = true;
            return;
        }
        this.targetReels[0] = Math.floorMod(r1, 6);
        this.targetReels[1] = Math.floorMod(r2, 6);
        this.targetReels[2] = Math.floorMod(r3, 6);
        this.pendingTier = tier;
        this.pendingMessage = msg;
    }

    /**
     * CRITICAL 1.21.1 FIX: Override renderBackground so vanilla does NOT run the Gaussian blur shader
     * over our slot machine cabinet! Only draws a crisp translucent dark dim behind the cabinet.
     */
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x9905070C);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // 1. Render crisp dark dim + widgets FIRST via renderBackground, then draw cabinet, then widgets!
        this.renderBackground(ctx, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 268;
        int panelH = 230;
        int left = cx - panelW / 2;
        int top = cy - panelH / 2;

        long now = System.currentTimeMillis();

        // Update animated spinning reels with sequential stops!
        if (this.spinning) {
            long elapsed = now - this.spinStartMs;
            long[] stopTimes = {650L, 1200L, 1750L};
            for (int i = 0; i < 3; i++) {
                if (elapsed < stopTimes[i]) {
                    this.shownReels[i] = (int) ((elapsed / 70L + i * 2) % 6);
                } else {
                    this.shownReels[i] = this.targetReels[i];
                    if (!this.stoppedSoundPlayed[i]) {
                        this.stoppedSoundPlayed[i] = true;
                        if (this.client != null && this.client.player != null) {
                            this.client.player.playSound(SoundEvents.BLOCK_LEVER_CLICK, 0.9f, 1.1f + i * 0.25f);
                        }
                    }
                }
            }
            if (elapsed >= 1820L) {
                this.spinning = false;
                this.displayedTier = this.pendingTier;
                this.displayedMessage = this.pendingMessage;
                if (this.spinButton != null) this.spinButton.active = true;
            }
        }

        // 2. Crisp Gold-Bordered Neon Cabinet
        ctx.fill(left - 3, top - 3, left + panelW + 3, top + panelH + 3, 0xFFFACC15);
        ctx.fill(left, top, left + panelW, top + panelH, 0xFF130B1E);

        // Flashing Casino Marquee Bulbs along top & bottom!
        int bulbPhase = (int) ((now / 220L) % 2);
        for (int i = 0; i < 12; i++) {
            int bx = left + 14 + i * 21;
            int col = ((i + bulbPhase) % 2 == 0) ? 0xFFFACC15 : 0xFFEF4444;
            ctx.fill(bx, top + 5, bx + 5, top + 10, col);
            ctx.fill(bx, top + panelH - 10, bx + 5, top + panelH - 5, col);
        }

        // Crisp Title Banner
        ctx.drawCenteredTextWithShadow(this.textRenderer, "§6§l*** КАЗИНО «ТРИ СІМКИ» ***", cx, top + 17, 0xFFFACC15);

        // 3. Three Large Crisp Animated Reel Windows with Custom Pixel Icons!
        int reelW = 72;
        int reelH = 84;
        int gap = 10;
        int startX = cx - (reelW * 3 + gap * 2) / 2;
        int reelY = top + 34;

        for (int i = 0; i < 3; i++) {
            int rx = startX + i * (reelW + gap);
            int symIdx = this.shownReels[i];
            int bgCol = BG_COLORS[symIdx];
            int accCol = ACCENT_COLORS[symIdx];

            // Chrome border & inner reel window
            int borderCol = (this.displayedTier == 3 && !this.spinning) ? 0xFFFACC15 : 0xFF94A3B8;
            ctx.fill(rx - 2, reelY - 2, rx + reelW + 2, reelY + reelH + 2, borderCol);
            ctx.fill(rx, reelY, rx + reelW, reelY + reelH, bgCol);

            // Subtle top/bottom roller shadow
            ctx.fill(rx, reelY, rx + reelW, reelY + 10, 0x55000000);
            ctx.fill(rx, reelY + reelH - 10, rx + reelW, reelY + reelH, 0x55000000);

            // Draw crisp custom geometric emblem inside reel!
            drawReelEmblem(ctx, rx + reelW / 2, reelY + 34, symIdx, accCol);

            // Crisp Name Plate
            ctx.drawCenteredTextWithShadow(this.textRenderer, NAMES[symIdx], rx + reelW / 2, reelY + reelH - 15, 0xFFF8FAFC);
        }

        // Payline indicators
        ctx.fill(startX - 9, reelY + reelH / 2 - 2, startX - 3, reelY + reelH / 2 + 2, 0xFFEF4444);
        ctx.fill(startX + reelW * 3 + gap * 2 + 3, reelY + reelH / 2 - 2, startX + reelW * 3 + gap * 2 + 9, reelY + reelH / 2 + 2, 0xFFEF4444);

        // 4. Result Banner
        int msgCol = switch (this.displayedTier) {
            case 3 -> 0xFFFACC15;
            case 2 -> 0xFF34D399;
            case 1 -> 0xFFF87171;
            default -> 0xFFE2E8F0;
        };
        ctx.fill(left + 10, reelY + reelH + 10, left + panelW - 10, reelY + reelH + 34, 0xFF090610);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.displayedMessage, cx, reelY + reelH + 18, msgCol);

        // 5. Render Buttons cleanly ON TOP of the cabinet (without calling renderBackground again!)
        for (var child : this.children()) {
            if (child instanceof net.minecraft.client.gui.Drawable drawable) {
                drawable.render(ctx, mouseX, mouseY, delta);
            }
        }
    }

    private void drawReelEmblem(DrawContext ctx, int cx, int cy, int symIdx, int col) {
        switch (symIdx) {
            case 0 -> { // Bold Golden "7"
                ctx.fill(cx - 12, cy - 16, cx + 12, cy - 10, col);
                ctx.fill(cx + 4, cy - 10, cx + 11, cy - 2, col);
                ctx.fill(cx - 1, cy - 2, cx + 6, cy + 6, col);
                ctx.fill(cx - 6, cy + 6, cx + 1, cy + 16, col);
            }
            case 1 -> { // Crisp Cyan Diamond
                ctx.fill(cx - 4, cy - 14, cx + 4, cy + 14, col);
                ctx.fill(cx - 10, cy - 8, cx + 10, cy + 8, col);
                ctx.fill(cx - 14, cy - 3, cx + 14, cy + 3, col);
                ctx.fill(cx - 4, cy - 6, cx + 2, cy, 0xFFE0F2FE);
            }
            case 2 -> { // Lucky Emerald Four-Leaf Clover
                ctx.fill(cx - 11, cy - 11, cx - 1, cy - 1, col);
                ctx.fill(cx + 1, cy - 11, cx + 11, cy - 1, col);
                ctx.fill(cx - 11, cy + 1, cx - 1, cy + 11, col);
                ctx.fill(cx + 1, cy + 1, cx + 11, cy + 11, col);
                ctx.fill(cx - 2, cy + 9, cx + 2, cy + 17, 0xFF059669);
            }
            case 3 -> { // Privat Coffee Cup
                ctx.fill(cx - 10, cy - 12, cx + 10, cy - 8, 0xFFF8FAFC);
                ctx.fill(cx - 8, cy - 8, cx + 8, cy + 14, 0xFF10B981);
                ctx.fill(cx - 5, cy - 2, cx + 5, cy + 6, 0xFFFACC15);
            }
            case 4 -> { // Skull
                ctx.fill(cx - 11, cy - 12, cx + 11, cy + 6, col);
                ctx.fill(cx - 7, cy + 6, cx + 7, cy + 13, col);
                ctx.fill(cx - 7, cy - 5, cx - 2, cy + 1, 0xFF0F172A);
                ctx.fill(cx + 2, cy - 5, cx + 7, cy + 1, 0xFF0F172A);
            }
            default -> { // Meme Clown
                ctx.fill(cx - 10, cy - 10, cx + 10, cy + 10, 0xFFF8FAFC);
                ctx.fill(cx - 14, cy - 12, cx - 8, cy - 2, col);
                ctx.fill(cx + 8, cy - 12, cx + 14, cy - 2, col);
                ctx.fill(cx - 3, cy - 2, cx + 3, cy + 4, 0xFFEF4444);
                ctx.fill(cx - 7, cy + 6, cx + 7, cy + 9, 0xFFEF4444);
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
