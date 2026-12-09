package com.socialrating.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.RailBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.RailShape;
import net.minecraft.block.enums.SlabType;
import net.minecraft.util.math.Direction;

import static com.socialrating.world.CityLayout.*;

/** Streets, sidewalks, lamps, the Dnipro, the railway, the forest and the city wall. */
public final class Streets {
    private Streets() {}

    static final BlockState ASPHALT = Blocks.GRAY_CONCRETE.getDefaultState();
    static final BlockState ASPHALT_PATCH = Blocks.BLACK_CONCRETE_POWDER.getDefaultState();
    static final BlockState MARKING = Blocks.WHITE_CONCRETE.getDefaultState();
    static final BlockState SIDEWALK = Blocks.POLISHED_ANDESITE.getDefaultState();
    static final BlockState SIDEWALK_B = Blocks.SMOOTH_STONE.getDefaultState();
    static final BlockState CURB = Blocks.STONE_BRICKS.getDefaultState();

    /** Draw the west + north street of a cell (whole cell coordinates, rot 0 frame at cell origin). */
    public static void cellStreets(Canvas c, int cx, int cz, boolean west, boolean north) {
        c.frame(cx * CELL, cz * CELL);
        if (west) streetNS(c, 0, 0, CELL - 1, cz);
        if (north) streetEW(c, 0, CELL - 1, 0, cx);
        if (west && north) {
            // intersection: plain asphalt both ways, sidewalk corners
            c.fill(2, 0, 0, 7, 0, 9, ASPHALT);
            c.fill(0, 0, 2, 9, 0, 7, ASPHALT);
            c.fill(0, 0, 0, 1, 0, 1, SIDEWALK);
            c.fill(8, 0, 8, 9, 0, 9, SIDEWALK);
            c.fill(0, 0, 8, 1, 0, 9, SIDEWALK);
            c.fill(8, 0, 0, 9, 0, 1, SIDEWALK);
            c.fill(0, 1, 0, 9, 7, 9, Blocks.AIR.getDefaultState());
            trafficLight(c, 8, 8, Direction.SOUTH);
            trafficLight(c, 1, 1, Direction.NORTH);
        }
    }

    /** North-south street occupying local x 0..9, z from..to. */
    static void streetNS(Canvas c, int x0, int from, int to, int cz) {
        c.fill(x0, 1, from, x0 + 9, 7, to, Blocks.AIR.getDefaultState());
        c.fill(x0, -1, from, x0 + 9, -1, to, Blocks.STONE.getDefaultState());
        c.fill(x0, 0, from, x0 + 1, 0, to, SIDEWALK);
        c.fill(x0 + 8, 0, from, x0 + 9, 0, to, SIDEWALK);
        c.fill(x0 + 2, 0, from, x0 + 7, 0, to, ASPHALT);
        for (int z = from; z <= to; z++) {
            if (Math.floorMod(z, 6) < 3 && z > 12) c.set(x0 + 5, 0, z, MARKING);
            if (((z * 31 + cz * 17) & 15) == 0) c.set(x0 + 3, 0, z, ASPHALT_PATCH);
        }
        // zebra after the intersection
        for (int x = x0 + 2; x <= x0 + 7; x += 1) if ((x & 1) == 0) c.fill(x, 0, 11, x, 0, 13, MARKING);
        for (int z = from + 16; z <= to - 4; z += 16) {
            lamp(c, x0 + 1, z, Direction.EAST);
            lamp(c, x0 + 8, z + 8 > to ? z : z + 8, Direction.WEST);
        }
        // manhole
        c.set(x0 + 4, 0, from + 36, Blocks.IRON_TRAPDOOR.getDefaultState().with(TrapdoorBlock.HALF, BlockHalf.TOP));
    }

    /** East-west street occupying local z 0..9, x from..to. */
    static void streetEW(Canvas c, int from, int to, int z0, int cx) {
        c.fill(from, 1, z0, to, 7, z0 + 9, Blocks.AIR.getDefaultState());
        c.fill(from, -1, z0, to, -1, z0 + 9, Blocks.STONE.getDefaultState());
        c.fill(from, 0, z0, to, 0, z0 + 1, SIDEWALK);
        c.fill(from, 0, z0 + 8, to, 0, z0 + 9, SIDEWALK);
        c.fill(from, 0, z0 + 2, to, 0, z0 + 7, ASPHALT);
        for (int x = from; x <= to; x++) {
            if (Math.floorMod(x, 6) < 3 && x > 12) c.set(x, 0, z0 + 5, MARKING);
            if (((x * 29 + cx * 13) & 15) == 0) c.set(x, 0, z0 + 4, ASPHALT_PATCH);
        }
        for (int z = z0 + 2; z <= z0 + 7; z++) if ((z & 1) == 0) c.fill(11, 0, z, 13, 0, z, MARKING);
        for (int x = from + 16; x <= to - 4; x += 16) {
            lamp(c, x, z0 + 1, Direction.SOUTH);
            lamp(c, x + 8 > to ? x : x + 8, z0 + 8, Direction.NORTH);
        }
        c.set(from + 36, 0, z0 + 4, Blocks.IRON_TRAPDOOR.getDefaultState().with(TrapdoorBlock.HALF, BlockHalf.TOP));
    }

    /** Kyiv-style street lamp: dark post, arm over the road, hanging lantern. */
    public static void lamp(Canvas c, int x, int z, Direction towardRoad) {
        BlockState post = Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState();
        c.fill(x, 1, z, x, 5, z, post);
        c.set(x, 6, z, Blocks.POLISHED_BLACKSTONE_SLAB.getDefaultState());
        int ax = x + towardRoad.getOffsetX(), az = z + towardRoad.getOffsetZ();
        c.set(ax, 6, az, Blocks.POLISHED_BLACKSTONE_SLAB.getDefaultState());
        c.set(ax, 5, az, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
    }

    static void trafficLight(Canvas c, int x, int z, Direction face) {
        c.fill(x, 1, z, x, 3, z, Blocks.POLISHED_BLACKSTONE_WALL.getDefaultState());
        c.fill(x, 4, z, x, 6, z, Blocks.BLACK_CONCRETE.getDefaultState());
        int lx = x + face.getOffsetX(), lz = z + face.getOffsetZ();
        c.set(lx, 6, lz, Blocks.RED_STAINED_GLASS.getDefaultState());
        c.set(lx, 5, lz, Blocks.ORANGE_STAINED_GLASS.getDefaultState());
        c.set(lx, 4, lz, Blocks.LIME_STAINED_GLASS.getDefaultState());
        c.set(x, 7, z, Blocks.POLISHED_BLACKSTONE_SLAB.getDefaultState());
    }

    // ------------------------------------------------------------------ special cells

    /** Dnipro: water between two embankments, bridges on some rows. */
    public static void river(Canvas c, int cx, int cz) {
        c.frame(cx * CELL, cz * CELL);
        boolean bridge = isBridgeRow(cz);
        // west embankment road (runs north-south along the right bank)
        streetNS(c, 0, 0, CELL - 1, cz);
        // water body x 10..63
        c.fill(10, -9, 0, 63, -9, 63, Blocks.SAND.getDefaultState());
        c.fill(10, -8, 0, 63, -1, 63, Blocks.WATER.getDefaultState());
        c.fill(10, 0, 0, 63, 12, 63, Blocks.AIR.getDefaultState());
        // granite embankment walls with railings
        int railFrom = bridge ? 10 : 0;
        c.fill(10, -8, 0, 10, 0, 63, Blocks.POLISHED_GRANITE.getDefaultState());
        c.fill(63, -8, 0, 63, 0, 63, Blocks.POLISHED_GRANITE.getDefaultState());
        c.fill(10, 1, railFrom, 10, 1, 63, Blocks.GRANITE_WALL.getDefaultState());
        c.fill(63, 1, railFrom, 63, 1, 63, Blocks.GRANITE_WALL.getDefaultState());
        for (int z = 16; z < 64; z += 12) {
            c.set(10, 2, z, Blocks.LANTERN.getDefaultState());
            c.set(63, 2, z, Blocks.LANTERN.getDefaultState());
        }
        // sandy island with willows in the middle of the river
        if (Math.floorMod(cz, 3) == 1 && !bridge) {
            c.disk(36, -1, 34, 9, 15, Blocks.SAND.getDefaultState());
            c.disk(36, 0, 34, 7, 12, Blocks.GRASS_BLOCK.getDefaultState());
            Nature.tree(c, 34, 1, 30, Nature.TreeKind.WILLOW);
            Nature.tree(c, 38, 1, 40, Nature.TreeKind.WILLOW);
        }
        if (bridge) {
            // bridge deck at ground level on the north road row
            c.fill(10, -1, 0, 63, -1, 9, Blocks.STONE_BRICKS.getDefaultState());
            c.fill(10, 0, 0, 63, 0, 9, ASPHALT);
            c.fill(10, 0, 0, 63, 0, 1, SIDEWALK);
            c.fill(10, 0, 8, 63, 0, 9, SIDEWALK);
            c.fill(10, 1, 0, 63, 1, 0, Blocks.STONE_BRICK_WALL.getDefaultState());
            c.fill(10, 1, 9, 63, 1, 9, Blocks.STONE_BRICK_WALL.getDefaultState());
            for (int x = 12; x < 64; x += 13) {
                c.fill(x, -9, 2, x + 1, -2, 7, Blocks.STONE_BRICKS.getDefaultState());
                lamp(c, x, 1, Direction.SOUTH);
            }
            for (int x = 10; x < 64; x++) if (Math.floorMod(x, 6) < 3) c.set(x, 0, 5, MARKING);
        }
    }

    /** Two tracks with a gravel bed, level crossings on the street rows. */
    public static void railway(Canvas c, int cx, int cz) {
        c.frame(cx * CELL, cz * CELL);
        streetEW(c, 0, CELL - 1, 0, cx);
        // ballast bed
        for (int z = 10; z < 64; z++) {
            for (int x = 14; x <= 48; x++) c.set(x, 0, z, Blocks.GRAVEL.getDefaultState());
            c.set(13, 1, z, Blocks.IRON_BARS.getDefaultState());
            c.set(49, 1, z, Blocks.IRON_BARS.getDefaultState());
        }
        track(c, TRACK_A - cx * CELL, 0, 63);
        track(c, TRACK_B - cx * CELL, 0, 63);
        // catenary masts
        for (int z = 14; z < 64; z += 16) {
            int mx = TRACK_A - cx * CELL - 4;
            c.fill(mx, 1, z, mx, 7, z, Blocks.IRON_BARS.getDefaultState());
            c.fill(mx, 8, z, TRACK_B - cx * CELL + 2, 8, z, Blocks.IRON_BARS.getDefaultState());
        }
        // grass + bushes outside the fences
        for (int z = 10; z < 64; z++) {
            for (int x = 10; x <= 12; x++) c.set(x, 0, z, Blocks.GRASS_BLOCK.getDefaultState());
            for (int x = 50; x <= 63; x++) c.set(x, 0, z, Blocks.GRASS_BLOCK.getDefaultState());
        }
        Nature.tree(c, 56, 1, 30, Nature.TreeKind.BIRCH);
        Nature.tree(c, 58, 1, 52, Nature.TreeKind.CHESTNUT);
    }

    /** One track (rails along z) at local x, used by the railway and the station. */
    public static void track(Canvas c, int x, int z1, int z2) {
        BlockState rail = Blocks.RAIL.getDefaultState().with(RailBlock.SHAPE, RailShape.NORTH_SOUTH);
        for (int z = z1; z <= z2; z++) {
            c.fill(x - 1, 0, z, x + 1, 0, z, Blocks.GRAVEL.getDefaultState());
            if ((z & 1) == 0) c.fill(x - 1, 0, z, x + 1, 0, z, Blocks.SPRUCE_PLANKS.getDefaultState());
            c.set(x, 1, z, rail);
        }
    }

    /** Dense mixed forest with a path, the city's western edge. */
    public static void forest(Canvas c, int cx, int cz) {
        c.frame(cx * CELL, cz * CELL);
        streetEW(c, 0, CELL - 1, 0, cx);
        c.fill(0, 0, 10, 63, 0, 63, Blocks.GRASS_BLOCK.getDefaultState());
        for (int z = 10; z < 64; z++) {
            c.set(30, 0, z, Blocks.DIRT_PATH.getDefaultState());
            c.set(31, 0, z, Blocks.DIRT_PATH.getDefaultState());
        }
        for (int i = 0; i < 26; i++) {
            int x = 2 + c.rnd(60), z = 12 + c.rnd(50);
            if (x >= 27 && x <= 34) continue;
            Nature.TreeKind k = c.pick(new Nature.TreeKind[]{Nature.TreeKind.OAK, Nature.TreeKind.BIRCH, Nature.TreeKind.CHESTNUT, Nature.TreeKind.PINE});
            Nature.tree(c, x, 1, z, k);
        }
        for (int i = 0; i < 40; i++) {
            int x = c.rnd(64), z = 10 + c.rnd(54);
            if (x >= 29 && x <= 32) continue;
            c.set(x, 1, z, c.chance(0.7f) ? Blocks.SHORT_GRASS.getDefaultState() : Blocks.FERN.getDefaultState());
        }
        if (Math.floorMod(cz, 3) == 0) Decor.bench(c, 33, 1, 40, Direction.WEST);
    }

    /** Endless wheat fields outside the city wall. */
    public static void outside(Canvas c, int cx, int cz, int chunkMinX, int chunkMinZ) {
        c.frame(0, 0);
        boolean wheat = Math.floorMod(cx + cz, 3) != 0;
        for (int x = chunkMinX; x < chunkMinX + 16; x++)
            for (int z = chunkMinZ; z < chunkMinZ + 16; z++) {
                boolean nearWall = Math.abs(x) <= BORDER + 8 && Math.abs(z) <= BORDER + 8;
                if (wheat && !nearWall && Math.floorMod(x, 9) != 0) {
                    c.set(x, 0, z, Blocks.FARMLAND.getDefaultState());
                    c.set(x, 1, z, Blocks.WHEAT.getDefaultState().with(net.minecraft.block.CropBlock.AGE, 7));
                } else if (!nearWall && ((x * 7 + z * 13) & 63) == 0) {
                    c.set(x, 1, z, Blocks.SUNFLOWER.getDefaultState());
                    c.set(x, 2, z, Blocks.SUNFLOWER.getDefaultState().with(net.minecraft.block.TallPlantBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
                }
            }
    }

    /** The perimeter wall: concrete with a blue-yellow stripe, barrier blocks above. */
    public static void border(Canvas c, int chunkMinX, int chunkMinZ) {
        c.frame(0, 0);
        int lo = -BORDER - 1, hi = BORDER;
        for (int x = chunkMinX; x < chunkMinX + 16; x++)
            for (int z = chunkMinZ; z < chunkMinZ + 16; z++) {
                boolean onX = (x == lo || x == hi) && z >= lo && z <= hi;
                boolean onZ = (z == lo || z == hi) && x >= lo && x <= hi;
                if (!onX && !onZ) continue;
                c.fill(x, -4, z, x, 2, z, Blocks.LIGHT_GRAY_CONCRETE.getDefaultState());
                c.set(x, 3, z, Blocks.BLUE_CONCRETE.getDefaultState());
                c.set(x, 4, z, Blocks.YELLOW_CONCRETE.getDefaultState());
                c.set(x, 5, z, Blocks.LIGHT_GRAY_CONCRETE.getDefaultState());
                c.set(x, 6, z, Blocks.IRON_BARS.getDefaultState());
                c.fill(x, 7, z, x, 254, z, Blocks.BARRIER.getDefaultState());
                if (Math.floorMod(onX ? z : x, 24) == 0) {
                    c.set(x, 7, z, Blocks.LANTERN.getDefaultState());
                }
            }
    }

    static BlockState slabTop(BlockState s) { return s.with(SlabBlock.TYPE, SlabType.TOP); }

    static BlockState stairs(BlockState s, Direction d) { return s.with(StairsBlock.FACING, d); }
}
