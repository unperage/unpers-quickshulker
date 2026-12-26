// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.client.ClientSoundPrefs;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#if MC >= 1.21.11
import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * S2C: one player's item interaction sound, addressed to a single receiving client.
 * <p>
 * The server no longer lets {@code Level.playSound} broadcast the sound to everyone: each nearby client gets this
 * packet with the source player's UUID and decides on its own whether to play it. That per-player decision is the
 * client command {@code /uqs client UseSound <player> true|false} (see {@link ClientSoundPrefs}): false means this
 * client does not accept (does not play) that player's item interaction sounds.
 */
public record PlayItemSoundPacket(int soundId, UUID source, double x, double y, double z) implements CustomPacketPayload {

    //#if MC <= 1.20.6
    //$$ public static final ResourceLocation PLAY_ITEM_SOUND = ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "play_item_sound");
    //#elseif MC >= 1.21.11
    public static final Identifier PLAY_ITEM_SOUND = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "play_item_sound");
    //#else
    //$$ public static final ResourceLocation PLAY_ITEM_SOUND = ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "play_item_sound");
    //#endif

    public static final Type<PlayItemSoundPacket> PLAY_ITEM_SOUND_ID = new Type<>(PLAY_ITEM_SOUND);

    public static final StreamCodec<FriendlyByteBuf, PlayItemSoundPacket> CODEC = StreamCodec.ofMember(
            (value, buf) -> {
                buf.writeVarInt(value.soundId);
                buf.writeUUID(value.source);
                buf.writeDouble(value.x);
                buf.writeDouble(value.y);
                buf.writeDouble(value.z);
            },
            buf -> new PlayItemSoundPacket(buf.readVarInt(), buf.readUUID(), buf.readDouble(), buf.readDouble(), buf.readDouble()));

    /** Common side: registers the payload type. */
    public static void register() {
        PayloadTypeRegistry.playS2C().register(PlayItemSoundPacket.PLAY_ITEM_SOUND_ID, PlayItemSoundPacket.CODEC);
    }

    /** Client side: plays the sound only when this client accepts the source player. */
    @Environment(EnvType.CLIENT)
    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(PlayItemSoundPacket.PLAY_ITEM_SOUND_ID, (payload, context) ->
                context.client().execute(() -> {
                    Minecraft client = context.client();
                    if (client.player == null || client.level == null) return;
                    // 本客户端是否接受该玩家的物品交互音效：/uqs client UseSound <玩家> true|false
                    if (!ClientSoundPrefs.accepts(payload.source())) return;
                    SoundEvent sound = soundById(payload.soundId());
                    if (sound == null) return;
                    client.level.playLocalSound(payload.x(), payload.y(), payload.z(), sound, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                }));
    }

    public static void sendTo(ServerPlayer target, int soundId, UUID source, double x, double y, double z) {
        ServerPlayNetworking.send(target, new PlayItemSoundPacket(soundId, source, x, y, z));
    }

    private static SoundEvent soundById(int id) {
        //#if MC >= 26.1
        //$$ return BuiltInRegistries.SOUND_EVENT.get(id).map(net.minecraft.core.Holder::value).orElse(null);
        //#else
        return BuiltInRegistries.SOUND_EVENT.byId(id);
        //#endif
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return PLAY_ITEM_SOUND_ID;
    }
}
