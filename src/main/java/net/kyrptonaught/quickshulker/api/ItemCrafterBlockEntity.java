// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.api;
//$$
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.core.NonNullList;
//$$ import net.minecraft.core.RegistryAccess;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$ import net.minecraft.world.entity.player.Player;
//$$ import net.minecraft.world.inventory.CrafterMenu;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.component.ItemContainerContents;
//$$ import net.minecraft.world.item.component.TypedEntityData;
//$$ import net.minecraft.world.level.block.Blocks;
//$$ import net.minecraft.world.level.block.entity.CrafterBlockEntity;
//$$
//$$ /**
//$$  * 第四批额外容器：物品形式的合成器（Crafter）所用的临时方块实体。
//$$  * <p>
//$$  * 不加入世界（位置为原点、没有 level），只把原版 {@link CrafterMenu} 的 9 格合成网格、禁用槽位状态映射
//$$  * 到物品组件：每次变化写 {@code minecraft:block_entity_data}（原版合成器 NBT，含 items / disabled_slots）
//$$  * 并同步一份 {@code minecraft:container} 供悬停预览与下次打开时读回。
//$$  */
//$$ public class ItemCrafterBlockEntity extends CrafterBlockEntity {
//$$     private final ItemStack ownerStack;
//$$     private final RegistryAccess registries;
//$$     private final Runnable afterSave;
//$$     private boolean loading = true;
//$$     private boolean saving = false;
//$$
//$$     public ItemCrafterBlockEntity(ItemStack stack, RegistryAccess registries, Runnable afterSave) {
//$$         super(BlockPos.ZERO, Blocks.CRAFTER.defaultBlockState());
//$$         this.ownerStack = stack;
//$$         this.registries = registries;
//$$         this.afterSave = afterSave;
//$$         // 先恢复禁用槽位（只能在槽为空时切换），再从 container 组件读回 9 格物品
//$$         TypedEntityData<?> raw = stack.getComponents().get(DataComponents.BLOCK_ENTITY_DATA);
//$$         if (raw != null) {
//$$             CompoundTag tag = raw.copyTagWithoutId();
//$$             tag.getIntArray("disabled_slots").ifPresent(arr -> {
//$$                 for (int i : arr) {
//$$                     if (i >= 0 && i < 9) super.setSlotState(i, false);
//$$                 }
//$$             });
//$$         }
//$$         ItemContainerContents saved = stack.getComponents().get(DataComponents.CONTAINER);
//$$         if (saved != null) {
//$$             NonNullList<ItemStack> list = NonNullList.withSize(9, ItemStack.EMPTY);
//$$             saved.copyInto(list);
//$$             for (int i = 0; i < 9; i++) super.setItem(i, list.get(i).copy());
//$$         }
//$$         this.loading = false;
//$$     }
//$$
//$$     /** 服务端创建菜单：原版 CrafterMenu，共用本实体的 containerData（禁用槽位 0..8 + triggered=9）。 */
//$$     public CrafterMenu createMenu(int syncId, Inventory playerInventory) {
//$$         return new CrafterMenu(syncId, playerInventory, this, this.containerData);
//$$     }
//$$
//$$     /** 临时实体不在世界里，没有距离判定；快捷打开由物品持有者关掉菜单。 */
//$$     @Override
//$$     public boolean stillValid(Player player) {
//$$         return true;
//$$     }
//$$
//$$     /** 任何槽位 / 禁用状态变化都会走到这里：立刻写回物品组件。 */
//$$     @Override
//$$     public void setChanged() {
//$$         super.setChanged();
//$$         if (this.loading || this.saving || this.ownerStack.isEmpty()) return;
//$$         this.saving = true;
//$$         try {
//$$             CompoundTag tag = this.saveWithFullMetadata(this.registries);
//$$             tag.remove("x");
//$$             tag.remove("y");
//$$             tag.remove("z");
//$$             this.ownerStack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.getType(), tag));
//$$             NonNullList<ItemStack> preview = NonNullList.withSize(9, ItemStack.EMPTY);
//$$             for (int i = 0; i < 9; i++) preview.set(i, this.getItem(i).copy());
//$$             this.ownerStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(preview));
//$$         } catch (Throwable t) {
//$$             QuickShulkerMod.LOGGER.error("[QS-CRAFTER] save failed for " + this.ownerStack.getItem(), t);
//$$         } finally {
//$$             this.saving = false;
//$$         }
//$$         if (this.afterSave != null) this.afterSave.run();
//$$     }
//$$ }
//#endif
