// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.menu;
//$$
//$$ import net.kyrptonaught.quickshulker.api.CauldronInventory;
//$$ import net.kyrptonaught.quickshulker.util.CursorGive;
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
//$$  * 物品形式炼药锅的菜单（26.3+）：一个居中的虚拟槽（SINGLE 布局）+ 只读屏障 + 玩家背包，
//$$  * 布局/坐标与堆肥桶菜单一致。所有点击槽位 0 的交互都在 {@link #clicked} 里按状态手工处理：
//$$  * 水瓶加水、水满后空瓶装水/空桶换水桶、岩浆/细雪占位仅可用空桶换回对应桶。
//$$  */
//$$ public class CauldronMenu extends AbstractContainerMenu {
//$$     public static final int IMAGE_WIDTH = ExtraGridMenu.IMAGE_WIDTH;
//$$     public static final int IMAGE_HEIGHT = ExtraGridMenu.IMAGE_HEIGHT;
//$$     private static final int CONTAINER_SLOT = 0;
//$$     private static final int PLAYER_SLOT_START = ExtraGridMenu.GRID_ROWS * ExtraGridMenu.GRID_COLUMNS;
//$$
//$$     private final Container container;
//$$     private final ContainerData data;
//$$
//$$     public CauldronMenu(int syncId, Inventory playerInventory, Container container, ContainerData data) {
//$$         super(MenuType.GENERIC_9x3, syncId);
//$$         this.container = container;
//$$         this.data = data;
//$$         int slotX = ExtraGridMenu.GRID_X + ExtraGridLayout.SINGLE.column(0) * ExtraGridMenu.SLOT_SIZE;
//$$         int slotY = ExtraGridMenu.GRID_Y + ExtraGridLayout.SINGLE.row(0) * ExtraGridMenu.SLOT_SIZE;
//#if MC >= 26.4
//$$         addSlot(new Slot(container, CONTAINER_SLOT, slotX, slotY, net.minecraft.world.inventory.Slot.Section.CONTAINER) {
//#else
//$$         addSlot(new Slot(container, CONTAINER_SLOT, slotX, slotY) {
//#endif
//$$             @Override
//$$             public boolean mayPlace(ItemStack stack) {
//$$                 return false;
//$$             }
//$$
//$$             @Override
//$$             public boolean mayPickup(Player player) {
//$$                 return false;
//$$             }
//$$         });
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
//$$                         ExtraGridMenu.PLAYER_INV_Y + row * ExtraGridMenu.SLOT_SIZE, net.minecraft.world.inventory.Slot.Section.INVENTORY));
//#else
//$$                 addSlot(new Slot(playerInventory, col + row * ExtraGridMenu.COLUMNS + ExtraGridMenu.COLUMNS,
//$$                         ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE,
//$$                         ExtraGridMenu.PLAYER_INV_Y + row * ExtraGridMenu.SLOT_SIZE));
//#endif
//$$             }
//$$         }
//$$         for (int col = 0; col < ExtraGridMenu.COLUMNS; col++) {
//#if MC >= 26.4
//$$             addSlot(new Slot(playerInventory, col, ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE, ExtraGridMenu.HOTBAR_Y, net.minecraft.world.inventory.Slot.Section.HOTBAR));
//#else
//$$             addSlot(new Slot(playerInventory, col, ExtraGridMenu.GRID_X + col * ExtraGridMenu.SLOT_SIZE, ExtraGridMenu.HOTBAR_Y));
//#endif
//$$         }
//$$         addDataSlots(data);
//$$     }
//$$
//$$     public int level() {
//$$         return this.data.get(0);
//$$     }
//$$
//$$     public int fluid() {
//$$         return this.data.get(1);
//$$     }
//$$
//$$     @Override
//$$     public boolean stillValid(Player player) {
//$$         return true;
//$$     }
//$$
//$$     /** 槽位 0 完全接管（不走原版放置/拿取）；其它槽位（背包、屏障）交给原版逻辑。 */
//$$     @Override
//$$     public void clicked(int slotId, int button, ContainerInput actionType, Player player) {
//$$         if (slotId == CONTAINER_SLOT) {
//$$             if (actionType == ContainerInput.PICKUP) {
//$$                 ItemStack carried = this.getCarried();
//$$                 if (!carried.isEmpty() && interact(player, carried)) {
//$$                     if (this.getCarried().isEmpty()) this.setCarried(ItemStack.EMPTY);
//$$                 }
//$$             }
//$$             return;
//$$         }
//$$         super.clicked(slotId, button, actionType, player);
//$$     }
//$$
//$$     /** Shift 点击背包物品：按同样的交互规则处理，放不下的部分留在原槽。 */
//$$     @Override
//$$     public ItemStack quickMoveStack(Player player, int index) {
//$$         Slot slot = this.slots.get(index);
//$$         if (slot instanceof BarrierSlot || index == CONTAINER_SLOT || slot == null || !slot.hasItem()) return ItemStack.EMPTY;
//$$         ItemStack stack = slot.getItem();
//$$         ItemStack result = stack.copy();
//$$         if (!interact(player, stack)) return ItemStack.EMPTY;
//$$         if (stack.isEmpty()) {
//$$             slot.setByPlayer(ItemStack.EMPTY);
//$$         } else {
//$$             slot.setChanged();
//$$         }
//$$         return result;
//$$     }
//$$
//$$     /**
//$$  * 处理一次“把 source 里的东西用在炼药锅上”：会就地消耗 source 中的物品，并用 {@link CursorGive} 发放产出；
//$$  * 返回是否有任何交互发生。
//$$  */
//$$     private boolean interact(Player player, ItemStack source) {
//$$         if (!(this.container instanceof CauldronInventory cauldron) || source.isEmpty()) return false;
//$$         int fluid = cauldron.fluid();
//$$         int level = cauldron.level();
//$$
//$$         // 空瓶：水阶段 1、2、3 都能装水；一次最多装 3 瓶且不超过当前水量，多余的空瓶原样保留/返还
//$$         if (source.is(Items.GLASS_BOTTLE)) {
//$$             if (fluid != CauldronInventory.WATER || level <= 0) return false;
//$$             int filled = Math.min(Math.min(3, level), source.getCount());
//$$             if (filled <= 0) return false;
//$$             source.shrink(filled);
//$$             cauldron.updateState(CauldronInventory.WATER, level - filled);
//$$             CursorGive.give(player, CauldronInventory.waterBottle(filled));
//$$             return true;
//$$         }
//$$
//$$         // 空桶：水 3/3 -> 水桶；岩浆 / 细雪 -> 对应桶；同时清空锅
//$$         if (source.is(Items.BUCKET)) {
//$$             ItemStack produced;
//$$             if (fluid == CauldronInventory.WATER && level >= CauldronInventory.MAX_WATER_LEVEL) {
//$$                 produced = new ItemStack(Items.WATER_BUCKET);
//$$             } else if (fluid == CauldronInventory.LAVA) {
//$$                 produced = new ItemStack(Items.LAVA_BUCKET);
//$$             } else if (fluid == CauldronInventory.POWDER_SNOW && level >= CauldronInventory.MAX_WATER_LEVEL) {
//$$                 produced = new ItemStack(Items.POWDER_SNOW_BUCKET);
//$$             } else {
//$$                 return false;
//$$             }
//$$             source.shrink(1);
//$$             cauldron.updateState(CauldronInventory.NONE, 0);
//$$             CursorGive.give(player, produced);
//$$             return true;
//$$         }
//$$
//$$         // 水瓶：空锅或水未满时逐瓶加水到 3/3，放不下的水瓶原样保留/返还
//$$         if (CauldronInventory.isWaterBottle(source)) {
//$$             if (fluid != CauldronInventory.NONE && fluid != CauldronInventory.WATER) return false;
//$$             if (level >= CauldronInventory.MAX_WATER_LEVEL) return false;
//$$             int add = Math.min(CauldronInventory.MAX_WATER_LEVEL - level, source.getCount());
//$$             if (add <= 0) return false;
//$$             source.shrink(add);
//$$             cauldron.updateState(CauldronInventory.WATER, level + add);
//$$             // 倒进水里的水瓶变成空瓶返还（每瓶一个）
//$$             CursorGive.give(player, new ItemStack(Items.GLASS_BOTTLE, add));
//$$             return true;
//$$         }
//$$
//$$         // 水桶 / 岩浆桶 / 细雪桶：只有空锅能倒入，倒完返还空桶
//$$         if (fluid != CauldronInventory.NONE) return false;
//$$         if (source.is(Items.WATER_BUCKET)) {
//$$             source.shrink(1);
//$$             cauldron.updateState(CauldronInventory.WATER, CauldronInventory.MAX_WATER_LEVEL);
//$$         } else if (source.is(Items.LAVA_BUCKET)) {
//$$             source.shrink(1);
//$$             cauldron.updateState(CauldronInventory.LAVA, 1);
//$$         } else if (source.is(Items.POWDER_SNOW_BUCKET)) {
//$$             source.shrink(1);
//$$             // 与原版一致：细雪桶把炼药锅填满到 3 级
//$$             cauldron.updateState(CauldronInventory.POWDER_SNOW, CauldronInventory.MAX_WATER_LEVEL);
//$$         } else {
//$$             return false;
//$$         }
//$$         CursorGive.give(player, new ItemStack(Items.BUCKET));
//$$         return true;
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 炼药锅菜单（自建 MenuType，构造器传入类型；1.21.11 用 ClickType）
package net.kyrptonaught.quickshulker.menu;

import net.kyrptonaught.quickshulker.api.CauldronInventory;
import net.kyrptonaught.quickshulker.util.CursorGive;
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

public class CauldronMenu extends AbstractContainerMenu {
    public static final int IMAGE_WIDTH = ExtraGridMenu.IMAGE_WIDTH;
    public static final int IMAGE_HEIGHT = ExtraGridMenu.IMAGE_HEIGHT;
    private static final int CONTAINER_SLOT = 0;

    private final Container container;
    private final ContainerData data;

    public CauldronMenu(MenuType<?> type, int syncId, Inventory playerInventory, Container container, ContainerData data) {
        super(type, syncId);
        this.container = container;
        this.data = data;
        int slotX = ExtraGridMenu.GRID_X + ExtraGridLayout.SINGLE.column(0) * ExtraGridMenu.SLOT_SIZE;
        int slotY = ExtraGridMenu.GRID_Y + ExtraGridLayout.SINGLE.row(0) * ExtraGridMenu.SLOT_SIZE;
        addSlot(new Slot(container, CONTAINER_SLOT, slotX, slotY) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        });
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

    public int level() {
        return this.data.get(0);
    }

    public int fluid() {
        return this.data.get(1);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

//#if MC >= 26.1
//$$     @Override
//$$     public void clicked(int slotId, int button, ContainerInput actionType, Player player) {
//$$         if (slotId == CONTAINER_SLOT) {
//$$             if (actionType == ContainerInput.PICKUP) {
//$$                 ItemStack carried = this.getCarried();
//$$                 if (!carried.isEmpty() && interact(player, carried)) {
//$$                     if (this.getCarried().isEmpty()) this.setCarried(ItemStack.EMPTY);
//$$                 }
//$$             }
//$$             return;
//$$         }
//$$         super.clicked(slotId, button, actionType, player);
//$$     }
//#else
    @Override
    public void clicked(int slotId, int button, ClickType actionType, Player player) {
        if (slotId == CONTAINER_SLOT) {
            if (actionType == ClickType.PICKUP) {
                ItemStack carried = this.getCarried();
                if (!carried.isEmpty() && interact(player, carried)) {
                    if (this.getCarried().isEmpty()) this.setCarried(ItemStack.EMPTY);
                }
            }
            return;
        }
        super.clicked(slotId, button, actionType, player);
    }
//#endif

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot instanceof BarrierSlot || index == CONTAINER_SLOT || slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (!interact(player, stack)) return ItemStack.EMPTY;
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    private boolean interact(Player player, ItemStack source) {
        if (!(this.container instanceof CauldronInventory cauldron) || source.isEmpty()) return false;
        int fluid = cauldron.fluid();
        int level = cauldron.level();

        if (source.is(Items.GLASS_BOTTLE)) {
            if (fluid != CauldronInventory.WATER || level <= 0) return false;
            int filled = Math.min(Math.min(3, level), source.getCount());
            if (filled <= 0) return false;
            source.shrink(filled);
            cauldron.updateState(CauldronInventory.WATER, level - filled);
            CursorGive.give(player, CauldronInventory.waterBottle(filled));
            return true;
        }

        if (source.is(Items.BUCKET)) {
            ItemStack produced;
            if (fluid == CauldronInventory.WATER && level >= CauldronInventory.MAX_WATER_LEVEL) {
                produced = new ItemStack(Items.WATER_BUCKET);
            } else if (fluid == CauldronInventory.LAVA) {
                produced = new ItemStack(Items.LAVA_BUCKET);
            } else if (fluid == CauldronInventory.POWDER_SNOW && level >= CauldronInventory.MAX_WATER_LEVEL) {
                produced = new ItemStack(Items.POWDER_SNOW_BUCKET);
            } else {
                return false;
            }
            source.shrink(1);
            cauldron.updateState(CauldronInventory.NONE, 0);
            CursorGive.give(player, produced);
            return true;
        }

        if (CauldronInventory.isWaterBottle(source)) {
            if (fluid != CauldronInventory.NONE && fluid != CauldronInventory.WATER) return false;
            if (level >= CauldronInventory.MAX_WATER_LEVEL) return false;
            int add = Math.min(CauldronInventory.MAX_WATER_LEVEL - level, source.getCount());
            if (add <= 0) return false;
            source.shrink(add);
            cauldron.updateState(CauldronInventory.WATER, level + add);
            CursorGive.give(player, new ItemStack(Items.GLASS_BOTTLE, add));
            return true;
        }

        if (fluid != CauldronInventory.NONE) return false;
        if (source.is(Items.WATER_BUCKET)) {
            source.shrink(1);
            cauldron.updateState(CauldronInventory.WATER, CauldronInventory.MAX_WATER_LEVEL);
        } else if (source.is(Items.LAVA_BUCKET)) {
            source.shrink(1);
            cauldron.updateState(CauldronInventory.LAVA, 1);
        } else if (source.is(Items.POWDER_SNOW_BUCKET)) {
            source.shrink(1);
            cauldron.updateState(CauldronInventory.POWDER_SNOW, CauldronInventory.MAX_WATER_LEVEL);
        } else {
            return false;
        }
        CursorGive.give(player, new ItemStack(Items.BUCKET));
        return true;
    }
}
//#endif
