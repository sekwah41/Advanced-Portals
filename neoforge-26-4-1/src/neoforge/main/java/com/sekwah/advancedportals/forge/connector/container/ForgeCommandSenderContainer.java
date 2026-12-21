package com.sekwah.advancedportals.forge.connector.container;

import com.sekwah.advancedportals.core.AdvancedPortalsCore;
import com.sekwah.advancedportals.core.connector.containers.CommandSenderContainer;
import com.sekwah.advancedportals.core.connector.containers.PlayerContainer;
import com.sekwah.advancedportals.core.connector.containers.ServerContainer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

public class ForgeCommandSenderContainer implements CommandSenderContainer {
    private final CommandSourceStack source;

    public ForgeCommandSenderContainer(CommandSourceStack source) {
        this.source = source;
    }

    @Override
    public void sendMessage(String message) {
        this.source.sendSystemMessage(Component.literal(message));
    }

    @Override
    public ServerContainer getServer() {
        return AdvancedPortalsCore.getInstance().getServerContainer();
    }

    @Override
    public PlayerContainer getPlayerContainer() {
        if(this.source.isPlayer()) {
            return new ForgePlayerContainer(this.source.getPlayer());
        }

        return null;
    }

    @Override
    public boolean isOp() {
        return this.source.permissions().hasPermission(Permissions.COMMANDS_OWNER);
    }

    @Override
    public boolean hasPermission(String permission) {
        return false;
    }
}
