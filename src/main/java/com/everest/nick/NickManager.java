package com.everest.nick;

import com.everest.networking.NickPayload;
import com.everest.nick.NickProfile;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class NickManager {
    private NickManager() {}

    public static void init() {
        //? if >=26.1 {
        PayloadTypeRegistry.clientboundPlay().register(NickPayload.TYPE, NickPayload.CODEC);
        //?} else {
        /*PayloadTypeRegistry.playS2C().register(NickPayload.TYPE, NickPayload.CODEC);
        *///?}

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> syncAll(handler.getPlayer(), server));
    }

    public static NickProfile getProfile(MinecraftServer server, UUID uuid) {
        return NickData.get(server).get(uuid);
    }

    public static void setProfile(MinecraftServer server, UUID uuid, NickProfile profile) {
        NickData.get(server).set(uuid, profile);

        ServerPlayer target = server.getPlayerList().getPlayer(uuid);

        if (target != null) {
            refreshTabName(server, target);
        }

        syncAll(server, uuid, profile);
    }

    private static void refreshTabName(MinecraftServer server, ServerPlayer target) {
        ClientboundPlayerInfoUpdatePacket packet = new ClientboundPlayerInfoUpdatePacket(
                ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, target);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(packet);
        }
    }

    public static void setPronouns(MinecraftServer server, UUID uuid, String pronouns) {
        setProfile(server, uuid, getProfile(server, uuid).withPronouns(pronouns));
    }

    public static void setNickname(MinecraftServer server, UUID uuid, String nickname) {
        setProfile(server, uuid, getProfile(server, uuid).withNickname(nickname));
    }

    public static void setPronounColor(MinecraftServer server, UUID uuid, NickColor color) {
        setProfile(server, uuid, getProfile(server, uuid).withPronounColor(color));
    }

    public static void setNameColor(MinecraftServer server, UUID uuid, NickColor color) {
        setProfile(server, uuid, getProfile(server, uuid).withNameColor(color));
    }

    public static void syncAll(MinecraftServer server, UUID uuid, NickProfile profile) {
        NickPayload payload = NickPayload.of(uuid, profile);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private static void syncAll(ServerPlayer joining, MinecraftServer server) {
        NickData.get(server).getAll().forEach((uuid, profile) ->
                ServerPlayNetworking.send(joining, NickPayload.of(UUID.fromString(uuid), profile)));
    }
}
