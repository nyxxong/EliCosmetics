package de.elicosmetics;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/** Welche Cosmetics ein Spieler trägt, in eine Zahl gepackt. */
public record EmotePayload(UUID player, int emote) implements CustomPacketPayload {
    public static final Type<EmotePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("elicosmetics", "emote"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EmotePayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, EmotePayload::player,
            ByteBufCodecs.VAR_INT, EmotePayload::emote,
            EmotePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
