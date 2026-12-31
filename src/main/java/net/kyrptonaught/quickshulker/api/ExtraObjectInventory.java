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
//$$     public enum Kind {SHELF, CHISELED, LECTERN, JUKEBOX, POT, ARMOR_STAND, FURNACE_MINECART}
//$$     public static final EquipmentSlot[] STAND_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND, EquipmentSlot.MAINHAND};
//$$     private final ItemStack stack; private final Object target; private final Kind kind; private final int realSize;
//$$     private final RegistryAccess registries; private final Runnable afterSave; private final net.minecraft.server.level.ServerPlayer opener; private boolean loading = true; private boolean consuming = false; public double pushX = 0.0D; public double pushZ = 0.0D;
//$$
//$$     public ExtraObjectInventory(int menuSize, ItemStack stack, Object target, Kind kind, RegistryAccess registries, Runnable afterSave, net.minecraft.server.level.ServerPlayer opener) {
//$$         super(menuSize);
//$$         this.stack = stack; this.target = target; this.kind = kind; this.registries = registries; this.afterSave = afterSave; this.opener = opener;
//$$         this.realSize = switch (kind) {
//$$             case SHELF -> ((ShelfBlockEntity) target).getItems().size();
//$$             case CHISELED -> ((ChiseledBookShelfBlockEntity) target).getItems().size();
//$$             case ARMOR_STAND -> 6;
//$$             default -> 1;
//$$         };
//$$         // 读回优先用每次保存时同时写入的 minecraft:container 组件（悬停预览读的也是它）：各 BlockEntity 的 loadInto 结果在
//$$         // 某些对象上读不回原 getter（重开后界面为空、点一下还用空内容覆盖掉 NBT）。组件为空时才回退到从方块实体 getter 读。
//$$         net.minecraft.world.item.component.ItemContainerContents saved = stack.getComponents().get(DataComponents.CONTAINER);
//$$         boolean restored = false;
//$$         if (saved != null) {
//$$             NonNullList<ItemStack> list = NonNullList.withSize(realSize, ItemStack.EMPTY);
//$$             saved.copyInto(list);
//$$             for (int i = 0; i < Math.min(realSize, menuSize); i++) super.setItem(i, list.get(i).copy());
//$$             restored = !list.stream().allMatch(ItemStack::isEmpty);
//$$         }
//$$         if (!restored) for (int i = 0; i < Math.min(realSize, menuSize); i++) super.setItem(i, read(i));
//$$         this.loading = false;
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
//$$         case FURNACE_MINECART -> ItemStack.EMPTY;
//$$     }; }
//$$     private void write(int i, ItemStack s) { switch (kind) {
//$$         case SHELF -> ((ShelfBlockEntity) target).getItems().set(i, s.copy());
//$$         case CHISELED -> ((ChiseledBookShelfBlockEntity) target).setItem(i, s.copy());
//$$         case LECTERN -> ((LecternBlockEntity) target).setBook(s.copy());
//$$         case JUKEBOX -> { try { java.lang.reflect.Field itemField = JukeboxBlockEntity.class.getDeclaredField("item"); itemField.setAccessible(true); itemField.set(target, s.copy()); } catch (Throwable t) { throw new RuntimeException(t); } }
//$$         case POT -> ((DecoratedPotBlockEntity) target).setTheItem(s.copy());
//$$         case ARMOR_STAND -> ((ArmorStand) target).setItemSlot(STAND_SLOTS[i], s.copy());
//$$         case FURNACE_MINECART -> { if (!s.isEmpty()) ((net.minecraft.world.entity.vehicle.minecart.MinecartFurnace) target).addFuel(((net.minecraft.world.entity.Entity) target).position(), s.copyWithCount(1)); }
//$$     } }
//$$     @Override public boolean canPlaceItem(int slot, ItemStack s) {
//$$         if (slot >= realSize || s.isEmpty()) return false;
//$$         return switch (kind) {
//$$             case SHELF -> true;
//$$             case CHISELED -> s.is(ItemTags.BOOKSHELF_BOOKS) && s.getCount() == 1;
//$$             case LECTERN -> s.is(ItemTags.LECTERN_BOOKS) && s.getCount() == 1;
//$$             case JUKEBOX -> s.get(DataComponents.JUKEBOX_PLAYABLE) != null && s.getCount() == 1;
//$$             case POT -> s.getCount() == 1;
//$$             case FURNACE_MINECART -> !s.isEmpty();
//$$             case ARMOR_STAND -> s.getCount() == 1 && (slot >= 4 || ((ArmorStand) target).getEquipmentSlotForItem(s) == STAND_SLOTS[slot]);
//$$         };
//$$     }
//$$     @Override public void setChanged() {
//$$         super.setChanged();
//$$         if (loading || consuming || stack.isEmpty()) return;
//$$         try {
//$$             for (int i = 0; i < Math.min(realSize, getContainerSize()); i++) write(i, getItem(i));
//$$             if (kind == Kind.FURNACE_MINECART) { consuming = true; super.setItem(0, ItemStack.EMPTY); consuming = false; }
//$$             if (kind == Kind.FURNACE_MINECART) {
//$$                 net.minecraft.world.entity.Entity ve = (net.minecraft.world.entity.Entity) target;
//$$                 TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
//$$                 ve.saveWithoutId(out);
//$$                 CompoundTag full = out.buildResult(), clean = new CompoundTag();
//$$                 Tag fuelTag = full.get("Fuel"); if (fuelTag != null) clean.put("Fuel", fuelTag.copy());
//$$                 stack.set(DataComponents.ENTITY_DATA, TypedEntityData.of(ve.getType(), clean));
//$$             } else if (kind == Kind.ARMOR_STAND) {
//$$                 ArmorStand stand = (ArmorStand) target;
//$$                 // 主手或副手有物品 -> 伸出手臂显示手持物；两格都空 -> 恢复无手
//$$                 stand.setShowArms(!getItem(4).isEmpty() || !getItem(5).isEmpty());
//$$                 TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
//$$                 stand.saveWithoutId(out);
//$$                 CompoundTag full = out.buildResult(), clean = full.copy();
//$$                 for (String k : new String[]{"Pos", "Motion", "Rotation", "UUID", "FallDistance", "Fire", "Air", "OnGround", "PortalCooldown", "Dimension"}) clean.remove(k);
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
//$$             if (kind == Kind.JUKEBOX && opener != null) net.kyrptonaught.quickshulker.util.ItemJukeboxPlayer.update(opener, stack);
//$$         } catch (Throwable t) { QuickShulkerMod.LOGGER.error("[QS-EXTRA] save failed for " + stack.getItem(), t); }
//$$         if (afterSave != null) afterSave.run();
//$$     }
//$$ }
//#endif
