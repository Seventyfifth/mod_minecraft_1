package com.socialrating.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallBannerBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** Street furniture, signs, chests and small props. */
public final class Decor {
    private Decor() {}

    // ------------------------------------------------------------------ text signs (text display entities)

    /**
     * Floating storefront text in front of a wall. {@code face} is the local direction the sign faces.
     * Text is JSON-free plain text; colour is RGB.
     */
    public static void sign(Canvas c, int x, int y, int z, Direction face, String text, int rgb, float scale, int bgArgb) {
        int X = c.wx(x, z), Z = c.wz(x, z);
        if (!c.inChunk(X, Z)) return;
        Direction wf = c.dir(face);
        double px = X + 0.5 + wf.getOffsetX() * 0.53;
        double pz = Z + 0.5 + wf.getOffsetZ() * 0.53;
        double py = Canvas.GROUND + y + 0.1;
        try {
            var world = c.world().toServerWorld();
            DisplayEntity.TextDisplayEntity e = new DisplayEntity.TextDisplayEntity(EntityType.TEXT_DISPLAY, world);
            NbtCompound n = new NbtCompound();
            String json = "{\"text\":\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\",\"color\":\"#" + String.format("%06X", rgb & 0xFFFFFF) + "\",\"bold\":true}";
            n.putString("text", json);
            n.putString("billboard", "fixed");
            n.putInt("background", bgArgb);
            n.putInt("line_width", 400);
            n.putString("alignment", "center");
            n.putBoolean("shadow", true);
            NbtCompound bright = new NbtCompound();
            bright.putInt("sky", 15);
            bright.putInt("block", 15);
            n.put("brightness", bright);
            NbtCompound tr = new NbtCompound();
            tr.put("left_rotation", floats(0, 0, 0, 1));
            tr.put("right_rotation", floats(0, 0, 0, 1));
            tr.put("translation", floats(0, 0, 0));
            float sc = scale * 2.0f;
            tr.put("scale", floats(sc, sc, sc));
            n.put("transformation", tr);
            e.readNbt(n);
            e.refreshPositionAndAngles(px, py, pz, wf.asRotation(), 0f);
            c.world().spawnEntity(e);
        } catch (Exception ignored) {
            // never let decoration break world generation
        }
    }

    private static NbtList floats(float... v) {
        NbtList l = new NbtList();
        for (float f : v) l.add(NbtFloat.of(f));
        return l;
    }

    // ------------------------------------------------------------------ containers

    public static void chest(Canvas c, int x, int y, int z, Direction facing, String lootTable) {
        c.set(x, y, z, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, facing));
        BlockPos p = c.worldPos(x, y, z);
        if (!c.inChunk(p.getX(), p.getZ())) return;
        BlockEntity be = c.world().getBlockEntity(p);
        if (be instanceof ChestBlockEntity chest) {
            chest.setLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, Identifier.of("socialrating", "chests/" + lootTable)), p.asLong() * 31L + lootTable.hashCode());
        }
    }

    // ------------------------------------------------------------------ street furniture

    public static void bench(Canvas c, int x, int y, int z, Direction facing) {
        // two oak stairs facing away from the backrest + armrests
        BlockState seat = Blocks.SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING, facing.getOpposite());
        Direction side = facing.rotateYClockwise();
        c.set(x, y, z, seat);
        c.set(x + side.getOffsetX(), y, z + side.getOffsetZ(), seat);
        c.set(x - side.getOffsetX(), y, z - side.getOffsetZ(), Blocks.SPRUCE_TRAPDOOR.getDefaultState().with(TrapdoorBlock.FACING, side.getOpposite()).with(TrapdoorBlock.OPEN, true));
        c.set(x + 2 * side.getOffsetX(), y, z + 2 * side.getOffsetZ(), Blocks.SPRUCE_TRAPDOOR.getDefaultState().with(TrapdoorBlock.FACING, side).with(TrapdoorBlock.OPEN, true));
    }

    public static void bin(Canvas c, int x, int y, int z) {
        c.set(x, y, z, Blocks.CAULDRON);
    }

    private static final BlockState[] CAR_COLORS = {
            Blocks.WHITE_CONCRETE.getDefaultState(), Blocks.BLACK_CONCRETE.getDefaultState(), Blocks.GRAY_CONCRETE.getDefaultState(),
            Blocks.RED_CONCRETE.getDefaultState(), Blocks.BLUE_CONCRETE.getDefaultState(), Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(),
            Blocks.YELLOW_CONCRETE.getDefaultState(), Blocks.GREEN_CONCRETE.getDefaultState()};
    private static final BlockState[] CAR_CARPETS = {
            Blocks.WHITE_CARPET.getDefaultState(), Blocks.BLACK_CARPET.getDefaultState(), Blocks.GRAY_CARPET.getDefaultState(),
            Blocks.RED_CARPET.getDefaultState(), Blocks.BLUE_CARPET.getDefaultState(), Blocks.LIGHT_GRAY_CARPET.getDefaultState(),
            Blocks.YELLOW_CARPET.getDefaultState(), Blocks.GREEN_CARPET.getDefaultState()};

    /** A parked car, 2 wide x 4 long, along local z (alongZ) or x. */
    public static void car(Canvas c, int x, int y, int z, boolean alongZ) {
        int i = c.rnd(CAR_COLORS.length);
        BlockState body = CAR_COLORS[i], hood = CAR_CARPETS[i];
        for (int a = 0; a < 4; a++)
            for (int b = 0; b < 2; b++) {
                int px = alongZ ? x + b : x + a, pz = alongZ ? z + a : z + b;
                c.set(px, y, pz, body);
                c.set(px, y + 1, pz, (a == 1 || a == 2) ? Blocks.TINTED_GLASS.getDefaultState() : hood);
            }
    }

    /** Marshrutka (minibus): yellow, 3 tall, 6 long. */
    public static void marshrutka(Canvas c, int x, int y, int z) {
        c.fill(x, y, z, x + 1, y + 1, z + 5, Blocks.YELLOW_CONCRETE);
        c.fill(x, y + 1, z + 1, x + 1, y + 1, z + 4, Blocks.GLASS_PANE);
        c.fill(x, y + 2, z, x + 1, y + 2, z + 5, Blocks.WHITE_CONCRETE);
        c.fill(x, y + 1, z, x + 1, y + 1, z, Blocks.BLACK_STAINED_GLASS);
    }

    /** Bus stop shelter (3 wide) with a bench. Front faces local north (towards z-). */
    public static void busStop(Canvas c, int x, int y, int z) {
        c.fill(x, y, z + 1, x + 4, y + 2, z + 1, Blocks.GLASS_PANE);
        c.fill(x, y, z, x, y + 2, z, Blocks.IRON_BARS);
        c.fill(x + 4, y, z, x + 4, y + 2, z, Blocks.IRON_BARS);
        c.fill(x, y + 3, z - 1, x + 4, y + 3, z + 1, Blocks.SMOOTH_STONE_SLAB.getDefaultState().with(SlabBlock.TYPE, SlabType.BOTTOM));
        bench(c, x + 2, y, z, Direction.NORTH);
        sign(c, x + 2, y + 3, z - 1, Direction.NORTH, "ЗУПИНКА", 0xFFFFFF, 0.6f, 0xCC1E5AA8);
    }

    /** A Kyiv "МАФ" kiosk (3x3) selling coffee / shawarma / cigarettes. */
    public static void kiosk(Canvas c, int x, int y, int z, Direction face, String label, BlockState color) {
        c.fill(x, y, z, x + 2, y + 2, z + 2, color);
        c.fill(x, y + 3, z, x + 2, y + 3, z + 2, Blocks.SMOOTH_QUARTZ_SLAB.getDefaultState());
        // service window on the front side
        int fx = x + 1 - face.getOffsetX() * -1 * 0, fz = z;
        if (face == Direction.NORTH) { c.set(x + 1, y + 1, z, Blocks.GLASS_PANE); fz = z; }
        if (face == Direction.SOUTH) { c.set(x + 1, y + 1, z + 2, Blocks.GLASS_PANE); fz = z + 2; }
        if (face == Direction.WEST) { c.set(x, y + 1, z + 1, Blocks.GLASS_PANE); fz = z + 1; fx = x; }
        if (face == Direction.EAST) { c.set(x + 2, y + 1, z + 1, Blocks.GLASS_PANE); fz = z + 1; fx = x + 2; }
        if (face == Direction.NORTH || face == Direction.SOUTH) fx = x + 1;
        c.set(x + 1, y + 2, z + 1, Blocks.SEA_LANTERN);
        sign(c, fx, y + 2, fz, face, label, 0xFFFFFF, 0.5f, 0xAA000000);
    }

    public static void flag(Canvas c, int x, int y, int z, int height) {
        c.fill(x, y, z, x, y + height, z, Blocks.IRON_BARS);
        c.fill(x + 1, y + height - 3, z, x + 4, y + height - 2, z, Blocks.YELLOW_WOOL);
        c.fill(x + 1, y + height - 1, z, x + 4, y + height, z, Blocks.BLUE_WOOL);
    }

    public static void fountain(Canvas c, int cx, int y, int cz, int r) {
        c.disk(cx, y, cz, r + 0.5, r + 0.5, Blocks.POLISHED_GRANITE.getDefaultState());
        c.disk(cx, y + 1, cz, r + 0.5, r + 0.5, Blocks.POLISHED_GRANITE.getDefaultState());
        c.disk(cx, y + 1, cz, r - 0.5, r - 0.5, Blocks.WATER.getDefaultState());
        c.fill(cx, y + 1, cz, cx, y + 3, cz, Blocks.QUARTZ_PILLAR);
        c.set(cx, y + 4, cz, Blocks.WATER);
    }

    public static void playground(Canvas c, int x, int y, int z) {
        c.fill(x, y - 1, z, x + 8, y - 1, z + 8, Blocks.ORANGE_TERRACOTTA);
        // swing
        c.fill(x + 1, y, z + 1, x + 1, y + 3, z + 1, Blocks.RED_CONCRETE);
        c.fill(x + 4, y, z + 1, x + 4, y + 3, z + 1, Blocks.RED_CONCRETE);
        c.fill(x + 1, y + 4, z + 1, x + 4, y + 4, z + 1, Blocks.RED_CONCRETE);
        c.set(x + 2, y + 3, z + 1, Blocks.CHAIN);
        c.set(x + 2, y + 2, z + 1, Blocks.CHAIN);
        c.set(x + 2, y + 1, z + 1, Blocks.OAK_PRESSURE_PLATE);
        // slide
        c.fill(x + 6, y, z + 4, x + 7, y + 2, z + 4, Blocks.YELLOW_CONCRETE);
        for (int i = 0; i < 3; i++) c.set(x + 6, y + 2 - i, z + 5 + i, Blocks.SMOOTH_QUARTZ_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH));
        // sandbox
        c.fill(x + 1, y, z + 5, x + 4, y, z + 7, Blocks.SPRUCE_SLAB);
        c.fill(x + 2, y, z + 6, x + 3, y, z + 6, Blocks.SAND);
    }

    public static void door(Canvas c, int x, int y, int z, net.minecraft.block.Block door, Direction facing) {
        BlockState s = door.getDefaultState().with(DoorBlock.FACING, facing);
        c.set(x, y, z, s.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        c.set(x, y + 1, z, s.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    public static void acUnit(Canvas c, int x, int y, int z, Direction out) {
        c.set(x + out.getOffsetX(), y, z + out.getOffsetZ(), Blocks.IRON_TRAPDOOR.getDefaultState()
                .with(TrapdoorBlock.FACING, out).with(TrapdoorBlock.OPEN, true).with(TrapdoorBlock.HALF, BlockHalf.BOTTOM));
    }

    public static void banner(Canvas c, int x, int y, int z, Direction facing, net.minecraft.block.Block wallBanner) {
        c.set(x, y, z, wallBanner.getDefaultState().with(WallBannerBlock.FACING, facing));
    }

    public static void table(Canvas c, int x, int y, int z) {
        c.set(x, y, z, Blocks.OAK_FENCE);
        c.set(x, y + 1, z, Blocks.OAK_PRESSURE_PLATE);
    }

    public static void stool(Canvas c, int x, int y, int z) {
        c.set(x, y, z, Blocks.SPRUCE_SLAB);
    }

    public static BlockState facing(BlockState s, Direction d) {
        return s.with(HorizontalFacingBlock.FACING, d);
    }
}
