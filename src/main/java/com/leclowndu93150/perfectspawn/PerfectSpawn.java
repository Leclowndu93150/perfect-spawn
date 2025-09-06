package com.leclowndu93150.perfectspawn;

import com.leclowndu93150.perfectspawn.config.PSConfigHandler;
import com.leclowndu93150.perfectspawn.handler.PSEventHandler;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(PerfectSpawn.MOD_ID)
@Mod.EventBusSubscriber(modid = PerfectSpawn.MOD_ID)
public class PerfectSpawn {
    public static final String MOD_ID = "perfectspawn";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static PerfectSpawn INSTANCE;

    private PSEventHandler eventHandler;
    private PSConfigHandler configHandler;

    public PerfectSpawn() {
        INSTANCE = this;
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        configHandler = new PSConfigHandler();
        eventHandler = new PSEventHandler();

        MinecraftForge.EVENT_BUS.register(eventHandler);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        configHandler.serverStarting(event);
        PSCommand.register(event.getServer().getCommands().getDispatcher());
    }

    public PSConfigHandler getConfigHandler() {
        return configHandler;
    }

    public static void warn(String message) {
        LOGGER.warn(message);
    }

    public static void debug(String message) {
        LOGGER.debug(message);
    }

}