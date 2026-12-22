package com.everest.nick;

import com.mojang.serialization.Codec;

import java.util.List;

public record NickColor(List<Integer> colors) {
    public static final NickColor WHITE = new NickColor(List.of(0xFFFFFF));

    public static final Codec<NickColor> CODEC = Codec.INT.listOf()
            .xmap(NickColor::new, NickColor::colors);

    public NickColor {
        colors = List.copyOf(colors);

        if (colors.isEmpty()) {
            throw new IllegalArgumentException("A colour requires at least one colour");
        }

        for (int color : colors) {
            if (color < 0 || color > 0xFFFFFF) {
                throw new IllegalArgumentException("Invalid RGB colour");
            }
        }
    }

    public boolean isGradient() {
        return colors.size() > 1;
    }

    public int getColor() {
        return colors.getFirst();
    }

    public static NickColor solid(int color) {
        return new NickColor(List.of(color));
    }

    public static NickColor gradient(List<Integer> colors) {
        return new NickColor(colors);
    }
}
