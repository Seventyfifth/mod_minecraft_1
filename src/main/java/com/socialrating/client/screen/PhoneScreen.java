package com.socialrating.client.screen;

import com.socialrating.client.ClientState;
import com.socialrating.world.CityLayout;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** The "Дія" smartphone. Data comes from the server on every open/refresh. */
public class PhoneScreen extends SrScreen {
    private final NbtCompound d;
    private String tab;
    private int scroll = 0;
    private static final String[][] TABS = {{"profile", "Я"}, {"quests", "Квести"}, {"job", "Робота"}, {"bank", "Банк"}, {"map", "Карта"}};

    public PhoneScreen(NbtCompound data) {
        super("Дія");
        this.d = data;
        this.tab = data.getString("tab");
        if (tab.isEmpty()) tab = "profile";
    }

    private int px() { return width / 2 - 110; }

    private int py() { return height / 2 - 130; }

    @Override
    protected void init() {
        clearChildren();
        int x = px(), y = py();
        for (int i = 0; i < TABS.length; i++) {
            String id = TABS[i][0];
            button((tab.equals(id) ? "§e" : "") + TABS[i][1], x + 6 + i * 42, y + 232, 40, 18, b -> { tab = id; scroll = 0; init(); });
        }
        int bx = x + 14, by = y + 150;
        switch (tab) {
            case "job" -> {
                if (d.getBoolean("hasOrder")) button("§cСкасувати", bx, by + 34, 94, 18, b -> act("cancel", ""));
                else button("Взяти замовлення", bx, by + 34, 94, 18, b -> act("order", ""));
                button("Зарплата", bx + 98, by + 34, 94, 18, b -> act("salary", ""));
                if (d.getBoolean("registered")) {
                    NbtList jobs = d.getList("jobs", NbtElement.COMPOUND_TYPE);
                    for (int i = 0; i < jobs.size(); i++) {
                        NbtCompound j = jobs.getCompound(i);
                        String id = j.getString("id");
                        boolean cur = id.equals(d.getString("job"));
                        button((cur ? "§a✔ " : "") + j.getString("title"), bx + (i % 2) * 98, y + 58 + (i / 2) * 20, 94, 18, b -> act("job", id));
                    }
                }
            }
            case "bank" -> {
                button("+100", bx, by, 46, 18, b -> act("deposit", "100"));
                button("+500", bx + 49, by, 46, 18, b -> act("deposit", "500"));
                button("+усе", bx + 98, by, 46, 18, b -> act("deposit", "all"));
                button("-100", bx, by + 22, 46, 18, b -> act("withdraw", "100"));
                button("-500", bx + 49, by + 22, 46, 18, b -> act("withdraw", "500"));
                button("-усе", bx + 98, by + 22, 46, 18, b -> act("withdraw", "all"));
                if (d.getInt("debt") > 0) button("Погасити борг", bx, by + 48, 192, 18, b -> act("repay", ""));
            }
            case "profile" -> button("Таксі «Шансон»", bx, by + 48, 192, 18, b -> act("taxi", ""));
            case "quests" -> {
                NbtList q = d.getList("quests", NbtElement.COMPOUND_TYPE);
                for (int i = 0; i < q.size() && i < 5; i++) {
                    int idx = i + scroll;
                    if (idx >= q.size()) break;
                    String id = q.getCompound(idx).getString("id");
                    if (!id.equals(d.getString("tracked")))
                        button("◎", x + 192, y + 30 + i * 38, 14, 14, b -> act("track", id));
                }
            }
            default -> {}
        }
    }

    private void act(String a, String v) {
        NbtCompound n = new NbtCompound();
        n.putString("a", a);
        n.putString("v", v);
        send("phone", n);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        int max = Math.max(0, d.getList("quests", NbtElement.COMPOUND_TYPE).size() - 5);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(v)));
        init();
        return true;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int x = px(), y = py();
        // phone body
        ctx.fill(x - 4, y - 4, x + 224, y + 260, 0xFF0B0D10);
        ctx.fill(x, y, x + 220, y + 256, 0xFF1A1F26);
        ctx.fill(x + 86, y + 3, x + 134, y + 7, 0xFF0B0D10);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Дія"), x + 8, y + 10, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("₴ " + d.getInt("uah")), x + 212 - textRenderer.getWidth("₴ " + d.getInt("uah")), y + 10, 0xFFFFD34E);
        ctx.fill(x + 6, y + 22, x + 214, y + 23, 0x30FFFFFF);
        int tx = x + 12, ty = y + 30;
        switch (tab) {
            case "profile" -> {
                int c = 0xFF000000 | d.getInt("tierColor");
                ctx.drawTextWithShadow(textRenderer, Text.literal("Соціальний рейтинг"), tx, ty, 0xFF8FA0B0);
                ctx.drawTextWithShadow(textRenderer, Text.literal("★ " + d.getInt("rating") + "  " + d.getString("tier")), tx, ty + 12, c);
                ctx.fill(tx, ty + 24, tx + 196, ty + 27, 0xFF2A2F36);
                ctx.fill(tx, ty + 24, tx + (int) (196 * Math.min(1, d.getInt("rating") / 3000f)), ty + 27, c);
                line(ctx, tx, ty + 36, "Готівка", d.getInt("uah") + " ₴", 0xFFFFD34E);
                line(ctx, tx, ty + 48, "Рахунок", d.getInt("bank") + " ₴", 0xFFE8ECF0);
                if (d.getInt("debt") > 0) line(ctx, tx, ty + 60, "Борг МФО", d.getInt("debt") + " ₴", 0xFFFF6060);
                line(ctx, tx, ty + 72, "Розшук", d.getInt("wanted") == 0 ? "чистий" : "★".repeat(d.getInt("wanted")), d.getInt("wanted") == 0 ? 0xFF7CFC7C : 0xFFFF4040);
                line(ctx, tx, ty + 84, "Робота", d.getString("jobTitle") + (d.getString("job").equals("none") ? "" : " (рів. " + d.getInt("jobLevel") + ")"), 0xFFE8ECF0);
                line(ctx, tx, ty + 96, "Квестів виконано", String.valueOf(d.getInt("doneCount")), 0xFFE8ECF0);
                line(ctx, tx, ty + 108, "Босів переможено", d.getInt("bosses") + " / 9", 0xFFE8ECF0);
                line(ctx, tx, ty + 120, "Відкрито місць", d.getInt("places") + " / 39", 0xFFE8ECF0);
                wrap(ctx, "Закон дня: " + d.getString("law"), tx, ty + 136, 196, 0xFFFFD34E);
            }
            case "quests" -> {
                NbtList q = d.getList("quests", NbtElement.COMPOUND_TYPE);
                if (q.isEmpty()) ctx.drawTextWithShadow(textRenderer, Text.literal("Немає активних квестів"), tx, ty, 0xFF8FA0B0);
                for (int i = 0; i < 5; i++) {
                    int idx = i + scroll;
                    if (idx >= q.size()) break;
                    NbtCompound e = q.getCompound(idx);
                    boolean main = e.getBoolean("main");
                    boolean tracked = e.getString("id").equals(d.getString("tracked"));
                    int yy = ty + i * 38;
                    ctx.fill(tx - 4, yy - 2, tx + 200, yy + 35, tracked ? 0x40FFD34E : 0x20FFFFFF);
                    String head = (main ? "Акт " + e.getInt("act") + " · " : "") + e.getString("title");
                    ctx.drawTextWithShadow(textRenderer, Text.literal(head), tx, yy, main ? 0xFFFFD34E : 0xFF55D6FF);
                    ctx.drawTextWithShadow(textRenderer, Text.literal(e.getInt("stepN") + "/" + e.getInt("steps")), tx + 176 - textRenderer.getWidth(e.getInt("stepN") + "/" + e.getInt("steps")), yy, 0xFF8FA0B0);
                    wrap(ctx, e.getString("step"), tx, yy + 11, 178, 0xFFE8ECF0);
                }
                if (q.size() > 5) ctx.drawTextWithShadow(textRenderer, Text.literal("↕ прокрутка"), tx, ty + 192, 0xFF8FA0B0);
            }
            case "job" -> {
                ctx.drawTextWithShadow(textRenderer, Text.literal(d.getString("jobTitle") + (d.getString("job").equals("none") ? "" : " · рівень " + d.getInt("jobLevel"))), tx, ty, 0xFFFFD34E);
                if (!d.getBoolean("registered")) wrap(ctx, "Щоб влаштуватися на роботу, зареєструйся в центрі «Дія».", tx, ty + 14, 196, 0xFF8FA0B0);
                else ctx.drawTextWithShadow(textRenderer, Text.literal("Змінити професію:"), tx, ty + 16, 0xFF8FA0B0);
                wrap(ctx, "Замовлення: " + d.getString("order"), tx, py() + 128, 196, 0xFFE8ECF0);
                int s = d.getInt("salaryIn");
                ctx.drawTextWithShadow(textRenderer, Text.literal(s == 0 ? "Зарплата готова!" : "Зарплата через " + (s / 60) + ":" + String.format("%02d", s % 60)), tx, py() + 206, s == 0 ? 0xFF7CFC7C : 0xFF8FA0B0);
            }
            case "bank" -> {
                ctx.drawTextWithShadow(textRenderer, Text.literal("ПриватБанк · Моно"), tx, ty, 0xFF7CFC7C);
                line(ctx, tx, ty + 18, "Готівка", d.getInt("uah") + " ₴", 0xFFFFD34E);
                line(ctx, tx, ty + 30, "Депозит", d.getInt("bank") + " ₴", 0xFFE8ECF0);
                line(ctx, tx, ty + 42, "Борг", d.getInt("debt") + " ₴", d.getInt("debt") > 0 ? 0xFFFF6060 : 0xFF8FA0B0);
                wrap(ctx, "Депозит: +2% кожні 20 хвилин. Гроші на рахунку не забирають колектори й податкова.", tx, ty + 60, 196, 0xFF8FA0B0);
                ctx.drawTextWithShadow(textRenderer, Text.literal("Поповнити / зняти:"), tx, py() + 138, 0xFF8FA0B0);
            }
            case "map" -> drawMap(ctx, mouseX, mouseY);
            default -> {}
        }
    }

    // ------------------------------------------------------------------ city map

    private static int districtColor(CityLayout.District d) {
        return switch (d) {
            case CENTER -> 0xFFB8A070; case PODIL -> 0xFFA88A6A; case PECHERSK -> 0xFF8FA0B4; case OBOLON -> 0xFF8098C0;
            case MIXED -> 0xFF9A928A; case PRIVATE -> 0xFF84AC74; case TROYESHCHYNA -> 0xFF8C8CA4; case LEFTBANK -> 0xFF94A08C;
            case DARNYTSIA -> 0xFFA4947C; case INDUSTRIAL -> 0xFF76766E; case FOREST -> 0xFF3E7A32; case RAILWAY -> 0xFF5E5656;
            case RIVER -> 0xFF2E6AB8; default -> 0xFF4A5E40;
        };
    }

    private void drawMap(DrawContext ctx, int mouseX, int mouseY) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int cells = CityLayout.MAX - CityLayout.MIN + 1, cs = 11;
        int ox = px() + 22, oy = py() + 38;
        ctx.drawTextWithShadow(textRenderer, Text.literal("Карта Києва"), px() + 14, py() + 27, 0xFFFFFFFF);
        ctx.fill(ox - 2, oy - 2, ox + cells * cs + 2, oy + cells * cs + 2, 0xFF2A2F36);
        String hover = null;
        for (int cx = CityLayout.MIN; cx <= CityLayout.MAX; cx++)
            for (int cz = CityLayout.MIN; cz <= CityLayout.MAX; cz++) {
                int x0 = ox + (cx - CityLayout.MIN) * cs, y0 = oy + (cz - CityLayout.MIN) * cs;
                CityLayout.District dd = CityLayout.inCity(cx, cz) ? CityLayout.district(cx, cz) : CityLayout.District.OUTSIDE;
                ctx.fill(x0 + 1, y0 + 1, x0 + cs, y0 + cs, districtColor(dd));
                if (mouseX >= x0 && mouseX < x0 + cs && mouseY >= y0 && mouseY < y0 + cs) {
                    CityLayout.Landmark lm = CityLayout.landmarkAt(cx, cz);
                    hover = lm != null ? lm.title() + " · " + dd.title : dd.title;
                }
            }
        for (CityLayout.Landmark lm : CityLayout.LANDMARKS.values()) {
            int x0 = ox + (lm.cx() - CityLayout.MIN) * cs, y0 = oy + (lm.cz() - CityLayout.MIN) * cs;
            int x1 = x0 + lm.w() * cs, y1 = y0 + lm.h() * cs;
            ctx.fill(x0 + 2, y0 + 2, x1 - 1, y1 - 1, 0xC0EDE4C8);
            ctx.fill(x0 + 2, y0 + 2, x1 - 1, y0 + 3, 0xFFFFD34E);
        }
        // targets and the player
        NbtCompound h = ClientState.hud;
        if (h.contains("tx")) marker(ctx, ox, oy, cs, h.getInt("tx"), h.getInt("tz"), "◆", 0xFFFFD34E);
        if (h.contains("ox")) marker(ctx, ox, oy, cs, h.getInt("ox"), h.getInt("oz"), "⚑", 0xFF2EE06A);
        if (mc.player != null) {
            int[] pp = toMap(ox, oy, cs, mc.player.getX(), mc.player.getZ());
            double yaw = Math.toRadians(mc.player.getYaw());
            int fx = pp[0] - (int) Math.round(Math.sin(yaw) * 5), fy = pp[1] + (int) Math.round(Math.cos(yaw) * 5);
            ctx.fill(Math.min(pp[0], fx), Math.min(pp[1], fy), Math.max(pp[0], fx) + 1, Math.max(pp[1], fy) + 1, 0xFFFFFFFF);
            ctx.fill(pp[0] - 2, pp[1] - 2, pp[0] + 3, pp[1] + 3, 0xFF000000);
            ctx.fill(pp[0] - 1, pp[1] - 1, pp[0] + 2, pp[1] + 2, 0xFFFF4040);
        }
        ctx.drawTextWithShadow(textRenderer, Text.literal("§c●§r ти  §e◆§r квест  §a⚑§r робота"), ox, oy + cells * cs + 5, 0xFFB0B8C0);
        if (hover != null) ctx.drawTooltip(textRenderer, Text.literal(hover), mouseX, mouseY);
    }

    private static int[] toMap(int ox, int oy, int cs, double x, double z) {
        int cells = CityLayout.MAX - CityLayout.MIN + 1;
        int mx = ox + (int) ((x - CityLayout.MIN * CityLayout.CELL) * cs / CityLayout.CELL);
        int my = oy + (int) ((z - CityLayout.MIN * CityLayout.CELL) * cs / CityLayout.CELL);
        return new int[]{Math.max(ox, Math.min(ox + cells * cs - 1, mx)), Math.max(oy, Math.min(oy + cells * cs - 1, my))};
    }

    private void marker(DrawContext ctx, int ox, int oy, int cs, int x, int z, String icon, int color) {
        int[] p = toMap(ox, oy, cs, x, z);
        ctx.fill(p[0] - 4, p[1] - 5, p[0] + 5, p[1] + 5, 0xC0000000);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(icon), p[0] + 1, p[1] - 4, color);
    }

    private void line(DrawContext ctx, int x, int y, String k, String v, int c) {
        ctx.drawTextWithShadow(textRenderer, Text.literal(k), x, y, 0xFF8FA0B0);
        ctx.drawTextWithShadow(textRenderer, Text.literal(v), x + 196 - textRenderer.getWidth(v), y, c);
    }

    private void wrap(DrawContext ctx, String s, int x, int y, int w, int c) {
        for (OrderedText l : textRenderer.wrapLines(Text.literal(s), w)) {
            ctx.drawTextWithShadow(textRenderer, l, x, y, c);
            y += 10;
        }
    }
}
