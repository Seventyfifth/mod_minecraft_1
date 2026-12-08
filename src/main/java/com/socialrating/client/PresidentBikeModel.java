package com.socialrating.client;

import com.socialrating.entity.PresidentBikeEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;

public class PresidentBikeModel extends SinglePartEntityModel<PresidentBikeEntity> {
    private final ModelPart root;
    private final ModelPart frontWheel;
    private final ModelPart rearWheel;

    public PresidentBikeModel(ModelPart root) {
        this.root = root;
        this.frontWheel = root.getChild("front_wheel");
        this.rearWheel = root.getChild("rear_wheel");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Front Wheel (rotates as you pedal!)
        root.addChild("front_wheel",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-1.5f, -5.0f, -5.0f, 3.0f, 10.0f, 10.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 19.0f, -9.5f));

        // Rear Wheel (rotates as you pedal!)
        root.addChild("rear_wheel",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-1.5f, -5.0f, -5.0f, 3.0f, 10.0f, 10.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 19.0f, 9.5f));

        // Main Steel Frame + Front Fork + Rear Stays
        root.addChild("frame",
                ModelPartBuilder.create()
                        // Top horizontal bar
                        .uv(0, 20).cuboid(-1.0f, -11.5f, -7.5f, 2.0f, 2.0f, 14.5f, Dilation.NONE)
                        // Lower diagonal bar
                        .uv(0, 20).cuboid(-1.0f, -6.5f, -7.0f, 2.0f, 2.0f, 14.0f, Dilation.NONE)
                        // Seat post
                        .uv(26, 0).cuboid(-1.0f, -14.5f, 3.5f, 2.0f, 10.0f, 2.0f, Dilation.NONE)
                        // Front steering tube & fork
                        .uv(26, 0).cuboid(-1.0f, -16.5f, -9.0f, 2.0f, 12.0f, 2.0f, Dilation.NONE)
                        // Rear wheel fork
                        .uv(26, 0).cuboid(-1.0f, -9.5f, 8.0f, 2.0f, 5.5f, 2.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 24.0f, 0.0f));

        // Leather Saddle
        root.addChild("saddle",
                ModelPartBuilder.create()
                        .uv(0, 24).cuboid(-2.5f, -16.0f, 1.5f, 5.0f, 2.0f, 6.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 24.0f, 0.0f));

        // Handlebars
        root.addChild("handlebars",
                ModelPartBuilder.create()
                        .uv(0, 20).cuboid(-7.0f, -17.5f, -9.5f, 14.0f, 1.8f, 1.8f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 24.0f, 0.0f));

        return TexturedModelData.of(modelData, 32, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(PresidentBikeEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.frontWheel.pitch = limbAngle * 1.4f;
        this.rearWheel.pitch = limbAngle * 1.4f;
    }
}
