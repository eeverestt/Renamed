
package com.everest;

import com.everest.client.hud.NametagHud;
import com.everest.networking.NickPayload;
import com.everest.nick.NickProfile;
import com.mojang.blaze3d.platform.InputConstants;
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///?} else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?}
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if >=1.21.6 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.ResourceLocation;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
 //?}
import net.minecraft.client.KeyMapping;
//? if >=26.4 {
/*import net.minecraft.client.Minecraft;
 *///?}

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Entrypoint
public class NamelessClient implements ClientModInitializer {
    public static boolean SHOW_PLAYER_INFO = true;
    public static final Map<UUID, NickProfile> NICK_PROFILES = new ConcurrentHashMap<>();

    //? if >=26.4 {
    /*public static final KeyMapping PLAYER_INFO_TOGGLE = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.renamed.toggle_player_info",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_J,
                    KeyMapping.Category.MULTIPLAYER
            )
    );
    *///?} elif >=26.1 {
    /*public static final KeyMapping PLAYER_INFO_TOGGLE = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.renamed.toggle_player_info",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_J,
                    KeyMapping.Category.MULTIPLAYER
            )
    );
    *///?} elif >=1.21.9 {
    /*public static final KeyMapping PLAYER_INFO_TOGGLE = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.renamed.toggle_player_info",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_J,
                    KeyMapping.Category.MULTIPLAYER
            )
    );
    *///?} else {
    public static final KeyMapping PLAYER_INFO_TOGGLE = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.renamed.toggle_player_info",
                    InputConstants.Type.KEYSYM,
                    InputConstants.KEY_J,
                    "key.categories.multiplayer"
            )
    );
    //?}

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(
                NickPayload.TYPE,
                (payload, context) -> context.client().execute(() ->
                        NICK_PROFILES.put(UUID.fromString(payload.uuid()), payload.toProfile())
                )
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> NICK_PROFILES.clear());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (PLAYER_INFO_TOGGLE.consumeClick()) {
                SHOW_PLAYER_INFO = !SHOW_PLAYER_INFO;
            }
        });

        //? if >=26.4 {
        /*HudElementRegistry.addLast(
                ResourceLocation.fromNamespaceAndPath("renamed", "nametag_hud"),
                graphics -> NametagHud.render(graphics, Minecraft.getInstance().getDeltaTracker())
        );
        *///?} elif >=1.21.6 {
        /*HudElementRegistry.addLast(
                ResourceLocation.fromNamespaceAndPath("renamed", "nametag_hud"),
                NametagHud::render
        );
        *///?} else {
        HudRenderCallback.EVENT.register(NametagHud::render);
         //?}
    }

    public static NickProfile getProfile(UUID uuid) {
        return NICK_PROFILES.getOrDefault(uuid, NickProfile.DEFAULT);
    }
}
