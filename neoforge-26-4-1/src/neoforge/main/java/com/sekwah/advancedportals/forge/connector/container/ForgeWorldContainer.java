package com.sekwah.advancedportals.forge.connector.container;

import com.sekwah.advancedportals.core.connector.containers.WorldContainer;
import com.sekwah.advancedportals.core.data.BlockAxis;
import com.sekwah.advancedportals.core.portal.AdvancedPortal;
import com.sekwah.advancedportals.core.serializeddata.BlockLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.Locale;

public class ForgeWorldContainer implements WorldContainer {
    private final Level level;

    public ForgeWorldContainer(Level level) {
        this.level = level;
    }

    private BlockPos blockPos(BlockLocation location) {
        return new BlockPos(location.getPosX(), location.getPosY(), location.getPosZ());
    }

    @Override
    public void setBlock(BlockLocation location, String material) {
        Identifier id = Identifier.parse(material.toLowerCase());
        Block block = BuiltInRegistries.BLOCK.getValue(id);
        if (block != null) this.level.setBlock(blockPos(location), block.defaultBlockState(), 3);
    }

    @Override
    public String getBlock(BlockLocation location) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(this.level.getBlockState(blockPos(location)).getBlock());
        return id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)
                ? id.getPath().toUpperCase(Locale.ROOT)
                : (id.getNamespace() + ":" + id.getPath()).toUpperCase(Locale.ROOT);
    }

    @Override
    public boolean isWaterlogged(BlockLocation location) {
        BlockState state = this.level.getBlockState(blockPos(location));
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                && state.getValue(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public void disableBeacon(BlockLocation location) {
        // NeoForge does not expose Spigot's EndGateway age operation here. Need to directly access
    }

    @Override
    public BlockAxis getBlockAxis(BlockLocation location) {
        BlockState state = this.level.getBlockState(blockPos(location));
        if (!state.hasProperty(BlockStateProperties.AXIS)) return null;
        try {
            return BlockAxis.valueOf(state.getValue(BlockStateProperties.AXIS).getName().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Override
    public void setBlockAxis(BlockLocation location, BlockAxis axis) {
        BlockPos pos = blockPos(location);
        BlockState state = this.level.getBlockState(pos);
        if (state.hasProperty(BlockStateProperties.AXIS)) {
            this.level.setBlock(pos, state.setValue(BlockStateProperties.AXIS,
                    net.minecraft.core.Direction.Axis.valueOf(axis.name())), 3);
        }
    }

    @Override
    public void disableBeacon(AdvancedPortal portal) {
        // NeoForge does not expose Spigot's EndGateway age operation here. Need to directly access.
    }
}
