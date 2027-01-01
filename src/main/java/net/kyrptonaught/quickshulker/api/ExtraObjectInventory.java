// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.api;
//$$
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.kyrptonaught.quickshulker.util.ItemJukeboxPlayer;
//$$ import net.kyrptonaught.quickshulker.util.CursorGive;
//$$ import net.minecraft.core.NonNullList;
//$$ import net.minecraft.core.RegistryAccess;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.nbt.Tag;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.tags.ItemTags;
//$$ import net.minecraft.util.ProblemReporter;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.inventory.ContainerData;
//$$ import net.minecraft.world.entity.EquipmentSlot;
//$$ import net.minecraft.world.entity.Entity;
//$$ import net.minecraft.world.entity.EntityType;
//$$ import net.minecraft.world.entity.decoration.ArmorStand;
//$$ import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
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
//$$ import java.lang.reflect.Field;
//$$
//$$ /**
//$$  * 第三批“游戏内没有 UI 的对象”的界面库存：把菜单槽位映射到真实方块实体/实体，
//$$  * 改动写回物品的 block_entity_data / entity_data（同时写一份 minecraft:container 供悬停预览）。
//$$  */
//$$ public class ExtraObjectInventory extends SimpleContainer implements ContainerData {
//$$     public enum Kind {SHELF, CHISELED, LECTERN, JUKEBOX, POT, ARMOR_STAND, FURNACE_MINECART}
//$$
//$$     /**
//$$      * 盔甲架界面两列三行的槽位顺序：左列自上而下 头盔、胸甲、副手（槽位 0..2），
//$$      * 右列自上而下 护腿、靴子、主手（槽位 3..5）。与 ExtraGridLayout.ARMOR 的坐标和 ExtraGridMenu.armorIcon 对应。
//$$      */
//$$     public static final EquipmentSlot[] STAND_SLOTS = {
//$$             EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.OFFHAND,
//$$             EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND
//$$     };
//$$
//$$     /** 运行时字段：加入世界时这些位置/状态会被原版写入，不能跟着物品的 entity_data 走。 */
//$$     private static final String[] ENTITY_RUNTIME_KEYS = {
//$$             "Pos", "Motion", "Rotation", "UUID", "FallDistance", "Fire", "Air",
//$$             "OnGround", "PortalCooldown", "Dimension"
//$$     };
//$$
//$$     /** JukeboxBlockEntity 的唱片字段。直接写字段而不调用 setTheItem：临时方块实体没有 level，后者会走 songPlayer.play 并 NPE。 */
//$$     private static final Field JUKEBOX_ITEM = jukeboxItemField();
//$$     /** MinecartFurnace.fuel（当前剩余燃料 tick）。每份燃料 +3600，上限 32000。 */
//$$     private static final Field FURNACE_FUEL = furnaceFuelField();
//$$     public static final int FURNACE_FUEL_PER_ITEM = 3600;
//$$     public static final int FURNACE_MAX_FUEL = 32000;
//$$
//$$     private final ItemStack stack;
//$$     private final Object target;
//$$     private final Kind kind;
//$$     private final int realSize;
//$$     private final RegistryAccess registries;
//$$     private final Runnable afterSave;
//$$     private final ServerPlayer opener;
//$$     private boolean loading = true;
//$$     private boolean consuming = false;
//$$
//$$     public ExtraObjectInventory(int menuSize, ItemStack stack, Object target, Kind kind, RegistryAccess registries, Runnable afterSave, ServerPlayer opener) {
//$$         super(menuSize);
//$$         this.stack = stack;
//$$         this.target = target;
//$$         this.kind = kind;
//$$         this.registries = registries;
//$$         this.afterSave = afterSave;
//$$         this.opener = opener;
//$$         this.realSize = switch (kind) {
//$$             case SHELF -> ((ShelfBlockEntity) target).getItems().size();
//$$             case CHISELED -> ((ChiseledBookShelfBlockEntity) target).getItems().size();
//$$             case ARMOR_STAND -> 6;
//$$             default -> 1;
//$$         };
//$$         // 读回优先用每次保存时同时写入的 minecraft:container 组件（悬停预览读的也是它）：各 BlockEntity 的 loadInto 结果在
//$$         // 某些对象上读不回原 getter（重开后界面为空、点一下还用空内容覆盖掉 NBT）。组件为空时才回退到从方块实体 getter 读。
//$$         ItemContainerContents saved = stack.getComponents().get(DataComponents.CONTAINER);
//$$         boolean restored = false;
//$$         if (saved != null) {
//$$             NonNullList<ItemStack> list = NonNullList.withSize(realSize, ItemStack.EMPTY);
//$$             saved.copyInto(list);
//$$             for (int i = 0; i < Math.min(realSize, menuSize); i++) super.setItem(i, list.get(i).copy());
//$$             restored = !list.stream().allMatch(ItemStack::isEmpty);
//$$         }
//$$         if (!restored) {
//$$             for (int i = 0; i < Math.min(realSize, menuSize); i++) super.setItem(i, read(i));
//$$         }
//$$         // 动力矿车：界面显示的燃料值来自物品里的 entity_data（Fuel）。临时实体没有进过世界，必须先把已存的 Fuel 读回来，
//$$         // 这样重开界面/物品在背包里放着时燃料值保持不变，不会每次打开都归零；只有真正放到世界里形成实体后原版才会消耗它。
//$$         if (kind == Kind.FURNACE_MINECART) {
//$$             TypedEntityData<EntityType<?>> entityData = stack.get(DataComponents.ENTITY_DATA);
//$$             if (entityData != null) entityData.loadInto((Entity) target);
//$$         }
//$$         this.loading = false;
//$$     }
//$$
//$$     public int realSize() {
//$$         return realSize;
//$$     }
//$$
//$$     /** 单格对象每格最多 1 个；展示架与动力矿车（燃料入口，可一次放一整叠）可正常堆叠。 */
//$$     @Override
//$$     public int getMaxStackSize() {
//$$         return kind == Kind.SHELF || kind == Kind.FURNACE_MINECART ? 64 : 1;
//$$     }
//$$
//$$     private ItemStack read(int i) {
//$$         return switch (kind) {
//$$             case SHELF -> ((ShelfBlockEntity) target).getItems().get(i).copy();
//$$             case CHISELED -> ((ChiseledBookShelfBlockEntity) target).getItems().get(i).copy();
//$$             case LECTERN -> ((LecternBlockEntity) target).getBook().copy();
//$$             case JUKEBOX -> ((JukeboxBlockEntity) target).getTheItem().copy();
//$$             case POT -> ((DecoratedPotBlockEntity) target).getTheItem().copy();
//$$             case ARMOR_STAND -> ((ArmorStand) target).getItemBySlot(STAND_SLOTS[i]).copy();
//$$             case FURNACE_MINECART -> ItemStack.EMPTY;
//$$         };
//$$     }
//$$
//$$     private void write(int i, ItemStack s) {
//$$         switch (kind) {
//$$             case SHELF -> ((ShelfBlockEntity) target).getItems().set(i, s.copy());
//$$             case CHISELED -> ((ChiseledBookShelfBlockEntity) target).setItem(i, s.copy());
//$$             case LECTERN -> ((LecternBlockEntity) target).setBook(s.copy());
//$$             case JUKEBOX -> setJukeboxItem((JukeboxBlockEntity) target, s.copy());
//$$             case POT -> ((DecoratedPotBlockEntity) target).setTheItem(s.copy());
//$$             case ARMOR_STAND -> ((ArmorStand) target).setItemSlot(STAND_SLOTS[i], s.copy());
//$$             // 动力矿车不走 write：燃料按叠处理，见 consumeFurnaceFuel()
//$$             case FURNACE_MINECART -> {
//$$             }
//$$         }
//$$     }
//$$
//$$     @Override
//$$     public boolean canPlaceItem(int slot, ItemStack s) {
//$$         if (slot >= realSize || s.isEmpty()) return false;
//$$         return switch (kind) {
//$$             case SHELF -> true;
//$$             case CHISELED -> s.is(ItemTags.BOOKSHELF_BOOKS) && s.getCount() == 1;
//$$             case LECTERN -> s.is(ItemTags.LECTERN_BOOKS) && s.getCount() == 1;
//$$             case JUKEBOX -> s.get(DataComponents.JUKEBOX_PLAYABLE) != null && s.getCount() == 1;
//$$             case POT -> s.getCount() == 1;
//$$             case FURNACE_MINECART -> s.is(ItemTags.FURNACE_MINECART_FUEL) && furnaceFuel() < FURNACE_MAX_FUEL;
//$$             // 副手（槽位 2）与主手（槽位 5）可放任意单件物品；头盔/胸甲/护腿/靴子槽位只收对应装备
//$$             case ARMOR_STAND -> s.getCount() == 1 && (slot == 2 || slot == 5 || ((ArmorStand) target).getEquipmentSlotForItem(s) == STAND_SLOTS[slot]);
//$$         };
//$$     }
//$$
//$$     @Override
//$$     public void setChanged() {
//$$         super.setChanged();
//$$         if (loading || consuming || stack.isEmpty()) return;
//$$         try {
//$$             if (kind == Kind.FURNACE_MINECART) {
//$$                 // 动力矿车：正常点击/Shift 转移已由 ExtraGridMenu 直接走 insertFuel；这里只是兜底（例如数字键交换等落到槽位的情况）：
//$$                 // 把槽位里的燃料叠按块消耗，没被消耗的剩余按统一给予规则返还（优先吸附光标，其次背包，溢出掉落），槽位清空。
//$$                 consumeFurnaceFuel();
//$$             } else {
//$$                 for (int i = 0; i < Math.min(realSize, getContainerSize()); i++) write(i, getItem(i));
//$$             }
//$$             switch (kind) {
//$$                 case FURNACE_MINECART -> saveFurnaceMinecart();
//$$                 case ARMOR_STAND -> saveArmorStand();
//$$                 default -> saveBlockEntity();
//$$             }
//$$             stack.set(DataComponents.CONTAINER, previewComponent());
//$$             if (kind == Kind.JUKEBOX && opener != null) ItemJukeboxPlayer.update(opener, stack);
//$$         } catch (Throwable t) {
//$$             QuickShulkerMod.LOGGER.error("[QS-EXTRA] save failed for " + stack.getItem(), t);
//$$         }
//$$         if (afterSave != null) afterSave.run();
//$$     }
//$$
//$$     private void saveFurnaceMinecart() {
//$$         Entity vehicle = (Entity) target;
//$$         TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
//$$         vehicle.saveWithoutId(out);
//$$         CompoundTag full = out.buildResult();
//$$         CompoundTag clean = new CompoundTag();
//$$         Tag fuelTag = full.get("Fuel");
//$$         if (fuelTag != null) clean.put("Fuel", fuelTag.copy());
//$$         stack.set(DataComponents.ENTITY_DATA, TypedEntityData.of(vehicle.getType(), clean));
//$$     }
//$$
//$$     /** 兜底：消耗落在槽位里的燃料叠，剩余交给 CursorGive（吸附光标 → 背包 → 掉落），槽位清空。 */
//$$     private void consumeFurnaceFuel() {
//$$         ItemStack slotStack = super.getItem(0);
//$$         if (slotStack.isEmpty()) return;
//$$         ItemStack working = slotStack.copy();
//$$         consuming = true;
//$$         try {
//$$             super.setItem(0, ItemStack.EMPTY);
//$$         } finally {
//$$             consuming = false;
//$$         }
//$$         takeFuel(working);
//$$         if (!working.isEmpty()) CursorGive.give(opener, working);
//$$     }
//$$
//$$     /**
//$$      * 从 input 中按块消耗燃料（每块 +3600，封顶 32000，到顶的那一块按补满余量处理），input 原地 shrink，剩余留在 input 里。
//$$      * 只改临时实体与 input，不保存；返回消耗数量。
//$$      */
//$$     private int takeFuel(ItemStack input) {
//$$         if (kind != Kind.FURNACE_MINECART || input.isEmpty() || !canPlaceItem(0, input)) return 0;
//$$         int fuel = furnaceFuel();
//$$         if (fuel >= FURNACE_MAX_FUEL) return 0;
//$$         int consumed = 0;
//$$         while (consumed < input.getCount() && fuel < FURNACE_MAX_FUEL) {
//$$             fuel = Math.min(FURNACE_MAX_FUEL, fuel + FURNACE_FUEL_PER_ITEM);
//$$             consumed++;
//$$         }
//$$         if (consumed == 0) return 0;
//$$         input.shrink(consumed);
//$$         setFurnaceFuel(fuel);
//$$         return consumed;
//$$     }
//$$
//$$     /**
//$$      * 动力矿车燃料入口（菜单点击 / Shift 转移调用）：从 input 中消耗可用的燃料块并立即保存、同步；
//$$      * 没被消耗的剩余留在 input 里（由调用方留在光标上或交给 CursorGive 返还）。返回消耗数量。
//$$      */
//$$     public int insertFuel(ItemStack input) {
//$$         int consumed = takeFuel(input);
//$$         if (consumed <= 0) return 0;
//$$         if (!stack.isEmpty()) {
//$$             try {
//$$                 saveFurnaceMinecart();
//$$                 stack.set(DataComponents.CONTAINER, previewComponent());
//$$             } catch (Throwable t) {
//$$                 QuickShulkerMod.LOGGER.error("[QS-EXTRA] save failed for " + stack.getItem(), t);
//$$             }
//$$         }
//$$         if (afterSave != null) afterSave.run();
//$$         return consumed;
//$$     }
//$$
//$$     private void saveArmorStand() {
//$$         ArmorStand stand = (ArmorStand) target;
//$$         // 副手（槽位 2）或主手（槽位 5）有物品 -> 伸出手臂显示手持物；两格都空 -> 恢复无手
//$$         stand.setShowArms(!getItem(2).isEmpty() || !getItem(5).isEmpty());
//$$         TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
//$$         stand.saveWithoutId(out);
//$$         CompoundTag clean = out.buildResult();
//$$         for (String key : ENTITY_RUNTIME_KEYS) clean.remove(key);
//$$         stack.set(DataComponents.ENTITY_DATA, TypedEntityData.of(stand.getType(), clean));
//$$     }
//$$
//$$     private void saveBlockEntity() {
//$$         BlockEntity be = (BlockEntity) target;
//$$         CompoundTag tag = be.saveWithFullMetadata(registries);
//$$         tag.remove("x");
//$$         tag.remove("y");
//$$         tag.remove("z");
//$$         stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(be.getType(), tag));
//$$     }
//$$
//$$     private ItemContainerContents previewComponent() {
//$$         NonNullList<ItemStack> preview = NonNullList.withSize(realSize, ItemStack.EMPTY);
//$$         for (int i = 0; i < realSize; i++) preview.set(i, getItem(i).copy());
//$$         return ItemContainerContents.fromItems(preview);
//$$     }
//$$
//$$     private static void setJukeboxItem(JukeboxBlockEntity be, ItemStack record) {
//$$         try {
//$$             JUKEBOX_ITEM.set(be, record);
//$$         } catch (ReflectiveOperationException e) {
//$$             throw new IllegalStateException("Cannot write JukeboxBlockEntity.item", e);
//$$         }
//$$     }
//$$
//$$     private static Field jukeboxItemField() {
//$$         try {
//$$             Field field = JukeboxBlockEntity.class.getDeclaredField("item");
//$$             field.setAccessible(true);
//$$             return field;
//$$         } catch (ReflectiveOperationException e) {
//$$             throw new ExceptionInInitializerError(e);
//$$         }
//$$     }
//$$
//$$     private int furnaceFuel() {
//$$         try {
//$$             return FURNACE_FUEL.getInt(target);
//$$         } catch (ReflectiveOperationException e) {
//$$             throw new IllegalStateException("Cannot read MinecartFurnace.fuel", e);
//$$         }
//$$     }
//$$
//$$     private void setFurnaceFuel(int value) {
//$$         try {
//$$             FURNACE_FUEL.setInt(target, Math.min(value, FURNACE_MAX_FUEL));
//$$         } catch (ReflectiveOperationException e) {
//$$             throw new IllegalStateException("Cannot write MinecartFurnace.fuel", e);
//$$         }
//$$     }
//$$
//$$     // ---- ContainerData：索引 0 = 动力矿车当前燃料值（其它对象恒为 0），由 ExtraGridMenu.addDataSlots 同步给客户端 ----
//$$     @Override
//$$     public int getCount() {
//$$         return 1;
//$$     }
//$$
//$$     @Override
//$$     public int get(int index) {
//$$         return index == 0 && kind == Kind.FURNACE_MINECART ? furnaceFuel() : 0;
//$$     }
//$$
//$$     @Override
//$$     public void set(int index, int value) {
//$$         // 客户端只读；服务端燃料值只由 MinecartFurnace.addFuel 修改
//$$     }
//$$
//$$     private static Field furnaceFuelField() {
//$$         try {
//$$             Field field = MinecartFurnace.class.getDeclaredField("fuel");
//$$             field.setAccessible(true);
//$$             return field;
//$$         } catch (ReflectiveOperationException e) {
//$$             throw new ExceptionInInitializerError(e);
//$$         }
//$$     }
//$$ }
//#endif
