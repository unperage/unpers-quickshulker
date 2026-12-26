// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.util;

//#if MC >= 26.1
//$$ import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
//#else

import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
//#endif
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.kyrptonaught.quickshulker.api.QuickOpenableRegistry;
import net.kyrptonaught.quickshulker.api.QuickShulkerData;
import net.kyrptonaught.quickshulker.api.Util;
import net.kyrptonaught.shulkerutils.ShulkerUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ClickAction;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public class BundleHelper {

    /** TEMPORARY: tracing while the "put back" behaviour is being chased. */
    public static final boolean DEBUG = false;

    private static void dbg(String message) {
        if (DEBUG) System.out.println("[QS-DRAG] t=" + System.currentTimeMillis() + " " + message);
    }

    public static boolean shouldAttemptBundle(Player player, ClickAction clickType, ItemStack hostStack, ItemStack insertStack, boolean enabledInConfig) {
        if (!enabledInConfig || clickType != ClickAction.SECONDARY || !Util.isOpenableItem(hostStack) || !isAcceptedInsertItem(insertStack)) return false;
        // 这里不再构造容器视图：只问注册数据是否声明支持 bundle（上游每次点击都 new 一个 27 格 ItemStackInventory 只为判空）
        net.kyrptonaught.quickshulker.api.QuickShulkerData data = net.kyrptonaught.quickshulker.api.QuickOpenableRegistry.getQuickie(hostStack.getItem());
        return data != null && data.supportsBundleing;
    }

    public static boolean shouldAttemptUnBundle(Player player, ClickAction clickType, ItemStack hostStack, ItemStack insertStack, boolean enabledInConfig) {
        // 廉价条件先判，只有候选容器才构造视图（高频点击时省掉无谓的容器对象）
        if (!enabledInConfig || clickType != ClickAction.SECONDARY || hostStack.getCount() != 1 || !insertStack.isEmpty()) return false;
        Container stackInv = Util.getQuickItemInventory(player, hostStack);
        return stackInv != null && !stackInv.isEmpty();
    }

    public static boolean shouldAttemptTransfer(Player player, ClickAction clickType, ItemStack hostStack, ItemStack insertStack, boolean enabledInConfig) {
        return enabledInConfig && clickType == ClickAction.SECONDARY && ShulkerUtils.isShulkerItem(hostStack) && hostStack.getCount() == 1 && Util.getQuickItemInventory(player, hostStack) != null && isAcceptedTransferItem(player, insertStack);
    }

    private static boolean isAcceptedInsertItem(ItemStack insertStack) {
        return !insertStack.isEmpty() && !ShulkerUtils.isShulkerItem(insertStack);
    }

    private static boolean isAcceptedTransferItem(Player player, ItemStack insertStack) {
        if (!ShulkerUtils.isShulkerItem(insertStack) || insertStack.getCount() != 1) return false;
        net.kyrptonaught.quickshulker.api.QuickShulkerData data = net.kyrptonaught.quickshulker.api.QuickOpenableRegistry.getQuickie(insertStack.getItem());
        return data != null && data.supportsBundleing;
    }

    public static void bundleItemIntoStack(Player player, ItemStack hostStack, ItemStack insertStack, CallbackInfoReturnable<Boolean> cir) {
        Container bundlingInv = Util.getQuickItemInventory(player, hostStack);
        if (bundlingInv == null) return;
        if (bundleItem(player, hostStack, insertStack, bundlingInv) != null && cir != null)
            cir.setReturnValue(true);
    }

    public static void bundleItemIntoStack(Player player, ItemStack hostStack, ItemStack insertStack, Slot slot, CallbackInfoReturnable<Boolean> cir) {
        // The container view is built once per click and handed down: shouldAttemptBundle() already built one to make
        // its decision, and bundleItem() used to build a third. At printer speeds that is dozens of throwaway objects
        // per second for no reason.
        Container bundlingInv = Util.getQuickItemInventory(player, hostStack);
        if (bundlingInv == null) return;
        if (bundleItem(player, hostStack, insertStack, slot, bundlingInv) != null && cir != null) {
            cir.setReturnValue(true);
        }
    }

    public static void unbundleStackIntoSlot(Player player, ItemStack hostStack, Slot unbundleSlot, CallbackInfoReturnable<Boolean> cir) {
        Container inv = Util.getQuickItemInventory(player, hostStack);
        if (inv == null) {
            // No container view at all: this click is not ours, so vanilla keeps it.
            return;
        }
        ItemStack output = unbundleItem(inv, unbundleSlot, player);
        if (output != null) {
            if (DEBUG) {
                dbg("unbundle EXEC slot=" + unbundleSlot.index + " item=" + output.getCount() + "x" + output.getItem());
            }
            unbundleSlot.setByPlayer(output);
            cir.setReturnValue(true);
        }
        else {
            // Nothing came out: the shulker is empty or the slot refused it. This click was ours, so
            // mark it handled - otherwise vanilla runs and drops the carried box into the slot.
            if (DEBUG) {
                dbg("unbundle REFUSED slot=" + unbundleSlot.index + " (container dry or slot rejected)");
            }
            if (cir != null) {
                cir.setReturnValue(true);
            }
        }
    }

    public static void transferItemsToShulker(Player player, ItemStack hostStack, ItemStack insertStack, CallbackInfoReturnable<Boolean> cir) {
        SimpleContainer source = (SimpleContainer) Util.getQuickItemInventory(player, insertStack);
        SimpleContainer target = (SimpleContainer) Util.getQuickItemInventory(player, hostStack);
        if (source != null && target != null) {
            int temp = 0;
            for (int i = source.getContainerSize() - 1; i >= 0; i--) {
                ItemStack stack = source.getItem(i);
                if (!stack.isEmpty() && target.canAddItem(stack)) {
                    ItemStack output = target.addItem(stack);
                    source.setItem(i, output);
                    temp++;
                }
            }
            if (temp > 0 && cir != null) {
                target.stopOpen(player);
                source.stopOpen(player);
                cir.setReturnValue(true);
            }
        }
    }

    public static ItemStack unbundleItem(Player player, ItemStack hostStack, Slot unbundleSlot) {
        return unbundleItem(Util.getQuickItemInventory(player, hostStack), unbundleSlot, player);
    }

    private static ItemStack unbundleItem(Container inv, Slot unbundleSlot, Player player) {
        if (inv == null) return null;
        for (int i = inv.getContainerSize() - 1; i >= 0; i--) {
            ItemStack output = inv.getItem(i);
            if (!output.isEmpty() && unbundleSlot.mayPlace(output)) {
                output = inv.removeItemNoUpdate(i);
                inv.stopOpen(player);
                return output;
            }
        }
        return null;
    }

//    private static ItemStack bundleItem(PlayerEntity player, ItemStack hostStack, ItemStack insertStack) {
//        Inventory bundlingInv = Util.getQuickItemInventory(player, hostStack);
//        QuickShulkerData qsdata = QuickOpenableRegistry.getQuickie(hostStack.getItem());
//        if (bundlingInv != null && qsdata.canBundleInsertItem(player, bundlingInv, hostStack, insertStack)) {
//            try (Transaction transaction = Transaction.openOuter()) {
//                long amount = InventoryStorage.of(bundlingInv, null).insert(ItemVariant.of(insertStack), insertStack.getCount(), transaction);
//                if (amount == 0) return null;
//                transaction.commit();
//                insertStack.decrement((int) amount);
//                bundlingInv.onClose(player);
//                return insertStack;
//            }
//        }
//        return null;
//    }

    private static ItemStack bundleItem(Player player, ItemStack hostStack, ItemStack insertStack, Container bundlingInv) {
        int amount = insertIntoInv(bundlingInv, player, hostStack, insertStack);
        if (amount != 0) {
            insertStack.shrink(amount);
            return insertStack;
        }
        return null;
    }

    private static ItemStack bundleItem(Player player, ItemStack hostStack, ItemStack insertStack, Slot slot, Container bundlingInv) {
        if (!slot.mayPickup(player)) return null;
        int amount = insertIntoInv(bundlingInv, player, hostStack, insertStack);
        if (amount != 0) {
            insertStack = slot.safeTake(amount, insertStack.getCount(), player);
            return insertStack;
        }
        return null;
    }

    private static int insertIntoInv(Container bundlingInv, Player player, ItemStack hostStack, ItemStack insertStack) {
        QuickShulkerData qsdata = QuickOpenableRegistry.getQuickie(hostStack.getItem());
        int amount = 0;
        if (bundlingInv != null && qsdata.canBundleInsertItem(player, bundlingInv, hostStack, insertStack)) {
            try (Transaction transaction = Transaction.openOuter()) {
                //#if MC >= 26.1
                //$$ amount = (int) ContainerStorage.of(bundlingInv, null).insert(ItemVariant.of(insertStack), insertStack.getCount(), transaction);
                //#else
                amount = (int) InventoryStorage.of(bundlingInv, null).insert(ItemVariant.of(insertStack), insertStack.getCount(), transaction);
                //#endif
                transaction.commit();
                bundlingInv.stopOpen(player);
                return amount;
            }
        }
        return amount;
    }
}
