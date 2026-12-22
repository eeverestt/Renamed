package com.everest.client.hud;

import com.everest.NamelessClient;
import com.everest.nick.NickProfile;
import com.everest.text.NickFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public final class NametagHud {
    private static float alpha;
    private static final float EASING_SPEED = 12.0f;

    private static Component cachedName;
    private static Component cachedPronouns;
    private static boolean hasPronouns;

    public static void render(
            //? if >=26.1 {
            /*GuiGraphicsExtractor graphics,
            *///?} else {
            GuiGraphics graphics,
            //?}
            DeltaTracker delta
    ) {
        if (!NamelessClient.SHOW_PLAYER_INFO) {
            return;
        }

        Minecraft client = Minecraft.getInstance();

        Entity target = null;

        if (client.player != null
                && client.level != null
                && client.hitResult instanceof EntityHitResult hit
                && hit.getEntity().isAlive()
                && hit.getEntity() != client.player) {

            target = hit.getEntity();
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());

            if (!id.toString().equals("postmortem:memorial_statue") && !(target instanceof Player)) {
                target = null;
            }
        }

        float targetAlpha = target != null ? 1.0f : 0.0f;
        float frameDelta = delta.getRealtimeDeltaTicks() / 20.0f;
        float easing = 1.0f - (float) Math.exp(-EASING_SPEED * frameDelta);

        alpha += (targetAlpha - alpha) * easing;
        alpha = Math.clamp(alpha, 0.0f, 1.0f);

        if (target != null) {
            if (target instanceof Player player) {
                NickProfile profile = NamelessClient.getProfile(player.getUUID());

                String nickname = profile.nickname().isBlank()
                        ? player.getName().getString()
                        : profile.nickname();

                cachedName = NickFormatter.gradient(nickname, profile.nameColor());
                cachedPronouns = NickFormatter.formatPronouns(profile);
                hasPronouns = !profile.pronouns().isBlank();
            } else {
                cachedName = target.getDisplayName();
                cachedPronouns = Component.empty();
                hasPronouns = false;
            }
        }

        int alphaByte = (int) (alpha * 255.0f);

        // 1.21.1 draws text with alpha below 4 as fully opaque, so skip it
        if (alphaByte < 4 || cachedName == null) {
            return;
        }

        int centerX = graphics.guiWidth() / 2;
        int nameY = graphics.guiHeight() / 2 + 12;
        int color = (alphaByte << 24) | 0xFFFFFF;

        drawCentered(graphics, client, cachedName, centerX, nameY, color);

        if (hasPronouns) {
            float scale = 0.75f;

            //? if >=1.21.6 {
            /*graphics.pose().pushMatrix();
            graphics.pose().scale(scale, scale);
            *///?} else {
            graphics.pose().pushPose();
            graphics.pose().scale(scale, scale, 1.0f);
            //?}

            drawCentered(graphics, client, cachedPronouns,
                    (int) (centerX / scale), (int) ((nameY + 12) / scale), color);

            //? if >=1.21.6 {
            /*graphics.pose().popMatrix();
            *///?} else {
            graphics.pose().popPose();
            //?}
        }
    }

    private static void drawCentered(
            //? if >=26.1 {
            /*GuiGraphicsExtractor graphics,
            *///?} else {
            GuiGraphics graphics,
            //?}
            Minecraft client, Component text, int x, int y, int color
    ) {
        //? if >=26.1 {
        /*graphics.centeredText(client.font, text, x, y, color);
        *///?} else {
        graphics.drawCenteredString(client.font, text, x, y, color);
        //?}
    }
}
