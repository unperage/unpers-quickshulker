// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.api;
//$$
//$$ import net.kyrptonaught.quickshulker.util.ComposterTimers;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.util.Mth;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.entity.player.Player;
//$$ import net.minecraft.world.inventory.ContainerData;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.Items;
//$$ import net.minecraft.world.item.component.BlockItemStateProperties;
//$$ import net.minecraft.world.item.component.Compostable;
//$$ import net.minecraft.world.level.block.Blocks;
//$$ import net.minecraft.world.level.block.ComposterBlock;
//$$ import net.minecraft.world.level.block.state.BlockState;
//$$ import net.minecraft.world.level.storage.loot.LootContext;
//$$ import net.minecraft.world.level.storage.loot.LootParams;
//$$ import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
//$$ import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
//$$ import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
//$$
//$$ import java.util.Optional;
//$$
//$$ /**
//$$  * 物品形式堆肥桶（26.3+）的界面库存。
//$$  * <p>
//$$  * 阶段 0..7 保存在堆肥桶物品的 {@code minecraft:block_state} 组件里（{@code level} 属性，与原版堆肥桶方块状态一致；
//$$ 放置时会直接成为对应阶段的堆肥桶）。槽位里不保留待堆肥物品：放入即按原版可堆肥判定（26.3 的
//$$ {@code minecraft:compostable} 组件 + LootContext）逐个计算晋升次数，累加到阶段后整批消耗。
//$$ 阶段上限 7；到 7 后锁定并 20gt 后自动到 8，8 阶段槽内显示一个骨粉（可取出，取出后回到 0 阶段）。
//$$ 8 阶段之前不可放入骨粉，任何阶段都不可放入骨粉。
//$$ </p>
//$$ 与菜单同步的阶段走 {@link ContainerData}（索引 0），实时从物品组件读取，所以 20gt 定时器改写组件后界面会看到 8。
//$$  */
//$$ public class ComposterInventory extends SimpleContainer implements ContainerData {
//$$     public static final int MAX_COMPOST_LEVEL = 7;
//$$     public static final int READY_LEVEL = 8;
//$$
//$$     private final ItemStack ownerStack;
//$$     private final ServerLevel level;
//$$     private final Player player;
//$$     private final Runnable afterSave;
//$$
//$$     public ComposterInventory(ItemStack stack, ServerLevel level, Player player, Runnable afterSave) {
//$$         super(1);
//$$         this.ownerStack = stack;
//$$         this.level = level;
//$$         this.player = player;
//$$         this.afterSave = afterSave;
//$$         if (stage() == MAX_COMPOST_LEVEL) ComposterTimers.schedule(this, level);
//$$     }
//$$
//$$     /** 读取物品上保存的阶段（0..8）；没有 block_state 组件时是 0。 */
//$$     public static int readStage(ItemStack stack) {
//$$         if (stack.isEmpty()) return 0;
//$$         BlockItemStateProperties props = stack.getComponents().get(DataComponents.BLOCK_STATE);
//$$         Integer stored = props == null ? null : props.get(ComposterBlock.LEVEL);
//$$         return stored == null ? 0 : Math.clamp(stored, 0, READY_LEVEL);
//$$     }
//$$
//$$     public ItemStack ownerStack() {
//$$         return this.ownerStack;
//$$     }
//$$
//$$     /** 当前阶段：每次实时读取物品组件，定时器改写后所有持有同一物品的视图立刻一致。 */
//$$     public int stage() {
//$$         return readStage(this.ownerStack);
//$$     }
//$$
//$$     /** 0..7：堆肥物；8：一个骨粉。 */
//$$     @Override
//$$     public ItemStack getItem(int slot) {
//$$         return slot == 0 && stage() == READY_LEVEL ? new ItemStack(Items.BONE_MEAL) : ItemStack.EMPTY;
//$$     }
//$$
//$$     @Override
//$$     public boolean isEmpty() {
//$$         return stage() != READY_LEVEL;
//$$     }
//$$
//$$     @Override
//$$     public boolean canPlaceItem(int slot, ItemStack stack) {
//$$         return slot == 0 && stage() < MAX_COMPOST_LEVEL && isCompostable(stack);
//$$     }
//$$
//$$     /** 可堆肥物品：带原版 compostable 组件；骨粉任何阶段都不可放入。 */
//$$     private static boolean isCompostable(ItemStack stack) {
//$$         return !stack.isEmpty()
//$$                 && !stack.is(Items.BONE_MEAL)
//$$                 && stack.getComponents().get(DataComponents.COMPOSTABLE) != null;
//$$     }
//$$
//$$     /**
//$$      * 由菜单调用：从一批可堆肥物品里最多判定 maxCount 个，逐个累加判中次数到阶段（上限 7），
//$$      * 返回实际被判定并应消耗的物品数量。到达 7 阶段后停止判定，剩下的数量不消耗、留在调用方（光标/原槽）里。
//$$      * 真正的光标扣除由 ComposterMenu 处理，这样不会受原版 doClick 的 carried.split/setCarried 影响。
//$$      */
//$$     public int applyBatch(ItemStack sample, int maxCount) {
//$$         if (maxCount <= 0 || stage() >= MAX_COMPOST_LEVEL || !isCompostable(sample)) return 0;
//$$         int current = stage();
//$$         int gained = 0;
//$$         int consumed = 0;
//$$         for (int i = 0; i < maxCount; i++) {
//$$             int probeStage = current + gained;
//$$             if (probeStage >= MAX_COMPOST_LEVEL) break;
//$$             gained += compostLayers(sample, probeStage);
//$$             consumed++;
//$$         }
//$$         if (consumed <= 0) return 0;
//$$         int next = Math.min(MAX_COMPOST_LEVEL, current + gained);
//$$         persistStage(next);
//$$         if (next == MAX_COMPOST_LEVEL) ComposterTimers.schedule(this, this.level);
//$$         return consumed;
//$$     }
//$$
//$$     /** 取走 8 阶段的骨粉：返回一个骨粉并把阶段重置为 0。 */
//$$     public ItemStack takeBonemeal() {
//$$         if (stage() != READY_LEVEL) return ItemStack.EMPTY;
//$$         persistStage(0);
//$$         return new ItemStack(Items.BONE_MEAL);
//$$     }
//$$
//$$     /** 20gt 定时器到点：7 -> 8。 */
//$$     public void finishComposting() {
//$$         if (stage() == MAX_COMPOST_LEVEL) persistStage(READY_LEVEL);
//$$     }
//$$
//$$     /** 原版 26.3 的可堆肥判中：以当前阶段构造堆肥桶方块状态作为探针，用物品的 compostable 组件求晋升层数。 */
//$$     private int compostLayers(ItemStack sample, int probeStage) {
//$$         BlockState probe = Blocks.COMPOSTER.defaultBlockState().setValue(ComposterBlock.LEVEL, probeStage);
//$$         LootParams params = new LootParams.Builder(this.level)
//$$                 .withParameter(LootContextParams.BLOCK_STATE, probe)
//$$                 .withParameter(LootContextParams.ORIGIN, this.player.position())
//$$                 .withOptionalParameter(LootContextParams.INTERACTING_ENTITY, this.player)
//$$                 .create(LootContextParamSets.BLOCK_INTERACT);
//$$         LootContext context = new LootContext.Builder(params).create(Optional.empty());
//$$         return ResolvableInt.getFromItem(sample, DataComponents.COMPOSTABLE, Compostable::layers, context, 0);
//$$     }
//$$
//$$     /** 把阶段写回堆肥桶物品的 block_state 组件并让菜单立刻同步。 */
//$$     private void persistStage(int newStage) {
//$$         if (!this.ownerStack.isEmpty()) {
//$$             BlockItemStateProperties props = this.ownerStack.getComponents().get(DataComponents.BLOCK_STATE);
//$$             if (props == null) props = BlockItemStateProperties.EMPTY;
//$$             this.ownerStack.set(DataComponents.BLOCK_STATE,
//$$                     props.with(ComposterBlock.LEVEL, Math.clamp(newStage, 0, READY_LEVEL)));
//$$         }
//$$         if (this.afterSave != null) this.afterSave.run();
//$$     }
//$$
//$$     // ---- ContainerData：索引 0 = 当前阶段（同步到客户端界面显示 k/8） ----
//$$     @Override
//$$     public int getCount() {
//$$         return 1;
//$$     }
//$$
//$$     @Override
//$$     public int get(int index) {
//$$         return stage();
//$$     }
//$$
//$$     @Override
//$$     public void set(int index, int value) {
//$$         // 阶段只由服务端写入物品组件；客户端菜单的 ContainerData 是独立的 SimpleContainerData 副本
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 物品形式堆肥桶库存（用旧版 ComposterBlock.COMPOSTABLES 概率表判定）
package net.kyrptonaught.quickshulker.api;

import net.kyrptonaught.quickshulker.util.ComposterTimers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.ComposterBlock;

public class ComposterInventory extends SimpleContainer implements ContainerData {
    public static final int MAX_COMPOST_LEVEL = 7;
    public static final int READY_LEVEL = 8;

    private final ItemStack ownerStack;
    private final ServerLevel level;
    private final Player player;
    private final Runnable afterSave;

    public ComposterInventory(ItemStack stack, ServerLevel level, Player player, Runnable afterSave) {
        super(1);
        this.ownerStack = stack;
        this.level = level;
        this.player = player;
        this.afterSave = afterSave;
        if (stage() == MAX_COMPOST_LEVEL) ComposterTimers.schedule(this, level);
    }

    public static int readStage(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        BlockItemStateProperties props = stack.getComponents().get(DataComponents.BLOCK_STATE);
        Integer stored = props == null ? null : props.get(ComposterBlock.LEVEL);
        return stored == null ? 0 : Math.clamp(stored, 0, READY_LEVEL);
    }

    public ItemStack ownerStack() {
        return this.ownerStack;
    }

    public int stage() {
        return readStage(this.ownerStack);
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 && stage() == READY_LEVEL ? new ItemStack(Items.BONE_MEAL) : ItemStack.EMPTY;
    }

    @Override
    public boolean isEmpty() {
        return stage() != READY_LEVEL;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && stage() < MAX_COMPOST_LEVEL && isCompostable(stack);
    }

    private static boolean isCompostable(ItemStack stack) {
        return !stack.isEmpty()
                && !stack.is(Items.BONE_MEAL)
                && ComposterBlock.COMPOSTABLES.containsKey(stack.getItem());
    }

    public int applyBatch(ItemStack sample, int maxCount) {
        if (maxCount <= 0 || stage() >= MAX_COMPOST_LEVEL || !isCompostable(sample)) return 0;
        int current = stage();
        int gained = 0;
        int consumed = 0;
        for (int i = 0; i < maxCount; i++) {
            if (current + gained >= MAX_COMPOST_LEVEL) break;
            gained += compostLayers(sample);
            consumed++;
        }
        if (consumed <= 0) return 0;
        int next = Math.min(MAX_COMPOST_LEVEL, current + gained);
        persistStage(next);
        if (next == MAX_COMPOST_LEVEL) ComposterTimers.schedule(this, this.level);
        return consumed;
    }

    public ItemStack takeBonemeal() {
        if (stage() != READY_LEVEL) return ItemStack.EMPTY;
        persistStage(0);
        return new ItemStack(Items.BONE_MEAL);
    }

    public void finishComposting() {
        if (stage() == MAX_COMPOST_LEVEL) persistStage(READY_LEVEL);
    }

    /** 旧版堆肥判定：每块按 COMPOSTABLES 概率成功则 +1 级。 */
    private int compostLayers(ItemStack sample) {
        float chance = ComposterBlock.COMPOSTABLES.getFloat(sample.getItem());
        return this.level.getRandom().nextFloat() < chance ? 1 : 0;
    }

    private void persistStage(int newStage) {
        if (!this.ownerStack.isEmpty()) {
            BlockItemStateProperties props = this.ownerStack.getComponents().get(DataComponents.BLOCK_STATE);
            if (props == null) props = BlockItemStateProperties.EMPTY;
            this.ownerStack.set(DataComponents.BLOCK_STATE,
                    props.with(ComposterBlock.LEVEL, Math.clamp(newStage, 0, READY_LEVEL)));
        }
        if (this.afterSave != null) this.afterSave.run();
    }

    @Override
    public int getCount() {
        return 1;
    }

    @Override
    public int get(int index) {
        return stage();
    }

    @Override
    public void set(int index, int value) {
    }
}
//#endif
