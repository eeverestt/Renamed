package com.everest.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
//? if >=26.4 {
/*import net.minecraft.commands.arguments.StringArgument;
*///?} else {
import com.mojang.brigadier.arguments.StringArgumentType;
//?}

/** 26.4 rejects Brigadier's own argument types, so pick the right one here. */
final class CommandArgs {
    static ArgumentType<String> word() {
        //? if >=26.4 {
        /*return StringArgument.word();
        *///?} else {
        return StringArgumentType.word();
        //?}
    }

    static ArgumentType<String> greedyString() {
        //? if >=26.4 {
        /*return StringArgument.greedyString();
        *///?} else {
        return StringArgumentType.greedyString();
        //?}
    }

    static String getString(CommandContext<?> context, String name) {
        return context.getArgument(name, String.class);
    }
}
