package com.sekwah.advancedportals.forge.connector.container;

import com.sekwah.advancedportals.core.connector.containers.EntityContainer;
import com.sekwah.advancedportals.core.connector.containers.WorldContainer;
import com.sekwah.advancedportals.core.serializeddata.BlockLocation;
import com.sekwah.advancedportals.core.serializeddata.PlayerLocation;
import com.sekwah.advancedportals.core.serializeddata.Vector;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

public class ForgeEntityContainer implements EntityContainer {

    private final Entity entity;

    public ForgeEntityContainer(Entity entity) {
        this.entity = entity;
    }

    @Override
    public PlayerLocation getLoc() {
        return new PlayerLocation(this.entity.level().dimension().identifier().toString(),
                this.entity.getX(), this.entity.getY(), this.entity.getZ(),
                this.entity.getYRot(), this.entity.getXRot());
    }

    @Override
    public double getHeight() {
        return this.entity.getBbHeight();
    }

    @Override
    public BlockLocation getBlockLoc() {
        BlockPos pos = this.entity.blockPosition();
        return new BlockLocation(this.entity.level().dimension().identifier().toString(),
                pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public boolean teleport(PlayerLocation location) {
        return false;
    }

    @Override
    public WorldContainer getWorld() {
        return new ForgeWorldContainer(this.entity.level());
    }

    @Override
    public String getName() {
        return this.entity.getName().getString();
    }

    @Override
    public String getWorldName() {
        return this.entity.level().dimension().identifier().toString();
    }

    @Override
    public void setVelocity(Vector vector) {

    }
}
