package com.socialrating.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.VineBlock;

/** Trees and greenery. All leaves are persistent so the city never decays. */
public final class Nature {
    private Nature() {}

    public enum TreeKind { OAK, BIRCH, CHESTNUT, PINE, WILLOW, APPLE, POPLAR }

    static BlockState leaves(BlockState s) {
        return s.with(LeavesBlock.PERSISTENT, true);
    }

    public static void tree(Canvas c, int x, int y, int z, TreeKind kind) {
        switch (kind) {
            case OAK -> {
                c.fill(x, y, z, x, y + 4, z, Blocks.OAK_LOG);
                c.blob(x, y + 5, z, 2.6, 2.2, 2.6, leaves(Blocks.OAK_LEAVES.getDefaultState()));
                c.set(x, y + 4, z, Blocks.OAK_LOG);
            }
            case BIRCH -> {
                c.fill(x, y, z, x, y + 5, z, Blocks.BIRCH_LOG);
                c.blob(x, y + 6, z, 1.8, 2.6, 1.8, leaves(Blocks.BIRCH_LEAVES.getDefaultState()));
                c.set(x, y + 5, z, Blocks.BIRCH_LOG);
            }
            case CHESTNUT -> { // Kyiv's symbol – big dark round crown with white "candles"
                c.fill(x, y, z, x, y + 3, z, Blocks.DARK_OAK_LOG);
                c.blob(x, y + 5, z, 3.2, 2.6, 3.2, leaves(Blocks.DARK_OAK_LEAVES.getDefaultState()));
                c.set(x, y + 4, z, Blocks.DARK_OAK_LOG);
                c.set(x + 2, y + 6, z, leaves(Blocks.CHERRY_LEAVES.getDefaultState()));
                c.set(x - 1, y + 7, z + 2, leaves(Blocks.CHERRY_LEAVES.getDefaultState()));
            }
            case PINE -> {
                c.fill(x, y, z, x, y + 7, z, Blocks.SPRUCE_LOG);
                BlockState l = leaves(Blocks.SPRUCE_LEAVES.getDefaultState());
                for (int i = 0; i < 4; i++) c.disk(x, y + 3 + i * 2, z, 2.8 - i * 0.6, 2.8 - i * 0.6, l);
                c.set(x, y + 9, z, l);
                c.fill(x, y, z, x, y + 7, z, Blocks.SPRUCE_LOG);
            }
            case WILLOW -> {
                c.fill(x, y, z, x, y + 4, z, Blocks.OAK_LOG);
                BlockState l = leaves(Blocks.JUNGLE_LEAVES.getDefaultState());
                c.blob(x, y + 5, z, 3.0, 1.6, 3.0, l);
                for (int dx = -3; dx <= 3; dx += 2)
                    for (int dz = -3; dz <= 3; dz += 3)
                        if (Math.abs(dx) == 3 || Math.abs(dz) == 3) {
                            c.set(x + dx, y + 4, z + dz, l);
                            c.set(x + dx, y + 3, z + dz, l);
                        }
            }
            case APPLE -> {
                c.fill(x, y, z, x, y + 2, z, Blocks.OAK_LOG);
                c.blob(x, y + 3, z, 2.0, 1.6, 2.0, leaves(Blocks.FLOWERING_AZALEA_LEAVES.getDefaultState()));
            }
            case POPLAR -> {
                c.fill(x, y, z, x, y + 7, z, Blocks.BIRCH_LOG);
                c.blob(x, y + 6, z, 1.3, 4.0, 1.3, leaves(Blocks.OAK_LEAVES.getDefaultState()));
            }
        }
    }

    /** Small flower bed with a stone border. */
    public static void flowerBed(Canvas c, int x1, int z1, int x2, int z2) {
        c.fill(x1, 0, z1, x2, 0, z2, Blocks.STONE_BRICKS);
        c.fill(x1 + 1, 0, z1 + 1, x2 - 1, 0, z2 - 1, Blocks.GRASS_BLOCK);
        BlockState[] flowers = {Blocks.POPPY.getDefaultState(), Blocks.CORNFLOWER.getDefaultState(), Blocks.DANDELION.getDefaultState(),
                Blocks.OXEYE_DAISY.getDefaultState(), Blocks.RED_TULIP.getDefaultState(), Blocks.BLUE_ORCHID.getDefaultState()};
        for (int x = x1 + 1; x < x2; x++)
            for (int z = z1 + 1; z < z2; z++)
                if (c.chance(0.6f)) c.set(x, 1, z, c.pick(flowers));
    }

    public static void lawn(Canvas c, int x1, int z1, int x2, int z2, float grassChance) {
        c.fill(x1, 0, z1, x2, 0, z2, Blocks.GRASS_BLOCK);
        for (int x = x1; x <= x2; x++)
            for (int z = z1; z <= z2; z++)
                if (c.chance(grassChance)) c.set(x, 1, z, Blocks.SHORT_GRASS);
    }

    public static void hedge(Canvas c, int x1, int z1, int x2, int z2) {
        c.fill(x1, 1, z1, x2, 1, z2, leaves(Blocks.OAK_LEAVES.getDefaultState()));
    }

    public static void vines(Canvas c, int x, int y1, int y2, int z, net.minecraft.util.math.Direction wallSide) {
        BlockState v = Blocks.VINE.getDefaultState().with(VineBlock.getFacingProperty(wallSide), true);
        for (int y = y1; y <= y2; y++) c.set(x, y, z, v);
    }
}
