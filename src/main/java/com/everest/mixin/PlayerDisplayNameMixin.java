package com.everest.mixin;

import com.everest.nick.NickData;
import com.everest.nick.NickProfile;
import com.everest.text.NickFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerDisplayNameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void renamed$customDisplayName(CallbackInfoReturnable<Component> cir) {
        if (!((Object) this instanceof ServerPlayer player)) {
            return;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }

        NickProfile profile = NickData.get(level.getServer()).get(player.getUUID());
        Component original = cir.getReturnValue();

        Component name = profile.nickname().isBlank()
                ? original
                : NickFormatter.gradient(profile.nickname(), profile.nameColor());

        if (!profile.pronouns().isBlank()) {
            name = name.copy()
                    .append(Component.literal(" ("))
                    .append(NickFormatter.formatPronouns(profile))
                    .append(Component.literal(")"));
        }

        Style originalStyle = original.getStyle();

        name = name.copy().withStyle(style -> style
                .withHoverEvent(originalStyle.getHoverEvent())
                .withInsertion(originalStyle.getInsertion()));

        cir.setReturnValue(name);
    }
}
