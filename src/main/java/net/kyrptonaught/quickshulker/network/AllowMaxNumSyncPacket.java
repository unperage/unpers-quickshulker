// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.AllowMaxNum;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Carries the hand-open stack limit to the client, which is the side that runs the check.
 *
 * @param allowMaxNum -1 for the default rule (single item only), otherwise the largest stack that may be opened
 */
public record AllowMaxNumSyncPacket(int allowMaxNum) implements CustomPacketPayload {

    //#if MC <= 1.20.6
    //$$ public static final ResourceLocation ALLOW_MAX_NUM_SYNC = ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "allow_max_num_sync");
    //#elseif MC >= 1.21.11
    public static final Identifier ALLOW_MAX_NUM_SYNC = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "allow_max_num_sync");
    //#else
    //$$ public static final ResourceLocation ALLOW_MAX_NUM_SYNC = ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "allow_max_num_sync");
    //#endif

    public static final Type<AllowMaxNumSyncPacket> ALLOW_MAX_NUM_SYNC_ID = new Type<>(ALLOW_MAX_NUM_SYNC);

    public static final StreamCodec<FriendlyByteBuf, AllowMaxNumSyncPacket> CODEC = StreamCodec.ofMember(
            (value, buf) -> buf.writeVarInt(value.allowMaxNum),
            buf -> new AllowMaxNumSyncPacket(buf.readVarInt()));

    public static void register() {
        PayloadTypeRegistry.playS2C().register(AllowMaxNumSyncPacket.ALLOW_MAX_NUM_SYNC_ID, AllowMaxNumSyncPacket.CODEC);
    }

    @Environment(EnvType.CLIENT)
    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(AllowMaxNumSyncPacket.ALLOW_MAX_NUM_SYNC_ID, (payload, context) ->
                context.client().execute(() -> AllowMaxNum.setClient(payload.allowMaxNum())));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return ALLOW_MAX_NUM_SYNC_ID;
    }
}
