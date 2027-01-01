// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.bundle;
//$$
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.entity.ContainerUser;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.ItemStackTemplate;
//$$ import net.minecraft.world.item.component.BundleContents;
//$$ import org.apache.commons.lang3.math.Fraction;
//$$
//$$ import java.util.ArrayList;
//$$ import java.util.Arrays;
//$$ import java.util.List;
//$$
//$$ /**
//$$  * 收纳袋（Bundle）的 64 格界面容器：把 {@code minecraft:bundle_contents} 的条目列表映射成槽位，
//$$  * 每次变化把非空槽位按原版 {@link BundleContents} 写回收纳袋物品组件。
//$$  * 客户端用无主物品的占位实例（itemStack 为空）承接同步来的槽位内容。
//$$  */
//$$ public class BundleContainer extends SimpleContainer {
//$$     private final ItemStack itemStack;
//$$     private final int size;
//$$
//$$     public BundleContainer(int size) {
//$$         super(size);
//$$         this.itemStack = ItemStack.EMPTY;
//$$         this.size = size;
//$$     }
//$$
//$$     public BundleContainer(ItemStack itemStack, int size) {
//$$         super(getItemsArray(itemStack, size));
//$$         this.itemStack = itemStack;
//$$         this.size = size;
//$$     }
//$$
//$$     public static ItemStack[] getItemsArray(ItemStack usedStack, int size) {
//$$         ItemStack[] itemStacks = new ItemStack[size];
//$$         Arrays.fill(itemStacks, ItemStack.EMPTY);
//$$         BundleContents contents = usedStack.getComponents().get(DataComponents.BUNDLE_CONTENTS);
//$$         if (contents == null) return itemStacks;
//$$         ItemStack[] stored = contents.itemCopies().toArray(ItemStack[]::new);
//$$         System.arraycopy(stored, 0, itemStacks, 0, Math.min(stored.length, size));
//$$         return itemStacks;
//$$     }
//$$
//$$     // 仅服务端：工具方法保留给兼容调用
//$$     public BundleContents getBundleContents() {
//$$         return this.itemStack.getComponents().get(DataComponents.BUNDLE_CONTENTS);
//$$     }
//$$
//$$     /** 由当前槽位内容构造 BundleContents（丢弃空槽）。 */
//$$     public BundleContents getBundleContentsByItems() {
//$$         return new BundleContents(templates(-1));
//$$     }
//$$
//$$     /** 构造时排除某个槽位（用于槽内已有不同物品时的“替换”容量判定）。 */
//$$     public BundleContents getBundleContentsExcluding(int excludedSlot) {
//$$         return new BundleContents(templates(excludedSlot));
//$$     }
//$$
//$$     private List<ItemStackTemplate> templates(int excludedSlot) {
//$$         List<ItemStackTemplate> list = new ArrayList<>();
//$$         for (int i = 0; i < this.getContainerSize(); i++) {
//$$             if (i == excludedSlot) continue;
//$$             ItemStack stack = this.getItem(i);
//$$             if (!stack.isEmpty()) list.add(ItemStackTemplate.fromNonEmptyStack(stack));
//$$         }
//$$         return list;
//$$     }
//$$
//$$     /** 当前内容下，传入堆叠最多能放进收纳袋多少个（按原版 BundleContents 规则）。 */
//$$     public int countCanInsertToBundle(ItemStack insertStack) {
//$$         BundleContents.Mutable builder = getBundleContentsByItems().asMutable();
//$$         return builder.tryInsert(insertStack.copy());
//$$     }
//$$
//$$     public static boolean isFull(ItemStack bundleItem) {
//$$         BundleContents content = bundleItem.getComponents().get(DataComponents.BUNDLE_CONTENTS);
//$$         return content == null || content.weight().getOrThrow().compareTo(Fraction.ONE) >= 0;
//$$     }
//$$
//$$     @Override
//$$     public void setChanged() {
//$$         super.setChanged();
//$$         if (this.itemStack.isEmpty()) return;
//$$         this.itemStack.set(DataComponents.BUNDLE_CONTENTS, getBundleContentsByItems());
//$$     }
//$$
//$$     @Override
//$$     public void stopOpen(ContainerUser user) {
//$$         setChanged();
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 的收纳袋容器（旧版 BundleContents：1.21.11 为 ItemStack 列表，26.1/26.2 为 ItemStackTemplate 列表）
package net.kyrptonaught.quickshulker.bundle;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.item.ItemStack;
//#if MC >= 26.1
//$$ import net.minecraft.world.item.ItemStackTemplate;
//#endif
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BundleContainer extends SimpleContainer {
    private final ItemStack itemStack;
    private final int size;

    public BundleContainer(int size) {
        super(size);
        this.itemStack = ItemStack.EMPTY;
        this.size = size;
    }

    public BundleContainer(ItemStack itemStack, int size) {
        super(getItemsArray(itemStack, size));
        this.itemStack = itemStack;
        this.size = size;
    }

    public static ItemStack[] getItemsArray(ItemStack usedStack, int size) {
        ItemStack[] itemStacks = new ItemStack[size];
        Arrays.fill(itemStacks, ItemStack.EMPTY);
        BundleContents contents = usedStack.getComponents().get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null) return itemStacks;
//#if MC >= 26.1
//$$         ItemStack[] arr = contents.itemCopyStream().toArray(ItemStack[]::new);
//#else
        List<ItemStack> stored = new ArrayList<>();
        for (ItemStack s : contents.items()) stored.add(s.copy());
        ItemStack[] arr = stored.toArray(new ItemStack[0]);
//#endif
        System.arraycopy(arr, 0, itemStacks, 0, Math.min(arr.length, size));
        return itemStacks;
    }

    public BundleContents getBundleContents() {
        return this.itemStack.getComponents().get(DataComponents.BUNDLE_CONTENTS);
    }

    public BundleContents getBundleContentsByItems() {
        return buildContents(-1);
    }

    public BundleContents getBundleContentsExcluding(int excludedSlot) {
        return buildContents(excludedSlot);
    }

    private BundleContents buildContents(int excludedSlot) {
//#if MC >= 26.1
//$$         List<ItemStackTemplate> list = new ArrayList<>();
//$$         for (int i = 0; i < this.getContainerSize(); i++) {
//$$             if (i == excludedSlot) continue;
//$$             ItemStack stack = this.getItem(i);
//$$             if (!stack.isEmpty()) list.add(ItemStackTemplate.fromNonEmptyStack(stack));
//$$         }
//$$         return new BundleContents(list);
//#else
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < this.getContainerSize(); i++) {
            if (i == excludedSlot) continue;
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty()) list.add(stack.copy());
        }
        return new BundleContents(list);
//#endif
    }

    public int countCanInsertToBundle(ItemStack insertStack) {
        BundleContents.Mutable builder = new BundleContents.Mutable(getBundleContentsByItems());
        return builder.tryInsert(insertStack.copy());
    }

    public static boolean isFull(ItemStack bundleItem) {
        BundleContents content = bundleItem.getComponents().get(DataComponents.BUNDLE_CONTENTS);
        if (content == null) return true;
//#if MC >= 26.1
//$$         return content.weight().getOrThrow().compareTo(Fraction.ONE) >= 0;
//#else
        return content.weight().compareTo(Fraction.ONE) >= 0;
//#endif
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.itemStack.isEmpty()) return;
        this.itemStack.set(DataComponents.BUNDLE_CONTENTS, getBundleContentsByItems());
    }

    @Override
    public void stopOpen(ContainerUser user) {
        setChanged();
    }
}
//#endif
