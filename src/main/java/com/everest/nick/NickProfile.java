package com.everest.nick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record NickProfile(String pronouns, String nickname, NickColor pronounColor, NickColor nameColor) {
    public static final NickProfile DEFAULT = new NickProfile("", "", NickColor.WHITE, NickColor.WHITE);

    public static final Codec<NickProfile> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("pronouns", "").forGetter(NickProfile::pronouns),
                    Codec.STRING.optionalFieldOf("nickname", "").forGetter(NickProfile::nickname),
                    NickColor.CODEC.optionalFieldOf("pronoun_color", NickColor.WHITE).forGetter(NickProfile::pronounColor),
                    NickColor.CODEC.optionalFieldOf("name_color", NickColor.WHITE).forGetter(NickProfile::nameColor)
            ).apply(instance, NickProfile::new)
    );

    public NickProfile withPronouns(String pronouns) {
        return new NickProfile(pronouns, nickname, pronounColor, nameColor);
    }

    public NickProfile withNickname(String nickname) {
        return new NickProfile(pronouns, nickname, pronounColor, nameColor);
    }

    public NickProfile withPronounColor(NickColor color) {
        return new NickProfile(pronouns, nickname, color, nameColor);
    }

    public NickProfile withNameColor(NickColor color) {
        return new NickProfile(pronouns, nickname, pronounColor, color);
    }
}
