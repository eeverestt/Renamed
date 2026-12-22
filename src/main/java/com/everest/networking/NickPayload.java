package com.everest.networking;

import com.everest.nick.NickColor;
import com.everest.nick.NickProfile;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record NickPayload(String uuid, String pronouns, String nickname, String pronounColors, String nameColors) implements CustomPacketPayload {
    public static final Type<NickPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("nameless", "nick_profile")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, NickPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, NickPayload::uuid,
                    ByteBufCodecs.STRING_UTF8, NickPayload::pronouns,
                    ByteBufCodecs.STRING_UTF8, NickPayload::nickname,
                    ByteBufCodecs.STRING_UTF8, NickPayload::pronounColors,
                    ByteBufCodecs.STRING_UTF8, NickPayload::nameColors,
                    NickPayload::new
            );

    public static NickPayload of(java.util.UUID uuid, NickProfile profile) {
        return new NickPayload(
                uuid.toString(),
                profile.pronouns(),
                profile.nickname(),
                encodeColors(profile.pronounColor()),
                encodeColors(profile.nameColor())
        );
    }

    public NickProfile toProfile() {
        return new NickProfile(pronouns, nickname, decodeColors(pronounColors), decodeColors(nameColors));
    }

    private static String encodeColors(NickColor color) {
        return color.colors().stream()
                .map(value -> String.format("%06X", value))
                .collect(java.util.stream.Collectors.joining(" "));
    }

    private static NickColor decodeColors(String value) {
        return NickColor.gradient(
                java.util.Arrays.stream(value.split(" "))
                        .map(hex -> Integer.parseInt(hex, 16))
                        .toList()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
