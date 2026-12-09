package com.socialrating.net;

import com.socialrating.SocialRatingMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Two generic payloads carry every message: a type string plus an NBT compound.
 * Server handlers are registered by type with {@link #on(String, BiConsumer)}.
 */
public final class SrNet {
    private SrNet() {}

    public record S2C(String type, NbtCompound data) implements CustomPayload {
        public static final Id<S2C> ID = new Id<>(SocialRatingMod.id("s2c"));
        public static final PacketCodec<RegistryByteBuf, S2C> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, S2C::type, PacketCodecs.NBT_COMPOUND, S2C::data, S2C::new);

        @Override
        public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record C2S(String type, NbtCompound data) implements CustomPayload {
        public static final Id<C2S> ID = new Id<>(SocialRatingMod.id("c2s"));
        public static final PacketCodec<RegistryByteBuf, C2S> CODEC = PacketCodec.tuple(
                PacketCodecs.STRING, C2S::type, PacketCodecs.NBT_COMPOUND, C2S::data, C2S::new);

        @Override
        public Id<? extends CustomPayload> getId() { return ID; }
    }

    private static final Map<String, BiConsumer<ServerPlayerEntity, NbtCompound>> HANDLERS = new HashMap<>();

    public static void init() {
        PayloadTypeRegistry.playS2C().register(S2C.ID, S2C.CODEC);
        PayloadTypeRegistry.playC2S().register(C2S.ID, C2S.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(C2S.ID, (payload, ctx) -> {
            BiConsumer<ServerPlayerEntity, NbtCompound> h = HANDLERS.get(payload.type());
            if (h != null) ctx.server().execute(() -> {
                try {
                    h.accept(ctx.player(), payload.data());
                } catch (Exception e) {
                    SocialRatingMod.LOGGER.error("Error handling {}", payload.type(), e);
                }
            });
        });
    }

    public static void on(String type, BiConsumer<ServerPlayerEntity, NbtCompound> handler) {
        HANDLERS.put(type, handler);
    }

    public static void send(ServerPlayerEntity player, String type, NbtCompound data) {
        if (player instanceof net.fabricmc.fabric.api.entity.FakePlayer) return;
        if (player.networkHandler == null) return;
        if (ServerPlayNetworking.canSend(player, S2C.ID)) ServerPlayNetworking.send(player, new S2C(type, data));
    }
}
