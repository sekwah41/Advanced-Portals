package com.sekwah.advancedportals.forge.connector.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.sekwah.advancedportals.core.commands.CommandTemplate;
import com.sekwah.advancedportals.forge.connector.container.ForgeCommandSenderContainer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ForgeCommandHandler implements Command<CommandSourceStack>, ServerOnlyCustomSuggestion {
    private final CommandTemplate commandExecutor;

    public ForgeCommandHandler(CommandTemplate commandExecutor) {
        this.commandExecutor = commandExecutor;
    }

    @Override
    public int run(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        var input = context.getInput().split(" ");
        var command = input[0];
        var args = new String[input.length - 1];
        System.arraycopy(input, 1, args, 0, input.length - 1);
        commandExecutor.onCommand(new ForgeCommandSenderContainer(context.getSource()), command, args);

        return Command.SINGLE_SUCCESS;
    }

    @Override
    public CompletableFuture<Suggestions> generate(MinecraftServer server,
            CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        if (!(context.getSource().entity() instanceof ServerPlayer player)) {
            return Suggestions.empty();
        }

        // Keep the empty final argument when the player types a space.
        String[] args = builder.getRemaining().split(" ", -1);
        List<String> results = commandExecutor.onTabComplete(
                new ForgeCommandSenderContainer(player.createCommandSourceStack()), args);
        if (results == null) {
            return Suggestions.empty();
        }

        var currentWord = builder.createOffset(builder.getInput().lastIndexOf(' ') + 1);
        results.forEach(currentWord::suggest);
        return currentWord.buildFuture();
    }
}
