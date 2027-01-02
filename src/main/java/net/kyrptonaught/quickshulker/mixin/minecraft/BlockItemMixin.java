// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.mixin.minecraft;
//$$
//$$ import net.kyrptonaught.quickshulker.api.CauldronInventory;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.world.InteractionResult;
//$$ import net.minecraft.world.item.BlockItem;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.Items;
//$$ import net.minecraft.world.item.context.BlockPlaceContext;
//$$ import net.minecraft.world.level.Level;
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
//$$
//$$ /** 兜底：放置流程返回成功但世界里落下的仍是空炼药锅时，按物品上的状态把方块换成对应液体炼药锅。 */
//$$ @Inject(method = "place", at = @At("RETURN"))
//$$ private void QS$fixPlacedCauldronFluid(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
//$$     if (!cir.getReturnValue().consumesAction()) return;
//$$     ItemStack stack = context.getItemInHand();
//$$     if (!stack.is(Items.CAULDRON)) return;
//$$     Level level = context.getLevel();
//$$     BlockPos pos = context.getClickedPos();
//$$     if (!level.getBlockState(pos).is(Blocks.CAULDRON)) return;
//$$     BlockState fluidState = CauldronInventory.placedState(stack);
//$$     if (fluidState != null) level.setBlock(pos, fluidState, 3);
//$$ }
//$$ }
//#endif
//#if MC < 26.3
package net.kyrptonaught.quickshulker.mixin.minecraft;

import net.kyrptonaught.quickshulker.api.CauldronInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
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

    /** 兜底：放置流程返回成功但世界里落下的仍是空炼药锅时，按物品上的状态把方块换成对应液体炼药锅。 */
    @Inject(method = "place", at = @At("RETURN"))
    private void QS$fixPlacedCauldronFluid(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!cir.getReturnValue().consumesAction()) return;
        ItemStack stack = context.getItemInHand();
        if (!stack.is(Items.CAULDRON)) return;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(Blocks.CAULDRON)) return;
        BlockState fluidState = CauldronInventory.placedState(stack);
        if (fluidState != null) level.setBlock(pos, fluidState, 3);
    }
}
//#endif
