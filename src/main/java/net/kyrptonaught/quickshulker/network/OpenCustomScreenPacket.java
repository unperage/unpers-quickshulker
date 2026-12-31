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
//$$ import net.minecraft.network.FriendlyByteBuf;
//$$ import net.minecraft.network.codec.StreamCodec;
//$$ import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import org.jetbrains.annotations.NotNull;
//$$
//$$ /**
//$$  * S2C：在服务端调用 {@code player.openMenu} <b>之前</b> 发出，告诉装了本模组的客户端“即将到来的原版 OpenScreen
//$$ 其实是哪种自定义界面”（收纳袋 / 第三批虚拟网格 / 堆肥桶 / 炼药锅）。
//$$  * <p>
//$$  * 客户端在客户端包监听器的 {@code handleOpenScreen} HEAD 里（{@code CustomScreenOpener.tryOpen}）拦截这次
//$$  * OpenScreen，直接用自定义菜单与界面替代，取消原版处理。这样服务端随 OpenScreen 之后立即发送的
//$$  * 初始槽位/数据同步包会落到正确的自定义菜单上（之前先由原版临时菜单接包、客户端再换菜单，
//$$  * 导致重开界面时物品不显示、或数据槽索引错位）。
//$$  * 服务端菜单载体用原版 {@code GENERIC_9x3}/{@code GENERIC_9x6}，不注册任何自定义 MenuType，
//$$  * 因此未装本模组的客户端不会被 Fabric registry sync 踢掉。
//$$  */
//$$ public record OpenCustomScreenPacket(int kind, int layout) implements CustomPacketPayload {
//$$     public static final int KIND_BUNDLE = 0;
//$$     public static final int KIND_EXTRA_GRID = 1;
//$$     public static final int KIND_COMPOSTER = 2;
//$$     public static final int KIND_CAULDRON = 3;
//$$     public static final Identifier PACKET_ID = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "open_custom_screen");
//$$     public static final Type<OpenCustomScreenPacket> TYPE = new Type<>(PACKET_ID);
//$$
//$$     public static final StreamCodec<FriendlyByteBuf, OpenCustomScreenPacket> CODEC = StreamCodec.ofMember(
//$$             (value, buf) -> {
//$$                 buf.writeVarInt(value.kind);
//$$                 buf.writeVarInt(value.layout);
//$$             },
//$$             buf -> new OpenCustomScreenPacket(buf.readVarInt(), buf.readVarInt()));
//$$
//$$     public static void register() {
//$$         PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
//$$     }
//$$
//$$     /** 必须在 {@code player.openMenu(...)} 之前调用。 */
//$$     public static void send(ServerPlayer player, int kind, int layout) {
//$$         ServerPlayNetworking.send(player, new OpenCustomScreenPacket(kind, layout));
//$$     }
//$$
//$$     @Environment(EnvType.CLIENT)
//$$     public static void registerClientReceiver() {
//$$         // 直接在收包线程记下待接管信息（只写静态字段），保证它先于紧随其后的 OpenScreen 处理生效；不要投递到主线程队列末尾。
//$$         ClientPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
//$$                 CustomScreenOpener.receive(payload.kind(), payload.layout()));
//$$     }
//$$
//$$     @Override
//$$     public @NotNull Type<? extends CustomPacketPayload> type() {
//$$         return TYPE;
//$$     }
//$$ }
//#endif
