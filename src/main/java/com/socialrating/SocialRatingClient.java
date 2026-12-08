package com.socialrating;

import com.socialrating.client.BikeMusicSoundInstance;
import com.socialrating.client.ClientRatingState;
import com.socialrating.client.KolomoyskyRenderer;
import com.socialrating.client.PresidentBikeModel;
import com.socialrating.client.PresidentBikeRenderer;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.network.RatingSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class SocialRatingClient implements ClientModInitializer {
    private static BikeMusicSoundInstance activeBikeMusic = null;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RatingSyncPayload.PACKET_ID, (payload, context) -> {
            context.client().execute(() -> {
                ClientRatingState.update(payload.rating(), payload.delta(), payload.reason(), payload.animId());
            });
        });

        EntityRendererRegistry.register(MemeEntities.KOLOMOYSKY, KolomoyskyRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(PresidentBikeRenderer.MODEL_LAYER, PresidentBikeModel::getTexturedModelData);
        EntityRendererRegistry.register(MemeEntities.PRESIDENT_BIKE, PresidentBikeRenderer::new);
        HudRenderCallback.EVENT.register(this::renderSocialRatingHud);

        // Start/stop looping "Слуга Народа" soundtrack automatically while riding the bike!
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.player.getVehicle() instanceof PresidentBikeEntity) {
                if (activeBikeMusic == null || activeBikeMusic.isDone() || !client.getSoundManager().isPlaying(activeBikeMusic)) {
                    activeBikeMusic = new BikeMusicSoundInstance(client.player);
                    client.getSoundManager().play(activeBikeMusic);
                }
            } else if (activeBikeMusic != null) {
                client.getSoundManager().stop(activeBikeMusic);
                activeBikeMusic = null;
            }
        });
    }

    private void renderSocialRatingHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        TextRenderer tr = client.textRenderer;
        int rating = ClientRatingState.getRating();
        String rank = SocialRatingManager.rankName(rating);
        int rankCol = SocialRatingManager.rankColor(rating);

        // 1. Sleek Top-Left Social Rating Card
        String line1 = "СОЦІАЛЬНИЙ РЕЙТИНГ: " + rating;
        String line2 = "РАНҐ: " + rank;
        int boxW = Math.max(tr.getWidth(line1), tr.getWidth(line2)) + 20;
        int boxX = 10;
        int boxY = 10;
        int boxH = 34;

        ctx.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xBB090D16);
        ctx.fill(boxX, boxY, boxX + 3, boxY + boxH, rankCol);
        ctx.drawTextWithShadow(tr, line1, boxX + 10, boxY + 6, 0xFFF8FAFC);
        ctx.drawTextWithShadow(tr, line2, boxX + 10, boxY + 19, rankCol);

        // 2. Dramatic Meme Popup Banner (+/- RATING) at Top-Center!
        float pop = ClientRatingState.getPopupProgress();
        if (pop >= 0.0f && pop <= 1.0f) {
            int delta = ClientRatingState.getLastDelta();
            String reason = ClientRatingState.getLastReason();
            if (delta != 0 || !reason.isEmpty()) {
                int sw = ctx.getScaledWindowWidth();
                int yOffset = (int) (Math.sin(Math.min(1.0, pop * 5.0) * Math.PI * 0.5) * 14.0);
                int centerY = 14 + yOffset;

                String title = delta > 0
                        ? ("+" + delta + " СОЦІАЛЬНОГО РЕЙТИНГУ!")
                        : (delta < 0 ? (delta + " СОЦІАЛЬНОГО РЕЙТИНГУ!") : "СОЦІАЛЬНИЙ РЕЙТИНГ");
                int bannerCol = delta > 0 ? 0xFF10B981 : (delta < 0 ? 0xFFEF4444 : 0xFF38BDF8);

                int w1 = tr.getWidth(title);
                int w2 = tr.getWidth(reason);
                int bw = Math.max(w1, w2) + 28;
                int bx = (sw - bw) / 2;
                int bh = reason.isEmpty() ? 22 : 34;

                ctx.fill(bx, centerY, bx + bw, centerY + bh, 0xCC0D111A);
                ctx.fill(bx, centerY, bx + bw, centerY + 2, bannerCol);
                ctx.drawCenteredTextWithShadow(tr, title, sw / 2, centerY + 6, bannerCol);
                if (!reason.isEmpty()) {
                    ctx.drawCenteredTextWithShadow(tr, reason, sw / 2, centerY + 19, 0xFFE2E8F0);
                }
            }
        }
    }
}
