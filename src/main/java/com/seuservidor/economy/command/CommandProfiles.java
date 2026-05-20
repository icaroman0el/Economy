package com.seuservidor.economy.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.seuservidor.economy.util.Texts;
import net.minecraft.command.argument.GameProfileArgumentType;
import net.minecraft.server.command.ServerCommandSource;

import java.util.Collection;

final class CommandProfiles {
    private static final SimpleCommandExceptionType MULTIPLE_PLAYERS =
            new SimpleCommandExceptionType(Texts.message("error.multiple_players"));

    private CommandProfiles() {
    }

    static GameProfile single(CommandContext<ServerCommandSource> context, String argumentName) throws CommandSyntaxException {
        Collection<GameProfile> profiles = GameProfileArgumentType.getProfileArgument(context, argumentName);
        if (profiles.size() != 1) {
            throw MULTIPLE_PLAYERS.create();
        }
        return profiles.iterator().next();
    }

    static String displayName(GameProfile profile) {
        return profile.getName() == null || profile.getName().isBlank() ? profile.getId().toString() : profile.getName();
    }
}
