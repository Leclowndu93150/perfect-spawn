package com.leclowndu93150.perfectspawn.mixin;

import com.leclowndu93150.perfectspawn.PerfectSpawn;
import com.leclowndu93150.perfectspawn.config.PSConfig;
import com.leclowndu93150.perfectspawn.config.internal.Bool;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionType.class)
public class MixinDimensionType {

    @Inject(method = "bedWorks", at = @At("HEAD"), cancellable = true)
    private void overrideBedWorks(CallbackInfoReturnable<Boolean> cir) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                for (var level : server.getAllLevels()) {
                    if (level.dimensionType() == (Object) this) {
                        Bool canSleep = config.canSleepHere(level);
                        if (canSleep == Bool.TRUE) {
                            cir.setReturnValue(true);
                            return;
                        } else if (canSleep == Bool.FALSE) {
                            cir.setReturnValue(false);
                            return;
                        }
                        break;
                    }
                }
            }
        }
    }

    @Inject(method = "respawnAnchorWorks", at = @At("HEAD"), cancellable = true)
    private void overrideRespawnAnchorWorks(CallbackInfoReturnable<Boolean> cir) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config != null) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                for (var level : server.getAllLevels()) {
                    if (level.dimensionType() == (Object) this) {
                        Bool canRespawn = config.canRespawnHere(level);
                        if (canRespawn == Bool.TRUE) {
                            cir.setReturnValue(true);
                            return;
                        } else if (canRespawn == Bool.FALSE) {
                            cir.setReturnValue(false);
                            return;
                        }
                        break;
                    }
                }
            }
        }
    }
}