package com.leclowndu93150.perfectspawn;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class PSCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("perfectspawn")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reload")
                        .executes(context -> {
                            PerfectSpawn.INSTANCE.getConfigHandler().reloadConfig();
                            context.getSource().sendSuccess(() -> Component.literal("PerfectSpawn config reloaded"), true);
                            return 1;
                        }));

        dispatcher.register(command);

        dispatcher.register(Commands.literal("ps").redirect(dispatcher.getRoot().getChild("perfectspawn")));
    }
}