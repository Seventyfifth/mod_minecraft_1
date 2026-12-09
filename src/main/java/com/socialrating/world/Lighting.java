package com.socialrating.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LightBlock;
import net.minecraft.block.Block;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;

/**
 * Post-pass after a chunk is painted: every enclosed space (rooms, halls, metro, arenas, underpasses)
 * gets invisible light blocks on a grid near floor level, so interiors are never pitch black no matter
 * how high their ceiling lamps are.
 */
public final class Lighting {
    private Lighting() {}

    private static final int STEP = 5;
    private static final int TOP = Canvas.GROUND + 130, BOTTOM = Canvas.GROUND - 48;
    private static final BlockState LIGHT = Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 14);

    public static void interiors(StructureWorldAccess world, int minX, int minZ) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int x = minX; x < minX + 16; x++) {
            if (Math.floorMod(x, STEP) != 2) continue;
            for (int z = minZ; z < minZ + 16; z++) {
                if (Math.floorMod(z, STEP) != 2) continue;
                column(world, p, x, z);
            }
        }
    }

    private static void column(StructureWorldAccess world, BlockPos.Mutable p, int x, int z) {
        int y = TOP;
        while (y > BOTTOM && world.getBlockState(p.set(x, y, z)).isAir()) y--;
        if (y <= BOTTOM) return;
        // y is the top-most solid block of the column; walk down looking for covered air runs
        BlockState ceiling = world.getBlockState(p.set(x, y, z));
        y--;
        while (y > BOTTOM) {
            BlockState s = world.getBlockState(p.set(x, y, z));
            if (!s.isAir()) { ceiling = s; y--; continue; }
            int hi = y;
            while (y > BOTTOM && world.getBlockState(p.set(x, y, z)).isAir()) y--;
            int lo = y + 1;
            BlockState floor = world.getBlockState(p.set(x, y, z));
            int h = hi - lo + 1;
            if (h >= 3 && h <= 45 && roof(ceiling) && solidFloor(floor)) {
                world.setBlockState(p.set(x, lo + 2, z), LIGHT, Block.NOTIFY_LISTENERS);
                if (h >= 14) world.setBlockState(p.set(x, lo + 9, z), LIGHT, Block.NOTIFY_LISTENERS);
            }
        }
    }

    private static boolean roof(BlockState s) {
        return !(s.getBlock() instanceof LeavesBlock) && !s.isIn(BlockTags.LOGS) && s.getFluidState().isEmpty();
    }

    private static boolean solidFloor(BlockState s) {
        return !s.isAir() && s.getFluidState().isEmpty() && !(s.getBlock() instanceof LeavesBlock);
    }
}
