package com.seuservidor.economy.economy;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionType;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.UUID;

public final class TransactionLogger {
    private final Path logFile = FabricLoader.getInstance().getGameDir()
            .resolve("logs")
            .resolve(EconomyMod.MOD_ID + "-transactions.log");

    public void log(TransactionType type, UUID from, UUID to, long amount, long resultingBalance) {
        String line = "%s type=%s from=%s to=%s amount=%d resultingBalance=%d%n".formatted(
                Instant.now(),
                type,
                from == null ? "server" : from,
                to == null ? "server" : to,
                amount,
                resultingBalance
        );

        try {
            Files.createDirectories(logFile.getParent());
            Files.writeString(logFile, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException exception) {
            EconomyMod.LOGGER.warn("Failed to write economy transaction log", exception);
        }
    }
}
