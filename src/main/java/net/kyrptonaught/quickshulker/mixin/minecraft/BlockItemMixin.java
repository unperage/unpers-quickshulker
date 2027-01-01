// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.mixin.minecraft;
//$$
//$$ import net.kyrptonaught.quickshulker.api.CauldronInventory;
//$$ import net.minecraft.world.item.BlockItem;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.Items;
//$$ import net.minecraft.world.item.context.BlockPlaceContext;
//$$ import net.minecraft.world.level.block.Blocks;
//$$ import net.minecraft.world.level.block.state.BlockState;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//$$
//$$ /** 26.3：物品形式炼药锅放置时把界面里记录的液体/阶段带到世界里的方块上。 */
//$$ @Mixin(BlockItem.class)
//$$ public abstract class BlockItemMixin {
//$$     @Inject(method = "getPlacementState", at = @At("RETURN"), cancellable = true)
//$$     private void QS$applyCauldronFluid(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
//$$         BlockState placed = cir.getReturnValue();
//$$         if (placed == null || placed.getBlock() != Blocks.CAULDRON) return;
//$$         ItemStack stack = context.getItemInHand();
//$$         if (!stack.is(Items.CAULDRON)) return;
//$$         BlockState fluidState = CauldronInventory.placedState(stack);
//$$         if (fluidState != null) cir.setReturnValue(fluidState);
//$$     }
//$$ }
//#endif
//#if MC < 26.3
package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.api.CauldronInventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.21.11 ~ 26.2：物品形式炼药锅放置时把界面里记录的液体/阶段带到世界里的方块上。 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(method = "getPlacementState", at = @At("RETURN"), cancellable = true)
    private void QS$applyCauldronFluid(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
        BlockState placed = cir.getReturnValue();
        if (placed == null || placed.getBlock() != Blocks.CAULDRON) return;
        ItemStack stack = context.getItemInHand();
        if (!stack.is(Items.CAULDRON)) return;
        BlockState fluidState = CauldronInventory.placedState(stack);
        if (fluidState != null) cir.setReturnValue(fluidState);
    }
}
//#endif
