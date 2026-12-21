package com.sekwah.advancedportals.forge;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.sekwah.advancedportals.core.AdvancedPortalsCore;
import com.sekwah.advancedportals.core.CoreListeners;
import com.sekwah.advancedportals.core.module.AdvancedPortalsModule;
import com.sekwah.advancedportals.core.serializeddata.BlockLocation;
import com.sekwah.advancedportals.core.util.GameScheduler;
import com.sekwah.advancedportals.forge.connector.command.ForgeCommandRegister;
import com.sekwah.advancedportals.forge.connector.container.ForgeEntityContainer;
import com.sekwah.advancedportals.forge.connector.container.ForgePlayerContainer;
import com.sekwah.advancedportals.forge.connector.container.ForgeServerContainer;
import com.sekwah.advancedportals.forge.module.ForgeModule;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.File;

@Mod("advancedportals")
public class AdvancedPortalsMod {

    public static final String MOD_ID = "advancedportals";

    private static final Logger LOGGER = LogManager.getLogger(AdvancedPortalsMod.MOD_ID);

    private AdvancedPortalsCore portalsCore;

    @Inject
    private ForgeCommandRegister commandRegister;
    private CoreListeners coreListeners;

    public AdvancedPortalsMod() {
        String version = ModList.get().getModContainerById("minecraft").get().getModInfo().getVersion().toString();

        ForgeServerContainer serverContainer =
                new ForgeServerContainer();

        File advancedPortalsConfigDir = new File(FMLPaths.CONFIGDIR.get().toFile(), "advancedportals");

        this.portalsCore = new AdvancedPortalsCore(
                version, advancedPortalsConfigDir,
                new ForgeInfoLogger(LOGGER), new ForgeServerContainer(), new ForgeModule());
        AdvancedPortalsModule module = this.portalsCore.getModule();

        Injector injector = module.getInjector();

        injector.injectMembers(this);
        injector.injectMembers(this.portalsCore);
        injector.injectMembers(serverContainer);
        this.coreListeners = injector.getInstance(CoreListeners.class);

        // Using the private methods to trigger allows for use of the dependency injection better.
        NeoForge.EVENT_BUS.addListener(this::onServerStarting);
        NeoForge.EVENT_BUS.addListener(this::onLeftClickBlock);
        NeoForge.EVENT_BUS.addListener(this::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(this::onBreakBlock);
        NeoForge.EVENT_BUS.addListener(this::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(this::onEntityTravelToDimension);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedOut);
        NeoForge.EVENT_BUS.addListener(this::onPlayerChangedDimension);

//        Listeners listeners = injector.getInstance(Listeners.class);
//        injector.injectMembers(listeners);
//        this.getServer().getPluginManager().registerEvents(listeners, this);

        GameScheduler scheduler = injector.getInstance(GameScheduler.class);
//        this.getServer().getScheduler().scheduleSyncRepeatingTask(
//                this, scheduler::tick, 1, 1);

//        SpigotWarpEffects warpEffects = new SpigotWarpEffects();
//        injector.injectMembers(warpEffects);
//        warpEffects.registerEffects();

        // Try to do this after setting up everything that would need to be
        // injected to.
        this.portalsCore.onEnable();
    }

    private void setup(final FMLCommonSetupEvent event)
    {
    }

    private void onServerStarting(RegisterCommandsEvent event) {
        this.commandRegister.registerCommandsEvent(event);
    }

    private void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        handleBlockClick(event, true);
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        handleBlockClick(event, false);
    }

    private void handleBlockClick(PlayerInteractEvent event, boolean leftClick) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (isPortalSelector(event.getItemStack())
                && event.getEntity() instanceof ServerPlayer serverPlayer) {
            var pos = event.getPos();
            var block = event.getLevel().getBlockState(pos);

            this.coreListeners.playerInteractWithBlock(new ForgePlayerContainer(serverPlayer),
                    BuiltInRegistries.BLOCK.getKey(block.getBlock()).getPath(),
                    BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getPath(),
                    event.getItemStack().get(DataComponents.CUSTOM_NAME).getString(),
                    new BlockLocation(
                            event.getLevel().dimension().identifier().toString(), pos.getX(), pos.getY(), pos.getZ()),
                    leftClick);

            if (event instanceof ICancellableEvent cancellableEvent) {
                cancellableEvent.setCanceled(true);
            }
        }
    }

    private void onBreakBlock(BreakBlockEvent event) {
        if (!event.getLevel().isClientSide() && isPortalSelector(event.getPlayer().getMainHandItem())) {
            event.setCanceled(true);
            event.setNotifyClient(true);
        }
    }

    private void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ForgePlayerContainer container = new ForgePlayerContainer(player);
        this.coreListeners.playerMove(container, container.getLoc());
    }

    private void onEntityTravelToDimension(EntityTravelToDimensionEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        boolean allowed;
        if (event.getEntity() instanceof ServerPlayer player) {
            ForgePlayerContainer container = new ForgePlayerContainer(player);
            allowed = this.coreListeners.playerPortalEvent(container, container.getLoc());
        } else {
            allowed = this.coreListeners.entityPortalEvent(new ForgeEntityContainer(event.getEntity()));
        }
        if (!allowed) event.setCanceled(true);
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            this.coreListeners.playerJoin(new ForgePlayerContainer(player));
        }
    }

    private void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            this.coreListeners.playerLeave(new ForgePlayerContainer(player));
        }
    }

    private void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        this.coreListeners.worldChange(new ForgePlayerContainer(event.getEntity()));
    }

    private boolean isPortalSelector(ItemStack stack) {
        if (!stack.has(DataComponents.CUSTOM_NAME)) return false;
        String name = stack.get(DataComponents.CUSTOM_NAME).getString();
        return name.equals("§ePortal Region Selector") || name.equals("§5Portal Block Placer");
    }

}
