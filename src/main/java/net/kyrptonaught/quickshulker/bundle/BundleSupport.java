// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.bundle;
//$$
//$$ import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//$$ import net.kyrptonaught.quickshulker.api.ClientSwitches;
//$$ import net.kyrptonaught.quickshulker.api.QuickOpenableRegistry;
//$$ import net.kyrptonaught.quickshulker.config.ConfigOptions;
//$$ import net.kyrptonaught.quickshulker.network.OpenCustomScreenPacket;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.world.SimpleMenuProvider;
//$$ import net.minecraft.world.item.BundleItem;
//$$
//$$ /**
//$$  * 收纳袋快捷打开的注册（26.3+，移植自上游 MoRanpcy/quickshulker 的 Bundle 界面）。
//$$  * <p>
//$$  * 上游把自定义菜单类型 {@code quickshulker:bundle_item} 注册进了全局 {@code minecraft:menu} 注册表，
//$$  * 导致 Fabric Registry Sync 向未装本模组的客户端发送这条注册项、客户端无法识别而被踢出服务器。
//$$  * 这里不再注册任何自定义 MenuType：服务端借用原版 {@code MenuType.GENERIC_9x6} 打开菜单（只是容器 ID 的载体），
//$$  * 随后给装了本模组且已注册 {@code OpenCustomScreenPacket} 接收器的客户端发一个包，客户端把菜单和界面换成
//$$  * {@link BundleItemMenu}/{@code BundleItemScreen}；其它客户端不参与这条路径。
//$$  */
//$$ public final class BundleSupport {
//$$     private BundleSupport() {
//$$     }
//$$
//$$     /** 网络包类型注册：在 mod 初始化阶段（common 侧）调用。 */
//$$     public static void registerNetworking() {
//$$         OpenCustomScreenPacket.register();
//$$     }
//$$
//$$     /** 注册收纳袋为可快捷打开容器；仅在服务端确认对方装了我们模组且能接收自定义界面包时才走打开流程。 */
//$$     public static void registerProviders(ConfigOptions options) {
//$$         new QuickOpenableRegistry.Builder()
//$$                 .setItem(BundleItem.class)
//$$                 .canOpen(() -> options.quickBundle)
//$$                 .requiresOurClient()
//$$                 .setOpenAction((player, stack) -> {
//$$                     if (!(player instanceof ServerPlayer sp)) return;
//$$                     if (!ClientSwitches.isOurClient(sp) || !ServerPlayNetworking.canSend(sp, OpenCustomScreenPacket.TYPE)) return;
//$$                     boolean customTitle = stack.getComponents().has(DataComponents.CUSTOM_NAME);
//$$                     Component title = customTitle ? stack.getHoverName() : Component.translatable("item.minecraft.bundle");
//$$                     OpenCustomScreenPacket.send(sp, OpenCustomScreenPacket.KIND_BUNDLE, 0);
//$$                     sp.openMenu(new SimpleMenuProvider((syncId, inv, p) ->
//$$                             new BundleItemMenu(syncId, inv, new BundleContainer(stack, BundleItemMenu.CONTAINER_SIZE)), title));
//$$                 })
//$$                 .register();
//$$     }
//$$ }
//#endif


//#if MC < 26.3
// LEGACY-PORT: 1.21.11 ~ 26.2 收纳袋注册（自建 MenuType ExtraGridTypes.BUNDLE 打开）
package net.kyrptonaught.quickshulker.bundle;

import net.kyrptonaught.quickshulker.api.ClientSwitches;
import net.kyrptonaught.quickshulker.api.QuickOpenableRegistry;
import net.kyrptonaught.quickshulker.config.ConfigOptions;
import net.kyrptonaught.quickshulker.menu.ExtraGridTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.BundleItem;

public final class BundleSupport {
    private BundleSupport() {
    }

    public static void registerNetworking() {
    }

    public static void registerProviders(ConfigOptions options) {
        new QuickOpenableRegistry.Builder()
                .setItem(BundleItem.class)
                .canOpen(() -> options.quickBundle)
                .requiresOurClient()
                .setOpenAction((player, stack) -> {
                    if (!(player instanceof ServerPlayer sp)) return;
                    if (!ClientSwitches.isOurClient(sp)) return;
                    boolean customTitle = stack.getComponents().has(DataComponents.CUSTOM_NAME);
                    Component title = customTitle ? stack.getHoverName() : Component.translatable("item.minecraft.bundle");
                    sp.openMenu(new SimpleMenuProvider((syncId, inv, p) ->
                            new BundleItemMenu(ExtraGridTypes.BUNDLE, syncId, inv, new BundleContainer(stack, BundleItemMenu.CONTAINER_SIZE)), title));
                })
                .register();
    }
}
//#endif
