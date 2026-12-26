// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import lib.blue.endless.jankson.Comment;
import net.kyrptonaught.kyrptconfig.config.AbstractConfigFile;
import net.kyrptonaught.quickshulker.QuickShulkerMod;

public class ConfigOptions implements AbstractConfigFile {
    public static String defualtKeybind = "key.keyboard.k";
    /**
     * Key bindings are stored as raw key names ("key.keyboard.k"), never as CustomKeyBinding objects.
     * <p>
     * A CustomKeyBinding field only survives a restart when its fromJson hook runs; if it does not, the field keeps
     * the value the freshly constructed ConfigOptions gave it - the default. A plain String has no such failure mode,
     * so the settings file is now the single source of truth and {@code KeybindManager} builds the runtime bindings
     * from these strings.
     */
    @Comment("Activation key")
    public String keybinding = "key.keyboard.k";
    @Comment("Second shortcut for using a held item - the right mouse button by default")
    public String keybinding2 = "key.mouse.right";
    @Comment("Open setting gui key")
    public String openSettingGui = "key.keyboard.keypad.add";
    @Comment("Hitting the keybind with shulker in hand opens it")
    public boolean keybind = true;
    @Comment("Hitting the keybind while hovering over shulker in inv opens it")
    public boolean keybingInInv = true;

    @Comment("Play sound when shulker is opened or closed")
    public boolean playSound = true;
    @Comment("Right Clicking a shulker with an item inserts it")
    public boolean supportsBundlingInsert = true;
    @Comment("Right Clicking an item with a shulker inserts it")
    public boolean supportsBundlingPickup = true;
    @Comment("Right Clicking a shulker with a shulker transfer items")
    public boolean supportsBundlingTransfer = true;
    @Comment("Right Clicking an empty slot with a shulker extracts an item")
    public boolean supportsBundlingExtract = true;
    @Comment("Right Clicking and Dragging with a shulker to bulk insert or extract items")
    public boolean supportsMouseDragged = true;

    @Comment("Move the cursor onto the slot the new container came from when quick-switching")
    public boolean cursorFollow = true;
    @Comment("How long a remembered pointer position stays valid, in game ticks (20 ticks = 1 second)")
    public int cursorHoldTicks = 2;
    @Comment("Key for quick-opening containers held inside another container. Hold it while using the keybind on a nested container")
    public String nestedKey = "key.keyboard.left.shift";
    @Comment("Allow quick-opening containers held inside another container (needs the nested key)")
    public boolean crossContainerOpen = false;
    @Comment("Key for the remembered-container chain. In Hold mode hold it while closing, in Toggle mode press it once to flip the state")
    public String memoryKey = "key.keyboard.left.control";
    @Comment("Quick-opened containers stack on top of the current screen: closing returns to the previous one (memory key closes the whole chain)")
    public boolean nestedScreens = false;
    @Comment("How the memory key closes the whole chain: false = hold it while closing, true = press it once to toggle the mode")
    public boolean nestedMode = false;
    @Comment("Current state of the toggle: true = closing leaves the whole chain, false = closing steps back one level")
    public boolean closeAllToggled = false;

    @Comment("Enable opening Shulker Boxes")
    public boolean quickShulkerBox = true;
    @Comment("Enable opening Crafting Tables")
    public boolean quickCraftingTables = true;
    @Comment("Enable opening Stonecutter")
    public boolean quickStonecutter = true;
    @Comment("Enable opening EnderChest")
    public boolean quickEChest = true;
    @Comment("Enable opening Smithing Table")
    public boolean quickSmithingTable = true;
    @Comment("Enable opening Loom")
    public boolean quickLoom = true;
    @Comment("Enable opening Anvil")
    public boolean quickAnvil = true;
    @Comment("Enable opening Grindstone")
    public boolean quickGrindstone = true;
    @Comment("Enable opening Cartography Table")
    public boolean quickCartographyTable = true;

    // Easter egg: set to true by /uqs UnperGG when it fires. Put it back to false by hand in this file to allow
    // the command to trigger again - there is no menu switch for it.
    public boolean unperGG = false;

    @Comment("Sort key: hover pre-sort and one-key sort share it")
    public String sortKey = "key.keyboard.l";
    @Comment("One-key sort: press the sort key in an open container screen to sort what is shown")
    public boolean sortOneKey = true;
    @Comment("Hover pre-sort: hover a container item and press the sort key to sort that container")
    public boolean sortHover = true;
    @Comment("Sort a container automatically after items were stored into it")
    public boolean sortOnInsert = true;
    @Comment("Sorting mode: CREATIVE (creative inventory order), ITEM_ID or CUSTOM (sortCustomOrder list)")
    public String sortMode = "CREATIVE";
    @Comment("Custom sorting order for sortMode=CUSTOM: item ids separated by comma, semicolon or whitespace, listed ids first in that order")
    public String sortCustomOrder = "";
    @Comment("Sorting config: absolute path of an IPN-format JSON file to import sorting settings from")
    public String sortConfigPath = "";

    /**
     * The per-item switches in the order {@code ClientSwitches} and the sync packet expect.
     * <p>
     * Kept here so the client sends exactly the values the config screen edits, and so the ordering lives next to the
     * fields rather than being duplicated in the networking code.
     */
    public boolean[] switchArray() {
        return new boolean[]{
                quickShulkerBox, quickCraftingTables, quickStonecutter, quickEChest,
                quickSmithingTable, quickLoom, quickAnvil, quickGrindstone, quickCartographyTable
        };
    }
}
