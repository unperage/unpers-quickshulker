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

    /** TEMPORARY：把快捷键的判定过程打到 latest.log 的 [QS-KEY] 行，排查「按 K 存入后又打开」用；查完改回 false。 */
    public static final boolean KEY_DEBUG = false;

    /** 正在按住的快捷键 keyCode，-1 表示没有：用来区分「新按下」与「按住期间系统重复发送的 keyPressed」。 */
    private static int heldShortcutKey = -1;

    private KeyBundleActions() {
    }

    /** 同一次按住期间的重复 keyPressed（键盘长按）。 */
    public static boolean isHeldRepeat(int keyCode) {
        return heldShortcutKey == keyCode;
    }

    /** 记录一次新的快捷键按下；键盘重复事件不会再被当作新按下。 */
    public static void markShortcutHeld(int keyCode) {
        heldShortcutKey = keyCode;
    }

    /** 每帧调用：快捷键都已松开时清除按住记录，下一次按下才算是新的按下。 */
    public static void pollHeldRelease() {
        if (heldShortcutKey == -1) return;
        if (!net.kyrptonaught.quickshulker.client.KeybindManager.openItem().isKeybindPressed()
                && !net.kyrptonaught.quickshulker.client.KeybindManager.shortcut2().isKeybindPressed()) {
            heldShortcutKey = -1;
        }
    }

    /** Performs the secondary click on the slot when it would store/transfer/take; returns true when it did. */
    public static boolean tryBundleClick(AbstractContainerScreen<?> screen, Slot slot) {
        if (screen == null || slot == null) return false;
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null) return false;
        ConfigOptions config = QuickShulkerMod.getConfig();
        ItemStack carried = screen.getMenu().getCarried();
        ItemStack hovered = slot.getItem();
        // 必须与 vanilla AbstractContainerMenu.tryItemClickBehaviourOverride 的两条 override 调用参数逐一对应：
        //   carried.overrideStackedOnOther(slot)      → ItemMixin.QS$onStackClicked：host=carried, insert=槽内物品
        //       shouldAttemptBundle(carried, 槽内, supportsBundlingPickup) / shouldAttemptUnBundle(carried, 槽内, supportsBundlingExtract)
        //   槽内物品.overrideOtherStackedOnMe(carried) → ItemMixin.QS$onClicked：host=槽内物品, insert=carried
        //       shouldAttemptBundle(槽内, carried, supportsBundlingInsert) / shouldAttemptTransfer(槽内, carried, supportsBundlingTransfer)
        // 顺序也与 vanilla 一致：先问 carried 的 overrideStackedOnOther，再问槽内物品的 overrideOtherStackedOnMe。
        boolean pickupBundle = BundleHelper.shouldAttemptBundle(client.player, ClickAction.SECONDARY, carried, hovered, config.supportsBundlingPickup);
        boolean extract = BundleHelper.shouldAttemptUnBundle(client.player, ClickAction.SECONDARY, carried, hovered, config.supportsBundlingExtract);
        boolean insert = BundleHelper.shouldAttemptBundle(client.player, ClickAction.SECONDARY, hovered, carried, config.supportsBundlingInsert);
        boolean transfer = BundleHelper.shouldAttemptTransfer(client.player, ClickAction.SECONDARY, hovered, carried, config.supportsBundlingTransfer);
        boolean applicable = pickupBundle || extract || insert || transfer;
        if (KEY_DEBUG) {
            net.kyrptonaught.quickshulker.QuickShulkerMod.LOGGER.info("[QS-KEY] tryBundle slot=" + slot.index + " applicable=" + applicable
                    + " [pickupBundle=" + pickupBundle + " extract=" + extract + " insert=" + insert + " transfer=" + transfer + "]"
                    + " carries=" + carried.getItem() + "x" + carried.getCount()
                    + " hovered=" + hovered.getItem() + "x" + hovered.getCount());
        }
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
