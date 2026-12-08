package com.socialrating.client;

import com.socialrating.entity.BallisticMissileEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;

/**
 * TRUE 3D BALLISTIC MISSILE MODEL: Long tapered rocket fuselage, pointed red/white warhead, 4 tail fins & glowing thruster!
 */
public class BallisticMissileModel extends SinglePartEntityModel<BallisticMissileEntity> {
    private final ModelPart root;

    public BallisticMissileModel(ModelPart root) {
        this.root = root;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Rocket Fuselage + Multi-Stage Tapered Warhead Cone
        root.addChild("body",
                ModelPartBuilder.create()
                        // Main cylindrical booster stage
                        .uv(0, 0).cuboid(-3.5f, -14.0f, -3.5f, 7.0f, 26.0f, 7.0f, Dilation.NONE)
                        // Tapered warhead collar
                        .uv(30, 0).cuboid(-2.8f, -20.0f, -2.8f, 5.6f, 6.0f, 5.6f, Dilation.NONE)
                        // Sharp pointed nosecone tip
                        .uv(30, 14).cuboid(-1.8f, -25.0f, -1.8f, 3.6f, 5.0f, 3.6f, Dilation.NONE)
                        .uv(30, 24).cuboid(-0.9f, -28.0f, -0.9f, 1.8f, 3.0f, 1.8f, Dilation.NONE)
                        // Glowing Rocket Exhaust Bell Nozzle
                        .uv(0, 36).cuboid(-4.0f, 12.0f, -4.0f, 8.0f, 3.5f, 8.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 12.0f, 0.0f));

        // 4 Swept Tail Stabilizer Fins
        root.addChild("fins",
                ModelPartBuilder.create()
                        .uv(34, 34).cuboid(-8.5f, 4.0f, -0.7f, 17.0f, 8.0f, 1.4f, Dilation.NONE)
                        .uv(34, 46).cuboid(-0.7f, 4.0f, -8.5f, 1.4f, 8.0f, 17.0f, Dilation.NONE),
                ModelTransform.pivot(0.0f, 12.0f, 0.0f));

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(BallisticMissileEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Steep downward plunging dive angle!
        this.root.pitch = 2.45f;
    }
}
