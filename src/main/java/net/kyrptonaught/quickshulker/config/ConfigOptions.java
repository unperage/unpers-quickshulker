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
    @Comment("Enable opening Bundle (client + server modded only; vanilla clients are unaffected)")
    public boolean quickBundle = true;

    // ---- 额外容器（仅 /uqs UnperGG 触发后注册；全部仅创造模式可用）----
    @Comment("Extra (creative only): enable opening Chest")
    public boolean quickChest = true;
    @Comment("Extra (creative only): enable opening Trapped Chest")
    public boolean quickTrappedChest = true;
    @Comment("Extra (creative only): enable opening Hopper")
    public boolean quickHopper = true;
    @Comment("Extra (creative only): enable opening Dropper")
    public boolean quickDropper = true;
    @Comment("Extra (creative only): enable opening Dispenser")
    public boolean quickDispenser = true;
    @Comment("Extra (creative only): enable opening Barrel")
    public boolean quickBarrel = true;

    // ---- 额外容器第二批（仅创造模式；26.1+）----
    @Comment("Extra (creative only): enable opening all Copper Chests")
    public boolean quickCopperChest = true;
    @Comment("Extra (creative only): enable opening Hopper Minecart")
    public boolean quickHopperMinecart = true;
    @Comment("Extra (creative only): enable opening Minecart with Chest")
    public boolean quickChestMinecart = true;
    @Comment("Extra (creative only): enable opening all Chest Boats")
    public boolean quickChestBoat = true;

    // ---- 额外容器第三批（仅创造模式；26.1+）----
    @Comment("Extra (creative only): enable opening all Shelves")
    public boolean quickShelf = true;
    @Comment("Extra (creative only): enable opening Lectern")
    public boolean quickLectern = true;
    @Comment("Extra (creative only): enable opening Chiseled Bookshelf")
    public boolean quickChiseledBookshelf = true;
    @Comment("Extra (creative only): enable opening Jukebox")
    public boolean quickJukebox = true;
    @Comment("Extra (creative only): enable opening Decorated Pot")
    public boolean quickDecoratedPot = true;
    @Comment("Extra (creative only): enable opening Armor Stand")
    public boolean quickArmorStand = true;
    @Comment("Extra (creative only): enable charging Powered Minecart (fuel slot)")
    public boolean quickFurnaceMinecart = true;
    @Comment("Extra (creative only): enable opening Crafter")
    public boolean quickCrafter = true;
    @Comment("Extra (creative only): enable opening Composter")
    public boolean quickComposter = true;
    @Comment("Extra (creative only): enable opening Cauldron")
    public boolean quickCauldron = true;

    // Easter egg: set to true by /uqs UnperGG when it fires. Put it back to false by hand in this file to allow
    // the command to trigger again - there is no menu switch for it.
    public boolean unperGG = false;


    /**
     * The per-item switches in the order {@code ClientSwitches} and the sync packet expect.
     * <p>
     * Kept here so the client sends exactly the values the config screen edits, and so the ordering lives next to the
     * fields rather than being duplicated in the networking code.
     */
    public boolean[] switchArray() {
        return new boolean[]{
                quickShulkerBox, quickCraftingTables, quickStonecutter, quickEChest,
                quickSmithingTable, quickLoom, quickAnvil, quickGrindstone, quickCartographyTable,
                quickChest, quickTrappedChest, quickHopper, quickDropper, quickDispenser, quickBarrel,
                quickCopperChest, quickHopperMinecart, quickChestMinecart, quickChestBoat,
                quickShelf, quickLectern, quickChiseledBookshelf, quickJukebox, quickDecoratedPot, quickArmorStand, quickFurnaceMinecart,
                quickCrafter, quickComposter, quickCauldron, quickBundle
        };
    }
}
