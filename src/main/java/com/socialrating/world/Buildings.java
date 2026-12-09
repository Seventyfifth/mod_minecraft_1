package com.socialrating.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.util.math.Direction;

import static com.socialrating.world.CityLayout.District;

/**
 * Procedural generic buildings. Every method works in a 54 x 54 lot frame (0..53), front facade at z = 0.
 * The random generator in {@link Canvas#random} must be consumed identically no matter which chunk is
 * being generated, so never branch random calls on clipping.
 */
public final class Buildings {
    private Buildings() {}

    public static final int LOT = 54;

    static BlockState S(Block b) { return b.getDefaultState(); }

    // ------------------------------------------------------------------ dispatcher

    public static void generic(Canvas c, District d) {
        int roll = c.rnd(100);
        switch (d) {
            case CENTER -> {
                if (roll < 40) stalinka(c);
                else if (roll < 62) glassTower(c);
                else if (roll < 76) podil(c);
                else if (roll < 88) park(c);
                else if (roll < 94) church(c);
                else mall(c, "ЦУМ");
            }
            case PODIL -> {
                if (roll < 60) podil(c);
                else if (roll < 75) stalinka(c);
                else if (roll < 88) park(c);
                else church(c);
            }
            case PECHERSK -> {
                if (roll < 40) stalinka(c);
                else if (roll < 65) glassTower(c);
                else if (roll < 85) park(c);
                else church(c);
            }
            case OBOLON -> {
                if (roll < 35) panel(c, 9);
                else if (roll < 58) panel(c, 16);
                else if (roll < 80) newBuild(c);
                else if (roll < 92) park(c);
                else mall(c, "Сільпо");
            }
            case TROYESHCHYNA -> {
                if (roll < 40) panel(c, 16);
                else if (roll < 70) panel(c, 9);
                else if (roll < 80) garages(c);
                else if (roll < 92) park(c);
                else mall(c, "Епіцентр");
            }
            case LEFTBANK -> {
                if (roll < 30) panel(c, 9);
                else if (roll < 55) newBuild(c);
                else if (roll < 70) glassTower(c);
                else if (roll < 80) gasStation(c);
                else if (roll < 92) park(c);
                else mall(c, "Novus");
            }
            case MIXED -> {
                if (roll < 40) khrushchevka(c);
                else if (roll < 62) panel(c, 9);
                else if (roll < 72) stalinka(c);
                else if (roll < 84) park(c);
                else if (roll < 90) gasStation(c);
                else if (roll < 95) school(c);
                else garages(c);
            }
            case PRIVATE -> {
                if (roll < 85) privateSector(c);
                else if (roll < 93) park(c);
                else church(c);
            }
            case DARNYTSIA, INDUSTRIAL -> {
                if (roll < 40) factory(c);
                else if (roll < 60) warehouse(c);
                else if (roll < 75) garages(c);
                else if (roll < 85) constructionSite(c, false);
                else if (roll < 92) khrushchevka(c);
                else gasStation(c);
            }
            default -> park(c);
        }
    }

    // ------------------------------------------------------------------ shared pieces

    static final BlockState AIR = S(Blocks.AIR);
    static final BlockState FLOOR = S(Blocks.SMOOTH_STONE);
    static final BlockState LIGHT = S(Blocks.SEA_LANTERN);

    /** Front yard: lawn, a couple of chestnuts, a bench and a bin along the street. */
    static void frontYard(Canvas c, int depth) {
        Nature.lawn(c, 0, 0, LOT - 1, LOT - 1, 0.08f);
        c.fill(0, 0, 0, LOT - 1, 0, 1, S(Blocks.POLISHED_ANDESITE));
        for (int x = 5; x < LOT - 3; x += 14) Nature.tree(c, x, 1, 3, Nature.TreeKind.CHESTNUT);
        Decor.bench(c, 12, 1, 2, Direction.NORTH);
        Decor.bin(c, 15, 1, 2);
    }

    /**
     * Generic multi-storey block: perimeter walls with window grid, floors every {@code h} blocks,
     * ceiling lights, entrance with canopy on the front, flat roof with parapet and roof clutter.
     */
    static void block(Canvas c, int x1, int z1, int x2, int z2, int floors, int h,
                      BlockState wall, BlockState trim, BlockState window, BlockState frame,
                      int every, boolean seams) {
        int top = floors * h;
        c.fill(x1, 1, z1, x2, top, z2, wall);
        c.air(x1 + 1, 1, z1 + 1, x2 - 1, top - 1, z2 - 1);
        for (int f = 0; f < floors; f++) {
            int base = f * h;
            if (f > 0) c.fill(x1 + 1, base, z1 + 1, x2 - 1, base, z2 - 1, FLOOR);
            else c.fill(x1 + 1, 0, z1 + 1, x2 - 1, 0, z2 - 1, S(Blocks.POLISHED_ANDESITE));
            if (seams && f > 0) {
                c.walls(x1, base, z1, x2, base, z2, trim);
            }
            // windows on all four faces
            for (int wy = base + 1; wy <= base + Math.min(2, h - 2); wy++) {
                for (int x = x1 + 2; x <= x2 - 2; x++) {
                    if (Math.floorMod(x - x1 - 2, every) == 0 || (every > 2 && Math.floorMod(x - x1 - 2, every) == 1)) {
                        c.set(x, wy, z1, window);
                        c.set(x, wy, z2, window);
                    }
                }
                for (int z = z1 + 2; z <= z2 - 2; z++) {
                    if (Math.floorMod(z - z1 - 2, every) == 0 || (every > 2 && Math.floorMod(z - z1 - 2, every) == 1)) {
                        c.set(x1, wy, z, window);
                        c.set(x2, wy, z, window);
                    }
                }
            }
            // ceiling lights (built into the slab above)
            int ly = base + h;
            for (int x = x1 + 3; x < x2 - 1; x += 6)
                for (int z = z1 + 3; z < z2 - 1; z += 6)
                    c.set(x, ly, z, LIGHT);
        }
        // roof + parapet
        c.fill(x1, top, z1, x2, top, z2, S(Blocks.GRAY_CONCRETE));
        c.walls(x1, top + 1, z1, x2, top + 1, z2, trim);
        if (frame != null) {
            // window frames as vertical pilasters every 'every' columns on the front
            for (int x = x1; x <= x2; x += Math.max(every, 3)) c.fill(x, 1, z1, x, top, z1, frame);
        }
    }

    static void entrance(Canvas c, int x, int z, BlockState canopy, Block door) {
        c.air(x - 1, 1, z, x + 1, 3, z);
        Decor.door(c, x, 1, z, door, Direction.NORTH);
        c.set(x - 1, 1, z, S(Blocks.GLASS_PANE));
        c.set(x + 1, 1, z, S(Blocks.GLASS_PANE));
        c.fill(x - 1, 3, z, x + 1, 3, z, S(Blocks.GLASS));
        c.fill(x - 2, 4, z - 2, x + 2, 4, z - 1, canopy);
        c.set(x, 3, z - 1, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
        c.fill(x - 1, 0, z - 2, x + 1, 0, z - 1, S(Blocks.SMOOTH_STONE));
    }

    static void roofClutter(Canvas c, int x1, int z1, int x2, int z2, int top) {
        // elevator machine room
        int mx = x1 + 2 + c.rnd(Math.max(1, x2 - x1 - 8)), mz = z1 + 2 + c.rnd(Math.max(1, z2 - z1 - 6));
        c.fill(mx, top + 1, mz, mx + 4, top + 3, mz + 3, S(Blocks.LIGHT_GRAY_CONCRETE));
        Decor.door(c, mx + 2, top + 1, mz, Blocks.IRON_DOOR, Direction.NORTH);
        int ax = x1 + 3 + c.rnd(Math.max(1, x2 - x1 - 6)), az = z1 + 3 + c.rnd(Math.max(1, z2 - z1 - 6));
        c.fill(ax, top + 1, az, ax, top + 5, az, S(Blocks.LIGHTNING_ROD));
        int dx = x1 + 2 + c.rnd(Math.max(1, x2 - x1 - 4)), dz = z1 + 2 + c.rnd(Math.max(1, z2 - z1 - 4));
        c.set(dx, top + 1, dz, S(Blocks.IRON_BARS));
        c.set(dx, top + 2, dz, S(Blocks.WHITE_BANNER));
        for (int i = 0; i < 3; i++) {
            int vx = x1 + 2 + c.rnd(Math.max(1, x2 - x1 - 4)), vz = z1 + 2 + c.rnd(Math.max(1, z2 - z1 - 4));
            c.set(vx, top + 1, vz, S(Blocks.IRON_BLOCK));
        }
    }

    static void ladderShaft(Canvas c, int x, int z, int top) {
        for (int y = 1; y <= top + 1; y++) {
            c.set(x, y, z, S(Blocks.LADDER).with(LadderBlock.FACING, Direction.SOUTH));
        }
        c.air(x, top, z, x, top, z);
        c.set(x, top + 1, z, AIR);
    }

    // ------------------------------------------------------------------ residential

    private static final BlockState[] BALCONY = {
            S(Blocks.WHITE_CONCRETE), S(Blocks.LIGHT_BLUE_TERRACOTTA), S(Blocks.GLASS), S(Blocks.BROWN_TERRACOTTA),
            S(Blocks.WHITE_TERRACOTTA), S(Blocks.CYAN_TERRACOTTA), S(Blocks.LIGHT_GRAY_CONCRETE), S(Blocks.YELLOW_TERRACOTTA)};

    /** Soviet panel block, 9 or 16 floors, with a patchwork of glazed balconies and 3 entrances. */
    public static void panel(Canvas c, int floors) {
        frontYard(c, 6);
        boolean tower = floors > 10;
        int x1 = tower ? 12 : 4, x2 = tower ? 41 : 49, z1 = 12, z2 = tower ? 38 : 25;
        BlockState wall = c.chance(0.5f) ? S(Blocks.WHITE_CONCRETE) : S(Blocks.LIGHT_GRAY_CONCRETE);
        BlockState trim = S(Blocks.LIGHT_GRAY_CONCRETE);
        if (wall.isOf(Blocks.LIGHT_GRAY_CONCRETE)) trim = S(Blocks.WHITE_CONCRETE);
        BlockState stripe = c.pick(new BlockState[]{S(Blocks.BLUE_TERRACOTTA), S(Blocks.ORANGE_TERRACOTTA), S(Blocks.LIGHT_BLUE_CONCRETE), S(Blocks.YELLOW_TERRACOTTA)});
        block(c, x1, z1, x2, z2, floors, 3, wall, trim, S(Blocks.GLASS_PANE), null, 3, true);
        int top = floors * 3;
        // coloured vertical stripe on the corners
        c.fill(x1, 1, z1, x1, top, z1, stripe);
        c.fill(x2, 1, z1, x2, top, z1, stripe);
        c.fill(x1, 1, z2, x1, top, z2, stripe);
        c.fill(x2, 1, z2, x2, top, z2, stripe);
        // balconies on the front, every 3rd window column, floors 2+
        for (int f = 1; f < floors; f++) {
            for (int x = x1 + 2; x + 1 <= x2 - 2; x += 6) {
                int y = f * 3;
                BlockState b = BALCONY[c.rnd(BALCONY.length)];
                c.fill(x, y, z1 - 1, x + 1, y, z1 - 1, S(Blocks.SMOOTH_STONE_SLAB).with(SlabBlock.TYPE, SlabType.TOP));
                c.fill(x, y + 1, z1 - 1, x + 1, y + 1, z1 - 1, b);
                if (c.chance(0.4f)) c.fill(x, y + 2, z1 - 1, x + 1, y + 2, z1 - 1, S(Blocks.GLASS_PANE));
                if (c.chance(0.15f)) Decor.acUnit(c, x + 2, y + 2, z1, Direction.NORTH);
            }
        }
        // entrances (під'їзди) with benches for the grannies
        int entries = tower ? 1 : 3;
        for (int i = 0; i < entries; i++) {
            int ex = tower ? (x1 + x2) / 2 : x1 + 8 + i * 15;
            entrance(c, ex, z1, S(Blocks.SMOOTH_STONE_SLAB), Blocks.IRON_DOOR);
            Decor.bench(c, ex + 3, 1, z1 - 3, Direction.NORTH);
        }
        roofClutter(c, x1, z1, x2, z2, top);
        ladderShaft(c, x2 - 1, z2 - 1, top);
        // courtyard: playground + parked cars
        if (!tower) {
            Decor.playground(c, 6, 1, 32);
            for (int i = 0; i < 4; i++) Decor.car(c, 22 + i * 5, 1, 32 + c.rnd(2), true);
            Nature.tree(c, 44, 1, 36, Nature.TreeKind.POPLAR);
            Nature.tree(c, 48, 1, 44, Nature.TreeKind.BIRCH);
        } else {
            Decor.playground(c, 4, 1, 42);
            Decor.car(c, 44, 1, 42, true);
            Decor.car(c, 47, 1, 43, true);
        }
        Decor.sign(c, (x1 + x2) / 2 + 4, 4, z1, Direction.NORTH, String.valueOf(1 + c.rnd(120)), 0xFFFFFF, 1.0f, 0xFF1E5AA8);
    }

    /** Five-storey brick "khrushchevka". */
    public static void khrushchevka(Canvas c) {
        frontYard(c, 6);
        BlockState wall = c.pick(new BlockState[]{S(Blocks.BRICKS), S(Blocks.WHITE_TERRACOTTA), S(Blocks.SMOOTH_SANDSTONE)});
        int x1 = 4, x2 = 49, z1 = 14, z2 = 26;
        block(c, x1, z1, x2, z2, 5, 3, wall, S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), null, 3, false);
        // pitched slate roof (khrushchevkas in Kyiv often have one)
        for (int i = 0; i <= (z2 - z1) / 2; i++) {
            c.fill(x1, 16 + i, z1 + i, x2, 16 + i, z1 + i, S(Blocks.DEEPSLATE_TILE_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
            c.fill(x1, 16 + i, z2 - i, x2, 16 + i, z2 - i, S(Blocks.DEEPSLATE_TILE_STAIRS).with(StairsBlock.FACING, Direction.NORTH));
        }
        c.fill(x1, 16 + (z2 - z1) / 2, z1 + (z2 - z1) / 2, x2, 16 + (z2 - z1) / 2, z1 + (z2 - z1) / 2, S(Blocks.DEEPSLATE_TILE_SLAB));
        for (int i = 0; i < 4; i++) {
            int ex = x1 + 6 + i * 11;
            entrance(c, ex, z1, S(Blocks.SMOOTH_STONE_SLAB), Blocks.SPRUCE_DOOR);
            if (i % 2 == 0) Decor.bench(c, ex + 3, 1, z1 - 3, Direction.NORTH);
        }
        for (int f = 1; f < 5; f++)
            for (int x = x1 + 3; x < x2 - 2; x += 9) {
                c.fill(x, f * 3, z1 - 1, x + 1, f * 3, z1 - 1, S(Blocks.SMOOTH_STONE_SLAB).with(SlabBlock.TYPE, SlabType.TOP));
                c.fill(x, f * 3 + 1, z1 - 1, x + 1, f * 3 + 1, z1 - 1, S(Blocks.IRON_BARS));
            }
        // garden of the ground-floor granny
        for (int x = 6; x < 20; x++) for (int z = 31; z < 37; z++) {
            c.set(x, 0, z, S(Blocks.FARMLAND));
            c.set(x, 1, z, (x % 3 == 0 ? S(Blocks.POTATOES) : S(Blocks.CARROTS)).with(CropBlock.AGE, 7));
        }
        c.fill(5, 1, 30, 20, 1, 30, S(Blocks.SPRUCE_FENCE));
        Nature.tree(c, 30, 1, 40, Nature.TreeKind.APPLE);
        Nature.tree(c, 44, 1, 38, Nature.TreeKind.CHESTNUT);
        Decor.car(c, 36, 1, 44, false);
        Decor.car(c, 24, 1, 46, false);
        // clothes line
        c.fill(22, 1, 34, 22, 3, 34, S(Blocks.OAK_FENCE));
        c.fill(28, 1, 34, 28, 3, 34, S(Blocks.OAK_FENCE));
        c.fill(23, 3, 34, 27, 3, 34, S(Blocks.WHITE_WOOL));
        c.set(25, 2, 34, S(Blocks.LIGHT_BLUE_WOOL));
    }

    /** Stalin-era Khreshchatyk style building with shops on the ground floor and a corner tower. */
    public static void stalinka(Canvas c) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.POLISHED_ANDESITE));
        BlockState wall = c.pick(new BlockState[]{S(Blocks.SMOOTH_SANDSTONE), S(Blocks.CALCITE), S(Blocks.SMOOTH_QUARTZ)});
        BlockState accent = c.pick(new BlockState[]{S(Blocks.CUT_SANDSTONE), S(Blocks.ORANGE_TERRACOTTA), S(Blocks.BRICKS)});
        int floors = 6 + c.rnd(3);
        int x1 = 2, x2 = 51, z1 = 4, z2 = 22;
        block(c, x1, z1, x2, z2, floors, 4, wall, S(Blocks.SMOOTH_QUARTZ), S(Blocks.GLASS_PANE), accent, 3, true);
        int top = floors * 4;
        // ground floor: tall shop windows and awnings
        c.fill(x1 + 1, 1, z1, x2 - 1, 3, z1, S(Blocks.GLASS_PANE));
        for (int x = x1; x <= x2; x += 8) c.fill(x, 1, z1, x, 4, z1, accent);
        String[] shops = {"АПТЕКА", "КАВА", "ПРОДУКТИ 24", "ЛОМБАРД", "КВІТИ", "ОБМІН ВАЛЮТ", "ОПТИКА", "БАНК", "СЕКОНД ХЕНД", "ВАРЕНИЧНА"};
        int[] colors = {0x2ECC71, 0xD35400, 0x3498DB, 0xF1C40F, 0xE91E63, 0x27AE60, 0x9B59B6, 0x16A085, 0xE67E22, 0xC0392B};
        for (int i = 0; i < 3; i++) {
            int sx = x1 + 6 + i * 16;
            int k = c.rnd(shops.length);
            Decor.sign(c, sx, 3, z1, Direction.NORTH, shops[k], 0xFFFFFF, 0.9f, 0xE0000000 | colors[k]);
            BlockState awn = c.pick(new BlockState[]{S(Blocks.RED_CARPET), S(Blocks.GREEN_CARPET), S(Blocks.BLUE_CARPET)});
            c.fill(sx - 2, 4, z1 - 1, sx + 2, 4, z1 - 1, S(Blocks.SMOOTH_SANDSTONE_SLAB).with(SlabBlock.TYPE, SlabType.TOP));
            c.fill(sx - 2, 5, z1 - 1, sx + 2, 5, z1 - 1, awn);
            Decor.door(c, sx, 1, z1, Blocks.DARK_OAK_DOOR, Direction.NORTH);
        }
        // cornice
        c.fill(x1 - 1, top, z1 - 1, x2 + 1, top, z1 - 1, S(Blocks.SMOOTH_QUARTZ_STAIRS).with(StairsBlock.FACING, Direction.SOUTH).with(StairsBlock.HALF, net.minecraft.block.enums.BlockHalf.TOP));
        // corner tower with spire
        if (c.chance(0.6f)) {
            c.fill(x2 - 5, top, z1, x2, top + 6, z1 + 5, wall);
            c.fill(x2 - 4, top + 2, z1, x2 - 1, top + 4, z1, S(Blocks.GLASS_PANE));
            c.fill(x2 - 4, top + 7, z1 + 1, x2 - 1, top + 7, z1 + 4, accent);
            c.fill(x2 - 3, top + 8, z1 + 2, x2 - 2, top + 10, z1 + 3, accent);
            c.fill(x2 - 3, top + 11, z1 + 2, x2 - 3, top + 15, z1 + 2, S(Blocks.LIGHTNING_ROD));
            c.set(x2 - 3, top + 5, z1 - 1, S(Blocks.GOLD_BLOCK));
        }
        roofClutter(c, x1, z1, x2, z2, top);
        // back courtyard with a wing
        block(c, 2, 22, 14, 50, floors - 1, 4, wall, S(Blocks.SMOOTH_QUARTZ), S(Blocks.GLASS_PANE), null, 3, true);
        block(c, 39, 22, 51, 50, floors - 1, 4, wall, S(Blocks.SMOOTH_QUARTZ), S(Blocks.GLASS_PANE), null, 3, true);
        Nature.lawn(c, 15, 23, 38, 50, 0.1f);
        Nature.tree(c, 22, 1, 34, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 32, 1, 42, Nature.TreeKind.CHESTNUT);
        Decor.bench(c, 26, 1, 30, Direction.SOUTH);
        Decor.car(c, 18, 1, 44, true);
        // street trees
        for (int x = 6; x < LOT - 2; x += 12) {
            c.fill(x - 1, 0, 1, x + 1, 0, 2, S(Blocks.COARSE_DIRT));
            Nature.tree(c, x, 1, 1, Nature.TreeKind.CHESTNUT);
        }
    }

    /** Modern glass office tower with setbacks. */
    public static void glassTower(Canvas c) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.SMOOTH_STONE));
        BlockState glass = c.pick(new BlockState[]{S(Blocks.LIGHT_BLUE_STAINED_GLASS), S(Blocks.CYAN_STAINED_GLASS), S(Blocks.GRAY_STAINED_GLASS), S(Blocks.BLUE_STAINED_GLASS)});
        BlockState frame = c.pick(new BlockState[]{S(Blocks.LIGHT_GRAY_CONCRETE), S(Blocks.WHITE_CONCRETE), S(Blocks.BLACK_CONCRETE)});
        int f1 = 8 + c.rnd(6), f2 = 6 + c.rnd(10);
        glassBox(c, 8, 8, 45, 45, 0, f1, glass, frame);
        glassBox(c, 13, 13, 40, 40, f1 * 4, f2, glass, frame);
        int top = (f1 + f2) * 4;
        c.fill(24, top + 1, 24, 29, top + 4, 29, frame);
        c.fill(26, top + 5, 26, 27, top + 14, 27, S(Blocks.IRON_BARS));
        c.set(26, top + 15, 26, S(Blocks.REDSTONE_LAMP));
        c.set(26, top + 15, 26, S(Blocks.SHROOMLIGHT));
        // lobby
        c.air(23, 1, 8, 30, 4, 8);
        c.fill(23, 1, 8, 30, 4, 8, S(Blocks.GLASS_PANE));
        Decor.door(c, 26, 1, 8, Blocks.IRON_DOOR, Direction.NORTH);
        Decor.door(c, 27, 1, 8, Blocks.IRON_DOOR, Direction.NORTH);
        String[] names = {"БІЗНЕС-ЦЕНТР «ПАРУС»", "IT-PARK", "ГОЛОВНИЙ ОФІС", "ГЕНЕРАЛ ПЛАЗА", "КИЇВ СІТІ"};
        Decor.sign(c, 26, 6, 8, Direction.NORTH, c.pick(names), 0xFFFFFF, 1.4f, 0x00000000);
        for (int x = 2; x < LOT - 2; x += 10) Nature.tree(c, x, 1, 3, Nature.TreeKind.POPLAR);
        for (int i = 0; i < 5; i++) Decor.car(c, 3 + i * 4, 1, 48, true);
    }

    static void glassBox(Canvas c, int x1, int z1, int x2, int z2, int y0, int floors, BlockState glass, BlockState frame) {
        int top = y0 + floors * 4;
        c.fill(x1, y0 + 1, z1, x2, top, z2, glass);
        c.air(x1 + 1, y0 + 1, z1 + 1, x2 - 1, top - 1, z2 - 1);
        for (int f = 0; f <= floors; f++) {
            int y = y0 + f * 4;
            c.walls(x1, y, z1, x2, y, z2, frame);
            if (f > 0 && f < floors) c.fill(x1 + 1, y, z1 + 1, x2 - 1, y, z2 - 1, FLOOR);
            if (f < floors) for (int x = x1 + 4; x < x2; x += 7) for (int z = z1 + 4; z < z2; z += 7) c.set(x, y + 4, z, LIGHT);
        }
        for (int x = x1; x <= x2; x += 4) {
            c.fill(x, y0 + 1, z1, x, top, z1, frame);
            c.fill(x, y0 + 1, z2, x, top, z2, frame);
        }
        for (int z = z1; z <= z2; z += 4) {
            c.fill(x1, y0 + 1, z, x1, top, z, frame);
            c.fill(x2, y0 + 1, z, x2, top, z, frame);
        }
        c.fill(x1, top, z1, x2, top, z2, frame);
    }

    /** Modern "ЖК" with colourful panels and an underground-parking ramp look. */
    public static void newBuild(Canvas c) {
        frontYard(c, 6);
        BlockState accent = c.pick(new BlockState[]{S(Blocks.ORANGE_CONCRETE), S(Blocks.YELLOW_CONCRETE), S(Blocks.LIGHT_BLUE_CONCRETE), S(Blocks.LIME_CONCRETE), S(Blocks.RED_TERRACOTTA)});
        int floors = 14 + c.rnd(10);
        for (int t = 0; t < 2; t++) {
            int x1 = 4 + t * 26, x2 = x1 + 19, z1 = 10, z2 = 29;
            block(c, x1, z1, x2, z2, floors, 3, S(Blocks.WHITE_CONCRETE), S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), null, 2, false);
            for (int x = x1 + 3; x < x2; x += 5) c.fill(x, 1, z1, x, floors * 3, z1, accent);
            for (int z = z1 + 3; z < z2; z += 5) c.fill(x1, 1, z, x1, floors * 3, z, accent);
            entrance(c, (x1 + x2) / 2, z1, S(Blocks.BLACK_CONCRETE), Blocks.IRON_DOOR);
            roofClutter(c, x1, z1, x2, z2, floors * 3);
        }
        Decor.sign(c, 26, 6, 10, Direction.NORTH, c.pick(new String[]{"ЖК «КОМФОРТ ТАУН»", "ЖК «ЧАРІВНИЙ»", "ЖК «НОВА АНГЛІЯ»", "ЖК «ЩАСЛИВИЙ»"}), 0xFFFFFF, 1.1f, 0xCC000000 | 0x333333);
        Decor.playground(c, 22, 1, 36);
        Nature.tree(c, 8, 1, 40, Nature.TreeKind.BIRCH);
        Nature.tree(c, 44, 1, 40, Nature.TreeKind.BIRCH);
        for (int i = 0; i < 6; i++) Decor.car(c, 4 + i * 8, 1, 48, false);
    }

    /** Old Podil: a row of colourful 3-4 storey houses with pitched roofs and cafes. */
    public static void podil(Canvas c) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.STONE_BRICKS));
        BlockState[] walls = {S(Blocks.PINK_TERRACOTTA), S(Blocks.YELLOW_TERRACOTTA), S(Blocks.WHITE_TERRACOTTA), S(Blocks.LIGHT_BLUE_TERRACOTTA), S(Blocks.LIME_TERRACOTTA), S(Blocks.ORANGE_TERRACOTTA)};
        String[] cafes = {"КАВ'ЯРНЯ", "ПИВО", "ВАРЕНИКИ", "ХІНКАЛЬНЯ", "БАР «ПІД ЛИПОЮ»", "ГАЛЕРЕЯ", "ВІНІЛ", "КНИГАРНЯ", "ПЕКАРНЯ"};
        int x = 1;
        int idx = 0;
        while (x < LOT - 8) {
            int w = 11 + c.rnd(6);
            if (x + w > LOT - 1) w = LOT - 1 - x;
            int floors = 3 + c.rnd(2);
            BlockState wall = walls[c.rnd(walls.length)];
            int x2 = x + w - 1;
            block(c, x, 3, x2, 18, floors, 4, wall, S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), null, 3, true);
            int top = floors * 4;
            // pitched roof
            BlockState roof = c.chance(0.5f) ? S(Blocks.BRICK_STAIRS) : S(Blocks.DEEPSLATE_TILE_STAIRS);
            for (int i = 0; i <= 7; i++) {
                c.fill(x, top + 1 + i, 3 + i, x2, top + 1 + i, 3 + i, roof.with(StairsBlock.FACING, Direction.SOUTH));
                c.fill(x, top + 1 + i, 18 - i, x2, top + 1 + i, 18 - i, roof.with(StairsBlock.FACING, Direction.NORTH));
                c.fill(x, top + 1 + i, 4 + i, x, top + 1 + i, 17 - i, wall);
                c.fill(x2, top + 1 + i, 4 + i, x2, top + 1 + i, 17 - i, wall);
            }
            c.fill(x, top + 9, 10, x2, top + 9, 11, roof.isOf(Blocks.BRICK_STAIRS) ? S(Blocks.BRICK_SLAB) : S(Blocks.DEEPSLATE_TILE_SLAB));
            // cafe on ground floor
            int mid = (x + x2) / 2;
            c.fill(x + 2, 1, 3, x2 - 2, 3, 3, S(Blocks.GLASS_PANE));
            Decor.door(c, mid, 1, 3, Blocks.SPRUCE_DOOR, Direction.NORTH);
            String name = cafes[c.rnd(cafes.length)];
            Decor.sign(c, mid, 4, 3, Direction.NORTH, name, 0xFFF3C4, 0.7f, 0xD0402010);
            // terrace
            if (c.chance(0.6f)) {
                Decor.table(c, mid - 3, 1, 0);
                Decor.table(c, mid + 3, 1, 0);
                Decor.stool(c, mid - 4, 1, 0);
                Decor.stool(c, mid + 4, 1, 0);
                c.fill(x + 1, 4, 1, x2 - 1, 4, 2, c.chance(0.5f) ? S(Blocks.RED_CARPET) : S(Blocks.GREEN_CARPET));
                c.fill(x + 1, 3, 2, x2 - 1, 3, 2, S(Blocks.AIR));
            }
            // flower boxes
            for (int f = 1; f < floors; f++) for (int wx = x + 2; wx < x2 - 1; wx += 3) {
                if (c.chance(0.35f)) c.set(wx, f * 4 + 1, 2, S(Blocks.FLOWER_POT));
            }
            x = x2 + 2;
            idx++;
        }
        // back yard
        Nature.lawn(c, 0, 20, LOT - 1, LOT - 1, 0.15f);
        Nature.tree(c, 10, 1, 32, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 40, 1, 40, Nature.TreeKind.OAK);
        Decor.bench(c, 25, 1, 30, Direction.SOUTH);
        Decor.car(c, 20, 1, 44, false);
    }

    /** Private sector: four plots with houses, gardens, fences and the occasional greenhouse. */
    public static void privateSector(Canvas c) {
        Nature.lawn(c, 0, 0, LOT - 1, LOT - 1, 0.12f);
        for (int px = 0; px < 2; px++)
            for (int pz = 0; pz < 2; pz++) {
                int ox = px * 27, oz = pz * 27;
                house(c, ox, oz, pz == 0);
            }
    }

    static void house(Canvas c, int ox, int oz, boolean faceNorth) {
        BlockState fence = c.pick(new BlockState[]{S(Blocks.SPRUCE_FENCE), S(Blocks.DARK_OAK_FENCE), S(Blocks.IRON_BARS), S(Blocks.BIRCH_FENCE)});
        c.walls(ox + 1, 1, oz + 1, ox + 25, 1, oz + 25, fence);
        int gz = faceNorth ? oz + 1 : oz + 25;
        c.air(ox + 11, 1, gz, ox + 13, 1, gz);
        c.set(ox + 12, 1, gz, S(Blocks.SPRUCE_FENCE_GATE));
        boolean old = c.chance(0.4f);
        BlockState wall = old ? S(Blocks.WHITE_TERRACOTTA) : c.pick(new BlockState[]{S(Blocks.BRICKS), S(Blocks.SMOOTH_SANDSTONE), S(Blocks.LIGHT_GRAY_CONCRETE), S(Blocks.YELLOW_TERRACOTTA)});
        BlockState roof = old ? S(Blocks.SPRUCE_STAIRS) : c.pick(new BlockState[]{S(Blocks.DEEPSLATE_TILE_STAIRS), S(Blocks.RED_NETHER_BRICK_STAIRS), S(Blocks.MUD_BRICK_STAIRS)});
        int hx1 = ox + 6, hx2 = ox + 18, hz1 = faceNorth ? oz + 6 : oz + 12, hz2 = hz1 + 8;
        int floors = old ? 1 : 1 + c.rnd(2);
        int top = floors * 4;
        c.fill(hx1, 1, hz1, hx2, top, hz2, wall);
        c.air(hx1 + 1, 1, hz1 + 1, hx2 - 1, top - 1, hz2 - 1);
        c.fill(hx1 + 1, 0, hz1 + 1, hx2 - 1, 0, hz2 - 1, S(Blocks.SPRUCE_PLANKS));
        if (floors == 2) c.fill(hx1 + 1, 4, hz1 + 1, hx2 - 1, 4, hz2 - 1, S(Blocks.SPRUCE_PLANKS));
        BlockState win = old ? S(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE) : S(Blocks.GLASS_PANE);
        for (int f = 0; f < floors; f++) {
            for (int x = hx1 + 2; x < hx2 - 1; x += 4) {
                c.fill(x, f * 4 + 2, hz1, x + 1, f * 4 + 2, hz1, win);
                c.fill(x, f * 4 + 2, hz2, x + 1, f * 4 + 2, hz2, win);
                if (old) {
                    c.set(x - 1, f * 4 + 2, hz1, S(Blocks.BLUE_TERRACOTTA));
                    c.set(x + 2, f * 4 + 2, hz1, S(Blocks.BLUE_TERRACOTTA));
                }
            }
            c.set(hx1 + 3, 3, hz1 + 4, LIGHT);
        }
        Direction front = faceNorth ? Direction.NORTH : Direction.SOUTH;
        Decor.door(c, (hx1 + hx2) / 2, 1, faceNorth ? hz1 : hz2, Blocks.OAK_DOOR, front);
        for (int i = 0; i <= 4; i++) {
            c.fill(hx1 - 1, top + 1 + i, hz1 - 1 + i, hx2 + 1, top + 1 + i, hz1 - 1 + i, roof.with(StairsBlock.FACING, Direction.SOUTH));
            c.fill(hx1 - 1, top + 1 + i, hz2 + 1 - i, hx2 + 1, top + 1 + i, hz2 + 1 - i, roof.with(StairsBlock.FACING, Direction.NORTH));
            c.fill(hx1, top + 1 + i, hz1 + i, hx1, top + 1 + i, hz2 - i, wall);
            c.fill(hx2, top + 1 + i, hz1 + i, hx2, top + 1 + i, hz2 - i, wall);
        }
        // chimney
        c.fill(hx2 - 2, top + 1, hz1 + 2, hx2 - 2, top + 6, hz1 + 2, S(Blocks.BRICKS));
        // garden
        int gz1 = faceNorth ? oz + 17 : oz + 3, gz2 = gz1 + 6;
        for (int x = ox + 3; x <= ox + 14; x++) for (int z = gz1; z <= gz2; z++) {
            c.set(x, 0, z, S(Blocks.FARMLAND));
            BlockState crop = (z % 2 == 0) ? S(Blocks.POTATOES) : (x % 4 == 0 ? S(Blocks.BEETROOTS) : S(Blocks.CARROTS));
            c.set(x, 1, z, crop.isOf(Blocks.BEETROOTS) ? crop.with(net.minecraft.block.BeetrootsBlock.AGE, 3) : crop.with(CropBlock.AGE, 7));
        }
        Nature.tree(c, ox + 21, 1, gz1 + 2, Nature.TreeKind.APPLE);
        if (c.chance(0.4f)) { // greenhouse
            c.fill(ox + 17, 1, gz1, ox + 23, 3, gz1 + 5, S(Blocks.GLASS));
            c.air(ox + 18, 1, gz1 + 1, ox + 22, 2, gz1 + 4);
            c.fill(ox + 18, 1, gz1 + 1, ox + 22, 1, gz1 + 4, S(Blocks.SWEET_BERRY_BUSH));
        } else if (c.chance(0.5f)) { // well
            c.fill(ox + 20, 1, gz1 + 4, ox + 22, 1, gz1 + 6, S(Blocks.COBBLESTONE));
            c.set(ox + 21, 1, gz1 + 5, S(Blocks.WATER));
            c.fill(ox + 20, 2, gz1 + 4, ox + 20, 3, gz1 + 4, S(Blocks.OAK_FENCE));
            c.fill(ox + 22, 2, gz1 + 6, ox + 22, 3, gz1 + 6, S(Blocks.OAK_FENCE));
            c.fill(ox + 20, 4, gz1 + 4, ox + 22, 4, gz1 + 6, S(Blocks.SPRUCE_SLAB));
        }
        // doghouse & car
        c.fill(ox + 3, 1, hz1, ox + 4, 1, hz1 + 1, S(Blocks.SPRUCE_PLANKS));
        c.fill(ox + 3, 2, hz1, ox + 4, 2, hz1 + 1, S(Blocks.SPRUCE_SLAB));
        if (c.chance(0.5f)) Decor.car(c, ox + 20, 1, faceNorth ? oz + 4 : oz + 18, true);
    }

    // ------------------------------------------------------------------ industry

    public static void factory(Canvas c) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.GRAY_CONCRETE_POWDER));
        c.walls(0, 1, 0, LOT - 1, 2, LOT - 1, S(Blocks.ANDESITE_WALL));
        c.air(22, 1, 0, 31, 2, 0);
        BlockState wall = c.pick(new BlockState[]{S(Blocks.BRICKS), S(Blocks.LIGHT_GRAY_CONCRETE), S(Blocks.GRAY_TERRACOTTA)});
        c.fill(4, 1, 8, 40, 10, 40, wall);
        c.air(5, 1, 9, 39, 9, 39);
        for (int x = 6; x < 40; x += 4) c.fill(x, 5, 8, x + 1, 8, 8, S(Blocks.GLASS_PANE));
        // saw-tooth roof
        for (int z = 8; z <= 40; z += 4) {
            for (int i = 0; i < 4; i++) c.fill(4, 11 + i, z + i, 40, 11 + i, z + i, i == 3 ? S(Blocks.GLASS) : S(Blocks.IRON_BLOCK));
        }
        c.air(18, 1, 8, 25, 6, 8);
        c.fill(18, 1, 8, 25, 6, 8, S(Blocks.IRON_BARS));
        // chimney with red-white stripes
        for (int y = 1; y <= 38; y++) {
            BlockState s = ((y / 4) % 2 == 0) ? S(Blocks.RED_TERRACOTTA) : S(Blocks.WHITE_TERRACOTTA);
            c.cylinder(47, y, 47, 2.4, y, s, true);
        }
        // containers
        BlockState[] cont = {S(Blocks.BLUE_CONCRETE), S(Blocks.RED_CONCRETE), S(Blocks.GREEN_CONCRETE), S(Blocks.ORANGE_CONCRETE)};
        for (int i = 0; i < 3; i++) {
            BlockState k = cont[c.rnd(cont.length)];
            c.fill(43, 1 + i * 3, 4 + i % 2 * 6, 50, 3 + i * 3, 7 + i % 2 * 6, k);
        }
        Decor.chest(c, 38, 1, 38, Direction.NORTH, "factory");
        Decor.sign(c, 26, 12, 8, Direction.NORTH, c.pick(new String[]{"ЗАВОД «БІЛЬШОВИК»", "КИЇВСЬКИЙ ЗАВОД ВАРЕНИКІВ", "КОМБІНАТ «РОСИНКА»", "ДЕПО"}), 0xFFFFFF, 1.2f, 0xC0202020);
    }

    public static void warehouse(Canvas c) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.GRAY_CONCRETE_POWDER));
        c.fill(3, 1, 6, 50, 8, 46, S(Blocks.LIGHT_GRAY_CONCRETE));
        c.air(4, 1, 7, 49, 7, 45);
        for (int x = 3; x <= 50; x += 3) c.fill(x, 1, 6, x, 8, 6, S(Blocks.GRAY_CONCRETE));
        for (int i = 0; i < 3; i++) c.air(10 + i * 14, 1, 6, 14 + i * 14, 5, 6);
        c.fill(3, 9, 6, 50, 9, 46, S(Blocks.IRON_BLOCK));
        for (int x = 8; x < 48; x += 10) c.set(x, 8, 26, LIGHT);
        for (int i = 0; i < 8; i++) c.fill(8 + (i % 4) * 9, 1, 20 + (i / 4) * 10, 10 + (i % 4) * 9, 2 + c.rnd(3), 22 + (i / 4) * 10, S(Blocks.BARREL));
        Decor.chest(c, 45, 1, 42, Direction.WEST, "factory");
        Decor.sign(c, 26, 9, 6, Direction.NORTH, c.pick(new String[]{"СКЛАД №7", "ЛОГІСТИКА", "НОВА ПОШТА: СОРТУВАЛЬНИЙ ЦЕНТР"}), 0xFFFFFF, 1.0f, 0xC0303030);
        Decor.marshrutka(c, 46, 1, 48 - 6);
    }

    public static void garages(Canvas c) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.GRAVEL));
        for (int row = 0; row < 3; row++) {
            int z1 = 4 + row * 17, z2 = z1 + 6;
            for (int g = 0; g < 10; g++) {
                int x1 = 2 + g * 5, x2 = x1 + 4;
                BlockState door = c.pick(new BlockState[]{S(Blocks.GREEN_CONCRETE), S(Blocks.BROWN_CONCRETE), S(Blocks.GRAY_CONCRETE), S(Blocks.BLUE_CONCRETE), S(Blocks.CYAN_TERRACOTTA)});
                c.fill(x1, 1, z1, x2, 3, z2, S(Blocks.LIGHT_GRAY_CONCRETE));
                c.fill(x1 + 1, 1, z1, x2 - 1, 2, z1, door);
                c.fill(x1, 4, z1, x2, 4, z2, S(Blocks.BLACK_CONCRETE));
            }
        }
        Decor.sign(c, 26, 5, 4, Direction.NORTH, "ГК «МРІЯ»", 0xFFFFFF, 0.8f, 0xC0000000);
        Decor.car(c, 10, 1, 13, false);
        Decor.chest(c, 48, 1, 14, Direction.NORTH, "garage");
    }

    public static void gasStation(Canvas c) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.SMOOTH_STONE));
        c.fill(8, 7, 8, 40, 7, 26, S(Blocks.WHITE_CONCRETE));
        c.fill(8, 8, 8, 40, 8, 8, S(Blocks.LIME_CONCRETE));
        for (int x = 10; x <= 38; x += 14) for (int z = 12; z <= 22; z += 10) c.fill(x, 1, z, x, 6, z, S(Blocks.WHITE_CONCRETE));
        for (int x = 14; x <= 34; x += 10) {
            c.fill(x, 1, 16, x, 2, 17, S(Blocks.IRON_BLOCK));
            c.set(x, 3, 16, S(Blocks.LIME_CONCRETE));
        }
        for (int x = 12; x < 38; x += 6) c.set(x, 6, 17, LIGHT);
        c.fill(12, 1, 34, 36, 5, 46, S(Blocks.WHITE_CONCRETE));
        c.air(13, 1, 35, 35, 4, 45);
        c.fill(13, 1, 34, 35, 3, 34, S(Blocks.GLASS_PANE));
        Decor.door(c, 24, 1, 34, Blocks.IRON_DOOR, Direction.NORTH);
        c.set(18, 4, 40, LIGHT);
        c.set(30, 4, 40, LIGHT);
        Decor.sign(c, 24, 8, 8, Direction.NORTH, "АЗС «ВОГОНЬ»", 0xFFFFFF, 1.4f, 0xE0118A3A);
        Decor.sign(c, 24, 5, 34, Direction.NORTH, "ХОТ-ДОГИ • КАВА • 24/7", 0xFFFFFF, 0.6f, 0xC0000000);
        Decor.car(c, 21, 1, 14, false);
    }

    /** Construction site with a concrete frame, scaffolding and a tower crane. */
    public static void constructionSite(Canvas c, boolean big) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.COARSE_DIRT));
        // fence with ads
        c.walls(0, 1, 0, LOT - 1, 2, LOT - 1, S(Blocks.BLUE_CONCRETE));
        c.walls(0, 3, 0, LOT - 1, 3, LOT - 1, S(Blocks.WHITE_CONCRETE));
        c.air(24, 1, 0, 29, 3, 0);
        int floors = big ? 18 : 7 + c.rnd(6);
        for (int f = 0; f <= floors; f++) {
            int y = f * 3;
            if (f > 0) c.fill(8, y, 10, 40, y, 34, S(Blocks.LIGHT_GRAY_CONCRETE));
            if (f < floors) for (int x = 8; x <= 40; x += 8) for (int z = 10; z <= 34; z += 8) c.fill(x, y + 1, z, x, y + 2, z, S(Blocks.GRAY_CONCRETE));
        }
        for (int y = 1; y <= floors * 3 - 3; y++) {
            c.fill(7, y, 9, 41, y, 9, S(Blocks.SCAFFOLDING));
        }
        // tower crane
        int ch = floors * 3 + 14;
        for (int y = 1; y <= ch; y++) {
            c.set(46, y, 40, S(Blocks.YELLOW_CONCRETE));
            c.set(47, y, 41, S(Blocks.YELLOW_CONCRETE));
            if (y % 3 == 0) { c.set(46, y, 41, S(Blocks.YELLOW_CONCRETE)); c.set(47, y, 40, S(Blocks.YELLOW_CONCRETE)); }
        }
        c.fill(10, ch + 1, 40, 52, ch + 1, 41, S(Blocks.YELLOW_CONCRETE));
        c.fill(44, ch + 2, 40, 48, ch + 3, 41, S(Blocks.WHITE_CONCRETE));
        c.fill(50, ch - 2, 40, 52, ch, 41, S(Blocks.GRAY_CONCRETE));
        c.fill(14, ch - 8, 40, 14, ch, 40, S(Blocks.CHAIN));
        c.fill(13, ch - 10, 39, 15, ch - 9, 41, S(Blocks.SMOOTH_STONE));
        c.set(46, ch + 4, 40, S(Blocks.REDSTONE_LAMP));
        // material piles
        c.fill(30, 1, 42, 36, 1, 48, S(Blocks.SAND));
        c.fill(31, 2, 43, 35, 2, 47, S(Blocks.SAND));
        c.fill(4, 1, 42, 10, 3, 48, S(Blocks.BRICKS));
        Decor.sign(c, 26, 4, 0, Direction.NORTH, "ТУТ БУДЕ ЖК «НАЙКРАЩИЙ»", 0xFFFFFF, 0.8f, 0xE01E5AA8);
    }

    // ------------------------------------------------------------------ public spaces

    public static void park(Canvas c) {
        Nature.lawn(c, 0, 0, LOT - 1, LOT - 1, 0.25f);
        for (int i = 0; i < LOT; i++) {
            c.set(i, 0, 26, S(Blocks.GRAVEL));
            c.set(i, 0, 27, S(Blocks.GRAVEL));
            c.set(26, 0, i, S(Blocks.GRAVEL));
            c.set(27, 0, i, S(Blocks.GRAVEL));
        }
        int kind = c.rnd(3);
        if (kind == 0) Decor.fountain(c, 26, 0, 26, 5);
        else if (kind == 1) { // monument
            c.fill(23, 1, 23, 30, 1, 30, S(Blocks.POLISHED_GRANITE));
            c.fill(25, 2, 25, 28, 4, 28, S(Blocks.POLISHED_GRANITE));
            c.fill(26, 5, 26, 27, 9, 27, S(Blocks.OXIDIZED_COPPER));
            c.set(26, 10, 26, S(Blocks.OXIDIZED_COPPER));
            Decor.sign(c, 26, 3, 25, Direction.NORTH, c.pick(new String[]{"ТАРАС ШЕВЧЕНКО", "ЛЕСЯ УКРАЇНКА", "ГРИГОРІЙ СКОВОРОДА", "ІВАН ФРАНКО"}), 0xF5E6B8, 0.5f, 0x00000000);
        } else {
            Decor.playground(c, 32, 1, 32);
            Decor.fountain(c, 14, 0, 14, 3);
        }
        Nature.TreeKind[] kinds = {Nature.TreeKind.CHESTNUT, Nature.TreeKind.OAK, Nature.TreeKind.BIRCH, Nature.TreeKind.CHESTNUT, Nature.TreeKind.POPLAR};
        for (int i = 0; i < 14; i++) {
            int x = 3 + c.rnd(48), z = 3 + c.rnd(48);
            if (Math.abs(x - 26.5) < 9 && Math.abs(z - 26.5) < 9) continue;
            if (Math.abs(x - 26.5) < 3 || Math.abs(z - 26.5) < 3) continue;
            Nature.tree(c, x, 1, z, kinds[c.rnd(kinds.length)]);
        }
        for (int i = 6; i < LOT; i += 12) {
            Decor.bench(c, 24, 1, i, Direction.EAST);
            Decor.bench(c, 29, 1, i, Direction.WEST);
            Streets.lamp(c, 25, i + 4, Direction.EAST);
        }
        Nature.flowerBed(c, 8, 34, 14, 40);
        Nature.flowerBed(c, 38, 8, 44, 14);
        if (c.chance(0.5f)) Decor.kiosk(c, 40, 1, 40, Direction.WEST, "КАВА З СОБОЮ", S(Blocks.ORANGE_CONCRETE));
    }

    public static void church(Canvas c) {
        Nature.lawn(c, 0, 0, LOT - 1, LOT - 1, 0.1f);
        for (int z = 0; z < 16; z++) { c.set(26, 0, z, S(Blocks.POLISHED_ANDESITE)); c.set(27, 0, z, S(Blocks.POLISHED_ANDESITE)); }
        BlockState wall = c.chance(0.5f) ? S(Blocks.WHITE_CONCRETE) : S(Blocks.SMOOTH_QUARTZ);
        BlockState accent = c.chance(0.5f) ? S(Blocks.LIGHT_BLUE_CONCRETE) : S(Blocks.LIME_TERRACOTTA);
        c.fill(15, 1, 16, 38, 12, 40, wall);
        c.air(16, 1, 17, 37, 11, 39);
        c.fill(16, 0, 17, 37, 0, 39, S(Blocks.POLISHED_GRANITE));
        for (int z = 19; z < 39; z += 4) { c.fill(15, 4, z, 15, 8, z, S(Blocks.YELLOW_STAINED_GLASS_PANE)); c.fill(38, 4, z, 38, 8, z, S(Blocks.YELLOW_STAINED_GLASS_PANE)); }
        c.walls(15, 12, 16, 38, 12, 40, accent);
        c.fill(15, 13, 16, 38, 13, 40, wall);
        c.air(25, 1, 16, 28, 5, 16);
        Decor.door(c, 26, 1, 16, Blocks.DARK_OAK_DOOR, Direction.NORTH);
        Decor.door(c, 27, 1, 16, Blocks.DARK_OAK_DOOR, Direction.NORTH);
        // drum + golden domes
        c.cylinder(26, 14, 28, 5.5, 20, wall, false);
        c.blob(26, 23, 28, 5.5, 6, 5.5, S(Blocks.GOLD_BLOCK));
        c.fill(26, 29, 28, 26, 33, 28, S(Blocks.GOLD_BLOCK));
        c.fill(25, 32, 28, 27, 32, 28, S(Blocks.GOLD_BLOCK));
        for (int[] p : new int[][]{{18, 20}, {34, 20}, {18, 36}, {34, 36}}) {
            c.cylinder(p[0], 14, p[1], 2.5, 17, wall, false);
            c.blob(p[0], 19, p[1], 2.5, 3, 2.5, S(Blocks.GOLD_BLOCK));
            c.fill(p[0], 22, p[1], p[0], 23, p[1], S(Blocks.GOLD_BLOCK));
        }
        for (int x = 18; x < 36; x += 6) c.set(x, 10, 28, LIGHT);
        c.fill(24, 1, 37, 29, 2, 38, S(Blocks.GOLD_BLOCK));
        for (int x = 17; x < 37; x += 2) c.set(x, 1, 30, S(Blocks.CANDLE).with(net.minecraft.block.CandleBlock.LIT, true));
        Nature.tree(c, 6, 1, 8, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 46, 1, 8, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 6, 1, 46, Nature.TreeKind.OAK);
        Nature.tree(c, 46, 1, 46, Nature.TreeKind.OAK);
    }

    public static void mall(Canvas c, String name) {
        c.fill(0, 0, 0, LOT - 1, 0, LOT - 1, S(Blocks.SMOOTH_STONE));
        c.fill(4, 1, 18, 49, 10, 50, S(Blocks.WHITE_CONCRETE));
        c.air(5, 1, 19, 48, 9, 49);
        c.fill(5, 5, 19, 48, 5, 49, FLOOR);
        c.air(20, 5, 28, 33, 5, 40);
        c.fill(12, 1, 18, 41, 9, 18, S(Blocks.LIGHT_BLUE_STAINED_GLASS));
        for (int x = 12; x <= 41; x += 5) c.fill(x, 1, 18, x, 9, 18, S(Blocks.LIGHT_GRAY_CONCRETE));
        c.air(24, 1, 18, 29, 3, 18);
        for (int x = 8; x < 48; x += 7) for (int z = 22; z < 48; z += 7) { c.set(x, 4, z, LIGHT); c.set(x, 9, z, LIGHT); }
        c.fill(4, 10, 18, 49, 10, 50, S(Blocks.GRAY_CONCRETE));
        // shop islands
        for (int i = 0; i < 4; i++) {
            c.fill(8 + i * 10, 1, 44, 13 + i * 10, 3, 48, c.pick(new BlockState[]{S(Blocks.RED_CONCRETE), S(Blocks.YELLOW_CONCRETE), S(Blocks.GREEN_CONCRETE), S(Blocks.PURPLE_CONCRETE)}));
        }
        Decor.sign(c, 26, 11, 18, Direction.NORTH, name, 0xFFFFFF, 2.5f, 0x00000000);
        for (int i = 0; i < 9; i++) Decor.car(c, 3 + i * 5, 1, 4 + (i % 2), true);
        for (int x = 2; x < LOT; x += 9) Streets.lamp(c, x, 12, Direction.SOUTH);
    }

    public static void school(Canvas c) {
        Nature.lawn(c, 0, 0, LOT - 1, LOT - 1, 0.1f);
        block(c, 4, 6, 49, 18, 3, 4, S(Blocks.BRICKS), S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), null, 2, true);
        block(c, 4, 18, 14, 32, 3, 4, S(Blocks.BRICKS), S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), null, 2, true);
        entrance(c, 26, 6, S(Blocks.SMOOTH_STONE_SLAB), Blocks.OAK_DOOR);
        Decor.sign(c, 26, 9, 6, Direction.NORTH, "ШКОЛА №" + (1 + c.rnd(300)), 0xFFFFFF, 1.0f, 0xC0000000);
        Decor.flag(c, 20, 1, 3, 8);
        // sports field
        c.fill(20, 0, 24, 50, 0, 50, S(Blocks.GREEN_CONCRETE));
        c.walls(20, 0, 24, 50, 0, 50, S(Blocks.WHITE_CONCRETE));
        c.fill(35, 0, 24, 35, 0, 50, S(Blocks.WHITE_CONCRETE));
        c.fill(33, 1, 24, 37, 3, 24, S(Blocks.WHITE_STAINED_GLASS_PANE));
        c.fill(33, 1, 50, 37, 3, 50, S(Blocks.WHITE_STAINED_GLASS_PANE));
    }
}
