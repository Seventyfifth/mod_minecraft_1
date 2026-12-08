package com.socialrating.mixin;

import com.socialrating.client.ClientRatingState;
import com.socialrating.item.MemeItems;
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

/**
 * TikTok / P Drilla-style expressive 3D first-person held-item animations!
 * Applies both signature idle poses and wild animated right-click choreography.
 */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(
            method = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD")
    )
    private void socialrating$applyMemeAnimations(
            AbstractClientPlayerEntity player,
            float tickDelta,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        if (item.isEmpty() || !(item.getItem() instanceof MemeItems.MemeItemBase memeItem)) {
            return;
        }

        float side = (hand == Hand.MAIN_HAND) ? 1.0f : -1.0f;
        float time = (System.currentTimeMillis() % 100000L) / 1000.0f;
        int itemAnimId = memeItem.getAnimId();
        int activeAnim = ClientRatingState.getActiveAnimId();
        float p = (activeAnim == itemAnimId) ? ClientRatingState.getAnimProgress() : 0.0f;

        // 1. Expressive Idle Poses (visible immediately when holding each meme item!)
        switch (itemAnimId) {
            case MemeItems.ANIM_SLAP -> {
                // Menacing raised palm trembling slightly
                float tremor = (float) Math.sin(time * 28.0f) * 0.008f;
                matrices.translate(tremor, 0.04f + (float) Math.sin(time * 5.0f) * 0.015f, -0.04f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -14.0f));
            }
            case MemeItems.ANIM_PHONE_SWIPE -> {
                // Holding smartphone tilted toward your eyes like scrolling TikTok
                matrices.translate(-side * 0.14f, 0.07f + (float) Math.sin(time * 3.5f) * 0.012f, -0.10f);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 24.0f));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-16.0f));
            }
            case MemeItems.ANIM_VAPE_PUFF -> {
                // Casual tilted vape hover
                matrices.translate(0.0f, (float) Math.sin(time * 4.0f) * 0.018f, -0.02f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 12.0f));
            }
            case MemeItems.ANIM_BRIBE_RAIN -> {
                // Proud cash-fan bobbing rhythmically
                float fan = (float) Math.sin(time * 7.0f) * 8.0f;
                matrices.translate(0.0f, 0.02f, -0.05f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * fan));
            }
            case MemeItems.ANIM_LOAN_SIGN -> {
                // Anxious shivering debt contract!
                float shakeX = (float) Math.sin(time * 45.0f) * 0.014f;
                float shakeY = (float) Math.cos(time * 39.0f) * 0.012f;
                matrices.translate(shakeX, shakeY, -0.04f);
            }
            case MemeItems.ANIM_SLIPPER_THROW -> {
                // Ready-to-strike Granny Slipper bobbing ominously
                float spinIdle = (float) Math.sin(time * 6.5f) * 18.0f;
                matrices.translate(0.0f, 0.05f, 0.0f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(spinIdle));
            }
            case MemeItems.ANIM_PILL_GULP -> {
                // Pill bottle subtle rattle
                float rattle = (float) Math.sin(time * 18.0f) * 4.5f;
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rattle));
            }
            case MemeItems.ANIM_COFFEE_SIP -> {
                // Classy warm coffee cup float
                matrices.translate(0.0f, 0.03f + (float) Math.sin(time * 3.0f) * 0.012f, -0.04f);
            }
            case MemeItems.ANIM_MEGAPHONE -> {
                // Ready-to-yell megaphone angled slightly up
                matrices.translate(0.0f, 0.04f, -0.06f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-12.0f));
            }
            default -> {}
        }

        // 2. Wild Active Use Animations (triggered on Right-Click!)
        if (activeAnim == itemAnimId && p > 0.0f) {
            switch (itemAnimId) {
                case MemeItems.ANIM_SLAP -> {
                    // Pull back -> ULTRA WHIP SLAP across entire screen!
                    if (p < 0.28f) {
                        float k = p / 0.28f;
                        matrices.translate(side * 0.30f * k, 0.14f * k, 0.18f * k);
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * -55.0f * k));
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -35.0f * k));
                    } else {
                        float k = (p - 0.28f) / 0.72f;
                        float whip = (float) Math.sin(k * Math.PI);
                        matrices.translate(-side * 0.72f * whip, -0.08f * whip, -0.35f * whip);
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 120.0f * whip));
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 55.0f * whip));
                    }
                }
                case MemeItems.ANIM_PHONE_SWIPE -> {
                    // Pull phone to center + 3 snappy TikTok scroll-up flicks!
                    float enter = (float) Math.sin(p * Math.PI);
                    float swipeFlick = (float) Math.sin(p * Math.PI * 6.0f);
                    matrices.translate(-side * 0.26f * enter, 0.12f * enter + 0.07f * Math.abs(swipeFlick), -0.18f * enter);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-25.0f * swipeFlick));
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 22.0f * enter));
                }
                case MemeItems.ANIM_VAPE_PUFF -> {
                    // Lift straight to mouth, vibrate deeply while puffing, then flick down!
                    float lift = (float) Math.sin(p * Math.PI);
                    float puffVib = (p > 0.25f && p < 0.75f) ? (float) Math.sin(p * 85.0f) * 0.022f : 0.0f;
                    matrices.translate(-side * 0.34f * lift + puffVib, 0.22f * lift, -0.24f * lift);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 42.0f * lift));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(25.0f * lift));
                }
                case MemeItems.ANIM_BRIBE_RAIN -> {
                    // 4 rhythmic Make-It-Rain cash-throwing hand flicks!
                    float flick = (float) Math.sin(p * Math.PI * 8.0f);
                    float arc = (float) Math.sin(p * Math.PI);
                    matrices.translate(-side * 0.22f * arc + side * 0.14f * flick, 0.10f * arc + 0.08f * flick, -0.25f * arc);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-48.0f * flick));
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 30.0f * flick));
                }
                case MemeItems.ANIM_LOAN_SIGN -> {
                    // Frantic signature zig-zag + dramatic slam!
                    float zigX = (float) Math.sin(p * Math.PI * 10.0f) * 0.18f;
                    float zigY = (float) Math.cos(p * Math.PI * 8.0f) * 0.10f;
                    float pop = (float) Math.sin(p * Math.PI);
                    matrices.translate(-side * 0.18f * pop + zigX, zigY + 0.08f * pop, -0.22f * pop);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(zigX * 160.0f));
                }
                case MemeItems.ANIM_SLIPPER_THROW -> {
                    // Crazy 720-degree helicopter spin + whip throw forward!
                    float arc = (float) Math.sin(p * Math.PI);
                    matrices.translate(0.0f, 0.24f * arc, -0.45f * arc);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-720.0f * p));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 360.0f * p));
                }
                case MemeItems.ANIM_PILL_GULP -> {
                    // Toss pill up -> Gulp straight toward camera!
                    float arc = (float) Math.sin(p * Math.PI);
                    matrices.translate(-side * 0.36f * arc, 0.28f * arc, -0.22f * arc);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(95.0f * arc));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 45.0f * arc));
                }
                case MemeItems.ANIM_COFFEE_SIP -> {
                    // Classy billionaire coffee sip -> satisfied nod!
                    float sip = (float) Math.sin(p * Math.PI);
                    matrices.translate(-side * 0.32f * sip, 0.24f * sip, -0.24f * sip);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 38.0f * sip));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(22.0f * sip));
                }
                case MemeItems.ANIM_MEGAPHONE -> {
                    // Pull megaphone to mouth + intense sonic boom bass vibration!
                    float hold = (float) Math.sin(p * Math.PI);
                    float bass = (float) Math.sin(p * 110.0f) * 0.035f * hold;
                    matrices.translate(-side * 0.28f * hold + bass, 0.16f * hold + bass, -0.22f * hold);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(bass * 240.0f));
                }
                case MemeItems.ANIM_SHAWARMA -> {
                    // Hearty bite toward mouth with happy munch bounce!
                    float bite = (float) Math.sin(p * Math.PI);
                    float chew = (float) Math.sin(p * Math.PI * 6.0f) * 0.04f;
                    matrices.translate(-side * 0.30f * bite, 0.18f * bite + chew, -0.24f * bite);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 32.0f * bite));
                }
                case MemeItems.ANIM_ATB_BAG -> {
                    // Proud ATB bag swing & flex!
                    float swing = (float) Math.sin(p * Math.PI * 3.0f);
                    matrices.translate(side * 0.18f * swing, 0.12f * Math.abs(swing), -0.18f * Math.abs(swing));
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * 40.0f * swing));
                }
                case MemeItems.ANIM_POWERBANK -> {
                    // Raise powerbank up high with electric spark pulse!
                    float lift = (float) Math.sin(p * Math.PI);
                    float zap = (float) Math.sin(p * 95.0f) * 0.02f * lift;
                    matrices.translate(-side * 0.18f * lift + zap, 0.26f * lift, -0.15f * lift);
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * 180.0f * p));
                }
                default -> {}
            }
        }
    }
}
