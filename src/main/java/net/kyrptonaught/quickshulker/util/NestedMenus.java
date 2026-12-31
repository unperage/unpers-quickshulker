// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.util;

import net.kyrptonaught.quickshulker.network.OpenInventoryPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Remembers, per server player, the container screens a quick-opened container was opened from, so closing it can
 * put the previous one back instead of dropping the player into the world.
 *
 * <p>Vanilla allows a single open menu per player, so "several containers at once" is emulated: opening the next
 * container closes the current one as usual, and that level is re-opened once the new one is gone. Every level is
 * a {@link ChestMenu} over some {@link Container}, which covers chests, ender chests and quick-opened shulkers
 * alike. The container itself is what survives, so entering a level again never loses its contents.
 */
public final class NestedMenus {

    private NestedMenus() {
    }

    private enum Kind {INVENTORY, CHEST, SHULKER}

    /** What sat underneath the container that is open right now. */
    private static final class Frame {
        final Kind kind;
        final Container container;
        final int rows;

        Frame(Kind kind, Container container, int rows) {
            this.kind = kind;
            this.container = container;
            this.rows = rows;
        }
    }

    private static final Map<ServerPlayer, Deque<Frame>> STACKS = new WeakHashMap<>();
    private static final Set<ServerPlayer> RESTORING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<ServerPlayer> OPENING = Collections.newSetFromMap(new WeakHashMap<>());
    private static final int MAX_DEPTH = 16;

    public static boolean isRestoring(ServerPlayer player) {
        return RESTORING.contains(player);
    }

    /**
     * True while a quick-open is in flight. {@code openMenu} closes the current menu first, and that close must not
     * be mistaken for the player leaving the new container - otherwise the level captured a moment ago would be
     * restored immediately and the stack would be empty by the time the new container is closed.
     */
    public static boolean isOpening(ServerPlayer player) {
        return OPENING.contains(player);
    }

    public static void beginOpening(ServerPlayer player) {
        OPENING.add(player);
    }

    public static void endOpening(ServerPlayer player) {
        OPENING.remove(player);
    }

    private static void push(ServerPlayer player, Frame frame) {
        if (isRestoring(player)) return;
        Deque<Frame> stack = STACKS.computeIfAbsent(player, key -> new ArrayDeque<>());
        stack.push(frame);
        while (stack.size() > MAX_DEPTH) stack.removeLast();
    }

    private static void pushInventory(ServerPlayer player) {
        push(player, new Frame(Kind.INVENTORY, null, 0));
    }

    /** Records a real container menu (chest or shulker box); returns false for anything else. */
    private static boolean pushContainerMenu(ServerPlayer player, AbstractContainerMenu menu) {
        if (menu instanceof ChestMenu chest && chest.getContainer() != null) {
            push(player, new Frame(Kind.CHEST, chest.getContainer(), chest.getRowCount()));
            return true;
        }
        if (menu instanceof ShulkerBoxMenu) {
            Container container = containerOf(menu);
            if (container != null) {
                push(player, new Frame(Kind.SHULKER, container, 3));
                return true;
            }
        }
        return false;
    }

    /**
     * Called right before a container is quick-opened: records whatever the player is looking at now, so it can
     * come back once the new container is closed.
     *
     * @param nest       the client's "remember containers" setting; off means nothing is recorded on any path
     * @param fromScreen whether the request came from an open screen (inventory, creative inventory, another
     *                   container) instead of from the world. Only decides which level is recorded.
     */
    public static void captureCurrent(ServerPlayer player, boolean nest, boolean fromScreen) {
        if (isRestoring(player)) return;
        if (!nest) {
            // Memory switched off: drop anything an earlier switch-on left on the stack.
            clear(player);
            return;
        }
        AbstractContainerMenu menu = player.containerMenu;
        if (fromScreen) {
            if (pushContainerMenu(player, menu)) return;
            // Anything other than the two container kinds rebuilding is skipped: the player inventory itself
            // is the one screen that should come back after closing the container.
            if (menu instanceof InventoryMenu) pushInventory(player);
            return;
        }
        // Opened from the world: the plain InventoryMenu is the default menu of a walking player, not a screen
        // they were looking at, so closing must land back in the world.
        if (menu instanceof InventoryMenu) return;
        if (pushContainerMenu(player, menu)) return;
        pushInventory(player);
    }

    /** First non-player container backing this menu's slots, or null when there is none. */
    private static Container containerOf(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.container == null) continue;
            if (slot.container instanceof Inventory) continue;
            return slot.container;
        }
        return null;
    }

    public static boolean isEmpty(ServerPlayer player) {
        Deque<Frame> stack = STACKS.get(player);
        return stack == null || stack.isEmpty();
    }

    public static void clear(ServerPlayer player) {
        STACKS.remove(player);
        RESTORING.remove(player);
    }

    /** Puts the previous level back. Returns true when a level was restored. */
    public static boolean restoreOne(ServerPlayer player) {
        Deque<Frame> stack = STACKS.get(player);
        if (stack == null || stack.isEmpty()) return false;
        Frame frame = stack.pop();
        RESTORING.add(player);
        try {
            if (frame.kind == Kind.INVENTORY || frame.container == null) {
                OpenInventoryPacket.send(player);
            } else if (frame.kind == Kind.SHULKER) {
                openShulker(player, frame.container);
            } else {
                openChest(player, frame.container, frame.rows);
            }
        } finally {
            RESTORING.remove(player);
        }
        return true;
    }

    private static void openShulker(ServerPlayer player, Container container) {
        player.openMenu(new SimpleMenuProvider(
                (windowId, inventory, owner) -> new ShulkerBoxMenu(windowId, inventory, container),
                Component.translatable("container.shulkerBox")));
    }

    private static void openChest(ServerPlayer player, Container container, int rows) {
        int clamped = Math.max(1, Math.min(6, rows <= 0 ? 3 : rows));
        MenuType<ChestMenu> type = switch (clamped) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
        player.openMenu(new SimpleMenuProvider(
                (windowId, inventory, owner) -> new ChestMenu(type, windowId, inventory, container, clamped),
                Component.translatable("container.chest")));
    }
}
