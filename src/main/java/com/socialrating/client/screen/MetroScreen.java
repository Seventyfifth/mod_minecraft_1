package com.socialrating.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

/** Metro map: red line with stations, click to ride. */
public class MetroScreen extends SrScreen {
    private final NbtList list;

    public MetroScreen(NbtCompound data) {
        super("Метро");
        this.list = data.getList("list", NbtElement.COMPOUND_TYPE);
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 70;
        for (int i = 0; i < list.size(); i++) {
            NbtCompound s = list.getCompound(i);
            String id = s.getString("id");
            var b = button(s.getString("title"), x + 30, y + 16 + i * 24, 150, 18, btn -> { send("metro_go", "id", id); close(); });
            b.active = !s.getBoolean("here");
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int x = width / 2 - 100, y = height / 2 - 70;
        panel(ctx, x - 10, y - 14, x + 200, y + 24 + list.size() * 24, 0xFFC0392B);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Ⓜ Київський метрополітен"), x, y - 6, 0xFFFFFFFF);
        ctx.fill(x + 12, y + 22, x + 16, y + 16 + (list.size() - 1) * 24 + 8, 0xFFC0392B);
        for (int i = 0; i < list.size(); i++) {
            int cy = y + 25 + i * 24;
            boolean here = list.getCompound(i).getBoolean("here");
            ctx.fill(x + 8, cy - 4, x + 20, cy + 4, here ? 0xFFFFD34E : 0xFFFFFFFF);
            ctx.fill(x + 10, cy - 2, x + 18, cy + 2, 0xFFC0392B);
        }
        ctx.drawTextWithShadow(textRenderer, Text.literal("Поїздка — жетон уже сплачено на турнікеті"), x, y + 18 + list.size() * 24, 0xFF8FA0B0);
    }
}
