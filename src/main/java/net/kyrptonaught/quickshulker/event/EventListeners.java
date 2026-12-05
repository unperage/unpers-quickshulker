// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.event;

//#if MC >= 26.1
//$$ import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
//#else
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
//#endif
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.util.NestedMenus;
import net.kyrptonaught.quickshulker.api.ItemInventoryContainer;
import net.kyrptonaught.quickshulker.api.Util;
import net.kyrptonaught.quickshulker.util.EnderChestSyncHandler;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.server.level.ServerPlayer;

public class EventListeners {

    public static void registerEventListeners() {

        // Log in
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> EnderChestSyncHandler.syncEnderChestContent(handler.player));

        // Respawn
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> EnderChestSyncHandler.syncEnderChestContent(newPlayer));

        // Change dimension
        //#if MC >= 26.1
        //$$ ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
        //#else
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
        //#endif
            EnderChestSyncHandler.syncEnderChestContent(player);
        });

    }

    // Open container
    public static void containerOpenedListener(ServerPlayer player) {
        if(player.containerMenu instanceof ChestMenu chestMenu && chestMenu.getContainer() == player.getEnderChestInventory()) {
            EnderChestSyncHandler.syncOnContainerOpened(player, chestMenu);
        }
    }

    public static void containerClosedListener(ServerPlayer player){
        // The "leave everything" gesture arrives as CloseAllPacket: the extra key is configurable, so only the
        // client knows which physical key it is bound to.
        if(QuickShulkerMod.getConfig().playSound) {
            int selectedSlot = ((ItemInventoryContainer) player.containerMenu).QS$getUsedSlotInPlayerInv();
            if (selectedSlot != -1) Util.playCloseSound(player, selectedSlot);
        }
    }

}
