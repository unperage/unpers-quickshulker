// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.event;

import net.kyrptonaught.kyrptconfig.keybinding.DisplayOnlyKeyBind;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.client.KeybindManager;
//#if MC >= 26.1
//$$ import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//#else
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#endif
//#if MC >= 1.21.11
import net.minecraft.resources.Identifier;
//#elseif MC >=1.21.10
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
//#if MC >= 1.21.10
import net.minecraft.client.KeyMapping;
//#endif

public class KeyBindingRegister {

    /** The bindings we registered, kept so the configured value can be re-applied once the game is up. */
    private static final java.util.List<DisplayOnlyKeyBind> REGISTERED = new java.util.ArrayList<>();

    /**
     * Minecraft seeds every key mapping with its default key while Options is being constructed, and these
     * mappings keep their value in the mod config rather than options.txt - so after that seeding the mapping
     * shows the default again and nothing ever reads the configured value back. Re-applying here, once the
     * client is running, is what makes a chosen key survive a restart.
     */
    public static void reapplyConfiguredKeys() {
        for (DisplayOnlyKeyBind bind : REGISTERED) {
            bind.syncFromConfig();
            // Only now may the controls screen write through: everything before this point comes from Options
            // feeding the mapping a key it read from options.txt, which has no entry for these bindings.
            bind.markReady();
        }
    }

    //#if MC >= 1.21.11
    public static final KeyMapping.Category MAIN = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "main"));
    //#elseif MC >= 1.21.10
    //$$ public static final KeyMapping.Category MAIN = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "main"));
    //#else
    //$$ public static final String MAIN = "key.categories.quickshulker";
    //#endif

    public static void register() {
        REGISTERED.add(setup(new DisplayOnlyKeyBind(
                "key.quickshulker.config.openSettingGui",
                MAIN,
                KeybindManager.openSettings(),
                setKey -> QuickShulkerMod.config.save()
        )));
        REGISTERED.add(setup(new DisplayOnlyKeyBind(
                "key.quickshulker.config.keybinding",
                MAIN,
                KeybindManager.openItem(),
                setKey -> QuickShulkerMod.config.save()
        )));
    }

    private static DisplayOnlyKeyBind setup(DisplayOnlyKeyBind bind) {
        //#if MC >= 26.1
        //$$ KeyMappingHelper.registerKeyMapping(bind);
        //#else
        KeyBindingHelper.registerKeyBinding(bind);
        //#endif
        return bind;
    }
}
