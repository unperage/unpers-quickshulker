// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.kyrptonaught.quickshulker.mixin.minecraft.AbstractContainerScreenInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Keyboard-shortcut path for the right-click store/take actions.
 * <p>
 * The five "物品存取" features are driven by the two item shortcuts (快捷键1 = keybinding, 快捷键2 = keybinding2), not
 * by the right mouse button alone: with a shortcut bound to a keyboard key, pressing it over a slot performs the very
 * same secondary click the right mouse button would - the click goes through the normal container click path, so the
 * ItemStack override hooks (BundleHelper.shouldAttemptBundle / Transfer / UnBundle) decide what happens. Nothing is
 * clicked when the slot and cursor would not store, transfer or take anything, so the shortcut keeps its other jobs
 * (opening a hovered container) untouched.
 */
@Environment(EnvType.CLIENT)
public final class KeyBundleActions {

    private KeyBundleActions() {
    }

    /** Performs the secondary click on the slot when it would store/transfer/take; returns true when it did. */
    public static boolean tryBundleClick(AbstractContainerScreen<?> screen, Slot slot) {
        if (screen == null || slot == null) return false;
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null) return false;
        ConfigOptions config = QuickShulkerMod.getConfig();
        ItemStack carried = screen.getMenu().getCarried();
        ItemStack hovered = slot.getItem();
        boolean applicable = BundleHelper.shouldAttemptBundle(client.player, ClickAction.SECONDARY, carried, hovered, config.supportsBundlingInsert)
                || BundleHelper.shouldAttemptBundle(client.player, ClickAction.SECONDARY, hovered, carried, config.supportsBundlingPickup)
                || BundleHelper.shouldAttemptTransfer(client.player, ClickAction.SECONDARY, carried, hovered, config.supportsBundlingTransfer)
                || BundleHelper.shouldAttemptUnBundle(client.player, ClickAction.SECONDARY, hovered, carried, config.supportsBundlingExtract);
        if (!applicable) return false;
        // The same secondary PICKUP (button 1) a right click produces; the ItemStack override hooks take it from here.
        //#if MC >= 26.1
        //$$ ((AbstractContainerScreenInvoker) screen).QS$onMouseClick(slot, slot.index, 1, net.minecraft.world.inventory.ContainerInput.PICKUP);
        //#elseif MC >= 1.21.10
        ((AbstractContainerScreenInvoker) screen).QS$onMouseClick(slot, slot.index, 1, net.minecraft.world.inventory.ClickType.PICKUP);
        //#else
        //$$ ((AbstractContainerScreenInvoker) screen).QS$onMouseClick(slot, slot.index, 1, net.minecraft.world.inventory.ClickType.PICKUP);
        //#endif
        return true;
    }
}
