// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.shulkerutils.mixin;

import net.kyrptonaught.shulkerutils.UpgradableShulker;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ShulkerBoxBlock.class)
public class ShulkerMixin implements UpgradableShulker {
    @Override
    public int QS$getInventorySize() {
        return 27;
    }
}
