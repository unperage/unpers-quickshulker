// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.ItemInventoryContainer;
import net.kyrptonaught.quickshulker.api.Util;
import net.kyrptonaught.quickshulker.api.QuickOpenableRegistry;
import net.kyrptonaught.quickshulker.api.QuickShulkerData;
import net.kyrptonaught.quickshulker.network.ItemSoundPacket;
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
        return tryOpen(stack, slot);
    }

    /**
     * Same as {@link #CheckAndSend}, but for a stack that sits in another container: the slot is encoded so
     * the server can tell it apart from an inventory slot and read the stack from the open menu instead.
     */
    public static boolean CheckAndSendMenuSlot(ItemStack stack, int menuSlotIndex) {
        return tryOpen(stack, ItemInventoryContainer.encodeMenuSlot(menuSlotIndex));
    }

    /** 能打开则请求打开音效并发打开包；encodedSlot 已经按来源编码好（物品栏槽位原样 / 菜单槽位为负数）。 */
    private static boolean tryOpen(ItemStack stack, int encodedSlot) {
        if (!Util.isOpenableItem(Minecraft.getInstance().player, stack)) return false;
        requestOpenSound(stack);
        SendOpenPacket(encodedSlot);
        return true;
    }

    /**
     * Asks the server to broadcast the "opened" sound for this stack. Only when the item interaction sound option is
     * on; the server checks whether this player may broadcast before playing it for everyone nearby.
     */
    public static void requestOpenSound(ItemStack stack) {
        if (!QuickShulkerMod.getConfig().playSound) return;
        QuickShulkerData data = QuickOpenableRegistry.getQuickie(stack.getItem());
        if (data == null) return;
        ItemSoundPacket.send(data.getSound(stack, true));
    }

    /** Same as {@link #requestOpenSound} for the sound of a container that is being closed. */
    public static void requestCloseSound(Player player, int usedSlot) {
        if (!QuickShulkerMod.getConfig().playSound) return;
        ItemStack stack = Util.getItemInUsedSlot(player, usedSlot);
        if (stack.isEmpty()) return;
        QuickShulkerData data = QuickOpenableRegistry.getQuickieRaw(stack.getItem());
        if (data == null) return;
        ItemSoundPacket.send(data.getSound(stack, false));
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

    /** 当前打开的创造模式物品栏界面（不是创造物品栏时为 null）。 */
    private static CreativeModeInventoryScreen creativeScreen() {
        //#if MC >= 26.2
        //$$ net.minecraft.client.gui.screens.Screen screen = Minecraft.getInstance().gui.screen();
        //#else
        net.minecraft.client.gui.screens.Screen screen = Minecraft.getInstance().screen;
        //#endif
        return screen instanceof CreativeModeInventoryScreen creative ? creative : null;
    }

    /**
     * 创造模式物品栏打开时，物品栏页签里的槽位是 SlotWrapper，真正要操作的是它包着的玩家背包槽位；
     * 其它情况返回 null，调用方直接用槽位自身。
     */
    private static Slot creativeTargetSlot(AbstractContainerMenu handler, Slot slot) {
        if (!(handler instanceof CreativeModeInventoryScreen.ItemPickerMenu)) return null;
        CreativeModeInventoryScreen screen = creativeScreen();
        if (screen != null && screen.isInventoryOpen() && slot instanceof CreativeModeInventoryScreen.SlotWrapper) {
            return ((CreativeSlotMixin) slot).getTarget();
        }
        return null;
    }

    public static int getSlotId(AbstractContainerMenu handler, Slot slot) {
        Slot target = creativeTargetSlot(handler, slot);
        return target != null ? target.index : slot.index;
    }

    public static int getPlayerInvSlot(AbstractContainerMenu handler, Slot slot) {
        Slot target = creativeTargetSlot(handler, slot);
        return target != null ? target.getContainerSlot() : slot.getContainerSlot();
    }
}
