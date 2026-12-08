package com.socialrating.client;

import com.socialrating.SocialRatingMod;
import com.socialrating.entity.BallisticMissileEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class BallisticMissileRenderer extends MobEntityRenderer<BallisticMissileEntity, BallisticMissileModel> {
    public static final EntityModelLayer MODEL_LAYER =
            new EntityModelLayer(Identifier.of(SocialRatingMod.MOD_ID, "ballistic_missile"), "main");
    private static final Identifier TEXTURE =
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/ballistic_missile.png");

    public BallisticMissileRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BallisticMissileModel(ctx.getPart(MODEL_LAYER)), 0.7f);
    }

    @Override
    protected void scale(BallisticMissileEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(1.85f, 1.85f, 1.85f);
    }

    @Override
    public Identifier getTexture(BallisticMissileEntity entity) {
        return TEXTURE;
    }
}
