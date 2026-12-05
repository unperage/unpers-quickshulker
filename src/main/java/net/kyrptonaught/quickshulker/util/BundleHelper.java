/*
 * MIT License
 *
 * Copyright (c) 2019 kyrptonaught
 * Copyright (c) 2024 Haocen2004
 * Copyright (c) 2025 MoRanpcy
 * Copyright (c) 2025 EnderPhantomWing
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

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

    /**
     * Slots a drag has just put a stack into. Lives here rather than in the drag handler because this class is reached
     * from item clicks on a dedicated server too, and the drag handler is client-side flavoured - referencing it from
     * here is what crashed servers with NoClassDefFoundError.
     * <p>
     * The mark exists for exactly one thing: the duplicate click that follows an insert arrives in the same
     * interaction, so it is single use (removed when read) and only lives for one client tick. It used to be a 500 ms
     * per-slot window, which silently swallowed any deliberate extract into that slot for half a second - the printer
     * and fast clicking both lost clicks to it, and the window looked like "it takes two tries".
     */
    private static final java.util.Map<Slot, Long> JUST_BUNDLED = new java.util.concurrent.ConcurrentHashMap<>();

    /** How long a bundle mark stays valid: one client tick, which is as long as a duplicate click can take. */
    public static final long JUST_BUNDLED_TTL_MS = 50L;

    /** TEMPORARY: tracing while the "put back" behaviour is being chased. */
    public static final boolean DEBUG = false;

    private static void dbg(String message) {
        if (DEBUG) System.out.println("[QS-DRAG] t=" + System.currentTimeMillis() + " " + message);
    }

    public static void markBundled(Slot slot) {
        long now = System.currentTimeMillis();
        if (JUST_BUNDLED.size() > 32) {
            // Nothing sweeps this map when the client never drags again (the server never calls the drag cleanup),
            // so stale entries are dropped on the way in instead of accumulating for the process lifetime.
            JUST_BUNDLED.entrySet().removeIf(entry -> now - entry.getValue() > JUST_BUNDLED_TTL_MS);
        }
        JUST_BUNDLED.put(slot, now);
        if (DEBUG) {
            dbg("markBundled slot=" + slot.index + " t=" + now + " size=" + JUST_BUNDLED.size());
        }
    }

    public static boolean wasJustBundled(Slot slot) {
        // Single use: one insert may swallow at most one duplicate click, never a later deliberate one.
        Long markedAt = JUST_BUNDLED.remove(slot);
        if (markedAt == null) {
            if (DEBUG) {
                dbg("wasJustBundled slot=" + slot.index + " -> false (never marked)");
            }
            return false;
        }
        long age = System.currentTimeMillis() - markedAt;
        if (age > JUST_BUNDLED_TTL_MS) {
            if (DEBUG) {
                dbg("wasJustBundled slot=" + slot.index + " -> false (expired age=" + age + "ms)");
            }
            return false;
        }
        if (DEBUG) {
            dbg("wasJustBundled slot=" + slot.index + " -> TRUE (age=" + age + "ms)");
        }
        return true;
    }

    public static void clearJustBundled() {
        if (!JUST_BUNDLED.isEmpty()) {
            if (DEBUG) {
                dbg("clearJustBundled size=" + JUST_BUNDLED.size());
            }
        }
        JUST_BUNDLED.clear();
    }
    public static boolean shouldAttemptBundle(Player player, ClickAction clickType, ItemStack hostStack, ItemStack insertStack, boolean enabledInConfig) {
        return (enabledInConfig && clickType == ClickAction.SECONDARY && Util.isOpenableItem(hostStack) && isAcceptedInsertItem(insertStack) && Util.getQuickItemInventory(player, hostStack) != null);
    }

    public static boolean shouldAttemptUnBundle(Player player, ClickAction clickType, ItemStack hostStack, ItemStack insertStack, boolean enabledInConfig) {
        Container stackInv = Util.getQuickItemInventory(player, hostStack);
        if (stackInv != null) {
            return (enabledInConfig && clickType == ClickAction.SECONDARY && hostStack.getCount() == 1 && !stackInv.isEmpty() && insertStack.isEmpty());
        }
        return false;
    }

    public static boolean shouldAttemptTransfer(Player player, ClickAction clickType, ItemStack hostStack, ItemStack insertStack, boolean enabledInConfig) {
        return enabledInConfig && clickType == ClickAction.SECONDARY && ShulkerUtils.isShulkerItem(hostStack) && hostStack.getCount() == 1 && Util.getQuickItemInventory(player, hostStack) != null && isAcceptedTransferItem(player, insertStack);
    }

    private static boolean isAcceptedInsertItem(ItemStack insertStack) {
        return !insertStack.isEmpty() && !ShulkerUtils.isShulkerItem(insertStack);
    }

    private static boolean isAcceptedTransferItem(Player player, ItemStack insertStack) {
        return ShulkerUtils.isShulkerItem(insertStack) && insertStack.getCount() == 1 && Util.getQuickItemInventory(player, insertStack) != null;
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
        if (wasJustBundled(unbundleSlot)) {
            // This drag already put a stack into this slot; the click arriving now is the duplicate one that
            // follows the insert. Cancel it outright - returning null here would fall through to vanilla, which
            // places the carried shulker into the slot instead of doing nothing.
            if (DEBUG) {
                dbg("unbundle SKIP slot=" + unbundleSlot.index + " reason=wasJustBundled");
            }
            if (cir != null) cir.setReturnValue(true);
            return;
        }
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
            markBundled(slot);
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
