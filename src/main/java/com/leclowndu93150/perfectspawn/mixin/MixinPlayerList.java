package com.leclowndu93150.perfectspawn.mixin;

import com.leclowndu93150.perfectspawn.PerfectSpawn;
import com.leclowndu93150.perfectspawn.config.PSConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public class MixinPlayerList {

    @Shadow
    @Final
    private MinecraftServer server;

    @ModifyVariable(
            method = "placeNewPlayer",
            at = @At(value = "STORE"),
            ordinal = 0
    )
    private ServerLevel modifyInitialLevel(ServerLevel serverLevel, Connection connection, ServerPlayer player) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();

        if (config != null) {
            int initialDim = config.getInitialSpawnDimension();
            ResourceKey<Level> targetDimension = getDimensionFromId(initialDim);

            if (targetDimension != null) {
                ServerLevel targetLevel = this.server.getLevel(targetDimension);
                if (targetLevel != null) {
                    player.setServerLevel(targetLevel);

                    // Set custom spawn position if configured
                    BlockPos customSpawn = config.getSpawnPoint(targetLevel);
                    if (customSpawn != null) {
                        player.moveTo(customSpawn.getX() + 0.5, customSpawn.getY(), customSpawn.getZ() + 0.5);
                    }

                    return targetLevel;
                }
            }
        }

        return serverLevel;
    }

    @Inject(
            method = "placeNewPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;addNewPlayer(Lnet/minecraft/server/level/ServerPlayer;)V"
            )
    )
    private void beforeAddNewPlayer(Connection connection, ServerPlayer player, CallbackInfo ci) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            BlockPos customSpawn = config.getSpawnPoint(player.serverLevel());
            if (customSpawn != null) {
                player.moveTo(customSpawn.getX() + 0.5, customSpawn.getY(), customSpawn.getZ() + 0.5);
            }
        }
    }

    private ResourceKey<Level> getDimensionFromId(int id) {
        return switch (id) {
            case 0 -> Level.OVERWORLD;
            case -1 -> Level.NETHER;
            case 1 -> Level.END;
            default -> Level.OVERWORLD;
        };
    }
}