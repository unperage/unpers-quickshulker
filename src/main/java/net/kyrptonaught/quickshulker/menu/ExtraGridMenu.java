// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.menu;
//$$
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.world.Container;
//$$ import net.minecraft.world.inventory.ContainerData;
//#if MC >= 26.1
//$$ import net.minecraft.world.inventory.ContainerInput;
//#else
//$$ import net.minecraft.world.inventory.ClickType;
//#endif
//$$ import net.minecraft.world.inventory.SimpleContainerData;
//$$ import net.kyrptonaught.quickshulker.api.ExtraObjectInventory;
//$$ import net.kyrptonaught.quickshulker.util.CursorGive;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$ import net.minecraft.world.entity.player.Player;
//$$ import net.minecraft.world.inventory.AbstractContainerMenu;
//$$ import net.minecraft.world.inventory.InventoryMenu;
//$$ import net.minecraft.world.inventory.MenuType;
//$$ import net.minecraft.world.inventory.Slot;
//$$ import net.minecraft.world.item.ItemStack;
//$$
//$$ /**
//$$  * 第三批额外容器（展示架、讲台、雕纹书架、唱片机、饰纹陶罐、盔甲架）统一使用的自建菜单。
//$$  * <p>
//$$  * 界面尺寸是普通箱子的 176×166：容器区域是三行虚拟网格（9 列 × 3 行，格子 (col,row) 的左上角 = (8 + col*18, 18 + row*18)），
//$$  * 按 {@link ExtraGridLayout} 只为对象实际可用的格子生成真实 {@link Slot}，其余格子只是背景空白、不是锁定槽。
//$$  * 玩家物品栏 36 格与原版箱子界面同坐标：背包三行 y=84/102/120，快捷栏 y=142，x=8+col*18。
//$$  * <p>
//$$  * 服务端用真实库存（{@code ExtraObjectInventory}，写回物品的 block_entity_data / entity_data），
//$$  * 客户端由菜单类型工厂用同尺寸的 {@code SimpleContainer} 占位；两边槽位数量与顺序必须完全一致，
//$$  * 所以布局连同槽位数由注册用的 {@link MenuType} 决定，不能每局变化。
//$$  */
//$$ public class ExtraGridMenu extends AbstractContainerMenu {
//$$     public static final int IMAGE_WIDTH = 176;
//$$     public static final int IMAGE_HEIGHT = 166;
//$$     /** 虚拟网格：9 列 × 3 行，覆盖整个箱子容器区域。 */
//$$     public static final int GRID_COLUMNS = 9;
//$$     public static final int GRID_ROWS = 3;
//$$     /** 虚拟网格第一格 (col 0, row 0) 的左上角；与原版箱子容器槽位坐标一致。 */
//$$     public static final int GRID_X = 8;
//$$     public static final int GRID_Y = 18;
//$$     public static final int SLOT_SIZE = 18;
//$$     /** 玩家背包第一行 y；与原版箱子界面一致（84/102/120，快捷栏 142）。 */
//$$     public static final int PLAYER_INV_Y = 84;
//$$     public static final int HOTBAR_Y = 142;
//$$     public static final int PLAYER_INV_ROWS = 3;
//$$     public static final int COLUMNS = 9;
//$$
//$$     private final Container container;
//$$     private final ExtraGridLayout layout;
//$$     private final int containerSlots;
//$$     /** 数据槽（索引 0 = 动力矿车燃料值）；客户端是 SimpleContainerData 占位，由服务端数据槽包写入。 */
//$$     private final ContainerData data;
//$$
//$$     public ExtraGridMenu(MenuType<?> type, int syncId, Inventory playerInventory, Container container, ExtraGridLayout layout) {
//$$         super(type, syncId);
//$$         this.container = container;
//$$         this.layout = layout;
//$$         this.containerSlots = layout.slotCount();
//$$         this.data = container instanceof ContainerData containerData ? containerData : new SimpleContainerData(1);
//$$         addDataSlots(this.data);
//$$         if (container.getContainerSize() < this.containerSlots) {
//$$             throw new IllegalArgumentException("Container size " + container.getContainerSize() + " is smaller than layout " + layout + " (" + this.containerSlots + " slots)");
//$$         }
//$$         for (int i = 0; i < this.containerSlots; i++) {
//$$             int x = GRID_X + layout.column(i) * SLOT_SIZE;
//$$             int y = GRID_Y + layout.row(i) * SLOT_SIZE;
//$$             Identifier icon = layout.isArmor() ? armorIcon(i) : null;
//$$             addSlot(icon == null ? new FilteredSlot(container, i, x, y) : new ArmorStandSlot(container, i, x, y, icon));
//$$         }
//$$         // 未注册的虚拟格（27 格中没被 layout 使用的）：放一个只读屏障占位槽，显示屏障图标；不可拿取、不可放入、不参与 Shift 移动。
//$$         boolean[][] used = new boolean[GRID_ROWS][GRID_COLUMNS];
//$$         for (int i = 0; i < this.containerSlots; i++) used[layout.row(i)][layout.column(i)] = true;
//$$         for (int row = 0; row < GRID_ROWS; row++) {
//$$             for (int col = 0; col < GRID_COLUMNS; col++) {
//$$                 if (!used[row][col]) addSlot(new BarrierSlot(GRID_X + col * SLOT_SIZE, GRID_Y + row * SLOT_SIZE));
//$$             }
//$$         }
//$$         // 原版玩家背包：3 行 × 9 列
//$$         for (int row = 0; row < PLAYER_INV_ROWS; row++) {
//$$             for (int col = 0; col < COLUMNS; col++) {
//#if MC >= 26.4
//$$                 addSlot(new Slot(playerInventory, col + row * COLUMNS + COLUMNS, GRID_X + col * SLOT_SIZE, PLAYER_INV_Y + row * SLOT_SIZE, Slot.Section.INVENTORY));
//#else
//$$                 addSlot(new Slot(playerInventory, col + row * COLUMNS + COLUMNS, GRID_X + col * SLOT_SIZE, PLAYER_INV_Y + row * SLOT_SIZE));
//#endif
//$$             }
//$$         }
//$$         // 原版快捷栏：1 行 × 9 列
//$$         for (int col = 0; col < COLUMNS; col++) {
//#if MC >= 26.4
//$$             addSlot(new Slot(playerInventory, col, GRID_X + col * SLOT_SIZE, HOTBAR_Y, Slot.Section.HOTBAR));
//#else
//$$             addSlot(new Slot(playerInventory, col, GRID_X + col * SLOT_SIZE, HOTBAR_Y));
//#endif
//$$         }
//$$     }
//$$
//$$     /** 本菜单使用的虚拟网格布局。 */
//$$     public ExtraGridLayout layout() {
//$$         return layout;
//$$     }
//$$
//$$     /** 动力矿车当前燃料值（0..32000）；其他布局恒为 0。 */
//$$     public int fuelValue() {
//$$         return this.data.get(0);
//$$     }
//$$
//$$     /** 容器槽位（不含玩家背包）的数量；容器槽位在 slots 里的索引是 0..containerSlots-1。 */
//$$     public int containerSlots() {
//$$         return containerSlots;
//$$     }
//$$
//$$     /**
//$$      * 盔甲架槽位图标：左列 0 头盔、1 胸甲、2 副手（原版用盾牌图标占位）；右列 3 护腿、4 靴子、5 主手（普通槽，无图标）。
//$$      * 与 {@link ExtraGridLayout} 的两列三行坐标（左列 col 3、右列 col 5，自上而下）及 ExtraObjectInventory.STAND_SLOTS 顺序一致。
//$$      */
//$$     private static Identifier armorIcon(int slot) {
//$$         return switch (slot) {
//$$             case 0 -> InventoryMenu.EMPTY_ARMOR_SLOT_HELMET;
//$$             case 1 -> InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE;
//$$             case 2 -> InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
//$$             case 3 -> InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS;
//$$             case 4 -> InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS;
//$$             default -> null;
//$$         };
//$$     }
//$$
//$$     /** 库存镜像自物品组件，菜单开着时始终有效；关闭/死亡/切维由原版负责。 */
//$$     @Override
//$$     public boolean stillValid(Player player) {
//$$         return true;
//$$     }
//$$
//$$     /** 与原版箱子菜单相同的快速移动：容器槽位 ↔ 玩家背包/快捷栏；目标槽位必须 mayPlace 通过（即 ExtraObjectInventory.canPlaceItem 的过滤）且未满。 */
//$$     @Override
//$$     public ItemStack quickMoveStack(Player player, int index) {
//$$         if (this.layout == ExtraGridLayout.FURNACE) {
//$$             return furnaceQuickMove(player, index);
//$$         }
//$$         ItemStack result = ItemStack.EMPTY;
//$$         Slot slot = this.slots.get(index);
//$$         if (slot instanceof BarrierSlot) return ItemStack.EMPTY;
//$$         if (slot != null && slot.hasItem()) {
//$$             ItemStack stack = slot.getItem();
//$$             result = stack.copy();
//$$             if (index < this.containerSlots) {
//$$                 // 容器 → 玩家背包：倒序（先快捷栏，再背包三行）
//$$                 if (!this.moveItemStackTo(stack, this.containerSlots, this.slots.size(), true)) {
//$$                     return ItemStack.EMPTY;
//$$                 }
//$$             } else {
//$$                 // 玩家背包/快捷栏 → 容器
//$$                 boolean moved;
//$$                 if (this.layout.singleItemPerSlot() && stack.getCount() > 1) {
//$$                     // 单格对象每格只收 1 个（canPlaceItem 要求 count==1）：快速移动一整叠时只送 1 个进真实槽位，剩下的留在原格
//$$                     ItemStack single = stack.copyWithCount(1);
//$$                     moved = this.moveItemStackTo(single, 0, this.containerSlots, false);
//$$                     if (moved) stack.shrink(1);
//$$                 } else {
//$$                     moved = this.moveItemStackTo(stack, 0, this.containerSlots, false);
//$$                 }
//$$                 if (!moved) {
//$$                     return ItemStack.EMPTY;
//$$                 }
//$$             }
//$$             if (stack.isEmpty()) {
//$$                 slot.setByPlayer(ItemStack.EMPTY);
//$$             } else {
//$$                 slot.setChanged();
//$$             }
//$$         }
//$$         return result;
//$$     }
//$$
//$$     /**
//$$      * 动力矿车：Shift 点击背包里的燃料叠 → 按块消耗能加的量（每块 +3600，封顶 32000）；
//$$      * 没被消耗的剩余交给 CursorGive（优先吸附光标，其次背包，满则掉落），不会留在容器槽位里。
//$$      */
//$$     private ItemStack furnaceQuickMove(Player player, int index) {
//$$         Slot slot = this.slots.get(index);
//$$         if (slot == null || slot instanceof BarrierSlot || index == 0 || !slot.hasItem()) return ItemStack.EMPTY;
//$$         if (!(this.container instanceof ExtraObjectInventory inv)) return ItemStack.EMPTY;
//$$         ItemStack stack = slot.getItem();
//$$         if (!inv.canPlaceItem(0, stack)) return ItemStack.EMPTY;
//$$         ItemStack working = stack.copy();
//$$         int consumed = inv.insertFuel(working);
//$$         if (consumed <= 0) return ItemStack.EMPTY;
//$$         ItemStack result = stack.copy();
//$$         stack.shrink(consumed);
//$$         if (stack.isEmpty()) {
//$$             slot.setByPlayer(ItemStack.EMPTY);
//$$         } else {
//$$             slot.setChanged();
//$$         }
//$$         if (!working.isEmpty()) CursorGive.give(player, working);
//$$         return result;
//$$     }
//$$
//$$     /**
//$$      * 动力矿车槽位（0）不接受存放物品：左/右键点击时直接把光标上的燃料按块消耗进矿车，
//$$      * 没消耗完的剩余自然留在光标上（等同“吸附光标”）；数字键交换时从快捷栏那格消耗；其余动作不处理。
//$$      * 其它布局与原版点击逻辑完全一致。
//$$      */
//$$     @Override
//#if MC >= 26.1
//$$     public void clicked(int slotId, int button, ContainerInput actionType, Player player) {
//$$         if (this.layout == ExtraGridLayout.FURNACE && slotId == 0) {
//$$             if (this.container instanceof ExtraObjectInventory inv) {
//$$                 if (actionType == ContainerInput.PICKUP) {
//$$                     ItemStack carried = this.getCarried();
//$$                     if (!carried.isEmpty()) {
//$$                         inv.insertFuel(carried);
//$$                         if (carried.isEmpty()) this.setCarried(ItemStack.EMPTY);
//$$                     }
//$$                 } else if (actionType == ContainerInput.SWAP && button >= 0 && button < player.getInventory().getContainerSize()) {
//$$                     ItemStack hotbar = player.getInventory().getItem(button);
//$$                     if (!hotbar.isEmpty()) {
//$$                         inv.insertFuel(hotbar);
//$$                         player.getInventory().setChanged();
//$$                     }
//$$                 }
//$$             }
//$$             return;
//$$         }
//$$         super.clicked(slotId, button, actionType, player);
//$$     }
//#else
//$$     public void clicked(int slotId, int button, ClickType actionType, Player player) {
//$$         if (this.layout == ExtraGridLayout.FURNACE && slotId == 0) {
//$$             if (this.container instanceof ExtraObjectInventory inv) {
//$$                 if (actionType == ClickType.PICKUP) {
//$$                     ItemStack carried = this.getCarried();
//$$                     if (!carried.isEmpty()) {
//$$                         inv.insertFuel(carried);
//$$                         if (carried.isEmpty()) this.setCarried(ItemStack.EMPTY);
//$$                     }
//$$                 } else if (actionType == ClickType.SWAP && button >= 0 && button < player.getInventory().getContainerSize()) {
//$$                     ItemStack hotbar = player.getInventory().getItem(button);
//$$                     if (!hotbar.isEmpty()) {
//$$                         inv.insertFuel(hotbar);
//$$                         player.getInventory().setChanged();
//$$                     }
//$$                 }
//$$             }
//$$             return;
//$$         }
//$$         super.clicked(slotId, button, actionType, player);
//$$     }
//#endif
//$$
//$$     /**
//$$      * 26.3 的 {@code Slot.mayPlace} 基类恒返回 true，不再询问 {@code Container.canPlaceItem}，
//$$      * 所以这里必须显式转交，否则展示架/雕纹书架/讲台/唱片机/饰纹陶罐/盔甲架/动力矿车的放入过滤全部失效。
//$$      */
//$$     private static class FilteredSlot extends Slot {
//$$         FilteredSlot(Container container, int slot, int x, int y) {
//#if MC >= 26.4
//$$             super(container, slot, x, y, Slot.Section.CONTAINER);
//#else
//$$             super(container, slot, x, y);
//#endif
//$$         }
//$$
//$$         @Override
//$$         public boolean mayPlace(ItemStack stack) {
//$$             return this.container.canPlaceItem(this.getContainerSlot(), stack);
//$$         }
//$$     }
//$$
//$$     /** 盔甲架装备槽：重写 getNoItemIcon() 让原版界面在空槽上画装备占位图标。 */
//$$     private static final class ArmorStandSlot extends FilteredSlot {
//$$         private final Identifier icon;
//$$
//$$         ArmorStandSlot(Container container, int slot, int x, int y, Identifier icon) {
//$$             super(container, slot, x, y);
//$$             this.icon = icon;
//$$         }
//$$
//$$         @Override
//$$         public Identifier getNoItemIcon() {
//$$             return this.icon;
//$$         }
//$$     }
//$$ }
//#endif
