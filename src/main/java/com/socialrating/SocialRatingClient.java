package com.socialrating;

import com.socialrating.client.BikeMusicSoundInstance;
import com.socialrating.client.ClientRatingState;
import com.socialrating.client.KolomoyskyRenderer;
import com.socialrating.client.PresidentBikeModel;
import com.socialrating.client.PresidentBikeRenderer;
import com.socialrating.client.SimpleBipedRenderer;
import com.socialrating.client.SlotMachineScreen;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.network.RatingSyncPayload;
import com.socialrating.network.SlotPayloads;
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
import net.minecraft.util.math.Box;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class SocialRatingClient implements ClientModInitializer {
    private static final Map<Integer, BikeMusicSoundInstance> ACTIVE_BIKE_MUSIC = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RatingSyncPayload.PACKET_ID, (payload, context) -> {
            context.client().execute(() -> {
                ClientRatingState.update(payload.rating(), payload.delta(), payload.reason(), payload.animId(), payload.activeLaw(), payload.activeQuest());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SlotPayloads.OpenSlotScreenPayload.PACKET_ID, (payload, context) -> {
            context.client().execute(() -> {
                context.client().setScreen(new SlotMachineScreen(payload.pos()));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SlotPayloads.SlotSpinResultPayload.PACKET_ID, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().currentScreen instanceof SlotMachineScreen screen) {
                    screen.onServerResult(payload.reel1(), payload.reel2(), payload.reel3(), payload.tier(), payload.message());
                }
            });
        });

        EntityRendererRegistry.register(MemeEntities.KOLOMOYSKY, KolomoyskyRenderer::new);
        EntityRendererRegistry.register(MemeEntities.POLICE, ctx -> new SimpleBipedRenderer<>(ctx, "police.png"));
        EntityRendererRegistry.register(MemeEntities.DOCTOR, ctx -> new SimpleBipedRenderer<>(ctx, "doctor.png"));
        EntityRendererRegistry.register(MemeEntities.TCK_OFFICER, ctx -> new SimpleBipedRenderer<>(ctx, "tck_officer.png"));
        EntityModelLayerRegistry.registerModelLayer(PresidentBikeRenderer.MODEL_LAYER, PresidentBikeModel::getTexturedModelData);
        EntityRendererRegistry.register(MemeEntities.PRESIDENT_BIKE, PresidentBikeRenderer::new);
        HudRenderCallback.EVENT.register(this::renderSocialRatingHud);

        // Start/stop looping 3D "Слуга Народа" soundtrack for ANY ridden bicycle nearby (works for all friends in multiplayer!)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) {
                for (BikeMusicSoundInstance inst : ACTIVE_BIKE_MUSIC.values()) {
                    client.getSoundManager().stop(inst);
                }
                ACTIVE_BIKE_MUSIC.clear();
                return;
            }

            Box searchBox = client.player.getBoundingBox().expand(32.0);
            List<PresidentBikeEntity> nearbyBikes = client.world.getEntitiesByClass(
                    PresidentBikeEntity.class, searchBox, b -> b.isAlive() && b.hasPassengers()
            );

            for (PresidentBikeEntity bike : nearbyBikes) {
                int id = bike.getId();
                BikeMusicSoundInstance existing = ACTIVE_BIKE_MUSIC.get(id);
                if (existing == null || existing.isDone() || !client.getSoundManager().isPlaying(existing)) {
                    BikeMusicSoundInstance sound = new BikeMusicSoundInstance(bike);
                    ACTIVE_BIKE_MUSIC.put(id, sound);
                    client.getSoundManager().play(sound);
                }
            }

            Iterator<Map.Entry<Integer, BikeMusicSoundInstance>> it = ACTIVE_BIKE_MUSIC.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<Integer, BikeMusicSoundInstance> entry = it.next();
                BikeMusicSoundInstance inst = entry.getValue();
                if (inst.isDone() || !client.getSoundManager().isPlaying(inst)) {
                    client.getSoundManager().stop(inst);
                    it.remove();
                }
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

        // 1. Sleek Top-Left Social Rating + Active Law + Active Quest Card
        String line1 = "СОЦІАЛЬНИЙ РЕЙТИНГ: " + rating;
        String line2 = "РАНҐ: " + rank;
        String line3 = "ЗАКОН: " + ClientRatingState.getActiveLaw();
        String line4 = "КВЕСТ: " + ClientRatingState.getActiveQuest();
        int boxW = Math.max(Math.max(tr.getWidth(line1), tr.getWidth(line2)), Math.max(tr.getWidth(line3), tr.getWidth(line4))) + 20;
        int boxX = 10;
        int boxY = 10;
        int boxH = 58;

        ctx.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0xBB090D16);
        ctx.fill(boxX, boxY, boxX + 3, boxY + boxH, rankCol);
        ctx.drawTextWithShadow(tr, line1, boxX + 10, boxY + 5, 0xFFF8FAFC);
        ctx.drawTextWithShadow(tr, line2, boxX + 10, boxY + 18, rankCol);
        ctx.drawTextWithShadow(tr, line3, boxX + 10, boxY + 31, 0xFFFACC15);
        ctx.drawTextWithShadow(tr, line4, boxX + 10, boxY + 44, 0xFF38BDF8);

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
