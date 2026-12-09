package com.socialrating.mixin;

import com.socialrating.client.ClientState;
import com.socialrating.item.ModItems;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Expressive first-person poses and use animations for the mod's items. */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"))
    private void socialrating$anims(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item,
                                    float equipProgress, MatrixStack m, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        if (item.isEmpty() || !(item.getItem() instanceof ModItems.UseItem use)) return;
        float side = hand == Hand.MAIN_HAND ? 1f : -1f;
        float time = (System.currentTimeMillis() % 100000L) / 1000f;
        int id = use.anim();
        // idle poses
        switch (id) {
            case ModItems.A_PHONE -> {
                m.translate(-side * 0.12f, 0.06f + (float) Math.sin(time * 3.2f) * 0.01f, -0.08f);
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 22f));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-14f));
            }
            case ModItems.A_THROW -> {
                m.translate(0, 0.04f, 0);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) Math.sin(time * 6f) * 14f));
            }
            case ModItems.A_SHOUT -> {
                m.translate(0, 0.04f, -0.06f);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-12f));
            }
            case ModItems.A_SLAP -> {
                m.translate((float) Math.sin(time * 26f) * 0.006f, 0.04f, -0.04f);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -14f));
            }
            default -> {}
        }
        if (hand != Hand.MAIN_HAND || ClientState.animId != id) return;
        float p = ClientState.animProgress();
        if (p < 0) return;
        float arc = (float) Math.sin(p * Math.PI);
        switch (id) {
            case ModItems.A_SLAP -> {
                if (p < 0.28f) {
                    float k = p / 0.28f;
                    m.translate(side * 0.3f * k, 0.14f * k, 0.18f * k);
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -55f * k));
                } else {
                    float k = (float) Math.sin((p - 0.28f) / 0.72f * Math.PI);
                    m.translate(-side * 0.72f * k, -0.08f * k, -0.35f * k);
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 120f * k));
                    m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 55f * k));
                }
            }
            case ModItems.A_PHONE -> {
                float flick = (float) Math.sin(p * Math.PI * 6f);
                m.translate(-side * 0.26f * arc, 0.12f * arc + 0.05f * Math.abs(flick), -0.18f * arc);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22f * flick));
            }
            case ModItems.A_THROW -> {
                m.translate(0, 0.24f * arc, -0.5f * arc);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-720f * p));
            }
            case ModItems.A_RAISE, ModItems.A_HEAL -> {
                m.translate(-side * 0.2f * arc, 0.3f * arc, -0.2f * arc);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 25f * arc));
            }
            case ModItems.A_MONEY -> {
                float flick = (float) Math.sin(p * Math.PI * 8f);
                m.translate(-side * 0.2f * arc + side * 0.12f * flick, 0.1f * arc + 0.07f * flick, -0.25f * arc);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-45f * flick));
            }
            case ModItems.A_PLAY -> {
                float strum = (float) Math.sin(p * Math.PI * 10f);
                m.translate(-side * 0.25f * arc, 0.05f * arc, -0.15f * arc);
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * (30f * arc + 6f * strum)));
            }
            case ModItems.A_HACK -> {
                float tap = (float) Math.sin(p * Math.PI * 14f) * 0.02f;
                m.translate(-side * 0.25f * arc, 0.15f * arc + tap, -0.2f * arc);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-30f * arc));
            }
            case ModItems.A_SHOUT -> {
                float bass = (float) Math.sin(p * 110f) * 0.035f * arc;
                m.translate(-side * 0.28f * arc + bass, 0.16f * arc + bass, -0.22f * arc);
            }
            default -> {}
        }
    }
}
