package com.everest.mixin;

import com.everest.nick.NickData;
import com.everest.nick.NickProfile;
import com.everest.text.NickFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
    private void renamed$customTabName(CallbackInfoReturnable<Component> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        NickProfile profile = NickData.get(player.level().getServer()).get(player.getUUID());

        if (profile.nickname().isBlank() && profile.pronouns().isBlank()) {
            return;
        }

        cir.setReturnValue(PlayerTeam.formatNameForTeam(
                player.getTeam(), NickFormatter.formatProfile(profile)));
    }
}
