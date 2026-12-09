package com.socialrating.npc;

import com.socialrating.SocialRatingMod;
import com.socialrating.mob.ModEntities;
import com.socialrating.world.CityLayout;
import com.socialrating.world.Landmarks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps story NPCs at their posts while players are nearby and fills the streets with citizens.
 * NPC entities are never saved, so this manager is the single source of truth.
 */
public final class NpcManager {
    private NpcManager() {}

    private static final Map<String, CityNpcEntity> LIVE = new HashMap<>();
    private static final int STORY_RANGE = 72;
    private static final int CITIZENS_PER_PLAYER = 10;

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) return;
        if (!SocialRatingMod.isCityWorld(server)) return;
        ServerWorld w = server.getOverworld();
        List<ServerPlayerEntity> players = w.getPlayers();
        if (players.isEmpty()) return;

        // story NPCs
        for (NpcDefs.Def d : NpcDefs.ALL.values()) {
            BlockPos home = Landmarks.anchor(d.anchor());
            if (home == null) continue;
            boolean near = false;
            for (ServerPlayerEntity p : players) if (p.getBlockPos().isWithinDistance(home, STORY_RANGE)) { near = true; break; }
            CityNpcEntity e = LIVE.get(d.id());
            if (e != null && (e.isRemoved() || e.getWorld() != w)) { LIVE.remove(d.id()); e = null; }
            if (!near) {
                if (e != null) { e.discard(); LIVE.remove(d.id()); }
                continue;
            }
            if (e == null && w.isChunkLoaded(ChunkPos.toLong(home.getX() >> 4, home.getZ() >> 4))) {
                CityNpcEntity n = ModEntities.CITY_NPC.create(w);
                if (n == null) continue;
                n.setup(d.id(), home, Landmarks.anchorYaw(d.anchor()));
                w.spawnEntity(n);
                LIVE.put(d.id(), n);
            }
        }

        // citizens
        if (server.getTicks() % 60 != 0) return;
        Random r = w.getRandom();
        for (ServerPlayerEntity p : players) {
            Box box = p.getBoundingBox().expand(48, 16, 48);
            List<CityNpcEntity> around = w.getEntitiesByClass(CityNpcEntity.class, box, CityNpcEntity::isCitizen);
            // despawn far citizens
            for (CityNpcEntity c : w.getEntitiesByClass(CityNpcEntity.class, p.getBoundingBox().expand(120, 40, 120), CityNpcEntity::isCitizen)) {
                if (c.squaredDistanceTo(p) > 80 * 80 && nobodyNear(players, c)) c.discard();
            }
            if (around.size() >= CITIZENS_PER_PLAYER) continue;
            long time = w.getTimeOfDay() % 24000;
            boolean night = time > 13000 && time < 23000;
            if (night && r.nextInt(3) != 0) continue;
            BlockPos spot = sidewalkNear(w, p.getBlockPos(), r);
            if (spot == null) continue;
            CityNpcEntity n = ModEntities.CITY_NPC.create(w);
            if (n == null) continue;
            n.setup("citizen_" + r.nextInt(NpcDefs.CITIZEN_SKINS), spot, r.nextFloat() * 360f);
            w.spawnEntity(n);
        }
    }

    private static boolean nobodyNear(List<ServerPlayerEntity> players, Entity e) {
        for (ServerPlayerEntity p : players) if (p.squaredDistanceTo(e) < 64 * 64) return false;
        return true;
    }

    /** Finds a sidewalk block 20-40 blocks from the player, out of direct sight if possible. */
    private static BlockPos sidewalkNear(ServerWorld w, BlockPos around, Random r) {
        for (int tries = 0; tries < 12; tries++) {
            double a = r.nextDouble() * Math.PI * 2;
            int dist = 20 + r.nextInt(20);
            int x = around.getX() + (int) (Math.cos(a) * dist), z = around.getZ() + (int) (Math.sin(a) * dist);
            int lx = Math.floorMod(x, CityLayout.CELL), lz = Math.floorMod(z, CityLayout.CELL);
            boolean sidewalk = lx == 0 || lx == 1 || lx == 8 || lx == 9 || lz == 0 || lz == 1 || lz == 8 || lz == 9;
            if (!sidewalk) continue;
            int cx = Math.floorDiv(x, CityLayout.CELL), cz = Math.floorDiv(z, CityLayout.CELL);
            if (!CityLayout.inCity(cx, cz) || CityLayout.district(cx, cz) == CityLayout.District.RIVER) continue;
            BlockPos ground = new BlockPos(x, 64, z);
            if (!w.isChunkLoaded(ChunkPos.toLong(x >> 4, z >> 4))) continue;
            BlockState below = w.getBlockState(ground);
            if (below.isAir() || !w.getBlockState(ground.up()).isAir() || !w.getBlockState(ground.up(2)).isAir()) continue;
            return ground.up();
        }
        return null;
    }

    public static void clear() {
        LIVE.clear();
    }

    @SuppressWarnings("unused")
    private static final SpawnReason REASON = SpawnReason.EVENT;
}
