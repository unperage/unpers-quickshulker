// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 26.3
//$$ package net.kyrptonaught.quickshulker.bundle;
//$$
//$$ import net.fabricmc.api.EnvType;
//$$ import net.fabricmc.api.Environment;
//$$ import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//$$ import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//$$ import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.kyrptonaught.quickshulker.client.BundleScreenOpener;
//$$ import net.minecraft.network.FriendlyByteBuf;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.network.codec.StreamCodec;
//$$ import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import org.jetbrains.annotations.NotNull;
//$$
//$$ /**
//$$  * S2C：服务端用原版 {@code GENERIC_9x6} 菜单打开收纳袋之后，立刻发这个包告诉“装了本模组的客户端”
//$$  * 把当前菜单/界面换成真正的收纳袋菜单（{@link BundleItemMenu} + BundleItemScreen）。
//$$  * 纯原版或未装本模组的客户端永远不会收到这个包，也不需要认识任何自定义 MenuType，
//$$  * 因此不会再出现“Registry entry (quickshulker:bundle_item) is missing from local registry (minecraft:menu)”的进服失败。
//$$  */
//$$ public record BundleOpenPacket(int containerId, String title, boolean customTitle) implements CustomPacketPayload {
//$$     public static final Identifier PACKET_ID = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "open_bundle_screen");
//$$     public static final Type<BundleOpenPacket> TYPE = new Type<>(PACKET_ID);
//$$
//$$     public static final StreamCodec<FriendlyByteBuf, BundleOpenPacket> CODEC = StreamCodec.ofMember(
//$$             (value, buf) -> {
//$$                 buf.writeVarInt(value.containerId);
//$$                 buf.writeUtf(value.title);
//$$                 buf.writeBoolean(value.customTitle);
//$$             },
//$$             buf -> new BundleOpenPacket(buf.readVarInt(), buf.readUtf(), buf.readBoolean()));
//$$
//$$     public static void register() {
//$$         PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
//$$     }
//$$
//$$     public static void send(ServerPlayer player, int containerId, String title, boolean customTitle) {
//$$         ServerPlayNetworking.send(player, new BundleOpenPacket(containerId, title, customTitle));
//$$     }
//$$
//$$     @Environment(EnvType.CLIENT)
//$$     public static void registerClientReceiver() {
//$$         ClientPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
//$$                 context.client().execute(() -> {
//$$                     Component title = payload.customTitle()
//$$                             ? Component.literal(payload.title())
//$$                             : Component.translatable(payload.title());
//$$                     BundleScreenOpener.request(payload.containerId(), title);
//$$                 }));
//$$     }
//$$
//$$     @Override
//$$     public @NotNull Type<? extends CustomPacketPayload> type() {
//$$         return TYPE;
//$$     }
//$$ }
//#endif
