// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.api;

import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
//#if MC >= 1.21.10
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.storage.TagValueOutput;
//#else
//$$ import net.minecraft.world.item.component.CustomData;
//#endif
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * 实体容器的存储视图：漏斗矿车（5 格）、运输矿车与所有运输船（27 格）。
 * <p>
 * 内容写进物品的 {@code minecraft:entity_data} 组件（实体形式的 NBT，矿车/船的 {@code Items} 列表），放置后原版
 * {@code MinecartItem} / {@code BoatItem} 把这份 NBT 交给生成的实体，矿车/船里就带着刚才放进去的物品。同时写一份
 * {@code minecraft:container} 组件给悬停提示的内容预览用。
 * <p>
 * 与 {@link BlockNbtInventory} 一样借真实实体实例（{@code EntityNbtInventory} 构造时新建、不加入世界）做 NBT
 * 编解码：{@code TypedEntityData.loadInto(Entity)} 读、{@code entity.saveWithoutId(ValueOutput)} 写。
 */
public class EntityNbtInventory extends SimpleContainer {

    private final ItemStack stack;
    private final Entity entity;
    private final RegistryAccess registries;
    private final Runnable afterSave;
    private boolean loading = false;

    public EntityNbtInventory(ItemStack stack, Entity entity, RegistryAccess registries, Runnable afterSave) {
        super(((Container) entity).getContainerSize());
        this.stack = stack;
        this.entity = entity;
        this.registries = registries;
        this.afterSave = afterSave;
        this.loading = true;
        try {
            //#if MC >= 1.21.10
            TypedEntityData<EntityType<?>> data = stack.getComponents().get(DataComponents.ENTITY_DATA);
            if (data != null) data.loadInto(entity);
            //#else
            //$$ CustomData data = stack.getComponents().get(DataComponents.ENTITY_DATA);
            //$$ if (data != null) data.loadInto(entity, registries);
            //#endif
            Container source = (Container) entity;
            for (int i = 0; i < getContainerSize(); i++) {
                super.setItem(i, source.getItem(i).copy());
            }
        } finally {
            this.loading = false;
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (loading || stack.isEmpty()) return;
        try {
            Container target = (Container) entity;
            for (int i = 0; i < getContainerSize(); i++) {
                target.setItem(i, getItem(i).copy());
            }
            //#if MC >= 1.21.10
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
            entity.saveWithoutId(output);
            net.minecraft.nbt.CompoundTag full = output.buildResult();
            //#else
            //$$ net.minecraft.nbt.CompoundTag full = new net.minecraft.nbt.CompoundTag();
            //$$ entity.saveWithoutId(full);
            //#endif
            // 只保留容器内容 Items：saveWithoutId 还会写出 Pos / Motion / Rotation / UUID 等运行时字段。这些字段若进了物品的
            // entity_data，原版放置时先 setInitialPos 把新矿车/船摆到目标位置、再应用物品组件，这些字段会把实体挪回保存时的
            // 坐标(0,0,0)并覆盖 UUID —— 结果 noCollision/生成失败，表现为对着地面或铁轨右键“无反应”。
            net.minecraft.nbt.CompoundTag clean = new net.minecraft.nbt.CompoundTag();
            net.minecraft.nbt.Tag items = full.get("Items");
            if (items != null) clean.put("Items", items.copy());
            //#if MC >= 1.21.10
            stack.set(DataComponents.ENTITY_DATA, TypedEntityData.of(entity.getType(), clean));
            //#else
            //$$ stack.set(DataComponents.ENTITY_DATA, CustomData.of(clean));
            //#endif
            // 悬停提示用的容器内容预览（原版读 minecraft:container 组件）
            NonNullList<ItemStack> preview = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
            for (int i = 0; i < getContainerSize(); i++) preview.set(i, getItem(i).copy());
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(preview));
        } catch (Throwable t) {
            QuickShulkerMod.LOGGER.error("[QS-EXTRA] save entity failed for " + stack.getItem(), t);
        }
        if (afterSave != null) afterSave.run();
    }
}
