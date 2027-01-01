// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.api;
//$$
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.util.Mth;
//$$ import net.minecraft.world.SimpleContainer;
//$$ import net.minecraft.world.level.block.Blocks;
//$$ import net.minecraft.world.level.block.LayeredCauldronBlock;
//$$ import net.minecraft.world.level.block.state.BlockState;
//$$ import net.minecraft.world.inventory.ContainerData;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import net.minecraft.world.item.Items;
//$$ import net.minecraft.world.item.alchemy.PotionContents;
//$$ import net.minecraft.world.item.alchemy.Potions;
//$$ import net.minecraft.world.item.component.CustomData;
//$$
//$$ import java.util.Optional;
//$$
//$$ /**
//$$  * 物品形式炼药锅（26.3+）的界面库存。
//$$  * <p>
//$$  * 状态（无 / 水 1..3 阶段 / 岩浆 / 细雪）保存在物品的 {@code minecraft:custom_data} 组件的
//$$  * {@code quickshulker:cauldron} 子标签里（{@code fluid} + {@code level}），打开界面时按该状态恢复显示；
//$$  * 槽位本身是虚拟的：只显示占位物品（水在 3 阶段显示、岩浆、细雪），所有交互由 {@code CauldronMenu.clicked} 接管。
//$$  * 阶段通过 ContainerData 同步：索引 0 = 水阶段（0..3，其他液体为 1），索引 1 = 液体种类
//$$  * （0 无、1 水、2 岩浆、3 细雪）。
//$$  */
//$$ public class CauldronInventory extends SimpleContainer implements ContainerData {
//$$     public static final int NONE = 0;
//$$     public static final int WATER = 1;
//$$     public static final int LAVA = 2;
//$$     public static final int POWDER_SNOW = 3;
//$$     public static final int MAX_WATER_LEVEL = 3;
//$$     private static final String DATA_KEY = "quickshulker:cauldron";
//$$     private static final String FLUID_KEY = "fluid";
//$$     private static final String LEVEL_KEY = "level";
//$$
//$$     private final ItemStack ownerStack;
//$$     private final Runnable afterSave;
//$$
//$$     public CauldronInventory(ItemStack stack, Runnable afterSave) {
//$$         super(1);
//$$         this.ownerStack = stack;
//$$         this.afterSave = afterSave;
//$$     }
//$$
//$$     /** 读取物品上的炼药锅状态：{液体种类, 阶段}。 */
//$$     public static int[] readState(ItemStack stack) {
//$$         if (stack.isEmpty()) return new int[]{NONE, 0};
//$$         CustomData data = stack.getComponents().get(DataComponents.CUSTOM_DATA);
//$$         if (data == null) return new int[]{NONE, 0};
//$$         CompoundTag tag = data.copyTag();
//$$         Optional<CompoundTag> subOptional = tag.getCompound(DATA_KEY);
//$$         if (subOptional.isEmpty()) return new int[]{NONE, 0};
//$$         CompoundTag sub = subOptional.get();
//$$         int fluid = switch (sub.getStringOr(FLUID_KEY, "")) {
//$$             case "water" -> WATER;
//$$             case "lava" -> LAVA;
//$$             case "powder_snow" -> POWDER_SNOW;
//$$             default -> NONE;
//$$         };
//$$         if (fluid == NONE) return new int[]{NONE, 0};
//$$         if (fluid == WATER) return new int[]{WATER, Math.clamp(sub.getInt(LEVEL_KEY).orElse(1), 1, MAX_WATER_LEVEL)};
//$$         // 细雪与原版一致只有满锅（3 级）形态：旧版本把细雪存成 1 级的物品也按满锅读取
//$$         if (fluid == POWDER_SNOW) return new int[]{POWDER_SNOW, MAX_WATER_LEVEL};
//$$         return new int[]{fluid, 1};
//$$     }
//$$
//$$     public static boolean isWaterBottle(ItemStack stack) {
//$$         if (!stack.is(Items.POTION)) return false;
//$$         PotionContents contents = stack.getComponents().get(DataComponents.POTION_CONTENTS);
//$$         return contents != null && contents.potion().map(potion -> potion.value() == Potions.WATER.value()).orElse(false);
//$$     }
//$$
//$$     /**
//$$      * 放置时对应的方块状态：含水（1..3 级）→ 装水炼药锅；岩浆 → 岩浆炼药锅；细雪（1..3 级）→ 细雪炼药锅。
//$$      * 空锅或没有本模组状态返回 null（保持普通空炼药锅）。
//$$      */
//$$     public static BlockState placedState(ItemStack stack) {
//$$         int[] state = readState(stack);
//$$         return switch (state[0]) {
//$$             case WATER -> Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, state[1]);
//$$             case LAVA -> Blocks.LAVA_CAULDRON.defaultBlockState();
//$$             case POWDER_SNOW -> Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, state[1]);
//$$             default -> null;
//$$         };
//$$     }
//$$
//$$     public static ItemStack waterBottle(int count) {
//$$         ItemStack bottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
//$$         bottle.setCount(count);
//$$         return bottle;
//$$     }
//$$
//$$     public int fluid() {
//$$         return readState(this.ownerStack)[0];
//$$     }
//$$
//$$     /** 水 1..3；岩浆/细雪恒为 1；空锅为 0。 */
//$$     public int level() {
//$$         return readState(this.ownerStack)[1];
//$$     }
//$$
//$$     /** 写入新状态（0 / 空）或阶段并立刻同步到界面；阶段 <= 0 或 NONE 表示空锅（移除状态标签，真正归零）。 */
//$$     public void updateState(int fluid, int level) {
//$$         if (!this.ownerStack.isEmpty()) {
//$$             if (fluid == NONE || level <= 0) {
//$$                 CustomData.update(DataComponents.CUSTOM_DATA, this.ownerStack, tag -> tag.remove(DATA_KEY));
//$$             } else {
//$$                 // 水与细雪都是 1..3 级分层：细雪桶倒满是 3 级（与原版一致）
//$$                 int storedLevel = (fluid == WATER || fluid == POWDER_SNOW) ? Math.clamp(level, 1, MAX_WATER_LEVEL) : 1;
//$$                 String fluidName = switch (fluid) {
//$$                     case WATER -> "water";
//$$                     case LAVA -> "lava";
//$$                     case POWDER_SNOW -> "powder_snow";
//$$                     default -> "";
//$$                 };
//$$                 CustomData.update(DataComponents.CUSTOM_DATA, this.ownerStack, tag -> {
//$$                     CompoundTag sub = new CompoundTag();
//$$                     sub.putString(FLUID_KEY, fluidName);
//$$                     sub.putInt(LEVEL_KEY, storedLevel);
//$$                     tag.put(DATA_KEY, sub);
//$$                 });
//$$             }
//$$         }
//$$         if (this.afterSave != null) this.afterSave.run();
//$$     }
//$$
//$$     /** 槽位显示：水与细雪仅在满锅（3 级）显示占位；岩浆始终显示占位。 */
//$$     @Override
//$$     public ItemStack getItem(int slot) {
//$$         if (slot != 0) return ItemStack.EMPTY;
//$$         int fluid = fluid();
//$$         // 占位显示用原版物品（不注册任何自定义物品，避免未装模组的客户端在 registry sync 被踢）：
//$$         // 冰/岩浆块/雪块加本地化名称（水/岩浆/细雪），不是水桶/岩浆桶/细雪桶，也不可被取出。
//$$         if (fluid == WATER && level() >= MAX_WATER_LEVEL) return display("water", "item.quickshulker.water");
//$$         if (fluid == LAVA) return display("lava", "item.quickshulker.lava");
//$$         if (fluid == POWDER_SNOW && level() >= MAX_WATER_LEVEL) return display("powder_snow", "item.quickshulker.powder_snow");
//$$         return ItemStack.EMPTY;
//$$     }
//$$
//$$     /**
//$$      * 用原版物品作载体，但通过 minecraft:item_model 组件套上本模组资源里的平面液体模型
//$$      * （water_still / lava_still / powder_snow 贴图，与之前图标样式一致）。这样不注册任何自定义物品，
//$$      * 未装模组的客户端不会被 registry sync 影响。占位物品只是显示，不能被正常取出。
//$$      */
//$$     private static ItemStack display(String modelPath, String nameKey) {
//$$         ItemStack stack = new ItemStack(Items.PAPER);
//$$         stack.set(DataComponents.ITEM_MODEL, net.minecraft.resources.Identifier.fromNamespaceAndPath("quickshulker", modelPath));
//$$         stack.set(DataComponents.CUSTOM_NAME, Component.translatable(nameKey));
//$$         return stack;
//$$     }
//$$
//$$     @Override
//$$     public boolean isEmpty() {
//$$         return getItem(0).isEmpty();
//$$     }
//$$
//$$     @Override
//$$     public boolean canPlaceItem(int slot, ItemStack stack) {
//$$         return false;
//$$     }
//$$
//$$     // ---- ContainerData：索引 0 = 水阶段，索引 1 = 液体种类 ----
//$$     @Override
//$$     public int getCount() {
//$$         return 2;
//$$     }
//$$
//$$     @Override
//$$     public int get(int index) {
//$$         return index == 0 ? level() : fluid();
//$$     }
//$$
//$$     @Override
//$$     public void set(int index, int value) {
//$$         // 客户端副本由同步包写入；服务端的阶段只通过上面两个读取方法暴露
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 物品形式炼药锅库存（与 26.3 逻辑一致，状态存 custom_data）
package net.kyrptonaught.quickshulker.api;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public class CauldronInventory extends SimpleContainer implements ContainerData {
    public static final int NONE = 0;
    public static final int WATER = 1;
    public static final int LAVA = 2;
    public static final int POWDER_SNOW = 3;
    public static final int MAX_WATER_LEVEL = 3;
    private static final String DATA_KEY = "quickshulker:cauldron";
    private static final String FLUID_KEY = "fluid";
    private static final String LEVEL_KEY = "level";

    private final ItemStack ownerStack;
    private final Runnable afterSave;

    public CauldronInventory(ItemStack stack, Runnable afterSave) {
        super(1);
        this.ownerStack = stack;
        this.afterSave = afterSave;
    }

    public static int[] readState(ItemStack stack) {
        if (stack.isEmpty()) return new int[]{NONE, 0};
        CustomData data = stack.getComponents().get(DataComponents.CUSTOM_DATA);
        if (data == null) return new int[]{NONE, 0};
        CompoundTag tag = data.copyTag();
        Optional<CompoundTag> subOptional = tag.getCompound(DATA_KEY);
        if (subOptional.isEmpty()) return new int[]{NONE, 0};
        CompoundTag sub = subOptional.get();
        int fluid = switch (sub.getStringOr(FLUID_KEY, "")) {
            case "water" -> WATER;
            case "lava" -> LAVA;
            case "powder_snow" -> POWDER_SNOW;
            default -> NONE;
        };
        if (fluid == NONE) return new int[]{NONE, 0};
        if (fluid == WATER) return new int[]{WATER, Math.clamp(sub.getInt(LEVEL_KEY).orElse(1), 1, MAX_WATER_LEVEL)};
        if (fluid == POWDER_SNOW) return new int[]{POWDER_SNOW, MAX_WATER_LEVEL};
        return new int[]{fluid, 1};
    }

    public static boolean isWaterBottle(ItemStack stack) {
        if (!stack.is(Items.POTION)) return false;
        PotionContents contents = stack.getComponents().get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.potion().map(potion -> potion.value() == Potions.WATER.value()).orElse(false);
    }

    public static ItemStack waterBottle(int count) {
        ItemStack bottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        bottle.setCount(count);
        return bottle;
    }

    public static BlockState placedState(ItemStack stack) {
        int[] state = readState(stack);
        return switch (state[0]) {
            case WATER -> Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, state[1]);
            case LAVA -> Blocks.LAVA_CAULDRON.defaultBlockState();
            case POWDER_SNOW -> Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, state[1]);
            default -> null;
        };
    }

    public int fluid() {
        return readState(this.ownerStack)[0];
    }

    public int level() {
        return readState(this.ownerStack)[1];
    }

    public void updateState(int fluid, int level) {
        if (!this.ownerStack.isEmpty()) {
            if (fluid == NONE || level <= 0) {
                CustomData.update(DataComponents.CUSTOM_DATA, this.ownerStack, tag -> tag.remove(DATA_KEY));
            } else {
                int storedLevel = (fluid == WATER || fluid == POWDER_SNOW) ? Math.clamp(level, 1, MAX_WATER_LEVEL) : 1;
                String fluidName = switch (fluid) {
                    case WATER -> "water";
                    case LAVA -> "lava";
                    case POWDER_SNOW -> "powder_snow";
                    default -> "";
                };
                CustomData.update(DataComponents.CUSTOM_DATA, this.ownerStack, tag -> {
                    CompoundTag sub = new CompoundTag();
                    sub.putString(FLUID_KEY, fluidName);
                    sub.putInt(LEVEL_KEY, storedLevel);
                    tag.put(DATA_KEY, sub);
                });
            }
        }
        if (this.afterSave != null) this.afterSave.run();
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot != 0) return ItemStack.EMPTY;
        int fluid = fluid();
        if (fluid == WATER && level() >= MAX_WATER_LEVEL) return display("water", "item.quickshulker.water");
        if (fluid == LAVA) return display("lava", "item.quickshulker.lava");
        if (fluid == POWDER_SNOW && level() >= MAX_WATER_LEVEL) return display("powder_snow", "item.quickshulker.powder_snow");
        return ItemStack.EMPTY;
    }

    private static ItemStack display(String modelPath, String nameKey) {
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.set(DataComponents.ITEM_MODEL, net.minecraft.resources.Identifier.fromNamespaceAndPath("quickshulker", modelPath));
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(nameKey));
        return stack;
    }

    @Override
    public boolean isEmpty() {
        return getItem(0).isEmpty();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public int getCount() {
        return 2;
    }

    @Override
    public int get(int index) {
        return index == 0 ? level() : fluid();
    }

    @Override
    public void set(int index, int value) {
    }
}
//#endif
