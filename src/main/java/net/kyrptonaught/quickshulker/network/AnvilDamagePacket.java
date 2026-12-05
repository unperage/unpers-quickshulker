/*
 * MIT License
 *
 * Copyright (c) 2019 kyrptonaught
 * Copyright (c) 2024 Haocen2004
 * Copyright (c) 2025 MoRanpcy
 * Copyright (c) 2025 EnderPhantomWing
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package net.kyrptonaught.quickshulker.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.kyrptonaught.quickshulker.QuickShulkerMod;
import net.kyrptonaught.quickshulker.api.AnvilDamage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Told by the client that the item-form anvil it is using just broke.
 * <p>
 * The roll itself is client-side on purpose: the anvil is an inventory item, not a block, so there is no block state
 * for the server to damage. The server only applies the result - next stage, or one anvil fewer at the last stage.
 *
 * @param invIndex player inventory index of the anvil that broke
 */
public record AnvilDamagePacket(int invIndex) implements CustomPacketPayload {

    //#if MC <= 1.20.6
    //$$ public static final ResourceLocation ANVIL_DAMAGE_PACKET = ResourceLocation.tryBuild(QuickShulkerMod.MOD_ID, "anvil_damage_packet");
    //#elseif MC >= 1.21.11
    public static final Identifier ANVIL_DAMAGE_PACKET = Identifier.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "anvil_damage_packet");
    //#else
    //$$ public static final ResourceLocation ANVIL_DAMAGE_PACKET = ResourceLocation.fromNamespaceAndPath(QuickShulkerMod.MOD_ID, "anvil_damage_packet");
    //#endif

    public static final Type<AnvilDamagePacket> ANVIL_DAMAGE_PACKET_ID = new Type<>(ANVIL_DAMAGE_PACKET);

    public static final StreamCodec<FriendlyByteBuf, AnvilDamagePacket> CODEC = StreamCodec.ofMember(
            (value, buf) -> buf.writeVarInt(value.invIndex),
            buf -> new AnvilDamagePacket(buf.readVarInt()));

    public static void registerReceivePacket() {
        PayloadTypeRegistry.playC2S().register(AnvilDamagePacket.ANVIL_DAMAGE_PACKET_ID, AnvilDamagePacket.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AnvilDamagePacket.ANVIL_DAMAGE_PACKET_ID, (payload, context) ->
                context.server().execute(() -> AnvilDamage.apply(context.player(), payload.invIndex())));
    }

    @Environment(EnvType.CLIENT)
    public static void send(int invIndex) {
        ClientPlayNetworking.send(new AnvilDamagePacket(invIndex));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return ANVIL_DAMAGE_PACKET_ID;
    }
}
