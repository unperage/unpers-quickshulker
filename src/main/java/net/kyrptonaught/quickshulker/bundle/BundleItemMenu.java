// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.bundle;
//$$
//$$ import net.kyrptonaught.quickshulker.mixin.minecraft.SlotAccessor;
//$$ import net.minecraft.util.Mth;
//$$ import net.minecraft.world.Container;
//$$ import net.minecraft.world.entity.player.Inventory;
//$$ import net.minecraft.world.entity.player.Player;
//$$ import net.minecraft.world.inventory.AbstractContainerMenu;
//$$ import net.minecraft.world.inventory.MenuType;
//$$ import net.minecraft.world.inventory.Slot;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.component.BundleContents;
//$$
//$$ /**
//$$  * 收纳袋界面菜单（26.3+）：8 列 × 5 可见行（共 8 行 64 格，靠滚动切换显示哪 5 行）+ 玩家背包。
//$$  * <p>
//$$  * 关键点：<b>不再注册自定义 MenuType</b>（上游 3.0.0 的 {@code quickshulker:bundle_item} 会进入
//$$  * {@code minecraft:menu} 注册表，Fabric 的 registry sync 会把这条注册项发给客户端，没装本模组的客户端
//$$  * 因此被踢出“Registry entry is missing”）。这里直接借用原版已有的 {@link MenuType#GENERIC_9x6} 作为
//$$  * 菜单类型：服务端打开后立刻给装了我们模组的客户端发 {@code OpenCustomScreenPacket}，客户端把自己的菜单与
//$$  * 界面换成 {@link BundleItemMenu} / BundleItemScreen；非本模组客户端永远不会收到这个打开流程。
//$$  */
//$$ public class BundleItemMenu extends AbstractContainerMenu {
//$$     public static final int CONTAINER_SIZE = 64;
//$$     private static final int VISIBLE_ROWS = 5;
//$$     private static final int ROWS = 8;
//$$     private static final int CLOS = 8;
//$$
//$$     private final Container container;
//$$
//$$     public BundleItemMenu(int syncId, Inventory playerInventory) {
//$$         this(syncId, playerInventory, new BundleContainer(CONTAINER_SIZE));
//$$     }
//$$
//$$     public BundleItemMenu(int syncId, Inventory playerInventory, Container container) {
//$$         super(MenuType.GENERIC_9x6, syncId);
//$$         checkContainerSize(container, CONTAINER_SIZE);
//$$         this.container = container;
//$$         container.startOpen(playerInventory.player);
//$$
//$$         for (int i = 0; i < this.container.getContainerSize(); i++) {
//$$             int col = i % CLOS;
//$$             int row = (i - col) / CLOS;
//$$             if (row < VISIBLE_ROWS) {
//$$                 this.addSlot(new BundleSlot(container, i, 8 + col * 18, 18 + row * 18));
//$$             } else {
//$$                 this.addSlot(new BundleSlot(container, i, Integer.MIN_VALUE, Integer.MIN_VALUE));
//$$             }
//$$         }
//$$         this.addStandardInventorySlots(playerInventory, 8, 18 + VISIBLE_ROWS * 18 + 13);
//$$     }
//$$
//$$     public void scrollItems(float position) {
//$$         int firstRow = this.getRow(position);
//$$         for (int i = 0; i < this.container.getContainerSize(); i++) {
//$$             int col = i % CLOS;
//$$             int row = (i - col) / CLOS;
//$$             Slot slot = this.getSlot(i);
//$$             if (row < firstRow || row >= firstRow + VISIBLE_ROWS) {
//$$                 ((SlotAccessor) slot).QS$setX(Integer.MIN_VALUE);
//$$                 ((SlotAccessor) slot).QS$setY(Integer.MIN_VALUE);
//$$             } else {
//$$                 ((SlotAccessor) slot).QS$setX(8 + col * 18);
//$$                 ((SlotAccessor) slot).QS$setY(18 + (row - firstRow) * 18);
//$$             }
//$$         }
//$$     }
//$$
//$$     public int countCanInsertToBundle(ItemStack insertStack) {
//$$         return ((BundleContainer) this.container).countCanInsertToBundle(insertStack);
//$$     }
//$$
//$$     @Override
//$$     public ItemStack quickMoveStack(Player player, int slot) {
//$$         ItemStack itemStack = ItemStack.EMPTY;
//$$         Slot slot2 = this.slots.get(slot);
//$$         if (slot2 != null && slot2.hasItem()) {
//$$             ItemStack itemStack2 = slot2.getItem();
//$$             itemStack = itemStack2.copy();
//$$             if (slot < this.container.getContainerSize()) {
//$$                 if (!this.moveItemStackTo(itemStack2, this.container.getContainerSize(), this.slots.size(), true)) {
//$$                     return ItemStack.EMPTY;
//$$                 }
//$$             } else {
//$$                 int count = countCanInsertToBundle(itemStack2);
//$$                 itemStack2.shrink(count);
//$$                 itemStack.setCount(count);
//$$                 if (!this.moveItemStackTo(itemStack, 0, this.container.getContainerSize(), false)) {
//$$                     return ItemStack.EMPTY;
//$$                 }
//$$             }
//$$
//$$             if (itemStack2.isEmpty()) {
//$$                 slot2.setByPlayer(ItemStack.EMPTY);
//$$             } else {
//$$                 slot2.setChanged();
//$$             }
//$$         }
//$$         return itemStack;
//$$     }
//$$
//$$     @Override
//$$     public boolean stillValid(Player player) {
//$$         return this.container.stillValid(player);
//$$     }
//$$
//$$     @Override
//$$     public void removed(Player player) {
//$$         super.removed(player);
//$$         this.container.stopOpen(player);
//$$     }
//$$
//$$     protected int getOverflowRows() {
//$$         return Mth.positiveCeilDiv(this.container.getContainerSize(), CLOS) - VISIBLE_ROWS;
//$$     }
//$$
//$$     protected float getScrollPosition(int row) {
//$$         return Math.clamp((float) row / this.getOverflowRows(), 0.0F, 1.0F);
//$$     }
//$$
//$$     public float getScrollPosition(float current, double amount) {
//$$         return Math.clamp(current - (float) (amount / this.getOverflowRows()), 0.0F, 1.0F);
//$$     }
//$$
//$$     protected int getRow(float scroll) {
//$$         return Math.max((int) (this.getOverflowRows() * scroll + 0.5F), 0);
//$$     }
//$$
//$$     public Container getContainer() {
//$$         return this.container;
//$$     }
//$$
//$$     class BundleSlot extends Slot {
//$$         public BundleSlot(Container container, int index, int x, int y) {
//#if MC >= 26.4
//$$             super(container, index, x, y, Slot.Section.CONTAINER);
//#else
//$$             super(container, index, x, y);
//#endif
//$$         }
//$$
//$$         @Override
//$$         public boolean mayPlace(ItemStack stack) {
//$$             if (!BundleContents.canItemBeInBundle(stack)) return false;
//$$             BundleContainer bundle = (BundleContainer) BundleItemMenu.this.container;
//$$             ItemStack stackInSlot = this.getItem();
//$$             BundleContents base;
//$$             if (stackInSlot.isEmpty() || ItemStack.isSameItemSameComponents(stackInSlot, stack)) {
//$$                 // 空槽或同物品合并：按整个袋子当前内容算剩余容量
//$$                 base = bundle.getBundleContentsByItems();
//$$             } else {
//$$                 // 不同物品替换：先扣除这个槽位原有物品再判断新物品能否放进袋子
//$$                 base = bundle.getBundleContentsExcluding(this.getContainerSlot());
//$$             }
//$$             return base.asMutable().tryInsert(stack.copy()) > 0;
//$$         }
//$$
//$$         @Override
//$$         public ItemStack safeInsert(ItemStack stack, int count) {
//$$             int canInsert = BundleItemMenu.this.countCanInsertToBundle(stack);
//$$             return super.safeInsert(stack, Math.min(count, canInsert));
//$$         }
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 收纳袋菜单（通过自建 MenuType 打开，菜单类型由构造器传入）
package net.kyrptonaught.quickshulker.bundle;

import net.kyrptonaught.quickshulker.mixin.minecraft.SlotAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;

public class BundleItemMenu extends AbstractContainerMenu {
    public static final int CONTAINER_SIZE = 64;
    private static final int VISIBLE_ROWS = 5;
    private static final int ROWS = 8;
    private static final int CLOS = 8;

    private final Container container;

    public BundleItemMenu(MenuType<?> type, int syncId, Inventory playerInventory, Container container) {
        super(type, syncId);
        checkContainerSize(container, CONTAINER_SIZE);
        this.container = container;
        container.startOpen(playerInventory.player);

        for (int i = 0; i < this.container.getContainerSize(); i++) {
            int col = i % CLOS;
            int row = (i - col) / CLOS;
            if (row < VISIBLE_ROWS) {
                this.addSlot(new BundleSlot(container, i, 8 + col * 18, 18 + row * 18));
            } else {
                this.addSlot(new BundleSlot(container, i, Integer.MIN_VALUE, Integer.MIN_VALUE));
            }
        }
        this.addStandardInventorySlots(playerInventory, 8, 18 + VISIBLE_ROWS * 18 + 13);
    }

    public void scrollItems(float position) {
        int firstRow = this.getRow(position);
        for (int i = 0; i < this.container.getContainerSize(); i++) {
            int col = i % CLOS;
            int row = (i - col) / CLOS;
            Slot slot = this.getSlot(i);
            if (row < firstRow || row >= firstRow + VISIBLE_ROWS) {
                ((SlotAccessor) slot).QS$setX(Integer.MIN_VALUE);
                ((SlotAccessor) slot).QS$setY(Integer.MIN_VALUE);
            } else {
                ((SlotAccessor) slot).QS$setX(8 + col * 18);
                ((SlotAccessor) slot).QS$setY(18 + (row - firstRow) * 18);
            }
        }
    }

    public int countCanInsertToBundle(ItemStack insertStack) {
        return ((BundleContainer) this.container).countCanInsertToBundle(insertStack);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot2 = this.slots.get(slot);
        if (slot2 != null && slot2.hasItem()) {
            ItemStack itemStack2 = slot2.getItem();
            itemStack = itemStack2.copy();
            if (slot < this.container.getContainerSize()) {
                if (!this.moveItemStackTo(itemStack2, this.container.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                int count = countCanInsertToBundle(itemStack2);
                itemStack2.shrink(count);
                itemStack.setCount(count);
                if (!this.moveItemStackTo(itemStack, 0, this.container.getContainerSize(), false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (itemStack2.isEmpty()) {
                slot2.setByPlayer(ItemStack.EMPTY);
            } else {
                slot2.setChanged();
            }
        }
        return itemStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    protected int getOverflowRows() {
        return Mth.positiveCeilDiv(this.container.getContainerSize(), CLOS) - VISIBLE_ROWS;
    }

    protected float getScrollPosition(int row) {
        return Math.clamp((float) row / this.getOverflowRows(), 0.0F, 1.0F);
    }

    public float getScrollPosition(float current, double amount) {
        return Math.clamp(current - (float) (amount / this.getOverflowRows()), 0.0F, 1.0F);
    }

    protected int getRow(float scroll) {
        return Math.max((int) (this.getOverflowRows() * scroll + 0.5F), 0);
    }

    public Container getContainer() {
        return this.container;
    }

    class BundleSlot extends Slot {
        public BundleSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (!BundleContents.canItemBeInBundle(stack)) return false;
            BundleContainer bundle = (BundleContainer) BundleItemMenu.this.container;
            ItemStack stackInSlot = this.getItem();
            BundleContents base;
            if (stackInSlot.isEmpty() || ItemStack.isSameItemSameComponents(stackInSlot, stack)) {
                base = bundle.getBundleContentsByItems();
            } else {
                base = bundle.getBundleContentsExcluding(this.getContainerSlot());
            }
            return new BundleContents.Mutable(base).tryInsert(stack.copy()) > 0;
        }

        @Override
        public ItemStack safeInsert(ItemStack stack, int count) {
            int canInsert = BundleItemMenu.this.countCanInsertToBundle(stack);
            return super.safeInsert(stack, Math.min(count, canInsert));
        }
    }
}
//#endif
