package com.socialrating.client.render;

import com.socialrating.SocialRatingMod;
import com.socialrating.mob.BikeEntity;
import com.socialrating.mob.MissileEntity;
import com.socialrating.mob.ShahedEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;

/** Custom entity models. All UV boxes stay inside their texture sheets. */
public final class Models {
    private Models() {}

    public static final EntityModelLayer SHAHED = new EntityModelLayer(SocialRatingMod.id("shahed"), "main");
    public static final EntityModelLayer MISSILE = new EntityModelLayer(SocialRatingMod.id("missile"), "main");
    public static final EntityModelLayer BIKE = new EntityModelLayer(SocialRatingMod.id("president_bike"), "main");
    public static final EntityModelLayer TAXI = new EntityModelLayer(SocialRatingMod.id("taxi"), "main");

    // ------------------------------------------------------------------ Shahed-136 (64x64)

    public static class ShahedModel extends SinglePartEntityModel<ShahedEntity> {
        private final ModelPart root, prop;

        public ShahedModel(ModelPart root) {
            this.root = root;
            this.prop = root.getChild("prop");
        }

        public static TexturedModelData data() {
            ModelData md = new ModelData();
            ModelPartData r = md.getRoot();
            r.addChild("body", ModelPartBuilder.create()
                            .uv(0, 0).cuboid(-2f, -2f, -10f, 4, 4, 20)
                            .uv(48, 0).cuboid(-1.5f, -1.5f, -13f, 3, 3, 3)
                            .uv(52, 6).cuboid(-1.5f, -1.5f, 10f, 3, 3, 2),
                    ModelTransform.pivot(0, 20, 0));
            r.addChild("wings", ModelPartBuilder.create()
                            // swept delta: outer trailing panels + inner leading panels
                            .uv(0, 24).cuboid(-14f, -0.5f, 0f, 12, 1, 8)
                            .uv(0, 24).mirrored().cuboid(2f, -0.5f, 0f, 12, 1, 8)
                            .uv(0, 34).cuboid(-8f, -0.5f, -6f, 6, 1, 6)
                            .uv(0, 34).mirrored().cuboid(2f, -0.5f, -6f, 6, 1, 6)
                            // vertical winglets
                            .uv(40, 24).cuboid(-14.5f, -3f, 3f, 1, 6, 5)
                            .uv(40, 24).mirrored().cuboid(13.5f, -3f, 3f, 1, 6, 5),
                    ModelTransform.pivot(0, 20, 0));
            r.addChild("prop", ModelPartBuilder.create()
                            .uv(24, 34).cuboid(-5f, -0.5f, 0f, 10, 1, 1)
                            .uv(48, 6).cuboid(-0.5f, -5f, 0f, 1, 10, 1),
                    ModelTransform.pivot(0, 20, 12.5f));
            return TexturedModelData.of(md, 64, 64);
        }

        @Override
        public ModelPart getPart() { return root; }

        @Override
        public void setAngles(ShahedEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            prop.roll = age * 2.2f;
            root.pitch = headPitch * 0.0174533f;
        }
    }

    // ------------------------------------------------------------------ ballistic missile (64x32)

    public static class MissileModel extends SinglePartEntityModel<MissileEntity> {
        private final ModelPart root;

        public MissileModel(ModelPart root) { this.root = root; }

        public static TexturedModelData data() {
            ModelData md = new ModelData();
            ModelPartData r = md.getRoot();
            // nose points down (the missile falls)
            r.addChild("body", ModelPartBuilder.create()
                            .uv(0, 0).cuboid(-2f, -24f, -2f, 4, 24, 4)
                            .uv(16, 0).cuboid(-1.5f, 0f, -1.5f, 3, 4, 3)
                            .uv(16, 8).cuboid(-4f, -24f, -0.5f, 8, 4, 1)
                            .uv(16, 14).cuboid(-0.5f, -24f, -4f, 1, 4, 8),
                    ModelTransform.pivot(0, 20, 0));
            return TexturedModelData.of(md, 64, 32);
        }

        @Override
        public ModelPart getPart() { return root; }

        @Override
        public void setAngles(MissileEntity e, float a, float b, float age, float c, float d) {
            root.yaw = age * 0.05f;
        }
    }

    // ------------------------------------------------------------------ bicycle (64x64)

    public static class BikeModel extends SinglePartEntityModel<BikeEntity> {
        private final ModelPart root, front, rear;

        public BikeModel(ModelPart root) {
            this.root = root;
            this.front = root.getChild("front");
            this.rear = root.getChild("rear");
        }

        public static TexturedModelData data() {
            ModelData md = new ModelData();
            ModelPartData r = md.getRoot();
            r.addChild("front", ModelPartBuilder.create().uv(0, 0).cuboid(-1f, -5f, -5f, 2, 10, 10), ModelTransform.pivot(0, 19, -9.5f));
            r.addChild("rear", ModelPartBuilder.create().uv(0, 0).cuboid(-1f, -5f, -5f, 2, 10, 10), ModelTransform.pivot(0, 19, 9.5f));
            r.addChild("frame", ModelPartBuilder.create()
                            .uv(0, 20).cuboid(-1f, -12f, -7f, 2, 2, 14)
                            .uv(0, 36).cuboid(-1f, -8f, -6f, 2, 2, 12)
                            .uv(32, 0).cuboid(-1f, -15f, 3f, 2, 9, 2)
                            .uv(40, 0).cuboid(-1f, -17f, -9f, 2, 13, 2)
                            .uv(48, 0).cuboid(-1f, -9f, 7f, 2, 5, 2)
                            .uv(32, 20).cuboid(-2.5f, -16.5f, 2f, 5, 2, 6)
                            .uv(32, 30).cuboid(-6f, -18f, -9.5f, 12, 2, 2)
                            .uv(28, 36).cuboid(-3f, -14f, -13f, 6, 4, 4),
                    ModelTransform.pivot(0, 24, 0));
            return TexturedModelData.of(md, 64, 64);
        }

        @Override
        public ModelPart getPart() { return root; }

        @Override
        public void setAngles(BikeEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            front.pitch = limbAngle * 1.4f;
            rear.pitch = limbAngle * 1.4f;
        }
    }

    /** Yellow "Lanos" taxi: body, cabin, roof sign, bumpers, four spinning wheels. Front is -z. */
    public static class TaxiModel extends SinglePartEntityModel<com.socialrating.mob.TaxiEntity> {
        private final ModelPart root, sign;
        private final ModelPart[] wheels = new ModelPart[4];

        public TaxiModel(ModelPart root) {
            this.root = root;
            this.sign = root.getChild("sign");
            for (int i = 0; i < 4; i++) wheels[i] = root.getChild("wheel" + i);
        }

        public static TexturedModelData data() {
            ModelData md = new ModelData();
            ModelPartData r = md.getRoot();
            r.addChild("body", ModelPartBuilder.create()
                            .uv(0, 0).cuboid(-11f, -13f, -22f, 22, 8, 44)
                            .uv(0, 56).cuboid(-10f, -24f, -8f, 20, 11, 24)
                            .uv(136, 0).cuboid(-11.5f, -8f, -23f, 23, 3, 1)
                            .uv(136, 8).cuboid(-11.5f, -8f, 22f, 23, 3, 1),
                    ModelTransform.pivot(0, 24, 0));
            r.addChild("sign", ModelPartBuilder.create().uv(96, 56).cuboid(-4f, -26f, 1f, 8, 2, 4), ModelTransform.pivot(0, 24, 0));
            float[][] pos = {{-10.5f, -14f}, {10.5f, -14f}, {-10.5f, 14f}, {10.5f, 14f}};
            for (int i = 0; i < 4; i++)
                r.addChild("wheel" + i, ModelPartBuilder.create().uv(136, 16).cuboid(-1.5f, -3.5f, -3.5f, 3, 7, 7),
                        ModelTransform.pivot(pos[i][0], 20.5f, pos[i][1]));
            return TexturedModelData.of(md, 256, 128);
        }

        @Override
        public ModelPart getPart() { return root; }

        @Override
        public void setAngles(com.socialrating.mob.TaxiEntity e, float limbAngle, float limbDistance, float age, float headYaw, float headPitch) {
            for (ModelPart w : wheels) w.pitch = limbAngle * 1.2f;
            String v = e.variant();
            sign.visible = v.equals("taxi") || v.equals("police") || v.equals("ambulance");
        }
    }

    @SuppressWarnings("unused")
    private static final Dilation NONE = Dilation.NONE;
}
