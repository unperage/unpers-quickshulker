// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.config;

import net.kyrptonaught.kyrptconfig.config.screen.ConfigScreen;
import net.kyrptonaught.kyrptconfig.config.screen.ConfigSection;
import net.kyrptonaught.kyrptconfig.config.screen.items.BooleanItem;
import net.kyrptonaught.kyrptconfig.config.screen.items.ConfigItem;
import net.kyrptonaught.kyrptconfig.config.screen.items.KeybindItem;
import net.kyrptonaught.kyrptconfig.config.screen.items.SubItem;
import net.kyrptonaught.quickshulker.client.KeybindManager;
import net.kyrptonaught.quickshulker.client.QuickShulkerModClient;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ModConfigMenu {
    /**
     * Applies a value and persists it at once.
     * <p>
     * The library exposes two hooks: {@code setSaveConsumer} fires only when the screen is closed with "save", and
     * {@code setValueUpdatedEvent} fires on every value change. Everything here is wired to the latter, so flipping a
     * switch in the menu is written to disk immediately and the player never has to remember to save on exit.
     */
    private static <T> ConfigItem<T> live(ConfigItem<T> item, Consumer<T> setter) {
        item.setValueUpdatedEvent(value -> {
            setter.accept(value);
            QuickShulkerMod.config.save();
            // Keep the server's per-player copy in step, otherwise a toggle here would only take effect after the
            // next join and the item would keep opening in the meantime.
            net.kyrptonaught.quickshulker.client.QuickShulkerModClient.sendSwitches();
        });
        return item;
    }

    private static Component tip(String name) {
        return Component.translatable("key.quickshulker.config.tooltip." + name);
    }

    public static Screen getModConfigMenu(Screen screen) {
        ConfigOptions options = QuickShulkerMod.getConfig();

        ConfigScreen configScreen = new ConfigScreen(screen, Component.translatable("key.quickshulker.config.category.title"));
        // Kept as a safety net for anything the live hooks do not see (e.g. a reset-to-default button).
        configScreen.setSavingEvent(() -> QuickShulkerMod.config.save());

        // ---- 功能 ----
        // Also holds what used to be the separate "增强功能" tab: nesting and container memory.
        ConfigSection activationSection = new ConfigSection(configScreen, Component.translatable("key.quickshulker.config.category.activation"));
        activationSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.playSound"), options.playSound, true), (Boolean value) -> options.playSound = value).setToolTip(tip("playSound")));
        activationSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.keybind"), options.keybind, true), (Boolean value) -> options.keybind = value).setToolTip(tip("keybind")));
        activationSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.keybindInInv"), options.keybingInInv, true), (Boolean value) -> options.keybingInInv = value).setToolTip(tip("keybindInInv")));

        // Two independent features, each self-contained: the outer row collapses a group that holds its own on/off
        // switch, its own key, and (for the memory chain only) the hold/toggle mode.
        @SuppressWarnings("unchecked")
        SubItem<Boolean> nestedContainerGroup = (SubItem<Boolean>) activationSection.addConfigItem(new SubItem<>(Component.translatable("key.quickshulker.config.crossContainerOpen")).setToolTip(tip("crossContainerOpen")));
        nestedContainerGroup.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.nestedEnabled"), options.crossContainerOpen, false), (Boolean value) -> options.crossContainerOpen = value));
        nestedContainerGroup.addConfigItem(live(new KeybindItem(Component.translatable("key.quickshulker.config.nestedKey"), options.nestedKey, "key.keyboard.left.shift"), (String value) -> { options.nestedKey = value; KeybindManager.refresh(); }).setToolTip(tip("nestedKey")));

        @SuppressWarnings("unchecked")
        SubItem<Boolean> nestedGroup = (SubItem<Boolean>) activationSection.addConfigItem(new SubItem<>(Component.translatable("key.quickshulker.config.nestedScreens")).setToolTip(tip("nestedScreens")));
        nestedGroup.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.nestedEnabled"), options.nestedScreens, false), (Boolean value) -> {
            options.nestedScreens = value;
            // Switch it off -> drop the chain the server is still holding, so no recorded level comes back.
            if (!value) QuickShulkerModClient.dropChain();
        }));
        nestedGroup.addConfigItem(live(new ModeItem(
                Component.translatable("key.quickshulker.config.nestedMode"),
                options.nestedMode,
                false,
                Component.translatable("key.quickshulker.config.modeHold"),
                Component.translatable("key.quickshulker.config.modeToggle")), (Boolean value) -> options.nestedMode = value).setToolTip(tip("nestedMode")));
        nestedGroup.addConfigItem(live(new KeybindItem(Component.translatable("key.quickshulker.config.memoryKey"), options.memoryKey, "key.keyboard.left.control"), (String value) -> { options.memoryKey = value; KeybindManager.refresh(); }).setToolTip(tip("memoryKey")));

        // ---- 选项 ----
        // Right-click to close is always on now and has no switch here any more.
        ConfigSection optionsSection = new ConfigSection(configScreen, Component.translatable("key.quickshulker.config.category.options"));

        // "使用物品": two shortcuts on one group - both rebindable, default K and right mouse button.
        @SuppressWarnings("unchecked")
        SubItem<Boolean> useItemGroup = (SubItem<Boolean>) optionsSection.addConfigItem(
                new SubItem<>(Component.translatable("key.quickshulker.config.useItem")).setToolTip(tip("useItem")));
        useItemGroup.addConfigItem(live(new KeybindItem(
                Component.translatable("key.quickshulker.config.shortcut1"), options.keybinding, ConfigOptions.defualtKeybind),
                (String value) -> { options.keybinding = value; KeybindManager.refresh(); }).setToolTip(tip("shortcut1")));
        useItemGroup.addConfigItem(live(new KeybindItem(
                Component.translatable("key.quickshulker.config.shortcut2"), options.keybinding2, "key.mouse.right"),
                (String value) -> { options.keybinding2 = value; KeybindManager.refresh(); }).setToolTip(tip("shortcut2")));

        optionsSection.addConfigItem(live(new KeybindItem(Component.translatable("key.quickshulker.config.openSettingGui"), options.openSettingGui, "key.keyboard.keypad.add"), (String value) -> { options.openSettingGui = value; KeybindManager.refresh(); }).setToolTip(tip("openSettingGui")));

        @SuppressWarnings("unchecked")
        SubItem<Boolean> cursorGroup = (SubItem<Boolean>) optionsSection.addConfigItem(new SubItem<>(Component.translatable("key.quickshulker.config.cursorFollow")).setToolTip(tip("cursorFollow")));
        cursorGroup.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.nestedEnabled"), options.cursorFollow, true), (Boolean value) -> options.cursorFollow = value));
        cursorGroup.addConfigItem(live(new SliderItem(
                Component.translatable("key.quickshulker.config.cursorHoldTicks"),
                options.cursorHoldTicks,
                2,
                1,
                20,
                "gt"), (Integer value) -> options.cursorHoldTicks = value).setToolTip(tip("cursorHoldTicks")));

        @SuppressWarnings("unchecked")
        SubItem<Boolean> sortGroup = (SubItem<Boolean>) optionsSection.addConfigItem(new SubItem<>(Component.translatable("key.quickshulker.config.sorting")).setToolTip(tip("sorting")));
        sortGroup.addConfigItem(live(new KeybindItem(Component.translatable("key.quickshulker.config.sortKey"), options.sortKey, "key.keyboard.l"), (String value) -> { options.sortKey = value; KeybindManager.refresh(); }).setToolTip(tip("sortKey")));
        sortGroup.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.sortOneKey"), options.sortOneKey, true), (Boolean value) -> options.sortOneKey = value).setToolTip(tip("sortOneKey")));
        sortGroup.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.sortHover"), options.sortHover, true), (Boolean value) -> options.sortHover = value).setToolTip(tip("sortHover")));
        sortGroup.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.sortOnInsert"), options.sortOnInsert, true), (Boolean value) -> options.sortOnInsert = value).setToolTip(tip("sortOnInsert")));
        java.util.Map<String, Component> sortModeLabels = new java.util.LinkedHashMap<>();
        sortModeLabels.put("CREATIVE", Component.translatable("key.quickshulker.config.sortMode.creative"));
        sortModeLabels.put("ITEM_ID", Component.translatable("key.quickshulker.config.sortMode.itemId"));
        sortModeLabels.put("CUSTOM", Component.translatable("key.quickshulker.config.sortMode.custom"));
        sortGroup.addConfigItem(live(new CycleItem(Component.translatable("key.quickshulker.config.sortMode"), options.sortMode, "CREATIVE", java.util.List.of("CREATIVE", "ITEM_ID", "CUSTOM"), sortModeLabels), (String value) -> options.sortMode = value).setToolTip(tip("sortMode")));
        // 整理配置：输入一个 IPN 格式 JSON 文件的绝对路径，回车或点击别处提交后导入排序设置
        sortGroup.addConfigItem(live(new TextItem(Component.translatable("key.quickshulker.config.sortConfigPath"), options.sortConfigPath, ""), (String value) -> { options.sortConfigPath = value; IpnSortingImport.importFrom(value, options); }).setToolTip(tip("sortConfigPath")));

        @SuppressWarnings("unchecked")
        SubItem<Boolean> subItem = (SubItem<Boolean>) optionsSection.addConfigItem(new SubItem<>(Component.translatable("key.quickshulker.config.category.bundleing")).setToolTip(tip("bundleing")));
        subItem.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.supportsBundlingInsert"), options.supportsBundlingInsert, true), (Boolean value) -> options.supportsBundlingInsert = value).setToolTip(tip("supportsBundlingInsert")));
        subItem.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.supportsBundlingPickup"), options.supportsBundlingPickup, true), (Boolean value) -> options.supportsBundlingPickup = value).setToolTip(tip("supportsBundlingPickup")));
        subItem.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.supportsBundlingTransfer"), options.supportsBundlingTransfer, true), (Boolean value) -> options.supportsBundlingTransfer = value).setToolTip(tip("supportsBundlingTransfer")));
        subItem.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.supportsBundlingExtract"), options.supportsBundlingExtract, true), (Boolean value) -> options.supportsBundlingExtract = value).setToolTip(tip("supportsBundlingExtract")));
        subItem.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.supportsMouseDragged"), options.supportsMouseDragged, true), (Boolean value) -> options.supportsMouseDragged = value).setToolTip(tip("supportsMouseDragged")));

        // ---- 物品 ----
        ConfigSection enabledSection = new ConfigSection(configScreen, Component.translatable("key.quickshulker.config.category.enabled"));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickShulkerBox"), options.quickShulkerBox, true), (Boolean value) -> options.quickShulkerBox = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickCraftingTable"), options.quickCraftingTables, true), (Boolean value) -> options.quickCraftingTables = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickStonecutter"), options.quickStonecutter, true), (Boolean value) -> options.quickStonecutter = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickEChest"), options.quickEChest, true), (Boolean value) -> options.quickEChest = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickSmithingTable"), options.quickSmithingTable, true), (Boolean value) -> options.quickSmithingTable = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickLoom"), options.quickLoom, true), (Boolean value) -> options.quickLoom = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickAnvil"), options.quickAnvil, true), (Boolean value) -> options.quickAnvil = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickGrindstone"), options.quickGrindstone, true), (Boolean value) -> options.quickGrindstone = value));
        enabledSection.addConfigItem(live(new BooleanItem(Component.translatable("key.quickshulker.config.quickCartographyTable"), options.quickCartographyTable, true), (Boolean value) -> options.quickCartographyTable = value));


        // ---- 物品：额外（彩蛋解锁后才出现）----
        // Only once /uqs UnperGG has fired: the extra containers it unlocks get their switches here. Items, their
        // config fields and their registrations are added to the list in ExtraContainers and wired up here.
        if (options.unperGG) {
            @SuppressWarnings("unchecked")
            SubItem<Boolean> extraGroup = (SubItem<Boolean>) enabledSection.addConfigItem(new SubItem<>(Component.translatable("key.quickshulker.config.category.extra")));
            ExtraContainers.addMenuItems(extraGroup, options);
        }

        return configScreen;
    }
}
