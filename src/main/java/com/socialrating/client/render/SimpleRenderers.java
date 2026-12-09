package com.socialrating.client.render;

import com.socialrating.SocialRatingMod;
import com.socialrating.mob.BikeEntity;
import com.socialrating.mob.MissileEntity;
import com.socialrating.mob.ShahedEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class SimpleRenderers {
    private SimpleRenderers() {}

    public static class Shahed extends MobEntityRenderer<ShahedEntity, Models.ShahedModel> {
        private static final Identifier TEX = SocialRatingMod.id("textures/entity/shahed.png");
        private static final Identifier TEX_MOTHER = SocialRatingMod.id("textures/entity/shahed_mother.png");

        public Shahed(EntityRendererFactory.Context ctx) {
            super(ctx, new Models.ShahedModel(ctx.getPart(Models.SHAHED)), 0.8f);
        }

        @Override
        public Identifier getTexture(ShahedEntity e) { return e.isMother() ? TEX_MOTHER : TEX; }

        @Override
        protected void scale(ShahedEntity e, MatrixStack m, float amount) {
            float s = e.isMother() ? 4.0f : 1.3f;
            m.scale(s, s, s);
        }
    }

    public static class Missile extends MobEntityRenderer<MissileEntity, Models.MissileModel> {
        private static final Identifier TEX = SocialRatingMod.id("textures/entity/missile.png");

        public Missile(EntityRendererFactory.Context ctx) {
            super(ctx, new Models.MissileModel(ctx.getPart(Models.MISSILE)), 0.4f);
        }

        @Override
        public Identifier getTexture(MissileEntity e) { return TEX; }

        @Override
        protected void scale(MissileEntity e, MatrixStack m, float amount) { m.scale(1.6f, 1.6f, 1.6f); }
    }

    public static class Bike extends MobEntityRenderer<BikeEntity, Models.BikeModel> {
        private static final Identifier TEX = SocialRatingMod.id("textures/entity/president_bike.png");

        public Bike(EntityRendererFactory.Context ctx) {
            super(ctx, new Models.BikeModel(ctx.getPart(Models.BIKE)), 0.5f);
        }

        @Override
        public Identifier getTexture(BikeEntity e) { return TEX; }
    }

    public static class Taxi extends MobEntityRenderer<com.socialrating.mob.TaxiEntity, Models.TaxiModel> {

        public Taxi(EntityRendererFactory.Context ctx) {
            super(ctx, new Models.TaxiModel(ctx.getPart(Models.TAXI)), 1.1f);
        }

        @Override
        public Identifier getTexture(com.socialrating.mob.TaxiEntity e) {
            String v = e.variant();
            if (e.sirenOn() && (e.age / 5) % 2 == 1) v = v + "_b";
            return SocialRatingMod.id("textures/entity/car_" + v + ".png");
        }

        @Override
        protected boolean hasLabel(com.socialrating.mob.TaxiEntity e) { return false; }
    }
}
