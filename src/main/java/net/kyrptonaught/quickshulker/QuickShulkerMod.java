// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.kyrptonaught.kyrptconfig.config.ConfigManager;
import net.kyrptonaught.quickshulker.api.*;
import net.kyrptonaught.quickshulker.compat.ModIds;
import net.kyrptonaught.quickshulker.compat.ModUtils;
import net.kyrptonaught.quickshulker.compat.reinfshulker.ReinfshulkerOpenableRegistry;
import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.kyrptonaught.quickshulker.config.ExtraContainers;
import net.kyrptonaught.quickshulker.command.QuickShulkerCommand;
import net.kyrptonaught.quickshulker.client.ClientUtil;
import net.kyrptonaught.quickshulker.event.EventListeners;
import net.kyrptonaught.quickshulker.api.MenuFactory;
import net.kyrptonaught.quickshulker.api.RegisterQuickShulker;
import net.kyrptonaught.quickshulker.network.CloseAllPacket;
import net.kyrptonaught.quickshulker.network.EnderChestS2CSyncPacket;
import net.kyrptonaught.quickshulker.network.OpenInventoryPacket;
import net.kyrptonaught.quickshulker.network.OpenShulkerPacket;
import net.kyrptonaught.quickshulker.network.OpenShulkerPacketV1;
import net.kyrptonaught.quickshulker.network.QuickBundlePacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.block.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
//#if MC >= 1.21.2
import net.minecraft.world.InteractionResult;
//#else
//$$ import net.minecraft.world.InteractionResultHolder;
//#endif
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuickShulkerMod implements ModInitializer, RegisterQuickShulker {

    public static final String MOD_ID = "quickshulker";
    public static ConfigManager.SingleConfigManager config = new ConfigManager.SingleConfigManager(MOD_ID, new ConfigOptions());
    public static double lastMouseX, lastMouseY;
    /** Player-inventory index of the slot the cursor was on when the last quick-open was triggered, or -1. */
    public static int lastCursorSlot = -1;
    /**
     * Where inside that slot the cursor sat, in GUI-scaled units (0..16 across the cell). Kept so the next
     * screen restores the same relative spot instead of snapping the pointer to the slot centre.
     */
    public static double lastCursorOffsetX, lastCursorOffsetY;
    public static Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ConfigOptions getConfig() {
        return (ConfigOptions) config.getConfig();
    }

    @Override
    public void onInitialize() {
        config.load();
        ServerRules.init(LOGGER);
        // Kept in a separate class on purpose - see QuickShulkerBootstrap for why the lambda count here matters.
        QuickShulkerBootstrap.registerNetworking();
        QuickShulkerBootstrap.registerCommands();
        // Both shapes stay registered: a client on an older build sends the one-field packet under the
        // original channel, and decoding it with the newer codec would kick that player off the server.
        OpenShulkerPacketV1.registerReceivePacket();
        OpenShulkerPacket.registerReceivePacket();
        QuickBundlePacket.registerReceivePacket();
        CloseAllPacket.registerReceivePacket();
        EventListeners.registerEventListeners();
        LOGGER.info("Unper's QuickShulker is loaded.");

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            // 带玩家判断：仅创造模式可用的容器（额外容器）在生存模式下不可打开
            boolean openable = Util.isOpenableItem(player, stack);
            boolean inHand = Util.canOpenInHand(stack);
            // Shortcut 2 is a real binding (right mouse button by default). This callback only ever fires for the
            // right button, so right-click opening follows the binding; any other binding is polled on the client tick.
            boolean shortcut2IsRightClick = "key.mouse.right".equals(QuickShulkerMod.getConfig().keybinding2)
                    || "key.mouse.right".equals(QuickShulkerMod.getConfig().keybinding);
            {
                // TEMPORARY 诊断：右键经过 UseItemCallback 时打印判定输入
                QuickShulkerData dbgData = QuickOpenableRegistry.getQuickieRaw(stack.getItem());
                if (dbgData != null && dbgData.placementFirst) {
                    QuickShulkerMod.LOGGER.info("[QS-PLACE] UseItemCallback side={} item={} openable={} inHand={} shortcut2Right={} creative={} carrying={}",
                            world.isClientSide() ? "client" : "server", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()),
                            openable, inHand, shortcut2IsRightClick, player.isCreative(), QuickShulkerMod.getConfig().keybinding + "/" + QuickShulkerMod.getConfig().keybinding2);
                }
            }
            if (shortcut2IsRightClick && openable && inHand) {
                // 放置优先：运输船/矿车这类实体容器，准星对着可放置目标（方块/水面、铁轨）时交给原版执行放置，
                // 不打开界面也不播音效。客户端与服务端各自按同一几何判定，服务端收到 use 包时同样放行。
                if (Util.vanillaPlacementAvailable(player, stack)) {
                    //#if MC >= 1.21.2
                    return InteractionResult.PASS;
                    //#else
                    //$$ return InteractionResultHolder.pass(stack);
                    //#endif
                }
                if (world.isClientSide()) {
                    ClientUtil.requestOpenSound(stack);
                    // The client has to agree with the server, otherwise it runs vanilla's "use item" for the same
                    // click and predicts placing the block while the server is opening a menu. Returning SUCCESS
                    // keeps the two sides on the same path; the menu itself still arrives from the server.
                    //#if MC >= 1.21.2
                    return InteractionResult.SUCCESS;
                    //#else
                    //$$ return InteractionResultHolder.success(stack);
                    //#endif
                }
                if (hand == InteractionHand.MAIN_HAND)
                    //#if MC >= 1.21.5
                    Util.openItem(player, 0, player.getInventory().getSelectedSlot(), true, false);
                    //#else
                    //$$ Util.openItem(player, 0, player.getInventory().selected, true, false);
                    //#endif
                else Util.openItem(player, 0, Inventory.SLOT_OFFHAND, true, false);

                //#if MC >= 1.21.2
                return InteractionResult.SUCCESS_SERVER;
                //#else
                //$$ return InteractionResultHolder.success(stack);
                //#endif
            }
            // A container the player turned off in their own settings: swallow the click on the client so vanilla
            // never sends the use-item packet. Without this the server - reading its own config - would still open
            // the menu, which is exactly how a disabled item kept opening.
            if (world.isClientSide() && shortcut2IsRightClick && !openable
                    && QuickOpenableRegistry.getQuickieRaw(stack.getItem()) != null
                    // 仅创造模式的容器在生存模式下不算“被关掉”，不能吞右键：要让箱子等物品照常放置/使用
                    && !Util.creativeOnlyBlocked(player, stack)) {
                //#if MC >= 1.21.2
                return InteractionResult.SUCCESS;
                //#else
                //$$ return InteractionResultHolder.success(stack);
                //#endif
            }
            //#if MC >= 1.21.2
            return InteractionResult.PASS;
            //#else
            //$$ return InteractionResultHolder.pass(stack);
            //#endif
        });

        PayloadTypeRegistry.playS2C().register(OpenInventoryPacket.OPEN_INV_ID, OpenInventoryPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(EnderChestS2CSyncPacket.S2CEChestContentPacket.S2C_ECHEST_CONTENT_PACKET_ID, EnderChestS2CSyncPacket.S2CEChestContentPacket.CODEC);
        PayloadTypeRegistry.playS2C().register(EnderChestS2CSyncPacket.S2CEChestSlotPacket.S2C_ECHEST_SLOT_PACKET_ID, EnderChestS2CSyncPacket.S2CEChestSlotPacket.CODEC);

        FabricLoader.getInstance().getEntrypoints(MOD_ID, RegisterQuickShulker.class).forEach(RegisterQuickShulker::registerProviders);
    }

    private static ContainerLevelAccess createAccess(Player player) {
        //#if MC >= 1.21.6
        return ContainerLevelAccess.create(player.level(), player.blockPosition());
        //#else
        //$$ return ContainerLevelAccess.create(player.getCommandSenderWorld(), player.blockPosition());
        //#endif
    }

    /**
     * Always registers, with the config switch attached as a live predicate. Dropping the registration when the
     * switch was off at launch meant the item stayed openable (or stayed dead) until a restart, because the registry
     * is only filled once.
     */
    private void registerMenuBlock(java.util.function.BooleanSupplier enabled, Block block, Component title, MenuFactory factory) {
        registerMenuBlock(enabled, block, title, factory, QuickShulkerMod::createAccess);
    }

    /**
     * @param access where the menu points for block lookups. The anvil passes {@link #createItemFormAccess} because its
     *               break roll is client-side - there is no block, the anvil is an item.
     */
    private void registerMenuBlock(java.util.function.BooleanSupplier enabled, Block block, Component title, MenuFactory factory,
                                   java.util.function.Function<Player, ContainerLevelAccess> access) {
        ServerRules.register(block, block.asItem());
        new QuickOpenableRegistry.Builder()
                .setItem(block.getClass())
                .ignoreSingleStackCheck(true)
                .canOpen(enabled)
                .setOpenAction((player, stack) ->
                        player.openMenu(new SimpleMenuProvider((i, playerInventory, playerEntity) ->
                                factory.create(i, playerInventory, access.apply(playerEntity)), title)))
                .register();
    }

    /**
     * A position no block can ever occupy, used by the item-form anvil menu.
     * <p>
     * The menu needs a level access that runs its consumers but never matches a block:
     * <ul>
     *   <li>{@code stillValid()} asks {@code !isValidBlock(state)}, which is true for the void air this position reads;</li>
     *   <li>the break check inside {@code onTake()} asks {@code state.is(ANVIL)}, which is false here, so vanilla never
     *       damages whatever the player is standing on;</li>
     *   <li>{@code removed()} runs {@code clearContainer(inputSlots)}, which is what returns the items left in the input
     *       slots - a null access skips it and the items are destroyed, which is exactly what happened when the menu
     *       used {@code ContainerLevelAccess.NULL}.</li>
     * </ul>
     * Pointing at the player's feet instead made both checks depend on the block under them: standing on an anvil
     * closed the menu immediately and damaged that block on a take.
     */
    private static ContainerLevelAccess createItemFormAccess(Player player) {
        //#if MC >= 1.21.6
        return ContainerLevelAccess.create(player.level(), ITEM_FORM_PROBE);
        //#else
        //$$ return ContainerLevelAccess.create(player.getCommandSenderWorld(), ITEM_FORM_PROBE);
        //#endif
    }

    private static final net.minecraft.core.BlockPos ITEM_FORM_PROBE =
            new net.minecraft.core.BlockPos(0, Integer.MIN_VALUE, 0);

    @Override
    public void registerProviders() {
        if (getConfig().quickShulkerBox) {
            ServerRules.register(Blocks.SHULKER_BOX, Items.SHULKER_BOX);
            new QuickOpenableRegistry.Builder()
                    .setItem(ShulkerBoxBlock.class)
                    .supportsBundleing(true)
                    .getSound((stack, isOpenSound) -> isOpenSound ? SoundEvents.SHULKER_BOX_OPEN : SoundEvents.SHULKER_BOX_CLOSE)
                    .setOpenAction(((player, stack) ->
                            player.openMenu(new SimpleMenuProvider((i, playerInventory, playerEntity) ->
                                    new ShulkerBoxMenu(i, player.getInventory(), new ItemStackInventory(stack, 27)),
                                    stack.getComponents().has(DataComponents.CUSTOM_NAME) ? stack.getHoverName() : Component.translatable("container.shulkerBox")))))
                    .register();
        }

        if (getConfig().quickEChest) {
            ServerRules.register(Blocks.ENDER_CHEST, Items.ENDER_CHEST);
            new QuickOpenableRegistry.Builder(new QuickShulkerData.QuickEnderData())
                    .setItem(EnderChestBlock.class)
                    .supportsBundleing(true)
                    .getSound((stack, isOpenSound) -> isOpenSound ? SoundEvents.ENDER_CHEST_OPEN : SoundEvents.ENDER_CHEST_CLOSE)
                    .ignoreSingleStackCheck(true)
                    .setOpenAction(((player, stack) ->
                            player.openMenu(new SimpleMenuProvider((i, playerInventory, playerEntity) ->
                                    ChestMenu.threeRows(i, playerInventory, player.getEnderChestInventory()), Component.translatable("container.enderchest")))))
                    .register();
        }

        registerMenuBlock(() -> getConfig().quickCraftingTables,  Blocks.CRAFTING_TABLE,
                Component.translatable("container.crafting"),           CraftingMenu::new);
        registerMenuBlock(() -> getConfig().quickStonecutter,     Blocks.STONECUTTER,
                Component.translatable("container.stonecutter"),        StonecutterMenu::new);
        // Item-form anvil: breaks client-side, server only applies the result. The access still has to run its
        // consumers (see createItemFormAccess) or the input slots are destroyed when the menu closes.
        registerMenuBlock(() -> getConfig().quickAnvil,       Blocks.ANVIL,
                Component.translatable("container.repair"),             AnvilMenu::new, QuickShulkerMod::createItemFormAccess);
        // Chipped and damaged anvils are separate items (not block states), so /uqs has to know all three or
        // "all" silently misses two of them. They share AnvilBlock, so item lookup already resolves them to the
        // same openable entry; this only adds their ids to the server's allow list.
        ServerRules.register(Blocks.CHIPPED_ANVIL, Items.CHIPPED_ANVIL);
        ServerRules.register(Blocks.DAMAGED_ANVIL, Items.DAMAGED_ANVIL);

        registerMenuBlock(() -> getConfig().quickGrindstone,      Blocks.GRINDSTONE,
                Component.translatable("container.grindstone_title"),   GrindstoneMenu::new);
        registerMenuBlock(() -> getConfig().quickSmithingTable,   Blocks.SMITHING_TABLE,
                Component.translatable("container.upgrade"),            SmithingMenu::new);
        registerMenuBlock(() -> getConfig().quickLoom,            Blocks.LOOM,
                Component.translatable("container.loom"),               LoomMenu::new);
        registerMenuBlock(() -> getConfig().quickCartographyTable, Blocks.CARTOGRAPHY_TABLE,
                Component.translatable("container.cartography_table"),  (i, inv, access) -> new CartographyTableMenu(i, inv));
        // 额外容器（第一批：箱子/陷阱箱/漏斗/投掷器/发射器/木桶）：只有 /uqs UnperGG 触发过才注册；全部仅创造模式可用
        ExtraContainers.registerProviders(getConfig());
        // Runs last so every provider is already registered: catches the dyed shulker boxes, the two extra anvil
        // items, and anything a compatible mod registered under an existing block class.
        ServerRules.scanRegistry();

        //#if MC < 26.1
        if (ModUtils.isModLoad(ModIds.reinfshulker) && QuickShulkerMod.getConfig().quickShulkerBox) {
            ReinfshulkerOpenableRegistry.registerProviders();
        }
        //#endif
    }

}
