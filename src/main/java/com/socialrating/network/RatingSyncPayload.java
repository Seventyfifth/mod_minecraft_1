package com.socialrating.network;

import com.socialrating.SocialRatingMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record RatingSyncPayload(int rating, int delta, String reason, int animId, String activeLaw, String activeQuest) implements CustomPayload {
    public static final CustomPayload.Id<RatingSyncPayload> PACKET_ID =
            new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "rating_sync"));

    public static final PacketCodec<RegistryByteBuf, RatingSyncPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, RatingSyncPayload::rating,
            PacketCodecs.INTEGER, RatingSyncPayload::delta,
            PacketCodecs.STRING, RatingSyncPayload::reason,
            PacketCodecs.INTEGER, RatingSyncPayload::animId,
            PacketCodecs.STRING, RatingSyncPayload::activeLaw,
            PacketCodecs.STRING, RatingSyncPayload::activeQuest,
            RatingSyncPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return PACKET_ID;
    }
}
