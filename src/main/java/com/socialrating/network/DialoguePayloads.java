package com.socialrating.network;

import com.socialrating.SocialRatingMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Interactive RPG Dialogue System Payloads (v7.0.0):
 * - S2C: OpenDialoguePayload (opens zero-blur RPG dialogue box with speaker, text & up to 4 clickable choices!)
 * - C2S: DialogueChoicePayload (sends the player's selected choice index back to the server!)
 */
public final class DialoguePayloads {
    private DialoguePayloads() {}

    public record OpenDialoguePayload(
            String dialogueId,
            String speakerName,
            int accentColor,
            String bodyText,
            String choicesPacked // Up to 4 choices separated by "|"
    ) implements CustomPayload {
        public static final CustomPayload.Id<OpenDialoguePayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "open_dialogue"));

        public static final PacketCodec<RegistryByteBuf, OpenDialoguePayload> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, OpenDialoguePayload::dialogueId,
                PacketCodecs.STRING, OpenDialoguePayload::speakerName,
                PacketCodecs.INTEGER, OpenDialoguePayload::accentColor,
                PacketCodecs.STRING, OpenDialoguePayload::bodyText,
                PacketCodecs.STRING, OpenDialoguePayload::choicesPacked,
                OpenDialoguePayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }

    public record DialogueChoicePayload(
            String dialogueId,
            int choiceIndex
    ) implements CustomPayload {
        public static final CustomPayload.Id<DialogueChoicePayload> PACKET_ID =
                new CustomPayload.Id<>(Identifier.of(SocialRatingMod.MOD_ID, "dialogue_choice"));

        public static final PacketCodec<RegistryByteBuf, DialogueChoicePayload> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, DialogueChoicePayload::dialogueId,
                PacketCodecs.INTEGER, DialogueChoicePayload::choiceIndex,
                DialogueChoicePayload::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return PACKET_ID;
        }
    }
}
