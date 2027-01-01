// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.menu;
//$$
//$$ import net.kyrptonaught.quickshulker.api.ComposterInventory;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.Container;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$ import net.minecraft.world.entity.player.Player;
//$$ import net.minecraft.world.inventory.AbstractContainerMenu;
//$$ import net.minecraft.world.inventory.ContainerData;
//$$ import net.minecraft.world.inventory.ContainerInput;
//$$ import net.minecraft.world.inventory.MenuType;
//$$ import net.minecraft.world.inventory.Slot;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.Items;
//$$
//$$ /**
//$$  * 物品形式堆肥桶的菜单（26.3+）。界面尺寸与第三批虚拟网格一致（176×166 箱子背景），
//$$  * 只有一个真实槽位（SINGLE 布局的正中格），其余 26 个虚拟格用 {@link BarrierSlot} 占位；
//$$  * 玩家背包/快捷栏坐标与 {@link ExtraGridMenu} 相同。索引 0 的 ContainerData 是当前阶段（0..8）。
//$$  */
//$$ public class ComposterMenu extends AbstractContainerMenu {
//$$     public static final int IMAGE_WIDTH = ExtraGridMenu.IMAGE_WIDTH;
//$$     public static final int IMAGE_HEIGHT = ExtraGridMenu.IMAGE_HEIGHT;
//$$     private static final int CONTAINER_SLOT = 0;
//$$     private static final int PLAYER_SLOT_START = ExtraGridMenu.GRID_ROWS * ExtraGridMenu.GRID_COLUMNS;
//$$
//$$     private final Container container;
//$$     private final ContainerData data;
//$$
//$$     public ComposterMenu(int syncId, Inventory playerInventory, Container container, ContainerData data) {
//$$         super(MenuType.GENERIC_9x3, syncId);
//$$         this.container = container;
//$$         this.data = data;
//$$         int slotX = ExtraGridMenu.GRID_X + ExtraGridLayout.SINGLE.column(0) * ExtraGridMenu.SLOT_SIZE;
//$$         int slotY = ExtraGridMenu.GRID_Y + ExtraGridLayout.SINGLE.row(0) * ExtraGridMenu.SLOT_SIZE;
//$$         addSlot(new ComposterSlot(container, CONTAINER_SLOT, slotX, slotY));
//$$         boolean[][] used = new boolean[ExtraGridMenu.GRID_ROWS][ExtraGridMenu.GRID_COLUMNS];
//$$         used[ExtraGridLayout.SINGLE.row(0)][ExtraGridLayout.SINGLE.column(0)] = true;
//$$         for (int row = 0; row < ExtraGridMenu.GRID_ROWS; row++) {
//$$             for (int col = 0; col < ExtraGridMenu.GRID_COLUMNS; col++) {
//$$                 if (!used[row][col]) {
//$$                     addSlot(new BarrierSlot(ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE, ExtraGridMenu.GRID_Y + row * ExtraGridMenu.SLOT_SIZE));
//$$                 }
//$$             }
//$$         }
//$$         for (int row = 0; row < ExtraGridMenu.PLAYER_INV_ROWS; row++) {
//$$             for (int col = 0; col < ExtraGridMenu.COLUMNS; col++) {
//#if MC >= 26.4
//$$                 addSlot(new Slot(playerInventory, col + row * ExtraGridMenu.COLUMNS + ExtraGridMenu.COLUMNS,
//$$                         ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE,
//$$                         ExtraGridMenu.PLAYER_INV_Y + row * ExtraGridMenu.SLOT_SIZE, Slot.Section.INVENTORY));
//#else
//$$                 addSlot(new Slot(playerInventory, col + row * ExtraGridMenu.COLUMNS + ExtraGridMenu.COLUMNS,
//$$                         ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE,
//$$                         ExtraGridMenu.PLAYER_INV_Y + row * ExtraGridMenu.SLOT_SIZE));
//#endif
//$$             }
//$$         }
//$$         for (int col = 0; col < ExtraGridMenu.COLUMNS; col++) {
//#if MC >= 26.4
//$$             addSlot(new Slot(playerInventory, col, ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE, ExtraGridMenu.HOTBAR_Y, Slot.Section.HOTBAR));
//#else
//$$             addSlot(new Slot(playerInventory, col, ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE, ExtraGridMenu.HOTBAR_Y));
//#endif
//$$         }
//$$         addDataSlots(data);
//$$     }
//$$
//$$     /** 当前阶段 0..8（客户端来自同步的 ContainerData）。 */
//$$     public int stage() {
//$$         return this.data.get(0);
//$$     }
//$$
//$$     @Override
//$$     public boolean stillValid(Player player) {
//$$         return true;
//$$     }
//$$
//$$     /** 槽位 0 完全接管：左键放入整叠（只扣除实际判定过的数量，剩余留在光标）、右键放入 1 个、8 阶段空手取出骨粉。 */
//$$     @Override
//$$     public void clicked(int slotId, int button, ContainerInput actionType, Player player) {
//$$         if (slotId == CONTAINER_SLOT) {
//$$             if (actionType == ContainerInput.PICKUP) this.handleSlotClick(button);
//$$             return;
//$$         }
//$$         super.clicked(slotId, button, actionType, player);
//$$     }
//$$
//$$     private void handleSlotClick(int button) {
//$$         if (!(this.container instanceof ComposterInventory composter)) return;
//$$         ItemStack carried = this.getCarried();
//$$         if (composter.stage() == ComposterInventory.READY_LEVEL) {
//$$             if (carried.isEmpty()) {
//$$                 ItemStack bonemeal = composter.takeBonemeal();
//$$                 if (!bonemeal.isEmpty()) this.setCarried(bonemeal);
//$$             }
//$$             return;
//$$         }
//$$         if (button != 0 && button != 1) return;
//$$         if (carried.isEmpty()) return;
//$$         int wanted = button == 1 ? 1 : carried.getCount();
//$$         int consumed = composter.applyBatch(carried, wanted);
//$$         if (consumed <= 0) return;
//$$         carried.shrink(consumed);
//$$         if (carried.isEmpty()) this.setCarried(ItemStack.EMPTY);
//$$     }
//$$
//$$     /** Shift 点击玩家背包里的一叠：按同样规则判定，消耗掉判定过的数量，剩余留在原槽位。 */
//$$     @Override
//$$     public ItemStack quickMoveStack(Player player, int index) {
//$$         Slot slot = this.slots.get(index);
//$$         if (slot instanceof BarrierSlot || slot == null || !slot.hasItem() || index == CONTAINER_SLOT) return ItemStack.EMPTY;
//$$         if (!(this.container instanceof ComposterInventory composter)) return ItemStack.EMPTY;
//$$         ItemStack stack = slot.getItem();
//$$         ItemStack result = stack.copy();
//$$         int consumed = composter.applyBatch(stack, stack.getCount());
//$$         if (consumed <= 0) return ItemStack.EMPTY;
//$$         if (stack.isEmpty()) {
//$$             slot.setByPlayer(ItemStack.EMPTY);
//$$         } else {
//$$             slot.setChanged();
//$$         }
//$$         return result;
//$$     }
//$$
//$$     /** 堆肥槽：阶段 <7 且可堆肥（骨粉除外）才可放入；只有阶段 8 的骨粉可取出。 */
//$$     private final class ComposterSlot extends Slot {
//$$         ComposterSlot(Container container, int slot, int x, int y) {
//#if MC >= 26.4
//$$             super(container, slot, x, y, Slot.Section.CONTAINER);
//#else
//$$             super(container, slot, x, y);
//#endif
//$$         }
//$$
//$$         @Override
//$$         public boolean mayPlace(ItemStack stack) {
//$$             if (stage() >= 7) return false;
//$$             if (stack.isEmpty() || stack.is(Items.BONE_MEAL)) return false;
//$$             return stack.getComponents().get(DataComponents.COMPOSTABLE) != null;
//$$         }
//$$
//$$         @Override
//$$         public boolean mayPickup(Player player) {
//$$             return stage() == 8;
//$$         }
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 堆肥桶菜单（自建 MenuType，构造器传入类型；1.21.11 用 ClickType）
package net.kyrptonaught.quickshulker.menu;

import net.kyrptonaught.quickshulker.api.ComposterInventory;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
//#if MC >= 26.1
//$$ import net.minecraft.world.inventory.ContainerInput;
//#else
import net.minecraft.world.inventory.ClickType;
//#endif
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ComposterBlock;

public class ComposterMenu extends AbstractContainerMenu {
    public static final int IMAGE_WIDTH = ExtraGridMenu.IMAGE_WIDTH;
    public static final int IMAGE_HEIGHT = ExtraGridMenu.IMAGE_HEIGHT;
    private static final int CONTAINER_SLOT = 0;
    private static final int PLAYER_SLOT_START = ExtraGridMenu.GRID_ROWS * ExtraGridMenu.GRID_COLUMNS;

    private final Container container;
    private final ContainerData data;

    public ComposterMenu(MenuType<?> type, int syncId, Inventory playerInventory, Container container, ContainerData data) {
        super(type, syncId);
        this.container = container;
        this.data = data;
        int slotX = ExtraGridMenu.GRID_X + ExtraGridLayout.SINGLE.column(0) * ExtraGridMenu.SLOT_SIZE;
        int slotY = ExtraGridMenu.GRID_Y + ExtraGridLayout.SINGLE.row(0) * ExtraGridMenu.SLOT_SIZE;
        addSlot(new ComposterSlot(container, CONTAINER_SLOT, slotX, slotY));
        boolean[][] used = new boolean[ExtraGridMenu.GRID_ROWS][ExtraGridMenu.GRID_COLUMNS];
        used[ExtraGridLayout.SINGLE.row(0)][ExtraGridLayout.SINGLE.column(0)] = true;
        for (int row = 0; row < ExtraGridMenu.GRID_ROWS; row++) {
            for (int col = 0; col < ExtraGridMenu.GRID_COLUMNS; col++) {
                if (!used[row][col]) {
                    addSlot(new BarrierSlot(ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE, ExtraGridMenu.GRID_Y + row * ExtraGridMenu.SLOT_SIZE));
                }
            }
        }
        for (int row = 0; row < ExtraGridMenu.PLAYER_INV_ROWS; row++) {
            for (int col = 0; col < ExtraGridMenu.COLUMNS; col++) {
                addSlot(new Slot(playerInventory, col + row * ExtraGridMenu.COLUMNS + ExtraGridMenu.COLUMNS,
                        ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE,
                        ExtraGridMenu.PLAYER_INV_Y + row * ExtraGridMenu.SLOT_SIZE));
            }
        }
        for (int col = 0; col < ExtraGridMenu.COLUMNS; col++) {
            addSlot(new Slot(playerInventory, col, ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE, ExtraGridMenu.HOTBAR_Y));
        }
        addDataSlots(data);
    }

    public int stage() {
        return this.data.get(0);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

//#if MC >= 26.1
//$$     @Override
//$$     public void clicked(int slotId, int button, ContainerInput actionType, Player player) {
//$$         if (slotId == CONTAINER_SLOT) {
//$$             if (actionType == ContainerInput.PICKUP) this.handleSlotClick(button);
//$$             return;
//$$         }
//$$         super.clicked(slotId, button, actionType, player);
//$$     }
//#else
    @Override
    public void clicked(int slotId, int button, ClickType actionType, Player player) {
        if (slotId == CONTAINER_SLOT) {
            if (actionType == ClickType.PICKUP) this.handleSlotClick(button);
            return;
        }
        super.clicked(slotId, button, actionType, player);
    }
//#endif

    private void handleSlotClick(int button) {
        if (!(this.container instanceof ComposterInventory composter)) return;
        ItemStack carried = this.getCarried();
        if (composter.stage() == ComposterInventory.READY_LEVEL) {
            if (carried.isEmpty()) {
                ItemStack bonemeal = composter.takeBonemeal();
                if (!bonemeal.isEmpty()) this.setCarried(bonemeal);
            }
            return;
        }
        if (button != 0 && button != 1) return;
        if (carried.isEmpty()) return;
        int wanted = button == 1 ? 1 : carried.getCount();
        int consumed = composter.applyBatch(carried, wanted);
        if (consumed <= 0) return;
        carried.shrink(consumed);
        if (carried.isEmpty()) this.setCarried(ItemStack.EMPTY);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot instanceof BarrierSlot || slot == null || !slot.hasItem() || index == CONTAINER_SLOT) return ItemStack.EMPTY;
        if (!(this.container instanceof ComposterInventory composter)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        int consumed = composter.applyBatch(stack, stack.getCount());
        if (consumed <= 0) return ItemStack.EMPTY;
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    private final class ComposterSlot extends Slot {
        ComposterSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (stage() >= 7) return false;
            if (stack.isEmpty() || stack.is(Items.BONE_MEAL)) return false;
            return ComposterBlock.COMPOSTABLES.containsKey(stack.getItem());
        }

        @Override
        public boolean mayPickup(Player player) {
            return stage() == 8;
        }
    }
}
//#endif
