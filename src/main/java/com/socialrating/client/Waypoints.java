package com.socialrating.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/**
 * Floating waypoint markers for the tracked quest (gold) and the active job order (green):
 * a label with the distance that is always visible (through walls), and a light column when close.
 */
public final class Waypoints {
    private Waypoints() {}

    public static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(Waypoints::render);
        ClientTickEvents.END_CLIENT_TICK.register(Waypoints::tick);
    }

    private static Vec3d quest() {
        NbtCompound h = ClientState.hud;
        return h.contains("tx") ? new Vec3d(h.getInt("tx") + 0.5, h.getInt("ty"), h.getInt("tz") + 0.5) : null;
    }

    private static Vec3d order() {
        NbtCompound h = ClientState.hud;
        return h.contains("ox") ? new Vec3d(h.getInt("ox") + 0.5, h.getInt("oy"), h.getInt("oz") + 0.5) : null;
    }

    private static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || ctx.matrixStack() == null || ctx.consumers() == null) return;
        Vec3d q = quest(), o = order();
        if (q != null) label(ctx, mc, q, "◆", 0xFFFFD34E);
        if (o != null) label(ctx, mc, o, "⚑", 0xFF7CFC7C);
        if (ctx.consumers() instanceof VertexConsumerProvider.Immediate im) im.draw();
    }

    private static void label(WorldRenderContext ctx, MinecraftClient mc, Vec3d target, String icon, int color) {
        Camera cam = ctx.camera();
        Vec3d cp = cam.getPos();
        Vec3d t = target.add(0, 2.6, 0);
        Vec3d dir = t.subtract(cp);
        double dist = dir.length();
        if (dist < 4) return;
        // draw far targets at a fixed distance in their direction, so the label keeps a readable size
        double shown = Math.min(dist, 24);
        Vec3d p = dir.multiply(shown / dist);
        int flat = (int) Math.sqrt((target.x - mc.player.getX()) * (target.x - mc.player.getX()) + (target.z - mc.player.getZ()) * (target.z - mc.player.getZ()));
        String s = icon + " " + flat + " м";
        MatrixStack m = ctx.matrixStack();
        m.push();
        m.translate(p.x, p.y, p.z);
        m.multiply(cam.getRotation());
        float scale = (float) (0.0042 * shown);
        m.scale(scale, -scale, scale);
        TextRenderer tr = mc.textRenderer;
        float x = -tr.getWidth(s) / 2f;
        tr.draw(Text.literal(s), x, 0, color, false, m.peek().getPositionMatrix(), ctx.consumers(),
                TextRenderer.TextLayerType.SEE_THROUGH, 0x60000000, 0xF000F0);
        tr.draw(Text.literal("▼"), -tr.getWidth("▼") / 2f, 9, color, false, m.peek().getPositionMatrix(), ctx.consumers(),
                TextRenderer.TextLayerType.SEE_THROUGH, 0, 0xF000F0);
        m.pop();
    }

    private static int ticks = 0;

    private static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.isPaused()) return;
        if (++ticks % 3 != 0) return;
        column(mc, quest(), 0);
        column(mc, order(), 1);
    }

    private static void column(MinecraftClient mc, Vec3d t, int kind) {
        if (t == null) return;
        double dx = t.x - mc.player.getX(), dz = t.z - mc.player.getZ();
        if (dx * dx + dz * dz > 64 * 64) return;
        for (int i = 0; i < 3; i++) {
            double y = t.y + mc.world.random.nextDouble() * 14;
            mc.world.addImportantParticle(kind == 0 ? ParticleTypes.END_ROD : ParticleTypes.HAPPY_VILLAGER,
                    t.x + (mc.world.random.nextDouble() - 0.5) * 0.4, y, t.z + (mc.world.random.nextDouble() - 0.5) * 0.4, 0, 0.04, 0);
        }
    }
}
