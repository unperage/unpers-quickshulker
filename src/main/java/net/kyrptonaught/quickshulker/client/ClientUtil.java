// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.ItemInventoryContainer;
import net.kyrptonaught.quickshulker.api.Util;
import net.kyrptonaught.quickshulker.mixin.minecraft.CreativeSlotMixin;
import net.kyrptonaught.quickshulker.network.OpenShulkerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public class ClientUtil {

    public static boolean CheckAndSend(ItemStack stack, int slot) {
        if (Util.isOpenableItem(stack)) {
            SendOpenPacket(slot);
            return true;
        }
        return false;
    }

    /**
     * Same as {@link #CheckAndSend}, but for a stack that sits in another container: the slot is encoded so
     * the server can tell it apart from an inventory slot and read the stack from the open menu instead.
     */
    public static boolean CheckAndSendMenuSlot(ItemStack stack, int menuSlotIndex) {
        if (Util.isOpenableItem(stack)) {
            SendOpenPacket(ItemInventoryContainer.encodeMenuSlot(menuSlotIndex));
            return true;
        }
        return false;
    }

    private static void SendOpenPacket(int slot) {
        // The nesting switch is a client setting, so it has to ride along: the server has no way to read it.
        // So does the origin: a screen being open means the request came from a slot on that screen (inventory,
        // creative inventory, another container) and closing should return there, while no screen means the item
        // was used from the world and closing should land back in the world.
        //#if MC >= 26.2
        //$$ boolean fromScreen = Minecraft.getInstance().gui.screen() != null;
        //#else
        boolean fromScreen = Minecraft.getInstance().screen != null;
        //#endif

        OpenShulkerPacket.sendOpenPacket(slot, QuickShulkerMod.getConfig().nestedScreens, fromScreen);
    }

    public static boolean isCreativeScreen(Player player) {
        return player.containerMenu instanceof CreativeModeInventoryScreen.ItemPickerMenu;

    }

    public static int getSlotId(AbstractContainerMenu handler, Slot slot) {
        if (handler instanceof CreativeModeInventoryScreen.ItemPickerMenu) {
            //#if MC >= 26.2
            //$$ if (((CreativeModeInventoryScreen) Minecraft.getInstance().gui.screen()).isInventoryOpen() && slot instanceof CreativeModeInventoryScreen.SlotWrapper) {
            //#else
            if (Minecraft.getInstance().screen != null && ((CreativeModeInventoryScreen) Minecraft.getInstance().screen).isInventoryOpen() && slot instanceof CreativeModeInventoryScreen.SlotWrapper) {
                //#endif
                return ((CreativeSlotMixin) slot).getTarget().index;
            }
        }
        return slot.index;
    }

    public static int getPlayerInvSlot(AbstractContainerMenu handler, Slot slot) {
        if (handler instanceof CreativeModeInventoryScreen.ItemPickerMenu) {
            //#if MC >= 26.2
            //$$ if (((CreativeModeInventoryScreen) Minecraft.getInstance().gui.screen()).isInventoryOpen() && slot instanceof CreativeModeInventoryScreen.SlotWrapper) {
            //#else
            if (Minecraft.getInstance().screen != null && ((CreativeModeInventoryScreen) Minecraft.getInstance().screen).isInventoryOpen() && slot instanceof CreativeModeInventoryScreen.SlotWrapper) {
                //#endif
                return ((CreativeSlotMixin) slot).getTarget().getContainerSlot();
            }
        }
        return slot.getContainerSlot();
    }
}
