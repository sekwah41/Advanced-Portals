package com.sekwah.advancedportals.forge.connector.command;

import com.google.inject.Inject;
import com.mojang.brigadier.CommandDispatcher;
import com.sekwah.advancedportals.core.commands.CommandTemplate;
import com.sekwah.advancedportals.core.connector.commands.CommandRegister;
import com.sekwah.advancedportals.core.util.InfoLogger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.HashMap;
import java.util.Map;

public class ForgeCommandRegister implements CommandRegister {

    @Inject
    private InfoLogger infoLogger;

    private Map<String, CommandTemplate> commands = new HashMap<>();

    @Override
    public void registerCommand(String commandName, CommandTemplate commandExecutor) {
        this.infoLogger.info("Registering command: " + commandName);
        this.commands.put(commandName, commandExecutor);
    }


    public void registerCommandsEvent(RegisterCommandsEvent event) {
        // Register commands on server start
        this.infoLogger.info("Registering commands on server start");

        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        for ( Map.Entry<String, CommandTemplate> entry : commands.entrySet()) {
            String commandName = entry.getKey();
            CommandTemplate commandExecutor = entry.getValue();

            ForgeCommandHandler commandHandler = new ForgeCommandHandler(commandExecutor);

            registerRoot(dispatcher, commandName, commandHandler);
            if ("destination".equals(commandName)) {
                registerRoot(dispatcher, "desti", commandHandler);
            }
        }
    }

    private void registerRoot(CommandDispatcher<CommandSourceStack> dispatcher,
                              String name, ForgeCommandHandler commandHandler) {
        dispatcher.register(Commands.literal(name)
                .executes(commandHandler)
                .then(Commands.argument("arg", StringArgument.greedyString())
                        .suggests(SuggestionProviders.serverOnly(commandHandler))
                        .executes(commandHandler)));
    }
}
