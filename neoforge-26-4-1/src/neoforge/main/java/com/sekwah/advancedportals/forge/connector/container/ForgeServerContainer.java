package com.sekwah.advancedportals.forge.connector.container;

import com.sekwah.advancedportals.core.connector.containers.PlayerContainer;
import com.sekwah.advancedportals.core.connector.containers.ServerContainer;
import com.sekwah.advancedportals.core.connector.containers.WorldContainer;
import com.sekwah.advancedportals.core.tags.CommandTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.Locale;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ForgeServerContainer implements ServerContainer {
    private static final List<String> COMMON_TRIGGER_BLOCKS = List.of(
            "WATER", "LAVA", "AIR", "NETHER_PORTAL", "END_GATEWAY", "END_PORTAL");

    private static final List<String> ALL_TRIGGER_BLOCKS = BuiltInRegistries.BLOCK.keySet().stream()
            .map(Identifier::toString)
            .map(ForgeServerContainer::formatMaterialName)
            .sorted()
            .collect(Collectors.toList());

    private static String formatMaterialName(String registryName) {
        Identifier id = Identifier.parse(registryName);
        return id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)
                ? id.getPath().toUpperCase(Locale.ROOT)
                : (id.getNamespace() + ":" + id.getPath()).toUpperCase(Locale.ROOT);
    }

    @Override
    public WorldContainer getWorld(String name) {
        return null;
    }

    @Override
    public PlayerContainer getPlayer(String name) {
        return null;
    }

    @Override
    public PlayerContainer getPlayer(UUID name) {
        return null;
    }

    @Override
    public List<String> getAllTriggerBlocks() {
        return ALL_TRIGGER_BLOCKS;
    }

    @Override
    public List<String> getCommonTriggerBlocks() {
        return COMMON_TRIGGER_BLOCKS;
    }

    @Override
    public PlayerContainer[] getPlayers() {
        return new PlayerContainer[0];
    }

    @Override
    public void registerOutgoingChannel(String channel) {

    }

    @Override
    public void registerIncomingChannel(String channel) {

    }

    @Override
    public void dispatchCommand(UUID uuid, String command, CommandTag.CommandLevel commandLevel) {

    }

    @Override
    public String matchMaterialName(String materialName) {
        if (materialName == null) return null;
        String normalized = materialName.trim().toUpperCase(Locale.ROOT);
        if (ALL_TRIGGER_BLOCKS.contains(normalized)) return normalized;
        if (normalized.contains(":")) {
            String namespaced = normalized.toLowerCase(Locale.ROOT);
            return BuiltInRegistries.BLOCK.containsKey(Identifier.parse(namespaced))
                    ? formatMaterialName(namespaced) : null;
        }
        return null;
    }
}
