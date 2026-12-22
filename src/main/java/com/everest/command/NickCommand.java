package com.everest.command;

import com.everest.nick.NickColor;
import com.everest.nick.NickManager;
import com.everest.nick.NickProfile;
import com.everest.text.NickFormatter;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public final class NickCommand {
    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("nick")
                        .executes(context -> {
                            var player = context.getSource().getPlayerOrException();
                            NickProfile profile = NickManager.getProfile(
                                    context.getSource().getServer(), player.getUUID());

                            context.getSource().sendSuccess(() -> Component.literal("Your profile: "), false);
                            context.getSource().sendSuccess(() -> NickFormatter.formatProfile(profile), false);
                            return 1;
                        })
                        .then(Commands.literal("pronouns")
                                .then(Commands.literal("set")
                                        .then(Commands.argument("pronouns", CommandArgs.greedyString())
                                                .executes(context -> setText(context, "pronouns",
                                                        "Pronouns cannot be empty.", "Pronouns set to ",
                                                        NickManager::setPronouns))))
                                .then(colors("colour", "Pronoun colour updated.",
                                        "Pronoun gradient updated.", NickManager::setPronounColor)))
                        .then(Commands.literal("name")
                                .then(Commands.literal("nick")
                                        .then(Commands.argument("nickname", CommandArgs.greedyString())
                                                .executes(context -> setText(context, "nickname",
                                                        "Nickname cannot be empty.", "Nickname set to ",
                                                        NickManager::setNickname))))
                                .then(colors("color", "Nickname colour updated.",
                                        "Nickname gradient updated.", NickManager::setNameColor)))
                )
        );
    }

    private interface Setter<T> {
        void set(MinecraftServer server, UUID uuid, T value);
    }

    private static int setText(CommandContext<CommandSourceStack> context, String argument,
                               String emptyMessage, String successPrefix, Setter<String> setter)
            throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        String value = CommandArgs.getString(context, argument).trim();

        if (value.isEmpty()) {
            return failure(context, emptyMessage);
        }

        setter.set(context.getSource().getServer(), player.getUUID(), value);
        return success(context, successPrefix + value);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> colors(
            String literal, String solidMessage, String gradientMessage, Setter<NickColor> setter) {
        return Commands.literal(literal)
                .then(Commands.literal("set")
                        .then(Commands.argument("hex_color", CommandArgs.word()).executes(context -> {
                            var player = context.getSource().getPlayerOrException();

                            try {
                                NickColor color = NickColor.solid(
                                        parseHex(CommandArgs.getString(context, "hex_color")));
                                setter.set(context.getSource().getServer(), player.getUUID(), color);
                                return success(context, solidMessage);
                            } catch (IllegalArgumentException exception) {
                                return failure(context, "Invalid hex colour.");
                            }
                        })))
                .then(Commands.literal("gradient")
                        .then(Commands.argument("hex_colors", CommandArgs.greedyString()).executes(context -> {
                            var player = context.getSource().getPlayerOrException();

                            try {
                                NickColor color = NickColor.gradient(
                                        parseColors(CommandArgs.getString(context, "hex_colors")));
                                setter.set(context.getSource().getServer(), player.getUUID(), color);
                                return success(context, gradientMessage);
                            } catch (IllegalArgumentException exception) {
                                return failure(context, "Invalid gradient colours.");
                            }
                        })));
    }

    private static int parseHex(String hex) {
        String value = hex.startsWith("#") ? hex.substring(1) : hex;

        if (!value.matches("[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("Invalid colour");
        }

        return Integer.parseInt(value, 16);
    }

    private static List<Integer> parseColors(String input) {
        String[] values = input.trim().split("\\s+");

        if (values.length == 0 || values[0].isEmpty()) {
            throw new IllegalArgumentException("No colours provided");
        }

        return Arrays.stream(values).map(NickCommand::parseHex).toList();
    }

    private static int success(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendSuccess(() -> Component.literal(message), false);
        return 1;
    }

    private static int failure(CommandContext<CommandSourceStack> context, String message) {
        context.getSource().sendFailure(Component.literal(message));
        return 0;
    }
}
