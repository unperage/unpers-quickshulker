// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Sorting for quick-opened containers, following Inventory Profiles Next: equal stacks are merged up to their max
 * stack size, the result is ordered and the filled slots come first with the empty ones trailing at the end.
 * <p>
 * Sorting mode (the "整理" group in the config screen, IPN's sort_order values are understood when importing an IPN
 * config):
 * <ul>
 *   <li>default - creative-inventory order (the order of the creative search tab), then item id;</li>
 *   <li>item id - registry id;</li>
 *   <li>custom - the ids listed in sortCustomOrder first, in that order, everything else after them.</li>
 * </ul>
 */
public final class ContainerSorter {

    /** Registry id first, then the data components, then fuller stacks. */
    private static final Comparator<ItemStack> BY_ID = Comparator
            .comparing((ItemStack stack) -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
            .thenComparing(stack -> String.valueOf(stack.getComponents()))
            .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());

    /** Creative-inventory index per item, built once from the vanilla creative tabs. */
    private static Map<Item, Integer> creativeOrder;

    private ContainerSorter() {
    }

    /**
     * Sorts slots {@code [from, to)} of a container: merges equal stacks, orders them, writes them back from
     * {@code from} onwards and leaves the rest empty. Returns true when something actually changed.
     */
    public static boolean sort(Container container, int from, int to, Player player) {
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
        merged.sort(order(player));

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
    public static boolean sort(Container container, Player player) {
        return sort(container, 0, container.getContainerSize(), player);
    }

    /** Comparator for the configured sorting mode. */
    private static Comparator<ItemStack> order(Player player) {
        ConfigOptions config = QuickShulkerMod.getConfig();
        String mode = config.sortMode == null ? "CREATIVE" : config.sortMode.toUpperCase(Locale.ROOT);
        if ("CUSTOM".equals(mode)) {
            Map<Item, Integer> custom = customOrder(config.sortCustomOrder);
            return Comparator.comparingInt((ItemStack stack) -> custom.getOrDefault(stack.getItem(), Integer.MAX_VALUE))
                    .thenComparing(BY_ID);
        }
        if ("ITEM_ID".equals(mode) || "ITEM_NAME".equals(mode) || "RAW_ID".equals(mode)) return BY_ID;
        Map<Item, Integer> creative = creativeOrder(player);
        return Comparator.comparingInt((ItemStack stack) -> creative.getOrDefault(stack.getItem(), Integer.MAX_VALUE))
                .thenComparing(BY_ID);
    }

    /**
     * Creative-inventory order: the position of each item in the creative search tab (built from the registered
     * creative tabs). Items the creative menu does not show sort after the ones it does.
     */
    private static Map<Item, Integer> creativeOrder(Player player) {
        Map<Item, Integer> map = creativeOrder;
        if (map != null && !map.isEmpty()) return map;
        map = new HashMap<>();
        try {
            // hasPermissions = true: the search-tab ordering is the one IPN's @creative_menu_order uses, and it is
            // only filled in when the parameters carry the permission flag.
            CreativeModeTab.ItemDisplayParameters params = new CreativeModeTab.ItemDisplayParameters(
                    player.level().enabledFeatures(), true, player.level().registryAccess());
            int index = 0;
            for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
                if (!tab.shouldDisplay()) continue;
                tab.buildContents(params);
                Collection<ItemStack> shown = tab.getSearchTabDisplayItems();
                if (shown == null || shown.isEmpty()) shown = tab.getDisplayItems();
                for (ItemStack stack : shown) {
                    if (stack.isEmpty()) continue;
                    if (!map.containsKey(stack.getItem())) map.put(stack.getItem(), index);
                    index++;
                }
            }
        } catch (RuntimeException e) {
            System.out.println("[QS-SORT] creative order build failed: " + e);
            e.printStackTrace();
        }
        if (!map.isEmpty()) creativeOrder = map;
        return map;
    }

    /** Parses the custom order text: item ids separated by comma, semicolon or whitespace, in priority order. */
    private static Map<Item, Integer> customOrder(String text) {
        Map<Item, Integer> map = new HashMap<>();
        if (text == null || text.isBlank()) return map;
        // Match by registry id string: building an Identifier / ResourceLocation here would need a version branch and
        // the 1.21.11 root source is compiled without preprocessing, so no id class is referenced at all.
        Map<String, Item> byId = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            byId.put(BuiltInRegistries.ITEM.getKey(item).toString(), item);
        }
        int index = 0;
        for (String token : text.split("[\\s,;]+")) {
            if (token.isEmpty()) continue;
            String id = token.trim().toLowerCase(Locale.ROOT);
            if (id.startsWith("@") || id.startsWith("::") || id.startsWith("#")) continue;
            Item item = byId.get(id);
            if (item != null && !map.containsKey(item)) map.put(item, index++);
        }
        return map;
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
            boolean changed = sort(inv, player);
            if (changed) menu.broadcastChanges();
            return changed;
        }

        AbstractContainerMenu menu = player.containerMenu;
        Container open = shownContainer(menu);
        if (open != null) {
            boolean changed = sort(open, player);
            if (changed) menu.broadcastChanges();
            return changed;
        }

        Inventory inventory = player.getInventory();
        boolean changed = sort(inventory, 9, 36, player);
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
