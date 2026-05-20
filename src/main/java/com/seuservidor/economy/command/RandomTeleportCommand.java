package com.seuservidor.economy.command;

import com.mojang.brigadier.CommandDispatcher;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.TeleportConfig;
import com.seuservidor.economy.teleport.RandomTeleportState;
import com.seuservidor.economy.util.Texts;
import net.minecraft.block.BlockState;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;

import java.util.Map;

public final class RandomTeleportCommand {
    private RandomTeleportCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("rtp")
                .executes(context -> execute(context.getSource())));
    }

    private static int execute(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        TeleportConfig config = EconomyMod.teleportConfig();
        if (!config.rtpEnabled) {
            player.sendMessage(Texts.message("rtp.disabled"), false);
            return 0;
        }
        if (config.rtpOverworldOnly && player.getWorld().getRegistryKey() != World.OVERWORLD) {
            player.sendMessage(Texts.message("rtp.overworld_only"), false);
            return 0;
        }

        int remaining = remainingCooldownSeconds(player, config);
        if (remaining > 0) {
            player.sendMessage(Texts.message("rtp.cooldown", Map.of("time", formatDuration(remaining))), false);
            return 0;
        }

        if (config.rtpPrice > 0L) {
            TransactionResult payment = EconomyMod.getEconomy(player.getServer()).withdraw(
                    player.getUuid(),
                    player.getName().getString(),
                    config.rtpPrice,
                    TransactionType.RANDOM_TELEPORT
            );
            if (!payment.success()) {
                player.sendMessage(Texts.message(payment.messageKey()), false);
                return 0;
            }
        }

        BlockPos destination = findDestination(player.getServerWorld(), player, config);
        if (destination == null) {
            if (config.rtpPrice > 0L) {
                EconomyMod.getEconomy(player.getServer()).deposit(
                        player.getUuid(),
                        player.getName().getString(),
                        config.rtpPrice,
                        TransactionType.RANDOM_TELEPORT
                );
            }
            player.sendMessage(Texts.message("rtp.failed"), false);
            return 0;
        }

        RandomTeleportState.get(player.getServer()).markUsed(player.getUuid(), System.currentTimeMillis());
        player.teleport(player.getServerWorld(), destination.getX() + 0.5D, destination.getY(), destination.getZ() + 0.5D, player.getYaw(), player.getPitch());
        player.getServer().saveAll(false, false, true);
        player.sendMessage(Texts.message("rtp.success", Map.of(
                "x", Integer.toString(destination.getX()),
                "y", Integer.toString(destination.getY()),
                "z", Integer.toString(destination.getZ())
        )), false);
        return 1;
    }

    private static BlockPos findDestination(ServerWorld world, ServerPlayerEntity player, TeleportConfig config) {
        Random random = world.getRandom();
        BlockPos center = config.rtpUseWorldSpawnAsCenter ? world.getSpawnPos() : player.getBlockPos();
        WorldBorder border = world.getWorldBorder();
        for (int i = 0; i < config.rtpMaxAttempts; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int radius = config.rtpMinRadius + random.nextInt(config.rtpMaxRadius - config.rtpMinRadius + 1);
            int x = center.getX() + (int) Math.round(Math.cos(angle) * radius);
            int z = center.getZ() + (int) Math.round(Math.sin(angle) * radius);
            BlockPos column = new BlockPos(x, world.getTopY(), z);
            BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
            if (!border.contains(top)) {
                continue;
            }
            BlockPos feet = top;
            BlockPos ground = feet.down();
            BlockState groundState = world.getBlockState(ground);
            BlockState feetState = world.getBlockState(feet);
            BlockState headState = world.getBlockState(feet.up());
            if (!groundState.isSolidBlock(world, ground) || !feetState.isAir() || !headState.isAir()) {
                continue;
            }
            if (groundState.getFluidState().isEmpty()) {
                return feet;
            }
        }
        return null;
    }

    private static int remainingCooldownSeconds(ServerPlayerEntity player, TeleportConfig config) {
        if (config.rtpCooldownSeconds <= 0) {
            return 0;
        }
        long last = RandomTeleportState.get(player.getServer()).lastUseMillis(player.getUuid());
        if (last <= 0L) {
            return 0;
        }
        long remaining = config.rtpCooldownSeconds * 1000L - (System.currentTimeMillis() - last);
        return remaining <= 0L ? 0 : (int) Math.ceil(remaining / 1000.0D);
    }

    private static String formatDuration(int seconds) {
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        if (minutes > 0) {
            return minutes + "m " + secs + "s";
        }
        return secs + "s";
    }
}
