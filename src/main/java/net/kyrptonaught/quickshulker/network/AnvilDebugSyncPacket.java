// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.client.AnvilDamageClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Carries the anvil break chance override to the client, which is the side that rolls it.
 *
 * @param anvilBreakPercent -1 for vanilla's 0.12, otherwise 0..100
 */
public record AnvilDebugSyncPacket(int anvilBreakPercent) implements CustomPacketPayload {

    //#if MC <= 1.20.6
    //$$ public static final ResourceLocation ANVIL_DEBUG_SYNC = ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "anvil_debug_sync");
    //#elseif MC >= 1.21.11
    public static final Identifier ANVIL_DEBUG_SYNC = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "anvil_debug_sync");
    //#else
    //$$ public static final ResourceLocation ANVIL_DEBUG_SYNC = ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "anvil_debug_sync");
    //#endif

    public static final Type<AnvilDebugSyncPacket> ANVIL_DEBUG_SYNC_ID = new Type<>(ANVIL_DEBUG_SYNC);

    public static final StreamCodec<FriendlyByteBuf, AnvilDebugSyncPacket> CODEC = StreamCodec.ofMember(
            (value, buf) -> buf.writeVarInt(value.anvilBreakPercent),
            buf -> new AnvilDebugSyncPacket(buf.readVarInt()));

    public static void register() {
        PayloadTypeRegistry.playS2C().register(AnvilDebugSyncPacket.ANVIL_DEBUG_SYNC_ID, AnvilDebugSyncPacket.CODEC);
    }

    @Environment(EnvType.CLIENT)
    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(AnvilDebugSyncPacket.ANVIL_DEBUG_SYNC_ID, (payload, context) ->
                context.client().execute(() -> AnvilDamageClient.setBreakPercent(payload.anvilBreakPercent())));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return ANVIL_DEBUG_SYNC_ID;
    }
}
