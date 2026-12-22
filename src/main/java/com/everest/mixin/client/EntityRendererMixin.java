package com.everest.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// AvatarRenderer (players) overrides the method, so it is targeted too
//? if >=1.21.9 {
@Mixin({EntityRenderer.class, AvatarRenderer.class})
//?} else {
/*@Mixin(EntityRenderer.class)
 *///?}
public abstract class EntityRendererMixin {
    @Inject(
            //? if >=26.1 {
            method = "submitNameDisplay*",
            //?} elif >=1.21.9 {
            /*method = "submitNameTag",
            *///?} else {
            /*method = "renderNameTag",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    private void renamed$hideNametags(CallbackInfo ci) {
        ci.cancel();
    }
}
