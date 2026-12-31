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
        //#if MC >= 26.1
        //$$ // 动力矿车：物品 entity_data 只带 Fuel，方向在“放置进世界”这一刻按放置玩家的朝向计算
        //$$ net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
        //$$     if (!(entity instanceof net.minecraft.world.entity.vehicle.minecart.MinecartFurnace furnace)) return;
        //$$     try {
        //$$         java.lang.reflect.Field fuelField = net.minecraft.world.entity.vehicle.minecart.MinecartFurnace.class.getDeclaredField("fuel");
        //$$         fuelField.setAccessible(true);
        //$$         if (fuelField.getInt(furnace) <= 0) return;
        //$$         java.lang.reflect.Field pushField = net.minecraft.world.entity.vehicle.minecart.MinecartFurnace.class.getField("push");
        //$$         Object rawPush = pushField.get(furnace);
        //$$         net.minecraft.world.phys.Vec3 push = rawPush instanceof net.minecraft.world.phys.Vec3 v ? v : net.minecraft.world.phys.Vec3.ZERO;
        //$$         if (push.lengthSqr() > 1.0E-6D) return;
        //$$         net.minecraft.world.entity.player.Player placer = world.getNearestPlayer(furnace, 16.0D);
        //$$         if (placer == null) return;
        //$$         net.minecraft.world.phys.Vec3 look = placer.getLookAngle();
        //$$         double horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
        //$$         if (horizontal <= 1.0E-4D) return;
        //$$         double distance = furnace.position().subtract(placer.position()).horizontalDistance();
        //$$         double magnitude = distance > 0.5D ? distance : 1.0D;
        //$$         pushField.set(furnace, new net.minecraft.world.phys.Vec3(look.x / horizontal * magnitude, 0.0D, look.z / horizontal * magnitude));
        //$$     } catch (Throwable t) {
        //$$         QuickShulkerMod.LOGGER.warn("[QS-MINECART] placement direction hook failed", t);
        //$$     }
        //$$ });
        //#endif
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
