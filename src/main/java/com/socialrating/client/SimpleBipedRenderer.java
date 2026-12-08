package com.socialrating.client;

import com.socialrating.SocialRatingMod;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

public class SimpleBipedRenderer<T extends MobEntity> extends BipedEntityRenderer<T, BipedEntityModel<T>> {
    private final Identifier texture;

    public SimpleBipedRenderer(EntityRendererFactory.Context ctx, String textureName) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
        this.texture = Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/" + textureName);
    }

    @Override
    public Identifier getTexture(T entity) {
        return this.texture;
    }
}
