// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.menu;
//$$
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.entity.player.Player;
//$$ import net.minecraft.world.inventory.Slot;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.Items;
//$$
//$$ /** 虚拟网格里未使用的格子：永远显示只读屏障图标，不可拿取、不可放入、不参与 Shift 移动。 */
//$$ final class BarrierSlot extends Slot {
//$$     BarrierSlot(int x, int y) {
//#if MC >= 26.4
//$$         super(new SimpleContainer(1), 0, x, y, Slot.Section.CONTAINER);
//#else
//$$         super(new SimpleContainer(1), 0, x, y);
//#endif
//$$     }
//$$
//$$     @Override
//$$     public ItemStack getItem() {
//$$         return new ItemStack(Items.BARRIER);
//$$     }
//$$
//$$     @Override
//$$     public boolean hasItem() {
//$$         return true;
//$$     }
//$$
//$$     @Override
//$$     public boolean mayPickup(Player player) {
//$$         return false;
//$$     }
//$$
//$$     @Override
//$$     public boolean mayPlace(ItemStack stack) {
//$$         return false;
//$$     }
//$$
//$$     @Override
//$$     public void set(ItemStack stack) {
//$$     }
//$$ }
//#endif
