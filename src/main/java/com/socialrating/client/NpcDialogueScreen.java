package com.socialrating.client;

import com.socialrating.network.DialoguePayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Crisp ZERO-BLUR RPG Interactive Dialogue Box (v7.0.0)!
 * Displays NPC speaker banner, wrapped dialogue lines, and clickable player choice buttons at bottom of screen.
 */
public class NpcDialogueScreen extends Screen {
    private final String dialogueId;
    private final String speakerName;
    private final int accentColor;
    private final String bodyText;
    private final String[] choices;

    public NpcDialogueScreen(String dialogueId, String speakerName, int accentColor, String bodyText, String choicesPacked) {
        super(Text.literal(speakerName));
        this.dialogueId = dialogueId == null ? "" : dialogueId;
        this.speakerName = speakerName == null ? "NPC" : speakerName;
        this.accentColor = accentColor;
        this.bodyText = bodyText == null ? "" : bodyText;
        this.choices = (choicesPacked == null || choicesPacked.isEmpty())
                ? new String[]{"Закрити"}
                : choicesPacked.split("\\|");
    }

    @Override
    protected void init() {
        int panelW = Math.min(370, this.width - 24);
        int panelH = 152 + Math.max(0, (choices.length - 2) * 22);
        int left = (this.width - panelW) / 2;
        int top = Math.max(16, this.height - panelH - 18);

        int btnYStart = top + 74;
        for (int i = 0; i < choices.length && i < 4; i++) {
            final int idx = i;
            String label = (i + 1) + ". " + choices[i];
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                ClientPlayNetworking.send(new DialoguePayloads.DialogueChoicePayload(this.dialogueId, idx));
                this.close();
            }).dimensions(left + 14, btnYStart + i * 23, panelW - 28, 20).build());
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Zero-blur translucent cinematic letterbox dim!
        ctx.fill(0, 0, this.width, this.height, 0x6603060D);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);

        int panelW = Math.min(370, this.width - 24);
        int panelH = 152 + Math.max(0, (choices.length - 2) * 22);
        int left = (this.width - panelW) / 2;
        int top = Math.max(16, this.height - panelH - 18);

        // Sleek RPG Dialogue Frame
        ctx.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, accentColor);
        ctx.fill(left, top, left + panelW, top + panelH, 0xEE0B101D);

        // Speaker Header Bar
        ctx.fill(left, top, left + panelW, top + 24, 0xFF131B2E);
        ctx.fill(left, top + 23, left + panelW, top + 24, accentColor);
        ctx.drawTextWithShadow(this.textRenderer, speakerName, left + 14, top + 8, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, "§7[Обери відповідь]", left + panelW - 96, top + 8, 0xFF94A3B8);

        // Wrapped Dialogue Text
        List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(bodyText), panelW - 28);
        int y = top + 32;
        for (int i = 0; i < lines.size() && i < 4; i++) {
            ctx.drawTextWithShadow(this.textRenderer, lines.get(i), left + 14, y + i * 10, 0xFFF1F5F9);
        }

        // Render Choice Buttons cleanly ON TOP without blur!
        for (var child : this.children()) {
            if (child instanceof Drawable d) {
                d.render(ctx, mouseX, mouseY, delta);
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
