package com.socialrating.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;

/**
 * Clipped block writer used by the city generator.
 * <p>
 * Every building is described in its own local frame (x to the right, z going "into" the lot,
 * front facade at z = 0, y = 0 is the ground surface block). The frame can be rotated in 90° steps,
 * and every write is clipped to the chunk that is currently being generated, so a building that spans
 * several chunks is simply re-evaluated for each of them.
 */
public final class Canvas {
    public static final int GROUND = 64;

    private final StructureWorldAccess world;
    private final int minX, minZ, maxX, maxZ;
    private final BlockPos.Mutable mut = new BlockPos.Mutable();

    // current frame
    private int ox, oz, size = 1, rot;
    private BlockRotation blockRot = BlockRotation.NONE;
    public Random random;

    public Canvas(StructureWorldAccess world, int chunkMinX, int chunkMinZ) {
        this.world = world;
        this.minX = chunkMinX;
        this.minZ = chunkMinZ;
        this.maxX = chunkMinX + 15;
        this.maxZ = chunkMinZ + 15;
    }

    public StructureWorldAccess world() { return world; }

    /** World-aligned frame with its origin at (x, z). */
    public Canvas frame(int x, int z) { return frame(x, z, 1, 0); }

    /**
     * Square frame of the given size whose local (0,0) maps to world (x, z) when rot = 0.
     * rot = 1 turns the frame clockwise (front facing east), 2 = south, 3 = west.
     */
    public Canvas frame(int x, int z, int size, int rot) {
        this.ox = x; this.oz = z; this.size = size; this.rot = rot & 3;
        this.blockRot = switch (this.rot) {
            case 1 -> BlockRotation.CLOCKWISE_90;
            case 2 -> BlockRotation.CLOCKWISE_180;
            case 3 -> BlockRotation.COUNTERCLOCKWISE_90;
            default -> BlockRotation.NONE;
        };
        return this;
    }

    public int rot() { return rot; }

    public int wx(int x, int z) {
        return ox + switch (rot) {
            case 1 -> size - 1 - z;
            case 2 -> size - 1 - x;
            case 3 -> z;
            default -> x;
        };
    }

    public int wz(int x, int z) {
        return oz + switch (rot) {
            case 1 -> x;
            case 2 -> size - 1 - z;
            case 3 -> size - 1 - x;
            default -> z;
        };
    }

    public BlockPos worldPos(int x, int y, int z) {
        return new BlockPos(wx(x, z), GROUND + y, wz(x, z));
    }

    public Direction dir(Direction local) {
        return blockRot.rotate(local);
    }

    public boolean inChunk(int worldX, int worldZ) {
        return worldX >= minX && worldX <= maxX && worldZ >= minZ && worldZ <= maxZ;
    }

    /** Does the local box intersect the current chunk at all? Cheap early-out for big structures. */
    public boolean touches(int x1, int z1, int x2, int z2) {
        int ax = wx(x1, z1), az = wz(x1, z1), bx = wx(x2, z2), bz = wz(x2, z2);
        return Math.max(ax, bx) >= minX && Math.min(ax, bx) <= maxX && Math.max(az, bz) >= minZ && Math.min(az, bz) <= maxZ;
    }

    public void set(int x, int y, int z, BlockState state) {
        int X = wx(x, z), Z = wz(x, z);
        if (X < minX || X > maxX || Z < minZ || Z > maxZ) return;
        int Y = GROUND + y;
        if (Y < -63 || Y > 318) return;
        world.setBlockState(mut.set(X, Y, Z), rot == 0 ? state : state.rotate(blockRot), Block.NOTIFY_LISTENERS);
    }

    public void set(int x, int y, int z, Block block) { set(x, y, z, block.getDefaultState()); }

    public BlockState get(int x, int y, int z) {
        int X = wx(x, z), Z = wz(x, z);
        if (X < minX || X > maxX || Z < minZ || Z > maxZ) return Blocks.AIR.getDefaultState();
        return world.getBlockState(mut.set(X, GROUND + y, Z));
    }

    public void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        int ax = wx(x1, z1), az = wz(x1, z1), bx = wx(x2, z2), bz = wz(x2, z2);
        int lx = Math.max(Math.min(ax, bx), minX), hx = Math.min(Math.max(ax, bx), maxX);
        int lz = Math.max(Math.min(az, bz), minZ), hz = Math.min(Math.max(az, bz), maxZ);
        if (lx > hx || lz > hz) return;
        int ly = Math.max(GROUND + Math.min(y1, y2), -63), hy = Math.min(GROUND + Math.max(y1, y2), 318);
        BlockState s = rot == 0 ? state : state.rotate(blockRot);
        for (int X = lx; X <= hx; X++)
            for (int Z = lz; Z <= hz; Z++)
                for (int Y = ly; Y <= hy; Y++)
                    world.setBlockState(mut.set(X, Y, Z), s, Block.NOTIFY_LISTENERS);
    }

    public void fill(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        fill(x1, y1, z1, x2, y2, z2, block.getDefaultState());
    }

    /** Four vertical walls of a box (no floor / roof). */
    public void walls(int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        fill(x1, y1, z1, x2, y2, z1, s);
        fill(x1, y1, z2, x2, y2, z2, s);
        fill(x1, y1, z1, x1, y2, z2, s);
        fill(x2, y1, z1, x2, y2, z2, s);
    }

    public void walls(int x1, int y1, int z1, int x2, int y2, int z2, Block b) { walls(x1, y1, z1, x2, y2, z2, b.getDefaultState()); }

    /** Hollow box: walls + floor + roof, air inside. */
    public void room(int x1, int y1, int z1, int x2, int y2, int z2, BlockState wall, BlockState floor, BlockState ceiling) {
        fill(x1 + 1, y1 + 1, z1 + 1, x2 - 1, y2 - 1, z2 - 1, Blocks.AIR.getDefaultState());
        walls(x1, y1, z1, x2, y2, z2, wall);
        fill(x1, y1, z1, x2, y1, z2, floor);
        fill(x1, y2, z1, x2, y2, z2, ceiling);
    }

    public void air(int x1, int y1, int z1, int x2, int y2, int z2) {
        fill(x1, y1, z1, x2, y2, z2, Blocks.AIR.getDefaultState());
    }

    /** Filled ellipse disk (horizontal) centered at (cx, cz). */
    public void disk(int cx, int y, int cz, double rx, double rz, BlockState s) {
        int ix = (int) Math.ceil(rx), iz = (int) Math.ceil(rz);
        for (int dx = -ix; dx <= ix; dx++)
            for (int dz = -iz; dz <= iz; dz++)
                if ((dx * dx) / (rx * rx) + (dz * dz) / (rz * rz) <= 1.0) set(cx + dx, y, cz + dz, s);
    }

    /** Filled ellipsoid. */
    public void blob(int cx, int cy, int cz, double rx, double ry, double rz, BlockState s) {
        int ix = (int) Math.ceil(rx), iy = (int) Math.ceil(ry), iz = (int) Math.ceil(rz);
        for (int dy = -iy; dy <= iy; dy++)
            for (int dx = -ix; dx <= ix; dx++)
                for (int dz = -iz; dz <= iz; dz++) {
                    double v = (dx * dx) / (rx * rx) + (dy * dy) / (ry * ry) + (dz * dz) / (rz * rz);
                    if (v <= 1.0) set(cx + dx, cy + dy, cz + dz, s);
                }
    }

    /** Vertical cylinder. */
    public void cylinder(int cx, int y1, int cz, double r, int y2, BlockState s, boolean hollow) {
        int ir = (int) Math.ceil(r);
        for (int dx = -ir; dx <= ir; dx++)
            for (int dz = -ir; dz <= ir; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= r && (!hollow || d > r - 1.2)) fill(cx + dx, y1, cz + dz, cx + dx, y2, cz + dz, s);
            }
    }

    /** Dome (half ellipsoid shell) used for church cupolas and the Maidan globe. */
    public void dome(int cx, int y, int cz, double r, double h, BlockState s) {
        int ir = (int) Math.ceil(r), ih = (int) Math.ceil(h);
        for (int dy = 0; dy <= ih; dy++)
            for (int dx = -ir; dx <= ir; dx++)
                for (int dz = -ir; dz <= ir; dz++) {
                    double v = (dx * dx + dz * dz) / (r * r) + (dy * dy) / (h * h);
                    if (v <= 1.0 && v > 0.62) set(cx + dx, y + dy, cz + dz, s);
                }
    }

    /** Thin (about one block) hollow half-ellipsoid; the inside is cleared. */
    public void shell(int cx, int y, int cz, double r, double h, BlockState s) {
        int ir = (int) Math.ceil(r), ih = (int) Math.ceil(h);
        for (int dy = 0; dy <= ih; dy++)
            for (int dx = -ir; dx <= ir; dx++)
                for (int dz = -ir; dz <= ir; dz++) {
                    double v = (dx * dx + dz * dz) / (r * r) + (dy * dy) / (h * h);
                    double vi = (dx * dx + dz * dz) / ((r - 1.2) * (r - 1.2)) + (dy * dy) / ((h - 1.2) * (h - 1.2));
                    if (v <= 1.0 && vi > 1.0) set(cx + dx, y + dy, cz + dz, s);
                    else if (vi <= 1.0 && dy >= 1) set(cx + dx, y + dy, cz + dz, Blocks.AIR.getDefaultState());
                }
    }

    public boolean chance(float p) { return random.nextFloat() < p; }

    public int rnd(int bound) { return random.nextInt(bound); }

    public <T> T pick(T[] arr) { return arr[random.nextInt(arr.length)]; }
}
