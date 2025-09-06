package com.leclowndu93150.perfectspawn.mixin;

import com.leclowndu93150.perfectspawn.PerfectSpawn;
import com.leclowndu93150.perfectspawn.config.PSConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer {

    @Shadow
    private ResourceKey<Level> respawnDimension;

    @Shadow
    @Nullable
    private BlockPos respawnPosition;

    @Shadow
    private boolean respawnForced;

    @Shadow
    private float respawnAngle;

    @Shadow
    public abstract ServerLevel serverLevel();

    @Shadow
    public abstract void setRespawnPosition(ResourceKey<Level> dimension, @Nullable BlockPos pos, float angle, boolean forced, boolean sendMessage);

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void afterReadAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            ServerPlayer player = (ServerPlayer)(Object)this;

            if (this.respawnPosition == null) {
                Integer respawnDim = config.getRespawnDimension(player.serverLevel());
                if (respawnDim != null) {
                    ResourceKey<Level> targetDimension = getDimensionFromId(respawnDim);
                    if (targetDimension != null) {
                        this.respawnDimension = targetDimension;
                    }
                }

                BlockPos customSpawn = config.getSpawnPoint(player.serverLevel());
                if (customSpawn != null) {
                    this.respawnPosition = customSpawn;
                }
            }
        }
    }

    @Inject(method = "getRespawnDimension", at = @At("HEAD"), cancellable = true)
    private void overrideRespawnDimension(CallbackInfoReturnable<ResourceKey<Level>> cir) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            Integer respawnDim = config.getRespawnDimension(this.serverLevel());
            if (respawnDim != null) {
                ResourceKey<Level> targetDimension = getDimensionFromId(respawnDim);
                if (targetDimension != null) {
                    cir.setReturnValue(targetDimension);
                }
            }
        }
    }

    @Inject(method = "getRespawnPosition", at = @At("HEAD"), cancellable = true)
    private void overrideRespawnPosition(CallbackInfoReturnable<BlockPos> cir) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            BlockPos customSpawn = config.getSpawnPoint(this.serverLevel());
            if (customSpawn != null) {
                cir.setReturnValue(customSpawn);
            }
        }
    }

    @Inject(method = "getRespawnAngle", at = @At("HEAD"), cancellable = true)
    private void overrideRespawnAngle(CallbackInfoReturnable<Float> cir) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            BlockPos customSpawn = config.getSpawnPoint(this.serverLevel());
            if (customSpawn != null) {
                cir.setReturnValue(0.0F);
            }
        }
    }

    @Inject(method = "isRespawnForced", at = @At("HEAD"), cancellable = true)
    private void overrideRespawnForced(CallbackInfoReturnable<Boolean> cir) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            BlockPos customSpawn = config.getSpawnPoint(this.serverLevel());
            if (customSpawn != null) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(
            method = "setRespawnPosition",
            at = @At("HEAD"),
            cancellable = true
    )
    private void interceptSetRespawnPosition(ResourceKey<Level> dimension, BlockPos pos, float angle, boolean forced, boolean sendMessage, CallbackInfo ci) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            Integer respawnDim = config.getRespawnDimension(this.serverLevel());
            if (respawnDim != null) {
                ResourceKey<Level> targetDimension = getDimensionFromId(respawnDim);
                if (targetDimension != null) {
                    dimension = targetDimension;
                }
            }

            BlockPos customSpawn = config.getSpawnPoint(this.serverLevel());
            if (customSpawn != null) {
                this.respawnPosition = customSpawn;
                this.respawnDimension = dimension;
                this.respawnAngle = 0.0F;
                this.respawnForced = false;
                ci.cancel();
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