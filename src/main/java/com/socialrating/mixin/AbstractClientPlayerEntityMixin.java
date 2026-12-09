package com.socialrating.mixin;

import com.socialrating.SocialRatingMod;
import com.socialrating.mob.BikeEntity;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** While riding the "Слуга Народу" bicycle the rider wears the president's outfit. */
@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {
    private static final Identifier SUIT = SocialRatingMod.id("textures/entity/npc/zelensky.png");

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void socialrating$bikeSkin(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (self.getVehicle() instanceof BikeEntity) {
            SkinTextures o = cir.getReturnValue();
            cir.setReturnValue(new SkinTextures(SUIT, null, o == null ? null : o.capeTexture(), o == null ? null : o.elytraTexture(), SkinTextures.Model.WIDE, true));
        }
    }
}
