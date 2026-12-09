package com.socialrating.client.render;

import com.socialrating.SocialRatingMod;
import com.socialrating.client.ClientState;
import com.socialrating.npc.CityNpcEntity;
import com.socialrating.npc.SkinHolder;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Player-model renderer for NPCs, thugs and bosses, with per-entity wide/slim skins and quest markers. */
public class HumanoidRenderer<T extends MobEntity> extends BipedEntityRenderer<T, PlayerEntityModel<T>> {
    private final PlayerEntityModel<T> wide, slim;
    private static final Map<String, Identifier> TEX = new HashMap<>();

    public HumanoidRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new PlayerEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER), false), 0.5f);
        this.wide = this.model;
        this.slim = new PlayerEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_SLIM), true);
        this.addFeature(new ArmorFeatureRenderer<>(this,
                new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_INNER_ARMOR)),
                new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)),
                ctx.getModelManager()));
    }

    @Override
    public Identifier getTexture(T entity) {
        String skin = entity instanceof SkinHolder s ? s.skinName() : "citizen_0";
        return TEX.computeIfAbsent(skin, k -> SocialRatingMod.id("textures/entity/npc/" + k + ".png"));
    }

    @Override
    public void render(T entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vcp, int light) {
        this.model = entity instanceof SkinHolder s && s.slimSkin() ? slim : wide;
        super.render(entity, yaw, tickDelta, matrices, vcp, light);
        if (entity instanceof CityNpcEntity npc) {
            char m = ClientState.marker(npc.npcId());
            if (m != 0) {
                matrices.push();
                matrices.translate(0, 0.45, 0);
                this.renderLabelIfPresent(entity, Text.literal(m == '?' ? "§a§l?" : "§e§l!"), matrices, vcp, light, tickDelta);
                matrices.pop();
            }
        }
    }

    @Override
    protected void scale(T entity, MatrixStack matrices, float amount) {
        float s = entity instanceof SkinHolder h ? h.renderScale() : 1f;
        matrices.scale(0.9375f * s, 0.9375f * s, 0.9375f * s);
    }
}
