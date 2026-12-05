// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.compat;

import net.fabricmc.loader.api.FabricLoader;

public class ModUtils {

    public static boolean isModLoad(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

}
