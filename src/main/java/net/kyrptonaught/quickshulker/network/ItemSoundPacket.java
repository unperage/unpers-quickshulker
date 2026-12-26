// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.UsingSound;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.NotNull;

/**
 * Client request to play an item interaction sound for everyone nearby. The server is the one that broadcasts it,
 * after checking whether this player is allowed to broadcast at all (see {@link UsingSound}); the client playing it
 * locally would only reach the player who opened the container.
 *
 * @param soundId registry id of the sound event
 */
public record ItemSoundPacket(int soundId) implements CustomPacketPayload {

    //#if MC <= 1.20.6
    //$$ public static final ResourceLocation ITEM_SOUND = ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "item_sound");
    //#elseif MC >= 1.21.11
    public static final Identifier ITEM_SOUND = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "item_sound");
    //#else
    //$$ public static final ResourceLocation ITEM_SOUND = ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "item_sound");
    //#endif

    public static final Type<ItemSoundPacket> ITEM_SOUND_ID = new Type<>(ITEM_SOUND);

    public static final StreamCodec<FriendlyByteBuf, ItemSoundPacket> CODEC = StreamCodec.ofMember(
            (value, buf) -> buf.writeVarInt(value.soundId),
            buf -> new ItemSoundPacket(buf.readVarInt()));

    /** Registers the payload and its server-side handler; safe to call on both sides. */
    public static void registerReceivePacket() {
        PayloadTypeRegistry.playC2S().register(ItemSoundPacket.ITEM_SOUND_ID, ItemSoundPacket.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ItemSoundPacket.ITEM_SOUND_ID, (payload, context) ->
                context.server().execute(() -> {
                    ServerPlayer player = context.player();
                    if (!UsingSound.allowed(player)) return;
                    SoundEvent sound = soundById(payload.soundId());
                    if (sound == null) return;
                    // 不再让 Level.playSound 直接广播：逐个发给附近玩家（含自己），由每个客户端按自己的
                    // /uqs client UseSound <玩家> true|false 设置决定是否播放（见 PlayItemSoundPacket / ClientSoundPrefs）
                    ServerLevel level = (ServerLevel) player.level();
                    for (ServerPlayer target : level.players()) {
                        if (target == player || target.distanceToSqr(player) <= 64.0D * 64.0D) {
                            PlayItemSoundPacket.sendTo(target, payload.soundId(), player.getUUID(), player.getX(), player.getY(), player.getZ());
                        }
                    }
                }));
    }

    private static SoundEvent soundById(int id) {
        //#if MC >= 26.1
        //$$ return BuiltInRegistries.SOUND_EVENT.get(id).map(net.minecraft.core.Holder::value).orElse(null);
        //#else
        return BuiltInRegistries.SOUND_EVENT.byId(id);
        //#endif
    }

    /** Client side: ask the server to broadcast this sound. */
    @Environment(EnvType.CLIENT)
    public static void send(SoundEvent sound) {
        if (sound == null) return;
        int id = BuiltInRegistries.SOUND_EVENT.getId(sound);
        if (id < 0) return;
        ClientPlayNetworking.send(new ItemSoundPacket(id));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return ITEM_SOUND_ID;
    }
}
