package com.socialrating.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

/** Taxi "Шансон": paid fast travel to every discovered place. */
public class TaxiScreen extends SrScreen {
    private final NbtList list;
    private final int money;
    private int page = 0;
    private static final int PER = 12;

    public TaxiScreen(NbtCompound data) {
        super("Таксі");
        this.list = data.getList("list", NbtElement.COMPOUND_TYPE);
        this.money = data.getInt("money");
    }

    @Override
    protected void init() {
        clearChildren();
        int x = width / 2 - 160, y = height / 2 - 100;
        for (int i = 0; i < PER; i++) {
            int idx = page * PER + i;
            if (idx >= list.size()) break;
            NbtCompound e = list.getCompound(idx);
            String id = e.getString("id");
            var b = button(e.getString("title") + " — " + e.getInt("price") + " ₴", x + (i % 2) * 162, y + 20 + (i / 2) * 24, 158, 20, btn -> { send("taxi_go", "id", id); close(); });
            b.active = money >= e.getInt("price");
        }
        if (list.size() > PER) {
            button("◀", x, y + 172, 30, 18, b -> { page = Math.max(0, page - 1); init(); });
            button("▶", x + 290, y + 172, 30, 18, b -> { page = Math.min((list.size() - 1) / PER, page + 1); init(); });
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int x = width / 2 - 160, y = height / 2 - 100;
        panel(ctx, x - 10, y - 12, x + 330, y + 196, 0xFFFFD34E);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Таксі «Шансон» · у тебе " + money + " ₴"), x, y - 4, 0xFFFFD34E);
        if (list.isEmpty()) ctx.drawTextWithShadow(textRenderer, Text.literal("Ти ще ніде не був. Досліджуй місто!"), x, y + 24, 0xFF8FA0B0);
    }
}
