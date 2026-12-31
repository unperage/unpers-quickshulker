// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.minecraft.world.item.BlockItem;
import org.spongepowered.asm.mixin.Mixin;
//#if MC >= 26.3
//$$ import net.kyrptonaught.quickshulker.api.CauldronInventory;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.context.BlockPlaceContext;
//$$ import net.minecraft.world.level.block.Blocks;
//$$ import net.minecraft.world.level.block.state.BlockState;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif

/**
 * 26.3：物品形式炼药锅放置时把界面里记录的液体/阶段带到世界里的方块上
 * （普通炼药锅、装水炼药锅、岩浆炼药锅、细雪炼药锅是四个不同方块，仅靠物品的方块状态组件无法切换方块种类）。
 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    //#if MC >= 26.3
    //$$ @Inject(method = "getPlacementState", at = @At("RETURN"), cancellable = true)
    //$$ private void QS$applyCauldronFluid(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
    //$$     BlockState placed = cir.getReturnValue();
    //$$     if (placed == null || placed.getBlock() != Blocks.CAULDRON) return;
    //$$     ItemStack stack = context.getItemInHand();
    //$$     if (!stack.is(net.minecraft.world.item.Items.CAULDRON)) return;
    //$$     BlockState fluidState = CauldronInventory.placedState(stack);
    //$$     if (fluidState != null) cir.setReturnValue(fluidState);
    //$$ }
    //#endif
}
