// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.1
//$$ package net.kyrptonaught.quickshulker.api;
//$$
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.minecraft.core.NonNullList;
//$$ import net.minecraft.core.RegistryAccess;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.nbt.Tag;
//$$ import net.minecraft.tags.ItemTags;
//$$ import net.minecraft.util.ProblemReporter;
//$$ import net.minecraft.world.Container;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.entity.EquipmentSlot;
//$$ import net.minecraft.world.entity.decoration.ArmorStand;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.component.ItemContainerContents;
//$$ import net.minecraft.world.item.component.TypedEntityData;
//$$ import net.minecraft.world.level.block.entity.BlockEntity;
//$$ import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
//$$ import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
//$$ import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
//$$ import net.minecraft.world.level.block.entity.LecternBlockEntity;
//$$ import net.minecraft.world.level.block.entity.ShelfBlockEntity;
//$$ import net.minecraft.world.level.storage.TagValueOutput;
//$$
//$$ /** 第三批“游戏内没有 UI 的对象”的界面库存：把菜单槽位映射到真实方块实体/实体，改动写回物品的 block_entity_data / entity_data。 */
//$$ public class ExtraObjectInventory extends SimpleContainer {
//$$     public enum Kind {SHELF, CHISELED, LECTERN, JUKEBOX, POT, ARMOR_STAND}
//$$     public static final EquipmentSlot[] STAND_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND, EquipmentSlot.MAINHAND};
//$$     private final ItemStack stack; private final Object target; private final Kind kind; private final int realSize;
//$$     private final RegistryAccess registries; private final Runnable afterSave; private boolean loading = true;
//$$
//$$     public ExtraObjectInventory(int menuSize, ItemStack stack, Object target, Kind kind, RegistryAccess registries, Runnable afterSave) {
//$$         super(menuSize);
//$$         this.stack = stack; this.target = target; this.kind = kind; this.registries = registries; this.afterSave = afterSave;
//$$         this.realSize = switch (kind) {
//$$             case SHELF -> ((ShelfBlockEntity) target).getItems().size();
//$$             case CHISELED -> ((ChiseledBookShelfBlockEntity) target).getItems().size();
//$$             case ARMOR_STAND -> 6;
//$$             default -> 1;
//$$         };
//$$         for (int i = 0; i < Math.min(realSize, menuSize); i++) super.setItem(i, read(i));
//$$         this.loading = false;
//$$         net.kyrptonaught.quickshulker.QuickShulkerMod.LOGGER.info("[QS-EXTRA3] load kind={} item={} realSize={} comps={} first={}", kind, stack.getItem(), realSize, stack.getComponents(), getContainerSize() > 0 ? getItem(0) : ItemStack.EMPTY);
//$$     }//$$     public int realSize() { return realSize; }
//$$     /** 单格对象（讲台/唱片机/饰纹陶罐/雕纹书架/盔甲架的每个装备格）每格最多 1 个；否则快速移动/合并会按 SimpleContainer 的默认上限把两个同物品叠进一格，绕过 canPlaceItem。展示架仍可正常堆叠。 */
//$$     @Override public int getMaxStackSize() { return kind == Kind.SHELF ? 64 : 1; }
//$$     private ItemStack read(int i) { return switch (kind) {
//$$         case SHELF -> ((ShelfBlockEntity) target).getItems().get(i).copy();
//$$         case CHISELED -> ((ChiseledBookShelfBlockEntity) target).getItems().get(i).copy();
//$$         case LECTERN -> ((LecternBlockEntity) target).getBook().copy();
//$$         case JUKEBOX -> ((JukeboxBlockEntity) target).getTheItem().copy();
//$$         case POT -> ((DecoratedPotBlockEntity) target).getTheItem().copy();
//$$         case ARMOR_STAND -> ((ArmorStand) target).getItemBySlot(STAND_SLOTS[i]).copy();
//$$     }; }
//$$     private void write(int i, ItemStack s) { switch (kind) {
//$$         case SHELF -> ((ShelfBlockEntity) target).getItems().set(i, s.copy());
//$$         case CHISELED -> ((ChiseledBookShelfBlockEntity) target).setItem(i, s.copy());
//$$         case LECTERN -> ((LecternBlockEntity) target).setBook(s.copy());
//$$         case JUKEBOX -> ((JukeboxBlockEntity) target).setTheItem(s.copy());
//$$         case POT -> ((DecoratedPotBlockEntity) target).setTheItem(s.copy());
//$$         case ARMOR_STAND -> ((ArmorStand) target).setItemSlot(STAND_SLOTS[i], s.copy());
//$$     } }
//$$     @Override public boolean canPlaceItem(int slot, ItemStack s) {
//$$         if (slot >= realSize || s.isEmpty()) return false;
//$$         return switch (kind) {
//$$             case SHELF -> true;
//$$             case CHISELED -> s.is(ItemTags.BOOKSHELF_BOOKS) && s.getCount() == 1;
//$$             case LECTERN -> s.is(ItemTags.LECTERN_BOOKS) && s.getCount() == 1;
//$$             case JUKEBOX -> s.get(DataComponents.JUKEBOX_PLAYABLE) != null && s.getCount() == 1;
//$$             case POT -> s.getCount() == 1;
//$$             case ARMOR_STAND -> s.getCount() == 1 && (slot >= 4 || ((ArmorStand) target).getEquipmentSlotForItem(s) == STAND_SLOTS[slot]);
//$$         };
//$$     }
//$$     @Override public void setChanged() {
//$$         super.setChanged();
//$$         if (loading || stack.isEmpty()) return;
//$$         try {
//$$             for (int i = 0; i < Math.min(realSize, getContainerSize()); i++) write(i, getItem(i));
//$$             if (kind == Kind.ARMOR_STAND) {
//$$                 ArmorStand stand = (ArmorStand) target;
//$$                 // 主手或副手有物品 -> 伸出手臂显示手持物；两格都空 -> 恢复无手
//$$                 stand.setShowArms(!getItem(4).isEmpty() || !getItem(5).isEmpty());
//$$                 TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
//$$                 stand.saveWithoutId(out);
//$$                 CompoundTag full = out.buildResult(), clean = new CompoundTag();
//$$                 for (String k : new String[]{"ArmorItems", "HandItems", "ShowArms"}) { Tag t = full.get(k); if (t != null) clean.put(k, t.copy()); }
//$$                 stack.set(DataComponents.ENTITY_DATA, TypedEntityData.of(stand.getType(), clean));
//$$             } else {
//$$                 BlockEntity be = (BlockEntity) target;
//$$                 CompoundTag tag = be.saveWithFullMetadata(registries);
//$$                 tag.remove("x"); tag.remove("y"); tag.remove("z");
//$$                 stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(be.getType(), tag));
//$$             }
//$$             NonNullList<ItemStack> preview = NonNullList.withSize(realSize, ItemStack.EMPTY);
//$$             for (int i = 0; i < realSize; i++) preview.set(i, getItem(i).copy());
//$$             stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(preview));
//$$             net.kyrptonaught.quickshulker.QuickShulkerMod.LOGGER.info("[QS-EXTRA3] save kind={} item={} beData={} clean={}", kind, stack.getItem(), stack.getComponents().get(DataComponents.BLOCK_ENTITY_DATA), stack.getComponents().get(DataComponents.ENTITY_DATA));
//$$         } catch (Throwable t) { QuickShulkerMod.LOGGER.error("[QS-EXTRA] save failed for " + stack.getItem(), t); }
//$$         if (afterSave != null) afterSave.run();
//$$     }
//$$ }
//#endif
