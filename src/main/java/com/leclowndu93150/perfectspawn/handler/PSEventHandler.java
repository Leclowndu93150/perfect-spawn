package com.leclowndu93150.perfectspawn.handler;

import com.leclowndu93150.perfectspawn.PerfectSpawn;
import com.leclowndu93150.perfectspawn.config.PSConfig;
import com.leclowndu93150.perfectspawn.config.internal.Bool;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PSEventHandler {

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onPlayerSleepInBed(PlayerSleepInBedEvent event) {
        PSConfig config = PerfectSpawn.INSTANCE.getConfigHandler().getActiveConfig();
        if (config == null) return;

        Player player = event.getEntity();
        Bool value = config.canSleepHere(player.level());

        if (value == Bool.FALSE) {
            event.setResult(Player.BedSleepingProblem.NOT_POSSIBLE_HERE);
        }
        // TRUE case is handled by MixinDimensionType
    }
}