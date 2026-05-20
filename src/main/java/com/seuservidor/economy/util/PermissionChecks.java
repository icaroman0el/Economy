package com.seuservidor.economy.util;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.server.command.ServerCommandSource;

public final class PermissionChecks {
    private PermissionChecks() {
    }

    public static boolean canUseAdminCommands(ServerCommandSource source) {
        return source.hasPermissionLevel(EconomyMod.economyConfig().adminPermissionLevel);
    }
}
