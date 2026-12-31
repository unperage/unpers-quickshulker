// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.network;
//$$
//$$ import net.fabricmc.api.EnvType;
//$$ import net.fabricmc.api.Environment;
//$$ import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//$$ import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//$$ import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.kyrptonaught.quickshulker.client.CustomScreenOpener;
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.network.FriendlyByteBuf;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.network.codec.StreamCodec;
//$$ import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.world.item.ItemStack;
//$$ import org.jetbrains.annotations.NotNull;
//$$
//$$ /**
//$$  * S2C：服务端用原版菜单类型（{@code GENERIC_9x3}/{@code GENERIC_9x6}，纯载体，不注册任何自定义 MenuType，
//$$ 避免 Fabric registry sync 因 {@code minecraft:menu} 多出条目而踢掉未装本模组的客户端）打开菜单后，
//$$ 立刻发这个包告诉装了本模组的客户端把当前菜单/界面换成对应的自定义菜单与界面：
//$$ {@code bundle}、{@code extra_grid}（布局按 {@code ExtraGridLayout} 序号）、{@code composter}、{@code cauldron}。
//$$ 未装本模组或纯原版的客户端永远不会收到这种打开流程。
//$$  */
//$$ public record OpenCustomScreenPacket(int containerId, int kind, int layout, String title, boolean customTitle) implements CustomPacketPayload {
//$$     public static final int KIND_BUNDLE = 0;
//$$     public static final int KIND_EXTRA_GRID = 1;
//$$     public static final int KIND_COMPOSTER = 2;
//$$     public static final int KIND_CAULDRON = 3;
//$$     public static final Identifier PACKET_ID = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "open_custom_screen");
//$$     public static final Type<OpenCustomScreenPacket> TYPE = new Type<>(PACKET_ID);
//$$
//$$     public static final StreamCodec<FriendlyByteBuf, OpenCustomScreenPacket> CODEC = StreamCodec.ofMember(
//$$             (value, buf) -> {
//$$                 buf.writeVarInt(value.containerId);
//$$                 buf.writeByte(value.kind);
//$$                 buf.writeByte(value.layout);
//$$                 buf.writeUtf(value.title);
//$$                 buf.writeBoolean(value.customTitle);
//$$             },
//$$             buf -> new OpenCustomScreenPacket(buf.readVarInt(), buf.readByte(), buf.readByte(), buf.readUtf(), buf.readBoolean()));
//$$
//$$     public static void register() {
//$$         PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
//$$     }
//$$
//$$     /** 触发打开时用：默认名字发物品/方块的翻译键，玩家自定义过名字才发字面文本。 */
//$$     public static void sendStack(ServerPlayer player, int containerId, int kind, int layout, ItemStack stack) {
//$$         boolean custom = stack.getComponents().has(DataComponents.CUSTOM_NAME);
//$$         String title = custom ? stack.getHoverName().getString() : stack.getItem().getDescriptionId();
//$$         ServerPlayNetworking.send(player, new OpenCustomScreenPacket(containerId, kind, layout, title, custom));
//$$     }
//$$
//$$     @Environment(EnvType.CLIENT)
//$$     public static void registerClientReceiver() {
//$$         ClientPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
//$$                 context.client().execute(() -> {
//$$                     Component title = payload.customTitle()
//$$                             ? Component.literal(payload.title())
//$$                             : Component.translatable(payload.title());
//$$                     CustomScreenOpener.request(payload.containerId(), payload.kind(), payload.layout(), title);
//$$                 }));
//$$     }
//$$
//$$     @Override
//$$     public @NotNull Type<? extends CustomPacketPayload> type() {
//$$         return TYPE;
//$$     }
//$$ }
//#endif
