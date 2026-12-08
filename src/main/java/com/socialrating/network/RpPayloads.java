package com.socialrating.network;

import com.socialrating.SocialRatingMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Networking Payloads for the Global RP System (v6.0.0):
 * - S2C: RpStateSyncPayload (UAH wallet, Bank deposit, Wanted Stars, Energy, Profession, Delivery/Boss status)
 * - S2C: OpenPhoneScreenPayload (opens the interactive Zero-Blur Diia/Mono Smartphone GUI!)
 * - C2S: RpActionPayload (buttons pressed in Smartphone GUI: jobs, bank, shop, taxi, courier, lawyer, TikTok!)
 */
public final class RpPayloads {
    private RpPayloads() {}

    public record RpStateSyncPayload(
            int uah,
            int bankUah,
            int wantedStars,
            int energy,
            int professionId,
            int bossesMask
    ) implements CustomPayload {
        public static final CustomPayload.Id<RpStateSyncPayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "rp_state_sync"));

        public static final PacketCodec<RegistryByteBuf, RpStateSyncPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.INTEGER, RpStateSyncPayload::uah,
                PacketCodecs.INTEGER, RpStateSyncPayload::bankUah,
                PacketCodecs.INTEGER, RpStateSyncPayload::wantedStars,
                PacketCodecs.INTEGER, RpStateSyncPayload::energy,
                PacketCodecs.INTEGER, RpStateSyncPayload::professionId,
                PacketCodecs.INTEGER, RpStateSyncPayload::bossesMask,
                RpStateSyncPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }

    public record OpenPhoneScreenPayload(
            String deliveryText,
            String cityCoordsText
    ) implements CustomPayload {
        public static final CustomPayload.Id<OpenPhoneScreenPayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "open_phone_screen"));

        public static final PacketCodec<RegistryByteBuf, OpenPhoneScreenPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, OpenPhoneScreenPayload::deliveryText,
                PacketCodecs.STRING, OpenPhoneScreenPayload::cityCoordsText,
                OpenPhoneScreenPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }

    public record RpActionPayload(
            int actionType,
            int param
    ) implements CustomPayload {
        public static final CustomPayload.Id<RpActionPayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "rp_action"));

        public static final PacketCodec<RegistryByteBuf, RpActionPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.INTEGER, RpActionPayload::actionType,
                PacketCodecs.INTEGER, RpActionPayload::param,
                RpActionPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }
}
