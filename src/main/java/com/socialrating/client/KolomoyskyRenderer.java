package com.socialrating.client;

import com.socialrating.SocialRatingMod;
import com.socialrating.entity.KolomoyskyEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class KolomoyskyRenderer extends BipedEntityRenderer<KolomoyskyEntity, BipedEntityModel<KolomoyskyEntity>> {
    private static final Identifier TEXTURE = Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/kolomoysky.png");

    public KolomoyskyRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
    }

    @Override
    public Identifier getTexture(KolomoyskyEntity entity) {
        return TEXTURE;
    }
}
