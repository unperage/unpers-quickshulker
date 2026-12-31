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
        // 动力矿车：放置进世界的那一刻取放置玩家（最近的玩家）朝向作为推力方向；物品 entity_data 只带 Fuel，不带方向
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof net.minecraft.world.entity.vehicle.minecart.MinecartFurnace furnace) {
                net.kyrptonaught.quickshulker.mixin.minecraft.MinecartFurnaceAccessor acc = (net.kyrptonaught.quickshulker.mixin.minecraft.MinecartFurnaceAccessor) (Object) furnace;
                if (acc.QS$getFuel() > 0) {
                    net.minecraft.world.phys.Vec3 push = acc.QS$getPush();
                    if (push == null || push.lengthSqr() < 1.0E-6D) {
                        net.minecraft.world.entity.player.Player placer = world.getNearestPlayer(furnace, 16.0D);
                        if (placer != null) {
                            net.minecraft.world.phys.Vec3 look = placer.getLookAngle();
                            double hl = Math.sqrt(look.x * look.x + look.z * look.z);
                            if (hl > 1.0E-4D) acc.QS$setPush(new net.minecraft.world.phys.Vec3(look.x / hl, 0.0D, look.z / hl));
                        }
                    }
                }
            }
        });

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
        // The close sound used to be played here; it is now requested by the client (ClientUtil.requestCloseSound)
        // so that the player's own sound option and the server's UsingSound permission both apply.
    }

}
