package com.socialrating.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Shop: items to buy on the left, items the shop buys from you (lombard) on the right. */
public class ShopScreen extends SrScreen {
    private final NbtCompound d;
    private final NbtList buy, sell;

    public ShopScreen(NbtCompound data) {
        super(data.getString("title"));
        this.d = data;
        this.buy = data.getList("buy", NbtElement.COMPOUND_TYPE);
        this.sell = data.getList("sell", NbtElement.COMPOUND_TYPE);
    }

    private int cols() { return sell.isEmpty() ? 1 : 2; }

    private int left() { return width / 2 - (cols() == 1 ? 120 : 220); }

    private int top() { return height / 2 - 110; }

    @Override
    protected void init() {
        int x = left(), y = top() + 28;
        for (int i = 0; i < buy.size() && i < 9; i++) {
            NbtCompound e = buy.getCompound(i);
            int idx = i;
            button(e.getInt("price") + " ₴", x + 172, y + i * 22, 62, 18, b -> {
                NbtCompound n = new NbtCompound();
                n.putString("shop", d.getString("id"));
                n.putInt("i", idx);
                send("shop_buy", n);
            }).active = d.getInt("money") >= e.getInt("price");
        }
        int sx = x + 250;
        for (int i = 0; i < sell.size() && i < 9; i++) {
            NbtCompound e = sell.getCompound(i);
            int idx = i;
            button("+" + e.getInt("price") + " ₴", sx + 132, y + i * 22, 58, 18, b -> {
                NbtCompound n = new NbtCompound();
                n.putString("shop", d.getString("id"));
                n.putInt("i", idx);
                send("shop_sell", n);
            }).active = e.getInt("have") > 0;
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int x = left(), y = top();
        int w = cols() == 1 ? 240 : 440;
        int rows = Math.max(Math.min(9, buy.size()), Math.min(9, sell.size()));
        panel(ctx, x - 8, y - 8, x + w + 8 - 8, y + 34 + rows * 22, 0xFFFFD34E);
        ctx.drawTextWithShadow(textRenderer, Text.literal(d.getString("title")), x, y, 0xFFFFD34E);
        String m = "У тебе: " + d.getInt("money") + " ₴";
        ctx.drawTextWithShadow(textRenderer, Text.literal(m), x + w - 16 - textRenderer.getWidth(m), y, 0xFFE8ECF0);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Купити"), x, y + 14, 0xFF8FA0B0);
        if (!sell.isEmpty()) ctx.drawTextWithShadow(textRenderer, Text.literal("Продати"), x + 250, y + 14, 0xFF8FA0B0);
        for (int i = 0; i < buy.size() && i < 9; i++) row(ctx, buy.getCompound(i), x, y + 28 + i * 22, false);
        for (int i = 0; i < sell.size() && i < 9; i++) row(ctx, sell.getCompound(i), x + 250, y + 28 + i * 22, true);
    }

    private void row(DrawContext ctx, NbtCompound e, int x, int y, boolean selling) {
        Identifier id = Identifier.tryParse(e.getString("item"));
        if (id == null || !Registries.ITEM.containsId(id)) return;
        ItemStack st = new ItemStack(Registries.ITEM.get(id), Math.max(1, e.getInt("count")));
        ctx.fill(x - 2, y - 1, x + (selling ? 128 : 168), y + 19, 0x30FFFFFF);
        ctx.drawItem(st, x, y + 1);
        ctx.drawItemInSlot(textRenderer, st, x, y + 1);
        String name = st.getName().getString();
        if (textRenderer.getWidth(name) > (selling ? 100 : 140)) name = textRenderer.trimToWidth(name, selling ? 96 : 136) + "…";
        ctx.drawTextWithShadow(textRenderer, Text.literal(name), x + 20, y + 5, 0xFFE8ECF0);
        if (selling) ctx.drawTextWithShadow(textRenderer, Text.literal("×" + e.getInt("have")), x + 112, y + 5, 0xFF8FA0B0);
    }
}
