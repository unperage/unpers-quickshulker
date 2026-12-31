// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
//#if MC >= 1.21.10
import net.minecraft.world.item.component.TypedEntityData;
//#else
//$$ import net.minecraft.world.item.component.CustomData;
//#endif
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * 物品形式的方块容器（箱子、陷阱箱、漏斗、投掷器、发射器、木桶）的存储视图。
 * <p>
 * 内容存进物品的 {@code minecraft:block_entity_data} 组件 —— 也就是“相应方块的 NBT”。这样物品被放置成方块时，原版
 * {@code BlockItem.updateCustomBlockEntityTag} 会把这份 NBT 交给方块实体，箱子/漏斗等里面就带着刚才放进去的物品。
 * <p>
 * 借用对应类型的真实 {@link BlockEntity} 实例（{@link BlockEntityType#create}，不加入世界）做 NBT 编解码：
 * {@code Items} 列表、槽位编号、物品堆本身在 1.21.x 各版本的格式差异（1.21.5 起改过物品 NBT 结构）全部交给原版
 * 的 {@code saveWithFullMetadata} / {@code loadInto} 处理，这里不手写格式。
 * <p>
 * 另外同时写一份 {@code minecraft:container} 组件：物品悬停提示里的“容器内容”预览读的是它（原版对
 * {@code block_entity_data} 不生成内容提示）；真正放置到地上用的仍是 {@code block_entity_data}。
 * <p>
 * 每次 {@link #setChanged()}（界面里每次改动槽位都会走到）都会把内容写回物品组件并发一次同步，所以玩家往容器里
 * 放东西的同时，物品栏里的那个容器物品就已经变成带 NBT 的容器了。
 */
public class BlockNbtInventory extends SimpleContainer {

    private final ItemStack stack;
    private final BlockEntity blockEntity;
    private final BlockEntityType<?> type;
    private final RegistryAccess registries;
    private final Runnable afterSave;
    private boolean loading = false;

    public BlockNbtInventory(ItemStack stack, BlockEntity blockEntity, BlockEntityType<?> type, RegistryAccess registries, Runnable afterSave) {
        super(((Container) blockEntity).getContainerSize());
        this.stack = stack;
        this.blockEntity = blockEntity;
        this.type = type;
        this.registries = registries;
        this.afterSave = afterSave;
        this.loading = true;
        try {
            // 从物品的 block_entity_data 组件里恢复方块实体内容（物品没有该组件时就是一个空容器）。
            //#if MC >= 1.21.10
            TypedEntityData<BlockEntityType<?>> data = stack.getComponents().get(DataComponents.BLOCK_ENTITY_DATA);
            if (data != null) data.loadInto(blockEntity, registries);
            //#else
            //$$ CustomData data = stack.getComponents().get(DataComponents.BLOCK_ENTITY_DATA);
            //$$ if (data != null) data.loadInto(blockEntity, registries);
            //#endif
            Container source = (Container) blockEntity;
            for (int i = 0; i < getContainerSize(); i++) {
                super.setItem(i, source.getItem(i).copy());
            }
        } finally {
            this.loading = false;
        }
        QuickShulkerMod.LOGGER.info("[QS-EXTRA] load {} size={} data={}",
                stack.getItem(), getContainerSize(), stack.getComponents().get(DataComponents.BLOCK_ENTITY_DATA));
    }

    @Override
    public void setChanged() {
        super.setChanged();
        // 构造时把方块实体里的内容搬进 SimpleContainer 也会触发 setChanged，那一步不能反过来覆盖物品 NBT。
        if (loading || stack.isEmpty()) return;
        try {
            Container target = (Container) blockEntity;
            for (int i = 0; i < getContainerSize(); i++) {
                target.setItem(i, getItem(i).copy());
            }
            // 写回物品组件：放置时原版会把这串 NBT 加载进对应方块实体。
            //#if MC >= 1.21.10
            stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(type, blockEntity.saveWithFullMetadata(registries)));
            //#else
            //$$ stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(blockEntity.saveWithFullMetadata(registries)));
            //#endif
            // 悬停提示用的容器内容预览（原版读 minecraft:container 组件）
            NonNullList<ItemStack> preview = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
            for (int i = 0; i < getContainerSize(); i++) preview.set(i, getItem(i).copy());
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(preview));
            QuickShulkerMod.LOGGER.info("[QS-EXTRA] save {} count={} -> block_entity_data={} container={}",
                    stack.getItem(), stack.getCount(),
                    stack.getComponents().get(DataComponents.BLOCK_ENTITY_DATA),
                    stack.getComponents().get(DataComponents.CONTAINER));
        } catch (Throwable t) {
            QuickShulkerMod.LOGGER.error("[QS-EXTRA] save failed for " + stack.getItem(), t);
        }
        if (afterSave != null) afterSave.run();
    }

    /** 创建一个未加入世界的空方块实体，只用来做 NBT 编解码与容量来源；失败返回 null。 */
    public static BlockEntity create(BlockEntityType<?> type, net.minecraft.world.level.block.Block block) {
        return type.create(BlockPos.ZERO, block.defaultBlockState());
    }
}
