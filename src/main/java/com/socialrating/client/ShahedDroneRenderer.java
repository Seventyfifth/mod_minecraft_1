package com.socialrating.client;

import com.socialrating.SocialRatingMod;
import com.socialrating.entity.ShahedDroneEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class ShahedDroneRenderer extends MobEntityRenderer<ShahedDroneEntity, ShahedDroneModel> {
    public static final EntityModelLayer MODEL_LAYER =
            new EntityModelLayer(Identifier.of(SocialRatingMod.MOD_ID, "shahed_drone"), "main");
    private static final Identifier TEXTURE =
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/shahed_drone.png");

    public ShahedDroneRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new ShahedDroneModel(ctx.getPart(MODEL_LAYER)), 0.8f);
    }

    @Override
    protected void scale(ShahedDroneEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(1.65f, 1.65f, 1.65f);
    }

    @Override
    public Identifier getTexture(ShahedDroneEntity entity) {
        return TEXTURE;
    }
}
