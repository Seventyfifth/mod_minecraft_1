package com.socialrating.network;

import com.socialrating.SocialRatingMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * Networking payloads for the visual 3-reel Casino "Три Сімки" Slot Machine GUI!
 */
public final class SlotPayloads {
    private SlotPayloads() {}

    // S2C: Tells client to open the visual SlotMachineScreen for this block position
    public record OpenSlotScreenPayload(BlockPos pos) implements CustomPayload {
        public static final CustomPayload.Id<OpenSlotScreenPayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "open_slot_screen"));

        public static final PacketCodec<RegistryByteBuf, OpenSlotScreenPayload> CODEC = PacketCodec.tuple(
                BlockPos.PACKET_CODEC, OpenSlotScreenPayload::pos,
                OpenSlotScreenPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }

    // C2S: Player clicked the SPIN button in the Casino GUI
    public record SpinSlotRequestPayload(BlockPos pos) implements CustomPayload {
        public static final CustomPayload.Id<SpinSlotRequestPayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "spin_slot_req"));

        public static final PacketCodec<RegistryByteBuf, SpinSlotRequestPayload> CODEC = PacketCodec.tuple(
                BlockPos.PACKET_CODEC, SpinSlotRequestPayload::pos,
                SpinSlotRequestPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }

    // S2C: Server sends the 3 reel outcomes (0..5) + outcome banner text + tier (0=err, 1=loss, 2=win, 3=jackpot)
    public record SlotSpinResultPayload(int reel1, int reel2, int reel3, int tier, String message) implements CustomPayload {
        public static final CustomPayload.Id<SlotSpinResultPayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "slot_spin_res"));

        public static final PacketCodec<RegistryByteBuf, SlotSpinResultPayload> CODEC = PacketCodec.tuple(
                PacketCodecs.INTEGER, SlotSpinResultPayload::reel1,
                PacketCodecs.INTEGER, SlotSpinResultPayload::reel2,
                PacketCodecs.INTEGER, SlotSpinResultPayload::reel3,
                PacketCodecs.INTEGER, SlotSpinResultPayload::tier,
                PacketCodecs.STRING, SlotSpinResultPayload::message,
                SlotSpinResultPayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }
}
