package com.socialrating.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** World-level save data: every player's {@link PlayerData} plus a few global timers. */
public final class CityState extends PersistentState {
    public final Map<UUID, PlayerData> players = new HashMap<>();
    public boolean spawnInitialised = false;
    public int lawIndex = 0;
    public long lawUntil = 0;
    public long nextRaid = 0;
    public long nextEvent = 0;

    public static final Type<CityState> TYPE = new Type<>(CityState::new, CityState::fromNbt, null);

    public static CityState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "socialrating_city");
    }

    public static PlayerData of(PlayerEntity player) {
        MinecraftServer server = player.getServer();
        if (server == null) return new PlayerData();
        CityState s = get(server);
        s.markDirty();
        return s.players.computeIfAbsent(player.getUuid(), u -> new PlayerData());
    }

    public static boolean known(PlayerEntity player) {
        MinecraftServer server = player.getServer();
        return server != null && get(server).players.containsKey(player.getUuid());
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound ps = new NbtCompound();
        players.forEach((k, v) -> ps.put(k.toString(), v.write()));
        nbt.put("players", ps);
        nbt.putBoolean("spawnInitialised", spawnInitialised);
        nbt.putInt("lawIndex", lawIndex);
        nbt.putLong("lawUntil", lawUntil);
        nbt.putLong("nextRaid", nextRaid);
        nbt.putLong("nextEvent", nextEvent);
        return nbt;
    }

    public static CityState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        CityState s = new CityState();
        NbtCompound ps = nbt.getCompound("players");
        for (String k : ps.getKeys()) {
            try {
                s.players.put(UUID.fromString(k), PlayerData.read(ps.getCompound(k)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        s.spawnInitialised = nbt.getBoolean("spawnInitialised");
        s.lawIndex = nbt.getInt("lawIndex");
        s.lawUntil = nbt.getLong("lawUntil");
        s.nextRaid = nbt.getLong("nextRaid");
        s.nextEvent = nbt.getLong("nextEvent");
        return s;
    }
}
