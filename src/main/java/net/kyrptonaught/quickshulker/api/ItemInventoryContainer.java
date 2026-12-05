// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

public interface ItemInventoryContainer {

    /** No container is associated with this menu. */
    int QS_NO_SLOT = -1;

    int QS$getUsedSlotInPlayerInv();

    default boolean hasItem() {
        return QS$getUsedSlotInPlayerInv() != QS_NO_SLOT;
    }

    void QS$setUsedSlot(int playerInvSlotID);

    /**
     * True when this menu was opened by QuickShulker. Menus for blocks (crafting table, anvil, ...) validate the
     * player's position against a real block, so a menu opened from an item has to be allowed through explicitly.
     */
    boolean QS$isQuickOpened();

    void QS$setQuickOpened(boolean opened);

    /**
     * A slot inside the player inventory is stored as-is (>= 0). A slot that lives in another container -
     * a chest, an ender chest, a shulker the player already has open - cannot collide with those, so it is
     * stored as a negative number: {@code -(menuSlotIndex + 2)}. {@code -1} stays reserved for "no container".
     */
    static int encodeMenuSlot(int menuSlotIndex) {
        return -(menuSlotIndex + 2);
    }

    static boolean isMenuSlot(int usedSlot) {
        return usedSlot <= -2;
    }

    static int menuSlotOf(int usedSlot) {
        return -usedSlot - 2;
    }

}
