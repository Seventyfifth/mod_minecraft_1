package com.socialrating.client;

import com.socialrating.entity.ShahedDroneEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;

/**
 * TRUE 3D CROPPED DELTA-WING SHAHED-136 MODEL with dual wingtip stabilizers & spinning pusher propeller!
 */
public class ShahedDroneModel extends SinglePartEntityModel<ShahedDroneEntity> {
    private final ModelPart root;
    private final ModelPart propeller;

    public ShahedDroneModel(ModelPart root) {
        this.root = root;
        this.propeller = root.getChild("propeller");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Central Aerodynamic Fuselage + Tapered Nosecone (pointing toward +Z / forward!)
        root.addChild("fuselage",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-2.5f, -2.5f, -12.0f, 5.0f, 4.5f, 24.0f, Dilation.NONE)
                        .uv(0, 30).cuboid(-1.8f, -1.8f, 12.0f, 3.6f, 3.2f, 5.0f, Dilation.NONE)
                        .uv(20, 30).cuboid(-1.0f, -1.0f, 17.0f, 2.0f, 2.0f, 3.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 18.0f, 0.0f));

        // Iconic Cropped Triangular Delta Wing (5 stepped swept spans!)
        root.addChild("delta_wing",
                ModelPartBuilder.create()
                        .uv(0, 40).cuboid(-15.0f, -0.8f, -11.0f, 30.0f, 1.5f, 6.0f, Dilation.NONE)
                        .uv(0, 48).cuboid(-12.0f, -0.8f, -5.0f, 24.0f, 1.5f, 5.0f, Dilation.NONE)
                        .uv(0, 54).cuboid(-9.0f, -0.8f, 0.0f, 18.0f, 1.5f, 5.0f, Dilation.NONE)
                        .uv(34, 30).cuboid(-6.0f, -0.8f, 5.0f, 12.0f, 1.5f, 4.0f, Dilation.NONE)
                        .uv(34, 36).cuboid(-3.5f, -0.8f, 9.0f, 7.0f, 1.5f, 3.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 18.0f, 0.0f));

        // Dual Vertical Wingtip Stabilizer Fins (classic Shahed-136 silhouette!)
        root.addChild("wingtip_fins",
                ModelPartBuilder.create()
                        .uv(48, 0).cuboid(-15.5f, -4.5f, -11.5f, 1.2f, 8.0f, 6.5f, Dilation.NONE)
                        .uv(48, 0).cuboid(14.3f, -4.5f, -11.5f, 1.2f, 8.0f, 6.5f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 18.0f, 0.0f));

        // Spinning Rear Pusher Propeller!
        root.addChild("propeller",
                ModelPartBuilder.create()
                        .uv(48, 18).cuboid(-5.5f, -0.8f, -0.5f, 11.0f, 1.6f, 1.0f, Dilation.NONE)
                        .uv(48, 22).cuboid(-0.8f, -5.5f, -0.5f, 1.6f, 11.0f, 1.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 18.0f, -12.8f));

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(ShahedDroneEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.propeller.roll = animationProgress * 1.95f;
    }
}
