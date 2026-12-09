package com.socialrating.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.socialrating.SocialRatingMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The "Місто" world: flat bedrock/stone/dirt base, then every chunk paints its share of the city
 * (streets, generic buildings, story landmarks) during the features step. Fully deterministic, so
 * chunks can be generated in any order and the city looks identical for everyone.
 */
public class CityChunkGenerator extends ChunkGenerator {
    public static final MapCodec<CityChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)
    ).apply(i, i.stable(CityChunkGenerator::new)));

    public static final int MIN_Y = -64;
    public static final int SURFACE = Canvas.GROUND; // 64

    public CityChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    private static BlockState layer(int y) {
        if (y == MIN_Y) return Blocks.BEDROCK.getDefaultState();
        if (y < SURFACE - 4) return Blocks.STONE.getDefaultState();
        if (y < SURFACE) return Blocks.DIRT.getDefaultState();
        if (y == SURFACE) return Blocks.GRASS_BLOCK.getDefaultState();
        return Blocks.AIR.getDefaultState();
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Blender blender, NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk) {
        BlockPos.Mutable m = new BlockPos.Mutable();
        Heightmap ocean = chunk.getHeightmap(Heightmap.Type.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG);
        int bottom = Math.max(MIN_Y, chunk.getBottomY());
        for (int y = bottom; y <= SURFACE; y++) {
            BlockState s = layer(y);
            for (int x = 0; x < 16; x++)
                for (int z = 0; z < 16; z++) {
                    chunk.setBlockState(m.set(x, y, z), s, false);
                    ocean.trackUpdate(x, y, z, s);
                    surface.trackUpdate(x, y, z, s);
                }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void generateFeatures(StructureWorldAccess world, Chunk chunk, StructureAccessor structureAccessor) {
        ChunkPos cp = chunk.getPos();
        int minX = cp.getStartX(), minZ = cp.getStartZ();
        try {
            paint(world, minX, minZ);
        } catch (Throwable t) {
            SocialRatingMod.LOGGER.error("City generation failed at chunk {}", cp, t);
        }
        try {
            Lighting.interiors(world, minX, minZ);
        } catch (Throwable t) {
            SocialRatingMod.LOGGER.error("Interior lighting failed at chunk {}", cp, t);
        }
    }

    private void paint(StructureWorldAccess world, int minX, int minZ) {
        Canvas c = new Canvas(world, minX, minZ);
        int cx = Math.floorDiv(minX, CityLayout.CELL), cz = Math.floorDiv(minZ, CityLayout.CELL);
        long seed = CityLayout.cellSeed(world.getSeed(), cx, cz);
        c.random = Random.create(seed);

        boolean nearBorder = Math.abs(minX + 8) >= CityLayout.BORDER - 24 || Math.abs(minZ + 8) >= CityLayout.BORDER - 24;

        if (!CityLayout.inCity(cx, cz)) {
            Streets.outside(c, cx, cz, minX, minZ);
            if (nearBorder) Streets.border(c, minX, minZ);
            return;
        }

        CityLayout.District d = CityLayout.district(cx, cz);
        CityLayout.Landmark lm = CityLayout.landmarkAt(cx, cz);

        if (lm != null) {
            boolean westRoad = cx == lm.cx() && cx != CityLayout.RAIL_CX && cx != CityLayout.FOREST_CX;
            boolean northRoad = cz == lm.cz();
            Streets.cellStreets(c, cx, cz, westRoad, northRoad);
            c.random = Random.create(CityLayout.cellSeed(world.getSeed(), lm.cx(), lm.cz()));
            Landmarks.build(c, lm);
            if (cx == CityLayout.RAIL_CX) {
                c.frame(cx * CityLayout.CELL, cz * CityLayout.CELL);
                Streets.track(c, CityLayout.TRACK_A - cx * CityLayout.CELL, 0, 9);
                Streets.track(c, CityLayout.TRACK_B - cx * CityLayout.CELL, 0, 9);
            }
        } else {
            switch (d) {
                case RIVER -> Streets.river(c, cx, cz);
                case RAILWAY -> Streets.railway(c, cx, cz);
                case FOREST -> Streets.forest(c, cx, cz);
                default -> {
                    Streets.cellStreets(c, cx, cz, true, true);
                    int rot = c.random.nextInt(4);
                    c.frame(cx * CityLayout.CELL + CityLayout.ROAD, cz * CityLayout.CELL + CityLayout.ROAD, Buildings.LOT, rot);
                    Buildings.generic(c, d);
                }
            }
        }
        if (nearBorder) Streets.border(c, minX, minZ);
    }

    // ------------------------------------------------------------------ boring overrides

    @Override
    public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) {
    }

    @Override
    public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noiseConfig, Chunk chunk) {
    }

    @Override
    public void populateEntities(ChunkRegion region) {
    }

    @Override
    public int getWorldHeight() {
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return SURFACE - 1;
    }

    @Override
    public int getMinimumY() {
        return MIN_Y;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig) {
        return SURFACE + 1;
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        int bottom = world.getBottomY();
        BlockState[] states = new BlockState[world.getHeight()];
        for (int i = 0; i < states.length; i++) states[i] = layer(bottom + i);
        return new VerticalBlockSample(bottom, states);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {
        text.add("SocialRating city: " + CityLayout.describe(pos));
    }

    @Override
    public int getSpawnHeight(HeightLimitView world) {
        return SURFACE + 1;
    }
}
