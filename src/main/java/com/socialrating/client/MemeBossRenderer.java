package com.socialrating.client;

import com.socialrating.SocialRatingMod;
import com.socialrating.entity.MemeBossEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * Custom 64x64 Biped Renderer for all 4 Multi-Phase RP Bosses (scaled imposing!).
 */
public class MemeBossRenderer extends BipedEntityRenderer<MemeBossEntity, BipedEntityModel<MemeBossEntity>> {
    private static final Identifier[] TEXTURES = {
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/boss_tax.png"),
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/boss_baron.png"),
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/boss_blackout.png"),
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/boss_bureaucrat.png")
    };

    public MemeBossRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.65f);
    }

    @Override
    protected void scale(MemeBossEntity entity, MatrixStack matrices, float amount) {
        float s = (entity.getBossType() == MemeBossEntity.BOSS_BUREAUCRAT) ? 1.32f : 1.22f;
        matrices.scale(s, s, s);
    }

    @Override
    public Identifier getTexture(MemeBossEntity entity) {
        int idx = Math.max(0, Math.min(TEXTURES.length - 1, entity.getBossType()));
        return TEXTURES[idx];
    }
}
