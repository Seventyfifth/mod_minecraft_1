package com.socialrating.client;

import com.socialrating.SocialRatingMod;
import com.socialrating.entity.PresidentBikeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class PresidentBikeRenderer extends MobEntityRenderer<PresidentBikeEntity, PresidentBikeModel> {
    public static final EntityModelLayer MODEL_LAYER =
            new EntityModelLayer(Identifier.of(SocialRatingMod.MOD_ID, "president_bike"), "main");
    private static final Identifier TEXTURE =
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/president_bike.png");

    public PresidentBikeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new PresidentBikeModel(ctx.getPart(MODEL_LAYER)), 0.65f);
    }

    @Override
    public Identifier getTexture(PresidentBikeEntity entity) {
        return TEXTURE;
    }
}
