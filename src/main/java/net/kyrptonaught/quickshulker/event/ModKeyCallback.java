// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.event;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.client.ClientUtil;
import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.kyrptonaught.quickshulker.config.ModConfigMenu;
import net.kyrptonaught.quickshulker.client.KeybindManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class ModKeyCallback {

    public static void onKeyPressed(ClientLevel clientWorld) {
        Minecraft mc = Minecraft.getInstance();
        ConfigOptions configs = QuickShulkerMod.getConfig();
        // Toggle the remembered-container chain: the memory key is pressed once anywhere and flips the "leave
        // everything" state, instead of having to be held down while closing. Checked every tick, screen open or
        // not. The state is a config field (not a runtime flag) so it survives a restart, and it is written through
        // immediately. Nested containers use their own key (ConfigOptions.nestedKey) and are unaffected.
        if (configs.nestedScreens && configs.nestedMode && KeybindManager.memory().wasPressed()) {
            configs.closeAllToggled = !configs.closeAllToggled;
            QuickShulkerMod.config.save();
            // In game (no screen open) report the new state right away: green when the memory is on, red when off.
            //#if MC >= 26.2
            //$$ boolean inGame = mc.gui.screen() == null;
            //#else
            boolean inGame = mc.screen == null;
            //#endif
            if (inGame && mc.player != null) {
                // Toggle true = closing drops the whole chain = memory off; show the human meaning, not the raw flag.
                boolean on = !configs.closeAllToggled;
                Component state = Component.translatable(on
                                ? "key.quickshulker.memory.enabled"
                                : "key.quickshulker.memory.disabled")
                        .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
                //#if MC >= 26.2
                //$$ mc.gui.hud.setOverlayMessage(Component.translatable("key.quickshulker.memory.toggle", state), false);
                //#elseif MC >= 26.1
                //$$ mc.gui.setOverlayMessage(Component.translatable("key.quickshulker.memory.toggle", state), false);
                //#else
                mc.player.displayClientMessage(Component.translatable("key.quickshulker.memory.toggle", state), true);
                //#endif
            }
        }
        if (KeybindManager.openSettings().wasPressed()) {
            //#if MC >= 26.2
            //$$ mc.gui.setScreen(ModConfigMenu.getModConfigMenu(mc.gui.screen()));
            //#else
            mc.setScreen(ModConfigMenu.getModConfigMenu(mc.screen));
            //#endif
        }
        // Handheld shortcuts: a binding set to the right mouse button is served by the vanilla use-item callback
        // (see QuickShulkerMod), any other binding is polled here. Both shortcuts follow the same rule, so binding
        // either of them to the right button never fires twice.
        pollHandShortcut(mc, KeybindManager.openItem(), configs.keybinding, configs.keybind);
        pollHandShortcut(mc, KeybindManager.shortcut2(), configs.keybinding2, true);
        // Sorting: hovering a container item and pressing the sort key sorts that container (hover pre-sort);
        // pressing it in an open container screen without a container under the pointer sorts what is shown.
        if (KeybindManager.sort().wasPressed()) {
            handleSort(mc);
        }
    }

    /**
     * Opens the held container when the given binding was just pressed. A binding on the right mouse button is skipped
     * here because the game delivers that press through the use-item callback instead.
     */
    private static void pollHandShortcut(Minecraft mc, net.kyrptonaught.kyrptconfig.keybinding.CustomKeyBinding binding,
                                         String rawKey, boolean enabled) {
        if (!enabled || "key.mouse.right".equals(rawKey)) return;
        if (!binding.wasPressed()) return;
        Player player = mc.player;
        //#if MC >= 26.2
        //$$ if (mc.gui.screen() != null || player == null || player.isSpectator()) return;
        //#else
        if (mc.screen != null || player == null || player.isSpectator()) return;
        //#endif
        if (player.getMainHandItem().isEmpty() && !player.getOffhandItem().isEmpty())
            ClientUtil.CheckAndSend(player.getOffhandItem(), 45);
        else
            //#if MC >= 1.21.5
            ClientUtil.CheckAndSend(player.getMainHandItem(), 36 + player.getInventory().getSelectedSlot());
            //#else
            //$$ ClientUtil.CheckAndSend(player.getMainHandItem(), 36 + player.getInventory().selected);
            //#endif
    }
    /** Sends the sort request for what the pointer is on: a hovered container item, or the open container / inventory. */
    private static void handleSort(Minecraft mc) {
        //#if MC >= 26.2
        //$$ net.minecraft.client.gui.screens.Screen screen = mc.gui.screen();
        //#else
        net.minecraft.client.gui.screens.Screen screen = mc.screen;
        //#endif
        if (!(screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> containerScreen)) return;
        net.minecraft.world.inventory.Slot hovered = ((net.kyrptonaught.quickshulker.mixin.minecraft.AbstractContainerScreenInvoker) containerScreen).QS$getHoveredSlot();
        if (hovered != null && mc.player != null) {
            net.minecraft.world.item.ItemStack stack = hovered.getItem();
            if (!stack.isEmpty()) {
                net.kyrptonaught.quickshulker.api.QuickShulkerData data = net.kyrptonaught.quickshulker.api.QuickOpenableRegistry.getQuickie(stack.getItem());
                if (data != null) {
                    net.minecraft.world.Container inv = null;
                    try {
                        inv = data.getInventory(mc.player, stack);
                    } catch (RuntimeException ignored) {
                    }
                    if (inv != null) {
                        net.kyrptonaught.quickshulker.network.SortContainerPacket.send(hovered.index);
                        return;
                    }
                }
            }
        }
        net.kyrptonaught.quickshulker.network.SortContainerPacket.send(-1);
    }
}
