package com.socialrating.client;

import com.socialrating.RpSystem;
import com.socialrating.SocialRatingManager;
import com.socialrating.network.RpPayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Razor-Sharp (ZERO-BLUR!) Interactive Smartphone "Дія / Моно / Робота / Магазин / Таксі" GUI!
 * Opened by right-clicking the Smartphone ("meme_phone").
 */
public class DiiaPhoneScreen extends Screen {
    private static final int TAB_DIIA = 0;
    private static final int TAB_MONO = 1;
    private static final int TAB_JOBS = 2;
    private static final int TAB_SHOP = 3;
    private static final int TAB_MAPS = 4;

    private int activeTab = TAB_DIIA;
    private final String deliveryText;
    private final String cityCoordsText;

    public DiiaPhoneScreen(String deliveryText, String cityCoordsText) {
        super(Text.literal("Смартфон «Дія»"));
        this.deliveryText = deliveryText == null ? "" : deliveryText;
        this.cityCoordsText = cityCoordsText == null ? "" : cityCoordsText;
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearChildren();
        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 296;
        int panelH = 232;
        int left = cx - panelW / 2;
        int top = cy - panelH / 2;

        // Top 5 App Tab Buttons
        String[] tabLabels = {"Дія", "Моно", "Робота", "Магаз", "Карта"};
        int tabW = 54;
        for (int i = 0; i < 5; i++) {
            final int t = i;
            String label = (activeTab == i) ? ("§e[" + tabLabels[i] + "]") : tabLabels[i];
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                this.activeTab = t;
                rebuildButtons();
            }).dimensions(left + 8 + i * (tabW + 3), top + 24, tabW, 18).build());
        }

        int bodyY = top + 54;
        switch (activeTab) {
            case TAB_DIIA -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Адвокат: зняти розшук (200₴/★)"),
                        b -> sendAction(RpSystem.ACT_CLEAR_WANTED_LAWYER, 0))
                        .dimensions(cx - 115, bodyY + 112, 230, 20).build());
            }
            case TAB_MONO -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Покласти +200 ₴"),
                        b -> sendAction(RpSystem.ACT_BANK_DEPOSIT, 200))
                        .dimensions(cx - 122, bodyY + 58, 118, 20).build());
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Зняти -200 ₴"),
                        b -> sendAction(RpSystem.ACT_BANK_WITHDRAW, 200))
                        .dimensions(cx + 4, bodyY + 58, 118, 20).build());
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Купити 1 Смарагд (250 ₴)"),
                        b -> sendAction(RpSystem.ACT_BUY_EMERALD, 1))
                        .dimensions(cx - 122, bodyY + 86, 118, 20).build());
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Продати Смарагд (+200 ₴)"),
                        b -> sendAction(RpSystem.ACT_SELL_EMERALD, 1))
                        .dimensions(cx + 4, bodyY + 86, 118, 20).build());
            }
            case TAB_JOBS -> {
                // 6 Professions grid (2x3)
                int[] profIds = {1, 2, 3, 4, 5, 6};
                String[] shortNames = {"Кур'єр Glovo", "Вело-Таксі", "Поліція", "Медик ВЛК", "Депутат (1300★)", "Хакер"};
                for (int i = 0; i < 6; i++) {
                    final int pid = profIds[i];
                    int col = i % 2;
                    int row = i / 2;
                    this.addDrawableChild(ButtonWidget.builder(Text.literal(shortNames[i]),
                            b -> sendAction(RpSystem.ACT_SET_PROFESSION, pid))
                            .dimensions(cx - 126 + col * 128, bodyY + 26 + row * 24, 124, 20).build());
                }
                this.addDrawableChild(ButtonWidget.builder(Text.literal("📦 Взяти Замовлення"),
                        b -> sendAction(RpSystem.ACT_START_DELIVERY, 0))
                        .dimensions(cx - 126, bodyY + 104, 124, 20).build());
                this.addDrawableChild(ButtonWidget.builder(Text.literal("💵 Забрати Зарплату"),
                        b -> sendAction(RpSystem.ACT_CLAIM_SALARY, 0))
                        .dimensions(cx + 2, bodyY + 104, 124, 20).build());
            }
            case TAB_SHOP -> {
                String[] items = {
                        "2 Жетони (80₴)", "Non-Stop (140₴)",
                        "Павербанк (350₴)", "Лапа Ляпаса (800₴)",
                        "Тапок (950₴)", "Велосипед (1200₴)",
                        "Мегафон (1100₴)", "Ключ Метро-2 (1500₴)"
                };
                for (int i = 0; i < items.length; i++) {
                    final int itemId = i;
                    int col = i % 2;
                    int row = i / 2;
                    this.addDrawableChild(ButtonWidget.builder(Text.literal(items[i]),
                            b -> sendAction(RpSystem.ACT_BUY_SHOP_ITEM, itemId))
                            .dimensions(cx - 132 + col * 134, bodyY + 22 + row * 24, 130, 20).build());
                }
            }
            case TAB_MAPS -> {
                this.addDrawableChild(ButtonWidget.builder(Text.literal("🚕 Таксі → Площа (100 ₴)"),
                        b -> { sendAction(RpSystem.ACT_TAXI_PLAZA, 0); this.close(); })
                        .dimensions(cx - 124, bodyY + 56, 248, 20).build());
                this.addDrawableChild(ButtonWidget.builder(Text.literal("🏠 Таксі → Квартира (100 ₴)"),
                        b -> { sendAction(RpSystem.ACT_TAXI_APARTMENT, 0); this.close(); })
                        .dimensions(cx - 124, bodyY + 82, 248, 20).build());
                this.addDrawableChild(ButtonWidget.builder(Text.literal("🎵 Крутнути ТікТок-Рулетку!"),
                        b -> { sendAction(RpSystem.ACT_SPIN_TIKTOK, 0); this.close(); })
                        .dimensions(cx - 124, bodyY + 108, 248, 20).build());
            }
        }

        // Bottom Close Button
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрити телефон"), b -> this.close())
                .dimensions(cx - 58, top + panelH - 26, 116, 18).build());
    }

    private void sendAction(int action, int param) {
        ClientPlayNetworking.send(new RpPayloads.RpActionPayload(action, param));
    }

    /**
     * ZERO-BLUR override for Minecraft 1.21.1!
     */
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0x9904070E);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 296;
        int panelH = 232;
        int left = cx - panelW / 2;
        int top = cy - panelH / 2;

        // Sleek Smartphone Bezel + Screen
        ctx.fill(left - 3, top - 3, left + panelW + 3, top + panelH + 3, 0xFF38BDF8);
        ctx.fill(left, top, left + panelW, top + panelH, 0xFF0B1120);
        // Status Bar
        ctx.fill(left, top, left + panelW, top + 18, 0xFF111827);
        ctx.drawTextWithShadow(this.textRenderer, "§b§lДІЯ OS 6.0", left + 8, top + 5, 0xFF38BDF8);
        ctx.drawTextWithShadow(this.textRenderer, "§6" + ClientRatingState.getUah() + " ₴ §7| §e⚡" + ClientRatingState.getEnergy() + "%", left + panelW - 106, top + 5, 0xFFFACC15);

        int bodyY = top + 52;
        int profIdx = Math.max(0, Math.min(RpSystem.PROF_NAMES.length - 1, ClientRatingState.getProfessionId()));

        switch (activeTab) {
            case TAB_DIIA -> {
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§f§lЕЛЕКТРОННИЙ ПАСПОРТ ГРОМАДЯНИНА", cx, bodyY, 0xFFFFFFFF);
                ctx.drawTextWithShadow(this.textRenderer, "Рейтинг: §e" + ClientRatingState.getRating() + " §7(" + SocialRatingManager.rankName(ClientRatingState.getRating()) + ")", left + 16, bodyY + 18, 0xFFF8FAFC);
                ctx.drawTextWithShadow(this.textRenderer, "Професія: §b" + RpSystem.PROF_NAMES[profIdx], left + 16, bodyY + 32, 0xFFE2E8F0);
                int w = ClientRatingState.getWantedStars();
                String stars = (w == 0) ? "§aЧистий (0★)" : ("§c" + "★".repeat(w) + "☆".repeat(5 - w));
                ctx.drawTextWithShadow(this.textRenderer, "Розшук: " + stars, left + 16, bodyY + 46, 0xFFF8FAFC);
                ctx.drawTextWithShadow(this.textRenderer, "Переможені Боси: §6" + ClientRatingState.getDefeatedBossesCount() + " / 4", left + 16, bodyY + 60, 0xFFFACC15);
                ctx.drawTextWithShadow(this.textRenderer, "Сюжет: §3" + ClientRatingState.getActiveQuest(), left + 16, bodyY + 76, 0xFF38BDF8);
                ctx.drawTextWithShadow(this.textRenderer, "Енергія: §e" + ClientRatingState.getEnergy() + "%", left + 16, bodyY + 92, 0xFFFACC15);
                // Energy Progress Bar
                int barX = left + 95;
                int barW = 175;
                ctx.fill(barX, bodyY + 93, barX + barW, bodyY + 101, 0xFF1E293B);
                int fillW = (barW * Math.max(0, Math.min(100, ClientRatingState.getEnergy()))) / 100;
                int eCol = ClientRatingState.getEnergy() > 30 ? 0xFF10B981 : 0xFFEF4444;
                ctx.fill(barX, bodyY + 93, barX + fillW, bodyY + 101, eCol);
            }
            case TAB_MONO -> {
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§f§l💳 MONOBANK — ВАШІ ФІНАНСИ", cx, bodyY, 0xFFFFFFFF);
                ctx.drawTextWithShadow(this.textRenderer, "Готівка в гаманці: §6" + ClientRatingState.getUah() + " ₴", left + 22, bodyY + 18, 0xFFFACC15);
                ctx.drawTextWithShadow(this.textRenderer, "Депозит у банку (+5%): §a" + ClientRatingState.getBankUah() + " ₴", left + 22, bodyY + 34, 0xFF34D399);
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§7Переказати другу: /rp pay <нік> <сума>", cx, bodyY + 118, 0xFF94A3B8);
            }
            case TAB_JOBS -> {
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§b§l💼 БІРЖА ПРАЦІ — ОБЕРИ ПРОФЕСІЮ", cx, bodyY, 0xFF38BDF8);
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§7Поточна: §e" + RpSystem.PROF_NAMES[profIdx] + " §7| §f" + trim(deliveryText, 38), cx, bodyY + 12, 0xFFE2E8F0);
            }
            case TAB_SHOP -> {
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§a§l🛒 ІНТЕРНЕТ-МАГАЗИН (БАЛАНС: " + ClientRatingState.getUah() + " ₴)", cx, bodyY + 4, 0xFF34D399);
            }
            case TAB_MAPS -> {
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§e§l🗺 НАВІГАТОР МІСТА ТА СЕРВІСИ", cx, bodyY, 0xFFFACC15);
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§f" + trim(cityCoordsText, 46), cx, bodyY + 16, 0xFFE2E8F0);
                ctx.drawCenteredTextWithShadow(this.textRenderer, "§7" + trim(deliveryText, 46), cx, bodyY + 32, 0xFF38BDF8);
            }
        }

        // Render widgets cleanly without blur!
        for (var child : this.children()) {
            if (child instanceof Drawable d) {
                d.render(ctx, mouseX, mouseY, delta);
            }
        }
    }

    private static String trim(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
