package com.socialrating.client.screen;

import com.socialrating.npc.CityNpcEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** RPG conversation window: 3D portrait, typewriter text, numbered choices. */
public class DialogueScreen extends SrScreen {
    private final String npc, name, role, text;
    private final List<String> choices = new ArrayList<>();
    private final long opened = System.currentTimeMillis();
    private boolean chosen = false;
    private int hovered = -1;

    public DialogueScreen(NbtCompound n) {
        super(n.getString("name"));
        this.npc = n.getString("npc");
        this.name = n.getString("name");
        this.role = n.getString("role");
        this.text = n.getString("text");
        NbtList l = n.getList("choices", NbtElement.STRING_TYPE);
        for (int i = 0; i < l.size(); i++) choices.add(l.getString(i));
    }

    private int boxTop() { return this.height - 92 - choices.size() * 14; }

    private int shownChars() {
        return (int) Math.min(text.length(), (System.currentTimeMillis() - opened) / 18);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int x1 = 20, x2 = this.width - 20, y1 = boxTop(), y2 = this.height - 12;
        panel(ctx, x1, y1, x2, y2, 0xFFFFD34E);
        // portrait
        LivingEntity portrait = findNpc();
        int textX = x1 + 12;
        if (portrait != null) {
            ctx.fill(x1 + 8, y1 + 8, x1 + 70, y2 - 8, 0x60000000);
            boolean label = portrait.isCustomNameVisible();
            portrait.setCustomNameVisible(false);
            InventoryScreen.drawEntity(ctx, x1 + 8, y1 + 8, x1 + 70, y2 - 8, 36, 0.0625f, mouseX, mouseY, portrait);
            portrait.setCustomNameVisible(label);
            textX = x1 + 80;
        }
        if (!name.isEmpty()) {
            ctx.drawTextWithShadow(textRenderer, Text.literal(name), textX, y1 + 8, 0xFFFFD34E);
            if (!role.isEmpty()) ctx.drawTextWithShadow(textRenderer, Text.literal(role), textX + textRenderer.getWidth(name) + 8, y1 + 8, 0xFF8FA0B0);
        }
        int maxW = x2 - textX - 12;
        String partial = text.substring(0, shownChars());
        int ty = y1 + 22;
        for (String para : partial.split("\n")) {
            for (OrderedText line : textRenderer.wrapLines(Text.literal(para), maxW)) {
                ctx.drawTextWithShadow(textRenderer, line, textX, ty, 0xFFE8ECF0);
                ty += 10;
            }
        }
        // choices
        int cy = y2 - 10 - choices.size() * 14;
        hovered = -1;
        for (int i = 0; i < choices.size(); i++) {
            int yy = cy + i * 14;
            boolean over = mouseX >= textX - 4 && mouseX <= x2 - 10 && mouseY >= yy - 2 && mouseY < yy + 12;
            if (over) {
                hovered = i;
                ctx.fill(textX - 4, yy - 2, x2 - 10, yy + 11, 0x40FFD34E);
            }
            ctx.drawTextWithShadow(textRenderer, Text.literal("§6" + (i + 1) + ". §f" + choices.get(i)), textX, yy, over ? 0xFFFFFFFF : 0xFFD0D4D8);
        }
    }

    private LivingEntity findNpc() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return null;
        for (CityNpcEntity e : mc.world.getEntitiesByClass(CityNpcEntity.class, mc.player.getBoundingBox().expand(10), x -> x.npcId().equals(npc))) return e;
        return null;
    }

    private void choose(int i) {
        if (chosen || i < 0 || i >= choices.size()) return;
        if (shownChars() < text.length()) return;
        chosen = true;
        MinecraftClient.getInstance().player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.4f, 1.2f);
        NbtCompound n = new NbtCompound();
        n.putInt("i", i);
        send("dialogue_choice", n);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (shownChars() < text.length()) {
            // first click finishes the typewriter
            return true;
        }
        if (hovered >= 0) { choose(hovered); return true; }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_9) { choose(key - GLFW.GLFW_KEY_1); return true; }
        if ((key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER) && choices.size() == 1) { choose(0); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void close() {
        if (!chosen) send("dialogue_close", new NbtCompound());
        super.close();
    }
}
