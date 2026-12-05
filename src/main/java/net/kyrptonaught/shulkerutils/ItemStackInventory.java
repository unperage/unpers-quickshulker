// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.shulkerutils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import org.jetbrains.annotations.NotNull;
//#if MC >= 1.21.10
import net.minecraft.world.entity.ContainerUser;
//#else
//#endif

import java.util.Objects;


public class ItemStackInventory extends SimpleContainer {
    protected final ItemStack itemStack;
    protected final int SIZE;

    public ItemStackInventory(ItemStack stack, int SIZE) {
        super(getStacks(stack, SIZE).toArray(new ItemStack[SIZE]));
        itemStack = stack;
        this.SIZE = SIZE;
    }

    public static NonNullList<ItemStack> getStacks(ItemStack usedStack, int SIZE) {
        NonNullList<ItemStack> itemStacks = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        Objects.requireNonNull(usedStack.getComponents().get(DataComponents.CONTAINER)).copyInto(itemStacks);
        return itemStacks;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        NonNullList<ItemStack> itemStacks = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < getContainerSize(); i++) {
            itemStacks.set(i, getItem(i));
        }
        itemStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(itemStacks));
    }

    @Override
    //#if MC >= 1.21.10
    public void stopOpen(@NotNull ContainerUser user) {
    //#else
    //$$ public void stopOpen(@NotNull Player playerEntity) {
    //#endif
        if (itemStack.getCount() > 1) {
            int count = itemStack.getCount();
            itemStack.setCount(1);
            //#if MC >= 1.21.10
            ((Player) user).addItem(new ItemStack(itemStack.getItem(), count - 1));
            //#else
            //$$ playerEntity.addItem(new ItemStack(itemStack.getItem(), count - 1));
            //#endif
        }
        setChanged();
    }
}