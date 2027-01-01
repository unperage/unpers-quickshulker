// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

//#if MC >= 1.21.11
//$$ package net.kyrptonaught.quickshulker.network;
//$$
//$$ import net.fabricmc.api.EnvType;
//$$ import net.fabricmc.api.Environment;
//$$ import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//$$ import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//$$ import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//$$ import net.kyrptonaught.quickshulker.QuickShulkerMod;
//$$ import net.kyrptonaught.quickshulker.client.ItemJukeboxSoundPlayer;
//$$ import net.minecraft.client.Minecraft;
//$$ import net.minecraft.network.FriendlyByteBuf;
//$$ import net.minecraft.network.codec.StreamCodec;
//$$ import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//$$ import net.minecraft.resources.Identifier;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.world.entity.Entity;
//$$ import org.jetbrains.annotations.NotNull;
//$$
//$$ /**
//$$  * S2C：物品形式唱片机开始 / 停止播放。开始包带音源实体 id（跟随该玩家移动）与曲目音效的 Identifier；
//$$  * 停止包只带实体 id。
//$$  */
//$$ public record ItemJukeboxPacket(int entityId, boolean stop, String soundId) implements CustomPacketPayload {
//$$     public static final Identifier PACKET_ID = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "item_jukebox");
//$$     public static final Type<ItemJukeboxPacket> TYPE = new Type<>(PACKET_ID);
//$$
//$$     public static final StreamCodec<FriendlyByteBuf, ItemJukeboxPacket> CODEC = StreamCodec.ofMember(
//$$             (value, buf) -> {
//$$                 buf.writeVarInt(value.entityId);
//$$                 buf.writeBoolean(value.stop);
//$$                 buf.writeUtf(value.soundId);
//$$             },
//$$             buf -> new ItemJukeboxPacket(buf.readVarInt(), buf.readBoolean(), buf.readUtf()));
//$$
//$$     public static void register() {
//$$         PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
//$$     }
//$$
//$$     @Environment(EnvType.CLIENT)
//$$     public static void registerClientReceiver() {
//$$         ClientPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
//$$                 context.client().execute(() -> {
//$$                     Minecraft client = context.client();
//$$                     if (client.level == null) return;
//$$                     if (payload.stop()) {
//$$                         ItemJukeboxSoundPlayer.stop(payload.entityId());
//$$                         return;
//$$                     }
//$$                     Entity follower = client.level.getEntity(payload.entityId());
//$$                     if (follower == null) return;
//$$                     Identifier soundId = Identifier.tryParse(payload.soundId());
//$$                     if (soundId == null) return;
//$$                     ItemJukeboxSoundPlayer.play(payload.entityId(), soundId, follower);
//$$                 }));
//$$     }
//$$
//$$     public static void sendStart(ServerPlayer target, int entityId, Identifier soundId) {
//$$         ServerPlayNetworking.send(target, new ItemJukeboxPacket(entityId, false, soundId.toString()));
//$$     }
//$$
//$$     public static void sendStop(ServerPlayer target, int entityId) {
//$$         ServerPlayNetworking.send(target, new ItemJukeboxPacket(entityId, true, ""));
//$$     }
//$$
//$$     @Override
//$$     public @NotNull Type<? extends CustomPacketPayload> type() {
//$$         return TYPE;
//$$     }
//$$ }
//#endif
