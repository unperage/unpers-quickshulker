// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kyrptonaught.kyrptconfig.keybinding.CustomKeyBinding;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.config.ConfigOptions;

/**
 * Runtime owner of the four key bindings.
 * <p>
 * The settings themselves are stored as plain strings in {@link ConfigOptions}. That is the whole point: a plain
 * String survives the config round trip unconditionally, while a {@code CustomKeyBinding} only round trips when its
 * {@code fromJson} hook is reached - if it is not, the field silently keeps whatever the freshly constructed
 * ConfigOptions put there, which is the default key. That is what made a rebound key look like it reset on restart.
 * <p>
 * These objects are rebuilt from those strings whenever the settings change, so the live binding and the stored value
 * can never drift apart.
 */
@Environment(EnvType.CLIENT)
public final class KeybindManager {

    private static CustomKeyBinding openItem;
    private static CustomKeyBinding openSettings;
    private static CustomKeyBinding nested;
    private static CustomKeyBinding memory;
    private static CustomKeyBinding shortcut2;
    private static CustomKeyBinding sort;

    private KeybindManager() {
    }

    /**
     * Pushes the current config strings into the existing binding objects.
     * <p>
     * The objects are reused rather than rebuilt: {@code DisplayOnlyKeyBind} keeps a reference to each of them and
     * registers a consumer on it, so replacing the instance would silently orphan that wiring and the controls
     * screen would stop updating the config.
     */
    public static void refresh() {
        ConfigOptions options = QuickShulkerMod.getConfig();
        openItem = apply(openItem, options.keybinding);
        openSettings = apply(openSettings, options.openSettingGui);
        nested = apply(nested, options.nestedKey);
        memory = apply(memory, options.memoryKey);
        shortcut2 = apply(shortcut2, options.keybinding2);
        sort = apply(sort, options.sortKey);
    }

    private static CustomKeyBinding apply(CustomKeyBinding existing, String rawKey) {
        if (existing == null) {
            CustomKeyBinding binding = new CustomKeyBinding(QuickShulkerMod.MOD_ID);
            binding.defaultKey = rawKey;
            binding.setRaw(rawKey);
            return binding;
        }
        if (!rawKey.equals(existing.rawKey)) {
            existing.setRaw(rawKey);
        }
        return existing;
    }

    public static CustomKeyBinding openItem() {
        if (openItem == null) refresh();
        return openItem;
    }

    public static CustomKeyBinding openSettings() {
        if (openSettings == null) refresh();
        return openSettings;
    }

    public static CustomKeyBinding nested() {
        if (nested == null) refresh();
        return nested;
    }

    public static CustomKeyBinding memory() {
        if (memory == null) refresh();
        return memory;
    }

    /** Second click shortcut (default right mouse button); polled when it is bound to something other than the right button. */
    public static CustomKeyBinding shortcut2() {
        if (shortcut2 == null) refresh();
        return shortcut2;
    }

    /** Sort key: hover pre-sort and one-key sort share it. */
    public static CustomKeyBinding sort() {
        if (sort == null) refresh();
        return sort;
    }
}
