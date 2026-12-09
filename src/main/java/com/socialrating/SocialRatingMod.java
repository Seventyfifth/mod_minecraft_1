package com.socialrating;

import com.socialrating.block.ModBlocks;
import com.socialrating.world.CityChunkGenerator;
import com.socialrating.world.CityLayout;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.chunk.ChunkStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SocialRatingMod implements ModInitializer {
    public static final String MOD_ID = "socialrating";
    public static final Logger LOGGER = LoggerFactory.getLogger("SocialRating3000");

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.CHUNK_GENERATOR, id("city"), CityChunkGenerator.CODEC);
        ModBlocks.init();

        if (System.getenv("SR_SMOKE") != null) SmokeTest.install();
        LOGGER.info("Social Rating 3000 initialised");
    }

    public static boolean isCityWorld(MinecraftServer server) {
        return server.getOverworld().getChunkManager().getChunkGenerator() instanceof CityChunkGenerator;
    }

    /** CI helper: generate every landmark, run a few ticks, then stop the server. */
    static final class SmokeTest {
        private static int ticks = 0;
        private static boolean done = false;

        static void install() {
            ServerLifecycleEvents.SERVER_STARTED.register(server -> {
                long t0 = System.currentTimeMillis();
                ServerWorld w = server.getOverworld();
                LOGGER.info("SR_SMOKE city world = {}", isCityWorld(server));
                int n = 0;
                for (CityLayout.Landmark lm : CityLayout.LANDMARKS.values()) {
                    for (int dx = 0; dx < lm.w() * 4; dx += 2)
                        for (int dz = 0; dz < lm.h() * 4; dz += 2) {
                            int chx = (lm.cx() * 64 >> 4) + dx, chz = (lm.cz() * 64 >> 4) + dz;
                            w.getChunk(chx, chz, ChunkStatus.FULL, true);
                            n++;
                        }
                }
                // a strip of generic districts + river + border
                for (int chx = -36; chx <= 36; chx += 3) w.getChunk(chx, 2, ChunkStatus.FULL, true);
                for (int chz = -36; chz <= 36; chz += 3) w.getChunk(13, chz, ChunkStatus.FULL, true);
                LOGGER.info("SR_SMOKE generated {} landmark chunks in {} ms", n, System.currentTimeMillis() - t0);
            });
            ServerTickEvents.END_SERVER_TICK.register(server -> {
                if (done) return;
                if (++ticks == 200) {
                    done = true;
                    LOGGER.info("SR_SMOKE_OK");
                    server.stop(false);
                }
            });
        }
    }
}
