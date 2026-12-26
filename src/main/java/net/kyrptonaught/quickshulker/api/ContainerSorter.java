// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sorting for quick-opened containers, in the spirit of Inventory Profiles: equal stacks are merged up to their max
 * stack size, the result is ordered (item id, then stack size), and the filled slots come first with the empty ones
 * trailing at the end.
 * <p>
 * Server-side only in its effects: the client just asks (a hovered container item, or the currently open menu) and
 * this class performs the rearrangement on the authoritative inventory.
 */
public final class ContainerSorter {

    /** Item id first, fuller stacks first among equals. */
    private static final Comparator<ItemStack> ORDER = Comparator
            .comparing((ItemStack stack) -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
            .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());

    private ContainerSorter() {
    }

    /**
     * Sorts slots {@code [from, to)} of a container: merges equal stacks, orders them, writes them back from
     * {@code from} onwards and leaves the rest empty. Returns true when something actually changed.
     */
    public static boolean sort(Container container, int from, int to) {
        if (container == null || from < 0 || to > container.getContainerSize() || from >= to) return false;

        List<ItemStack> merged = new ArrayList<>();
        for (int i = from; i < to; i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) continue;
            ItemStack rest = stack.copy();
            for (ItemStack existing : merged) {
                if (rest.isEmpty()) break;
                if (ItemStack.isSameItemSameComponents(existing, rest) && existing.getCount() < existing.getMaxStackSize()) {
                    int move = Math.min(rest.getCount(), existing.getMaxStackSize() - existing.getCount());
                    existing.grow(move);
                    rest.shrink(move);
                }
            }
            if (!rest.isEmpty()) merged.add(rest);
        }
        merged.sort(ORDER);

        boolean changed = false;
        int next = 0;
        for (int i = from; i < to; i++) {
            ItemStack desired = next < merged.size() ? merged.get(next++) : ItemStack.EMPTY;
            if (!ItemStack.matches(container.getItem(i), desired)) {
                container.setItem(i, desired.copy());
                changed = true;
            }
        }
        if (changed) container.setChanged();
        return changed;
    }

    /** Sorts the whole container. */
    public static boolean sort(Container container) {
        return sort(container, 0, container.getContainerSize());
    }

    /**
     * Applies a sort request coming from a client.
     * <ul>
     *   <li>{@code target >= 0}: hover pre-sort - sort the container carried by the stack in that menu slot;</li>
     *   <li>{@code target < 0}: one-key sort - sort the storage container the open menu shows (chest, ender chest,
     *       shulker box), or the player's main inventory when the menu is the plain inventory.</li>
     * </ul>
     */
    public static boolean handleRequest(ServerPlayer player, int target) {
        if (target >= 0) {
            AbstractContainerMenu menu = player.containerMenu;
            if (target >= menu.slots.size()) return false;
            ItemStack stack = menu.slots.get(target).getItem();
            if (stack.isEmpty()) return false;
            QuickShulkerData data = QuickOpenableRegistry.getQuickie(stack.getItem());
            if (data == null) return false;
            Container inv;
            try {
                inv = data.getInventory(player, stack);
            } catch (RuntimeException ignored) {
                return false;
            }
            if (inv == null) return false;
            boolean changed = sort(inv);
            if (changed) menu.broadcastChanges();
            return changed;
        }

        AbstractContainerMenu menu = player.containerMenu;
        Container open = shownContainer(menu);
        if (open != null) {
            boolean changed = sort(open);
            if (changed) menu.broadcastChanges();
            return changed;
        }

        Inventory inventory = player.getInventory();
        boolean changed = sort(inventory, 9, 36);
        if (changed) {
            inventory.setChanged();
            menu.broadcastChanges();
        }
        return changed;
    }

    /** The storage container behind the open menu, or null when the menu does not show one. */
    public static Container shownContainer(AbstractContainerMenu menu) {
        if (menu instanceof ChestMenu chest) return chest.getContainer();
        if (menu instanceof ShulkerBoxMenu) {
            for (Slot slot : menu.slots) {
                if (!(slot.container instanceof Inventory)) return slot.container;
            }
        }
        return null;
    }
}
