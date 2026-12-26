// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.items.SubItem;

/**
 * Extra containers unlocked by the {@code /uqs UnperGG} easter egg.
 * <p>
 * Nothing here is available until the egg has fired ({@link ConfigOptions#unperGG}): the containers are only registered
 * (and only listed under 物品 → 额外) once that flag is set. This class is the single place holding the list, so the
 * registration in {@code QuickShulkerMod}, the menu rows built by {@link ModConfigMenu} and the switch indices all
 * grow from the same table.
 */
public final class ExtraContainers {

    private ExtraContainers() {
    }

    /**
     * Adds the switch rows of the extra containers to the 物品 → 额外 group. Called only when the egg has fired.
     * The concrete entries (and their config fields) are added to this list once the container list is finalised.
     */
    public static void addMenuItems(SubItem<Boolean> group, ConfigOptions options) {
        // Rows are added here as the extra-container list is filled in.
    }
}
