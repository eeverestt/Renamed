package com.everest.text;

import com.everest.nick.NickColor;
import com.everest.nick.NickProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.List;

public final class NickFormatter {
    private NickFormatter() {}

    public static Component formatName(NickProfile profile) {
        if (profile.nickname().isEmpty()) {
            return Component.empty();
        }

        return gradient(profile.nickname(), profile.nameColor());
    }

    public static Component formatPronouns(NickProfile profile) {
        if (profile.pronouns().isEmpty()) {
            return Component.empty();
        }

        return gradient(profile.pronouns(), profile.pronounColor());
    }

    public static Component formatProfile(NickProfile profile) {
        MutableComponent result = Component.empty();

        if (!profile.nickname().isEmpty()) {
            result.append(formatName(profile));
        }

        if (!profile.pronouns().isEmpty()) {
            if (!profile.nickname().isEmpty()) {
                result.append(Component.literal(" "));
            }

            result.append(Component.literal("("));
            result.append(formatPronouns(profile));
            result.append(Component.literal(")"));
        }

        return result;
    }

    public static Component gradient(String text, NickColor color) {
        int[] characters = text.codePoints().toArray();
        List<Integer> colors = color.colors();

        MutableComponent result = Component.empty();

        for (int i = 0; i < characters.length; i++) {
            double progress = characters.length == 1
                    ? 0.0
                    : (double) i / (characters.length - 1);

            int rgb = interpolate(colors, progress);
            String character = new String(Character.toChars(characters[i]));

            result.append(Component.literal(character)
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))));
        }

        return result;
    }

    private static int interpolate(List<Integer> colors, double progress) {
        if (colors.size() == 1) {
            return colors.getFirst();
        }

        double scaled = progress * (colors.size() - 1);
        int index = Math.min((int) scaled, colors.size() - 2);
        double local = scaled - index;

        int first = colors.get(index);
        int second = colors.get(index + 1);

        int red = interpolateChannel(first >> 16 & 0xFF, second >> 16 & 0xFF, local);
        int green = interpolateChannel(first >> 8 & 0xFF, second >> 8 & 0xFF, local);
        int blue = interpolateChannel(first & 0xFF, second & 0xFF, local);

        return red << 16 | green << 8 | blue;
    }

    private static int interpolateChannel(int first, int second, double progress) {
        return (int) Math.round(first + (second - first) * progress);
    }
}
