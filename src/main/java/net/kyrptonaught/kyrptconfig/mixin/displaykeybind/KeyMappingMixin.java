// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.mixin.displaykeybind;

import net.kyrptonaught.kyrptconfig.keybinding.DisplayOnlyKeyBind;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code resetMapping} is where Minecraft walks every registered key mapping and seeds it with its default key -
 * on startup and whenever the player hits "reset keys". For QuickShulker's mappings that default is whatever the
 * config said at construction time, so the seeding write looked exactly like a player edit and overwrote the
 * player's own binding with the default on the next launch.
 * <p>
 * Nothing inside that call is a player action, so persistence is switched off for its duration.
 */
@Mixin(KeyMapping.class)
public class KeyMappingMixin {

    @Inject(method = "resetMapping", at = @At("HEAD"))
    private static void quickshulker$suppressPersistOnReset(CallbackInfo ci) {
        DisplayOnlyKeyBind.SUPPRESS_PERSIST = true;
    }

    @Inject(method = "resetMapping", at = @At("RETURN"))
    private static void quickshulker$resumePersistAfterReset(CallbackInfo ci) {
        DisplayOnlyKeyBind.SUPPRESS_PERSIST = false;
    }
}
