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
 * Full Interactive Animated 3-Reel Casino "Три Сімки" GUI!
 * Spins 3 visual reels with staggered sequential stops and glowing jackpot marquee bulbs.
 */
public class SlotMachineScreen extends Screen {
    private static final String[] SYMBOLS = {"7", "♦", "♣", "☕", "☠", "☺"};
    private static final String[] NAMES = {"СІМКА", "АЛМАЗ", "ФАРТ", "КАВА", "ЧЕРЕП", "КЛОУН"};
    private static final int[] BG_COLORS = {
            0xFF7F1D1D, // 7 -> Crimson Gold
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
            0xFF94A3B8,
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

        this.spinButton = ButtonWidget.builder(Text.literal("🎰 КРУТИТИ (1 Смарагд / Золото)"), btn -> {
            if (this.spinning) return;
            this.spinning = true;
            this.spinStartMs = System.currentTimeMillis();
            this.stoppedSoundPlayed = new boolean[]{false, false, false};
            this.displayedTier = 0;
            this.displayedMessage = "Барабани крутяться…";
            btn.active = false;
            ClientPlayNetworking.send(new SlotPayloads.SpinSlotRequestPayload(this.blockPos));
        }).dimensions(cx - 105, cy + 56, 210, 24).build();

        ButtonWidget closeButton = ButtonWidget.builder(Text.literal("Закрити"), btn -> this.close())
                .dimensions(cx - 50, cy + 86, 100, 20).build();

        this.addDrawableChild(this.spinButton);
        this.addDrawableChild(closeButton);
    }

    public void onServerResult(int r1, int r2, int r3, int tier, String msg) {
        if (tier == 0) {
            // Not enough Emerald / Gold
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

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 256;
        int panelH = 224;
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

        // 1. Outer Gold-Bordered Neon Cabinet
        ctx.fill(left - 3, top - 3, left + panelW + 3, top + panelH + 3, 0xFFFACC15);
        ctx.fill(left, top, left + panelW, top + panelH, 0xF0120B1C);

        // Flashing Casino Marquee Bulbs along top & bottom!
        int bulbPhase = (int) ((now / 200L) % 2);
        for (int i = 0; i < 12; i++) {
            int bx = left + 12 + i * 21;
            int col = ((i + bulbPhase) % 2 == 0) ? 0xFFFACC15 : 0xFFEF4444;
            ctx.fill(bx, top + 4, bx + 5, top + 9, col);
            ctx.fill(bx, top + panelH - 9, bx + 5, top + panelH - 4, col);
        }

        // Title Banner
        ctx.drawCenteredTextWithShadow(this.textRenderer, "§6§l★ КАЗИНО «ТРИ СІМКИ» ★", cx, top + 16, 0xFFFACC15);

        // 2. Three Large Animated Reel Windows
        int reelW = 68;
        int reelH = 82;
        int gap = 10;
        int startX = cx - (reelW * 3 + gap * 2) / 2;
        int reelY = top + 34;

        for (int i = 0; i < 3; i++) {
            int rx = startX + i * (reelW + gap);
            int symIdx = this.shownReels[i];
            int bgCol = BG_COLORS[symIdx];
            int accCol = ACCENT_COLORS[symIdx];

            // Reel chrome border & inner glass
            ctx.fill(rx - 2, reelY - 2, rx + reelW + 2, reelY + reelH + 2, this.displayedTier == 3 ? 0xFFFACC15 : 0xFF64748B);
            ctx.fill(rx, reelY, rx + reelW, reelY + reelH, bgCol);

            // Reel top & bottom shading for cylindrical depth
            ctx.fill(rx, reelY, rx + reelW, reelY + 12, 0x66000000);
            ctx.fill(rx, reelY + reelH - 12, rx + reelW, reelY + reelH, 0x66000000);

            // Big Scaled Symbol in Center!
            ctx.getMatrices().push();
            ctx.getMatrices().translate(rx + reelW / 2.0f, reelY + 22.0f, 0.0f);
            ctx.getMatrices().scale(3.0f, 3.0f, 1.0f);
            ctx.drawCenteredTextWithShadow(this.textRenderer, SYMBOLS[symIdx], 0, 0, accCol);
            ctx.getMatrices().pop();

            // Symbol Name Plate at Bottom of Reel
            ctx.drawCenteredTextWithShadow(this.textRenderer, NAMES[symIdx], rx + reelW / 2, reelY + reelH - 16, 0xFFF8FAFC);
        }

        // Center payline indicator arrows
        ctx.fill(startX - 8, reelY + reelH / 2 - 2, startX - 3, reelY + reelH / 2 + 2, 0xFFEF4444);
        ctx.fill(startX + reelW * 3 + gap * 2 + 3, reelY + reelH / 2 - 2, startX + reelW * 3 + gap * 2 + 8, reelY + reelH / 2 + 2, 0xFFEF4444);

        // 3. Result Status Banner
        int msgCol = switch (this.displayedTier) {
            case 3 -> 0xFFFACC15;
            case 2 -> 0xFF34D399;
            case 1 -> 0xFFF87171;
            default -> 0xFFE2E8F0;
        };
        ctx.fill(left + 10, reelY + reelH + 10, left + panelW - 10, reelY + reelH + 34, 0xAA000000);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.displayedMessage, cx, reelY + reelH + 18, msgCol);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
