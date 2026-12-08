package com.socialrating.mixin;

import com.socialrating.SocialRatingMod;
import com.socialrating.entity.PresidentBikeEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Temporarily transforms the player's skin into Zelensky ("Слуга Народа" suit)
 * for as long as they are riding the PresidentBikeEntity!
 */
@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {
    private static final Identifier ZELENSKY_SKIN_TEX =
            Identifier.of(SocialRatingMod.MOD_ID, "textures/entity/zelensky_skin.png");

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void socialrating$applyZelenskySkinOnBike(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) (Object) this;
        if (player.getVehicle() instanceof PresidentBikeEntity) {
            SkinTextures orig = cir.getReturnValue();
            SkinTextures custom = new SkinTextures(
                    ZELENSKY_SKIN_TEX,
                    null,
                    orig != null ? orig.capeTexture() : null,
                    orig != null ? orig.elytraTexture() : null,
                    SkinTextures.Model.WIDE,
                    true
            );
            cir.setReturnValue(custom);
        }
    }
}
