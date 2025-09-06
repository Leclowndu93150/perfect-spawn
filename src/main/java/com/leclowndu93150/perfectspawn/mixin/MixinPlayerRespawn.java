package com.leclowndu93150.perfectspawn.mixin;

import com.leclowndu93150.perfectspawn.PerfectSpawn;
import com.leclowndu93150.perfectspawn.config.PSConfig;
import net.minecraft.core.BlockPos;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerList.class)
public class MixinPlayerRespawn {

    @Shadow
    @Final
    private MinecraftServer server;

    @ModifyVariable(
            method = "respawn",
            at = @At(value = "STORE"),
            ordinal = 1
    )
    private ServerLevel modifyRespawnLevel(ServerLevel serverLevel, ServerPlayer player, boolean keepEverything) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            Integer respawnDim = config.getRespawnDimension(player.serverLevel());
            if (respawnDim != null) {
                ResourceKey<Level> targetDimension = getDimensionFromId(respawnDim);
                if (targetDimension != null) {
                    ServerLevel targetLevel = this.server.getLevel(targetDimension);
                    if (targetLevel != null) {
                        return targetLevel;
                    }
                }
            }
        }
        return serverLevel;
    }

    @Inject(
            method = "respawn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;moveTo(DDDFF)V"
            )
    )
    private void beforeMoveTo(ServerPlayer player, boolean keepEverything, CallbackInfoReturnable<ServerPlayer> cir) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            ServerPlayer newPlayer = cir.getReturnValue();
            if (newPlayer != null) {
                BlockPos customSpawn = config.getSpawnPoint(newPlayer.serverLevel());
                if (customSpawn != null) {
                    newPlayer.moveTo(customSpawn.getX() + 0.5, customSpawn.getY(), customSpawn.getZ() + 0.5, newPlayer.getYRot(), newPlayer.getXRot());
                }
            }
        }
    }

    private ResourceKey<Level> getDimensionFromId(int id) {
        return switch (id) {
            case 0 -> Level.OVERWORLD;
            case -1 -> Level.NETHER;
            case 1 -> Level.END;
            default -> null;
        };
    }
}