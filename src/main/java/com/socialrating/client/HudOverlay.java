package com.socialrating.client;

import com.socialrating.world.CityLayout;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.util.List;

/** Rating / money / wanted panel, quest tracker with a direction arrow, toasts, alerts and fades. */
public final class HudOverlay {
    private HudOverlay() {}

    private static String lastPlace = "";
    private static long placeShownAt = 0;

    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        NbtCompound h = ClientState.hud;
        int W = ctx.getScaledWindowWidth(), H = ctx.getScaledWindowHeight();
        long now = System.currentTimeMillis();

        if (h.contains("rating")) {
            // ---- status panel (top-left)
            int rating = h.getInt("rating");
            int color = 0xFF000000 | h.getInt("tierColor");
            int money = h.getInt("uah");
            ClientState.shownMoney += (money - ClientState.shownMoney) * 0.15f;
            if (Math.abs(money - ClientState.shownMoney) < 1) ClientState.shownMoney = money;
            int x = 6, y = 6, w = 126;
            ctx.fill(x - 3, y - 3, x + w, y + 37, 0x90101418);
            ctx.fill(x - 3, y - 3, x - 1, y + 37, color);
            ctx.drawTextWithShadow(tr, Text.literal("★ " + rating), x + 2, y, color);
            ctx.drawTextWithShadow(tr, Text.literal(h.getString("tier")), x + 2 + tr.getWidth("★ " + rating) + 6, y, 0xFFB0B8C0);
            // rating bar
            float frac = MathHelper.clamp(rating / 3000f, 0, 1);
            ctx.fill(x + 2, y + 11, x + w - 4, y + 13, 0xFF2A2F36);
            ctx.fill(x + 2, y + 11, x + 2 + (int) ((w - 6) * frac), y + 13, color);
            ctx.drawTextWithShadow(tr, Text.literal("₴ " + Math.round(ClientState.shownMoney)), x + 2, y + 17, 0xFFFFD34E);
            int bank = h.getInt("bank");
            if (bank > 0) ctx.drawTextWithShadow(tr, Text.literal("банк " + bank), x + 64, y + 17, 0xFF8FA0B0);
            int wanted = h.getInt("wanted");
            String stars = "★".repeat(wanted) + "☆".repeat(5 - wanted);
            boolean blink = wanted > 0 && (now / 400) % 2 == 0;
            ctx.drawTextWithShadow(tr, Text.literal(stars), x + 2, y + 27, wanted > 0 ? (blink ? 0xFFFF4040 : 0xFF4080FF) : 0xFF404850);
            ctx.drawTextWithShadow(tr, Text.literal(h.getString("job")), x + 40, y + 27, 0xFF8FA0B0);
            if (h.getInt("debt") > 0) ctx.drawTextWithShadow(tr, Text.literal("борг " + h.getInt("debt") + " ₴"), x + 2, y + 39, 0xFFFF6060);

            // ---- quest tracker + job order tracker (top-right)
            int ty = 6;
            if (h.contains("qTitle")) {
                boolean main = h.getBoolean("qMain");
                String extra = h.contains("qProg") ? h.getString("qProg") + "  " : "";
                if (h.contains("tx")) extra += arrowTo(mc, h.getInt("tx"), h.getInt("ty"), h.getInt("tz"));
                ty = tracker(ctx, tr, W, ty, (main ? "◆ " : "◇ ") + h.getString("qTitle"), h.getString("qStep"), extra,
                        main ? 0xFFFFD34E : 0xFF55D6FF);
            }
            if (h.contains("oTitle")) {
                String extra = h.contains("ox") ? arrowTo(mc, h.getInt("ox"), h.getInt("oy"), h.getInt("oz")) : "";
                int left = h.getInt("oLeft") - (int) ((now - ClientState.hudAt) / 1000);
                extra += left >= 0 ? "   ⏱ " + left / 60 + ":" + String.format("%02d", left % 60) : "   ⏱ запізнення";
                tracker(ctx, tr, W, ty + 4, "⚑ " + h.getString("oTitle"), h.getString("oStep"), extra, 0xFF7CFC7C);
            }
        }

        // ---- place name when entering a landmark / district
        BlockPos pp = mc.player.getBlockPos();
        int cx = Math.floorDiv(pp.getX(), CityLayout.CELL), cz = Math.floorDiv(pp.getZ(), CityLayout.CELL);
        CityLayout.Landmark lm = CityLayout.landmarkAt(cx, cz);
        String place = lm != null ? lm.title() : CityLayout.district(cx, cz).title;
        if (!place.equals(lastPlace)) {
            lastPlace = place;
            placeShownAt = now;
        }
        long pt = now - placeShownAt;
        if (pt < 3500 && h.contains("rating")) {
            int a = (int) (255 * Math.min(1, Math.min(pt / 300f, (3500 - pt) / 600f)));
            if (a > 8) {
                int c = (a << 24) | 0xF0F0F0;
                ctx.drawCenteredTextWithShadow(tr, Text.literal("— " + place + " —"), W / 2, 22, c);
            }
        }

        // ---- alerts
        if (h.getBoolean("alarm")) {
            boolean on = (now / 500) % 2 == 0;
            String s = "⚠ ПОВІТРЯНА ТРИВОГА ⚠";
            int sw = tr.getWidth(s);
            ctx.fill(W / 2 - sw / 2 - 6, 4, W / 2 + sw / 2 + 6, 17, on ? 0xC0A00000 : 0xC0400000);
            ctx.drawCenteredTextWithShadow(tr, Text.literal(s), W / 2, 7, 0xFFFFFFFF);
        } else if (h.getBoolean("blackout")) {
            ctx.drawCenteredTextWithShadow(tr, Text.literal("⚡ БЛЕКАУТ"), W / 2, 7, 0xFF9AA0A8);
        }

        // ---- toasts (left, under the status panel; newest on top, sliding in from the left)
        int ty = 56;
        var it = ClientState.TOASTS.descendingIterator();
        int shown = 0;
        while (it.hasNext() && shown < 3) {
            ClientState.Toast t = it.next();
            long age = now - t.start();
            if (age > 5000) continue;
            float alpha = Math.min(1, Math.min(age / 200f, (5000 - age) / 600f));
            int a = (int) (alpha * 220);
            if (a < 10) continue;
            List<OrderedText> body = tr.wrapLines(Text.literal(t.body()), 160);
            int th = 13 + body.size() * 10;
            if (ty + th > H - 70) break;
            int tx = 4 - (int) ((1 - Math.min(1, age / 180f)) * 60);
            ctx.fill(tx, ty, tx + 170, ty + th, (a << 24) | 0x101418);
            ctx.fill(tx, ty, tx + 2, ty + th, (Math.min(255, a + 30) << 24) | (t.color() & 0xFFFFFF));
            ctx.drawTextWithShadow(tr, Text.literal(t.title()), tx + 6, ty + 3, (Math.min(255, a + 30) << 24) | (t.color() & 0xFFFFFF));
            int by = ty + 14;
            for (OrderedText l : body) {
                ctx.drawTextWithShadow(tr, l, tx + 6, by, (Math.min(255, a + 30) << 24) | 0xE0E0E0);
                by += 10;
            }
            ty += th + 4;
            shown++;
        }
        ClientState.TOASTS.removeIf(t -> now - t.start() > 5200);

        // ---- full-screen fade (travel)
        if (ClientState.fx.equals("fade")) {
            long dt = now - ClientState.fxStart;
            long total = ClientState.fxTicks * 50L;
            if (dt < total) {
                float f = dt < total / 2 ? dt / (total / 2f) : 1 - (dt - total / 2f) / (total / 2f);
                int a = (int) (255 * MathHelper.clamp(f * 1.4f, 0, 1));
                ctx.fill(0, 0, W, H, a << 24);
            } else ClientState.fx = "";
        }
    }

    /** Draws one tracker box at the top-right; returns the y below it. */
    private static int tracker(DrawContext ctx, TextRenderer tr, int W, int qy, String title, String step, String extra, int accent) {
        int qw = 170, qx = W - qw - 6;
        List<OrderedText> lines = tr.wrapLines(Text.literal(step), qw - 8);
        int qh = 14 + lines.size() * 10 + (extra.isEmpty() ? 0 : 12);
        ctx.fill(qx - 4, qy - 3, qx + qw, qy + qh, 0x90101418);
        ctx.fill(qx - 4, qy - 3, qx + qw, qy - 1, accent);
        ctx.drawTextWithShadow(tr, Text.literal(title), qx, qy + 1, accent);
        int ly = qy + 13;
        for (OrderedText l : lines) {
            ctx.drawTextWithShadow(tr, l, qx + 2, ly, 0xFFE8ECF0);
            ly += 10;
        }
        if (!extra.isEmpty()) ctx.drawTextWithShadow(tr, Text.literal(extra), qx + 2, ly + 1, 0xFF7CFC7C);
        return qy + qh + 3;
    }

    /** "↗ 120 м ▲" towards a block, relative to where the player looks. */
    public static String arrowTo(MinecraftClient mc, int x, int y, int z) {
        double dx = x + 0.5 - mc.player.getX(), dz = z + 0.5 - mc.player.getZ();
        int dist = (int) Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) (MathHelper.atan2(dz, dx) * 180 / Math.PI) - 90f;
        float rel = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
        String[] arrows = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
        int idx = Math.floorMod(Math.round(rel / 45f), 8);
        int dy = (int) (y - mc.player.getY());
        String vert = dist < 24 && Math.abs(dy) > 3 ? (dy > 0 ? " ▲" : " ▼") : "";
        return arrows[idx] + " " + dist + " м" + vert;
    }
}
