package com.socialrating.world;

import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.SlabType;
import net.minecraft.util.math.Direction;

import static com.socialrating.world.Landmarks.*;

/** Pechersk, the stadium, the private sector and the southern industrial zone. */
final class LandmarksSouth {
    private LandmarksSouth() {}

    static void anchors() {
        A("president.zelensky", 27, 1, 40, 180);
        A("president.guard", 30, 1, 8, 180);
        A("president.aide", 18, 1, 28, 90);
        A("court.judge", 27, 2, 42, 180);
        A("court.dock", 27, 1, 30, 0);
        A("court.lawyer", 18, 1, 24, 90);
        A("court.bailiff", 37, 1, 24, 270);
        A("court.arena", 27, -12, 42, 180);
        A("court.arena_entry", 45, -12, 27, 0);
        A("lavra.monk", 27, 1, 26, 180);
        A("motherland.guide", 27, 1, 10, 180);
        A("motherland.plaza", 27, 1, 14, 0);
        A("stadium.coach", 59, 1, 34, 0);
        A("stadium.center", 59, 1, 59, 0);
        A("home.spawn", 27, 1, 26, 0);
        A("home.bed", 22, 1, 30, 0);
        A("home.mailbox", 30, 1, 4, 0);
        A("granny.galya", 26, 1, 20, 180);
        A("garages.mechanic", 22, 1, 12, 180);
        A("tck.officer", 27, 1, 24, 180);
        A("tck.bus", 44, 1, 8, 180);
        A("poligon.sergeant", 59, 2, 20, 180);
        A("poligon.range", 59, 1, 74, 0);
        A("poligon.course_start", 20, 1, 40, 0);
        A("poligon.course_end", 20, 1, 100, 0);
        A("construction.foreman", 26, 1, 4, 180);
        A("construction.arena", 24, 1, 22, 180);
        A("dacha.guard", 27, 1, 6, 180);
        A("dacha.pool", 27, 1, 32, 180);
    }

    // ------------------------------------------------------------------ Офіс Президента

    static void president(Canvas c) {
        plaza(c, 54);
        BlockState wall = S(Blocks.LIGHT_GRAY_CONCRETE), col = S(Blocks.QUARTZ_PILLAR);
        Buildings.block(c, 4, 14, 49, 48, 5, 5, wall, S(Blocks.SMOOTH_QUARTZ), S(Blocks.GLASS_PANE), null, 3, true);
        // portico with columns
        c.fill(14, 1, 9, 40, 1, 13, S(Blocks.SMOOTH_QUARTZ));
        for (int x = 15; x <= 39; x += 4) c.fill(x, 2, 10, x, 14, 10, col);
        c.fill(13, 15, 8, 41, 15, 13, S(Blocks.SMOOTH_QUARTZ));
        for (int i = 0; i < 4; i++) c.fill(17 + i * 2, 16 + i, 8, 37 - i * 2, 16 + i, 8, S(Blocks.SMOOTH_QUARTZ));
        c.air(25, 1, 14, 29, 4, 14);
        Decor.sign(c, 27, 12, 13, Direction.NORTH, "ОФІС ПРЕЗИДЕНТА УКРАЇНИ", 0xFFD34E, 0.9f, 0x00000000);
        Decor.flag(c, 27, 26, 30, 8);
        Decor.flag(c, 6, 1, 4, 10);
        Decor.flag(c, 46, 1, 4, 10);
        // reception + cabinet
        c.fill(5, 0, 15, 48, 0, 47, S(Blocks.POLISHED_GRANITE));
        c.fill(16, 0, 18, 38, 0, 46, S(Blocks.RED_CARPET));
        c.fill(10, 1, 34, 44, 4, 34, S(Blocks.DARK_OAK_PLANKS));
        c.air(26, 1, 34, 28, 3, 34);
        c.fill(20, 1, 42, 34, 1, 42, S(Blocks.DARK_OAK_SLAB).with(SlabBlock.TYPE, SlabType.TOP));
        c.set(27, 1, 44, S(Blocks.DARK_OAK_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
        c.fill(16, 1, 47, 38, 4, 47, S(Blocks.BOOKSHELF));
        Decor.sign(c, 27, 3, 47, Direction.NORTH, "СЛУГА НАРОДУ", 0xFFD34E, 0.5f, 0xC01E5AA8);
        for (int x = 17; x < 38; x += 5) c.set(x, 1, 36, S(Blocks.FLOWER_POT));
        Decor.sign(c, 27, 4, 34, Direction.NORTH, "КАБІНЕТ", 0xFFFFFF, 0.5f, 0xC0000000);
        // concrete blocks & sandbags (wartime Bankova)
        for (int x = 2; x < 52; x += 5) c.fill(x, 1, 2, x + 2, 2, 3, S(Blocks.SMOOTH_STONE));
        for (int x = 8; x < 48; x += 3) c.set(x, 1, 6, S(Blocks.MUD_BRICKS));
    }

    // ------------------------------------------------------------------ Печерський суд (+ bunker arena)

    static void court(Canvas c) {
        plaza(c, 54);
        BlockState wall = S(Blocks.SMOOTH_SANDSTONE);
        c.fill(6, 1, 12, 47, 14, 50, wall);
        c.air(7, 1, 13, 46, 13, 49);
        c.fill(7, 0, 13, 46, 0, 49, S(Blocks.POLISHED_GRANITE));
        for (int x = 8; x < 46; x += 3) c.fill(x, 4, 12, x + 1, 10, 12, S(Blocks.GLASS_PANE));
        for (int x = 9; x <= 45; x += 6) c.fill(x, 1, 9, x, 12, 9, S(Blocks.QUARTZ_PILLAR));
        c.fill(7, 13, 8, 46, 13, 12, S(Blocks.SMOOTH_SANDSTONE));
        c.fill(15, 14, 8, 38, 14, 12, S(Blocks.CUT_SANDSTONE));
        c.fill(21, 15, 9, 32, 15, 11, S(Blocks.CUT_SANDSTONE));
        c.air(24, 1, 12, 29, 4, 12);
        Decor.sign(c, 27, 11, 8, Direction.NORTH, "ПЕЧЕРСЬКИЙ РАЙОННИЙ СУД", 0xFFFFFF, 0.9f, 0x00000000);
        Decor.sign(c, 27, 6, 8, Direction.NORTH, "⚖", 0xFFD34E, 3.0f, 0x00000000);
        // courtroom: judge bench, dock cage, benches
        c.fill(16, 1, 42, 38, 1, 46, S(Blocks.DARK_OAK_PLANKS));
        c.fill(18, 2, 41, 36, 2, 41, S(Blocks.DARK_OAK_SLAB));
        c.fill(24, 2, 44, 30, 2, 44, S(Blocks.DARK_OAK_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
        c.fill(16, 2, 48, 38, 6, 48, S(Blocks.RED_WOOL));
        Decor.sign(c, 27, 5, 48, Direction.NORTH, "ІМЕНЕМ УКРАЇНИ", 0xFFD34E, 0.6f, 0x00000000);
        c.fill(24, 1, 28, 30, 3, 33, S(Blocks.IRON_BARS));
        c.air(25, 1, 29, 29, 3, 32);
        c.fill(24, 1, 28, 24, 1, 28, S(Blocks.AIR));
        for (int z = 16; z < 26; z += 3) {
            c.fill(10, 1, z, 22, 1, z, S(Blocks.SPRUCE_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
            c.fill(32, 1, z, 44, 1, z, S(Blocks.SPRUCE_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
        }
        for (int x = 12; x < 44; x += 6) for (int z = 18; z < 48; z += 8) c.set(x, 13, z, S(Blocks.SEA_LANTERN));
        // secret bunker → Metro-2 arena
        c.fill(42, 1, 13, 47, 4, 13, S(Blocks.POLISHED_DEEPSLATE));
        c.air(44, 1, 13, 45, 2, 13);
        stairsDown(c, 44, 45, 14, 13, S(Blocks.DEEPSLATE_BRICKS));
        LandmarksCenter.arena(c, 10, -13, 26, 50, -3, 52, S(Blocks.POLISHED_DEEPSLATE), S(Blocks.SMOOTH_STONE));
        c.air(44, -12, 26, 45, -9, 26);
        for (int x = 14; x < 48; x += 6) c.fill(x, -12, 50, x + 2, -8, 51, S(Blocks.IRON_BLOCK));
        for (int z = 30; z < 50; z += 4) c.set(12, -11, z, S(Blocks.REDSTONE_LAMP));
        Decor.sign(c, 27, -6, 52, Direction.NORTH, "МЕТРО-2 • СЕРВЕРНА БЮРОКРАТІЇ", 0x55FFFF, 0.8f, 0xC0000000);
    }

    // ------------------------------------------------------------------ Лавра

    static void lavra(Canvas c) {
        Nature.lawn(c, 0, 0, 53, 53, 0.1f);
        BlockState wall = S(Blocks.WHITE_CONCRETE);
        c.walls(1, 1, 1, 52, 4, 52, wall);
        c.walls(1, 5, 1, 52, 5, 52, S(Blocks.GREEN_TERRACOTTA));
        c.air(24, 1, 1, 29, 4, 1);
        for (int z = 0; z < 20; z++) { c.set(26, 0, z, S(Blocks.POLISHED_ANDESITE)); c.set(27, 0, z, S(Blocks.POLISHED_ANDESITE)); }
        // cathedral
        c.fill(14, 1, 20, 40, 14, 44, wall);
        c.air(15, 1, 21, 39, 13, 43);
        c.fill(15, 0, 21, 39, 0, 43, S(Blocks.POLISHED_GRANITE));
        for (int z = 23; z < 43; z += 4) { c.fill(14, 5, z, 14, 10, z, S(Blocks.YELLOW_STAINED_GLASS_PANE)); c.fill(40, 5, z, 40, 10, z, S(Blocks.YELLOW_STAINED_GLASS_PANE)); }
        c.fill(14, 14, 20, 40, 14, 44, S(Blocks.GREEN_TERRACOTTA));
        c.air(25, 1, 20, 28, 5, 20);
        c.cylinder(27, 15, 32, 5, 22, wall, false);
        c.blob(27, 26, 32, 5.5, 6.5, 5.5, S(Blocks.GOLD_BLOCK));
        c.fill(27, 32, 32, 27, 37, 32, S(Blocks.GOLD_BLOCK));
        c.fill(26, 35, 32, 28, 35, 32, S(Blocks.GOLD_BLOCK));
        for (int[] p : new int[][]{{18, 24}, {36, 24}, {18, 40}, {36, 40}, {27, 24}}) {
            c.cylinder(p[0], 15, p[1], 2, 18, wall, false);
            c.blob(p[0], 20, p[1], 2.2, 3, 2.2, S(Blocks.GOLD_BLOCK));
            c.fill(p[0], 23, p[1], p[0], 24, p[1], S(Blocks.GOLD_BLOCK));
        }
        for (int x = 17; x < 38; x += 2) c.set(x, 1, 41, S(Blocks.CANDLE).with(net.minecraft.block.CandleBlock.LIT, true));
        c.fill(22, 1, 43, 32, 6, 43, S(Blocks.GOLD_BLOCK));
        for (int x = 18; x < 38; x += 6) c.set(x, 12, 32, S(Blocks.LANTERN));
        // great bell tower
        c.fill(4, 1, 4, 12, 30, 12, wall);
        c.air(5, 1, 5, 11, 29, 11);
        for (int y = 6; y < 30; y += 8) c.walls(4, y, 4, 12, y, 12, S(Blocks.GREEN_TERRACOTTA));
        c.fill(5, 22, 4, 11, 27, 12, S(Blocks.AIR));
        for (int x = 4; x <= 12; x += 8) for (int z = 4; z <= 12; z += 8) c.fill(x, 22, z, x, 27, z, wall);
        c.set(8, 26, 8, S(Blocks.BELL));
        c.fill(5, 28, 5, 11, 30, 11, wall);
        c.blob(8, 33, 8, 3.2, 4, 3.2, S(Blocks.GOLD_BLOCK));
        c.fill(8, 37, 8, 8, 41, 8, S(Blocks.GOLD_BLOCK));
        Nature.tree(c, 46, 1, 10, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 46, 1, 46, Nature.TreeKind.APPLE);
        Nature.tree(c, 8, 1, 46, Nature.TreeKind.APPLE);
        Nature.flowerBed(c, 42, 20, 49, 40);
    }

    // ------------------------------------------------------------------ Батьківщина-Мати

    static void motherland(Canvas c) {
        Nature.lawn(c, 0, 0, 53, 53, 0.05f);
        plazaRect(c, 4, 0, 49, 20);
        // museum pedestal
        BlockState stone = S(Blocks.POLISHED_ANDESITE), steel = S(Blocks.IRON_BLOCK), steel2 = S(Blocks.LIGHT_GRAY_CONCRETE);
        c.fill(14, 1, 22, 40, 12, 48, stone);
        c.air(15, 1, 23, 39, 11, 47);
        c.air(25, 1, 22, 29, 4, 22);
        c.fill(15, 0, 23, 39, 0, 47, S(Blocks.POLISHED_GRANITE));
        Decor.sign(c, 27, 7, 22, Direction.NORTH, "МУЗЕЙ ІСТОРІЇ УКРАЇНИ", 0xFFFFFF, 0.9f, 0x00000000);
        for (int x = 18; x < 38; x += 5) c.set(x, 11, 35, S(Blocks.SEA_LANTERN));
        // the statue (faces the plaza, local north): flowing dress, torso, head with hair bun,
        // right arm raised with the sword, left arm holding the shield with the trident in front
        for (int y = 13; y <= 38; y++) {
            double t = (y - 13) / 25.0;
            double rx = 9.0 - t * 5.2, rz = 7.0 - t * 3.8;
            c.disk(27, y, 36, rx, rz, steel);
            if (y % 5 == 0) c.disk(27, y, 36, rx, rz, steel2);
        }
        for (int y = 39; y <= 50; y++) c.disk(27, y, 36, 3.8 - (y - 39) * 0.08, 2.6, steel);
        c.disk(27, 47, 36, 4.6, 2.8, steel);
        c.fill(26, 51, 35, 28, 52, 37, steel);
        c.blob(27, 55, 36, 2.4, 2.8, 2.4, steel);
        c.blob(27, 56, 38, 1.4, 1.4, 1.2, steel2);
        // right arm (east, +x) raised, sword pointing to the sky
        for (int i = 0; i <= 12; i++) c.blob(31 + i / 3, 48 + i, 36, 1.3, 1.3, 1.3, steel);
        c.fill(34, 60, 36, 34, 61, 36, steel2);
        c.fill(32, 61, 36, 36, 61, 36, steel2);
        c.fill(34, 62, 36, 34, 86, 36, steel2);
        c.fill(34, 87, 36, 34, 89, 36, S(Blocks.LIGHTNING_ROD));
        // left arm (west, -x) forward-down, shield facing the plaza
        for (int i = 0; i <= 6; i++) c.blob(23 - i / 2, 47 - i / 2, 35 - i / 2, 1.3, 1.3, 1.3, steel);
        for (int dx = -7; dx <= 7; dx++)
            for (int dy = -8; dy <= 8; dy++)
                if (dx * dx / 49.0 + dy * dy / 64.0 <= 1.0) { c.set(19 + dx, 44 + dy, 31, steel2); c.set(19 + dx, 44 + dy, 32, steel); }
        int[][] trident = {{0, 4}, {0, 3}, {0, 2}, {0, 1}, {0, 0}, {0, -1}, {0, -2}, {0, -3}, {-1, -3}, {1, -3}, {-2, -2}, {2, -2},
                {-3, -1}, {3, -1}, {-3, 0}, {3, 0}, {-3, 1}, {3, 1}, {-3, 2}, {3, 2}, {-2, 3}, {2, 3}, {-1, 5}, {1, 5}, {0, 6}};
        for (int[] t : trident) c.set(19 + t[0], 44 + t[1], 30, S(Blocks.YELLOW_CONCRETE));
        // anti-air positions on the plaza for the final battle
        for (int x : new int[]{8, 46}) {
            c.fill(x - 2, 1, 6, x + 2, 1, 10, S(Blocks.MUD_BRICKS));
            c.set(x, 1, 8, com.socialrating.block.ModBlocks.AIR_DEFENSE.getDefaultState());
        }
        for (int x = 6; x < 50; x += 8) Streets.lamp(c, x, 18, Direction.NORTH);
    }

    static void plazaRect(Canvas c, int x1, int z1, int x2, int z2) {
        for (int x = x1; x <= x2; x++)
            for (int z = z1; z <= z2; z++)
                c.set(x, 0, z, ((x / 3 + z / 3) & 1) == 0 ? S(Blocks.POLISHED_ANDESITE) : S(Blocks.SMOOTH_STONE));
    }

    // ------------------------------------------------------------------ НСК Олімпійський

    static void stadium(Canvas c) {
        int N = 118;
        plaza(c, N);
        double cx = 59, cz = 59, rx = 30, rz = 44;
        for (int x = 0; x < N; x++)
            for (int z = 0; z < N; z++) {
                double e = Math.sqrt(Math.pow((x - cx) / rx, 2) + Math.pow((z - cz) / rz, 2));
                if (e <= 1.0) {
                    boolean lines = (Math.abs(z - cz) < 0.6) || (e > 0.97) || (Math.abs(Math.hypot(x - cx, z - cz) - 8) < 0.6);
                    c.set(x, 0, z, lines ? S(Blocks.WHITE_CONCRETE) : (((z / 4) & 1) == 0 ? S(Blocks.GREEN_CONCRETE) : S(Blocks.LIME_CONCRETE)));
                } else if (e <= 1.12) {
                    c.set(x, 0, z, S(Blocks.RED_TERRACOTTA));
                } else if (e <= 1.55) {
                    int h = (int) ((e - 1.12) / 0.43 * 22) + 1;
                    BlockState seat = ((int) (Math.atan2(z - cz, x - cx) * 6) & 1) == 0 ? S(Blocks.BLUE_CONCRETE) : S(Blocks.YELLOW_CONCRETE);
                    c.fill(x, 1, z, x, h - 1, z, S(Blocks.LIGHT_GRAY_CONCRETE));
                    c.set(x, h, z, seat);
                } else if (e <= 1.6) {
                    c.fill(x, 1, z, x, 26, z, S(Blocks.WHITE_CONCRETE));
                    if ((x + z) % 5 == 0) c.fill(x, 4, z, x, 22, z, S(Blocks.LIGHT_BLUE_STAINED_GLASS));
                }
                if (e > 1.4 && e <= 1.6) c.set(x, 27, z, S(Blocks.WHITE_STAINED_GLASS));
            }
        // goals
        c.fill(55, 1, 15, 63, 3, 15, S(Blocks.WHITE_STAINED_GLASS_PANE));
        c.fill(55, 1, 103, 63, 3, 103, S(Blocks.WHITE_STAINED_GLASS_PANE));
        // entrance tunnels
        c.air(56, 1, 4, 62, 4, 16);
        c.air(56, 1, 102, 62, 4, 114);
        c.air(10, 1, 56, 30, 4, 62);
        Decor.sign(c, 59, 28, 6, Direction.NORTH, "НСК «ОЛІМПІЙСЬКИЙ»", 0xFFFFFF, 3.0f, 0x00000000);
        // floodlights
        for (int[] p : new int[][]{{20, 20}, {98, 20}, {20, 98}, {98, 98}}) {
            c.fill(p[0], 1, p[1], p[0], 34, p[1], S(Blocks.IRON_BARS));
            c.fill(p[0] - 1, 35, p[1] - 1, p[0] + 1, 36, p[1] + 1, S(Blocks.SEA_LANTERN));
        }
    }

    // ------------------------------------------------------------------ Твоя хата

    static void home(Canvas c) {
        Nature.lawn(c, 0, 0, 53, 53, 0.08f);
        c.walls(2, 1, 2, 51, 1, 51, S(Blocks.SPRUCE_FENCE));
        c.air(25, 1, 2, 28, 1, 2);
        c.set(30, 1, 4, S(Blocks.BARREL));
        Decor.sign(c, 30, 2, 4, Direction.NORTH, "ПОШТА", 0xFFFFFF, 0.4f, 0xC01E5AA8);
        for (int z = 2; z < 18; z++) { c.set(26, 0, z, S(Blocks.DIRT_PATH)); c.set(27, 0, z, S(Blocks.DIRT_PATH)); }
        BlockState wall = S(Blocks.WHITE_TERRACOTTA), wood = S(Blocks.SPRUCE_LOG);
        c.fill(14, 1, 18, 40, 5, 38, wall);
        c.air(15, 1, 19, 39, 4, 37);
        c.fill(15, 0, 19, 39, 0, 37, S(Blocks.SPRUCE_PLANKS));
        for (int x = 14; x <= 40; x += 13) for (int z = 18; z <= 38; z += 20) c.fill(x, 1, z, x, 5, z, wood);
        for (int x = 17; x < 38; x += 4) { c.fill(x, 2, 18, x + 1, 3, 18, S(Blocks.GLASS_PANE)); c.fill(x, 2, 38, x + 1, 3, 38, S(Blocks.GLASS_PANE)); }
        c.fill(14, 2, 24, 14, 3, 32, S(Blocks.GLASS_PANE));
        c.fill(40, 2, 24, 40, 3, 32, S(Blocks.GLASS_PANE));
        Decor.door(c, 27, 1, 18, Blocks.SPRUCE_DOOR, Direction.NORTH);
        for (int i = 0; i <= 11; i++) {
            c.fill(13, 6 + i / 2, 17 + i, 41, 6 + i / 2, 17 + i, i % 2 == 0 ? S(Blocks.DARK_OAK_STAIRS).with(StairsBlock.FACING, Direction.SOUTH) : S(Blocks.DARK_OAK_PLANKS));
            c.fill(13, 6 + i / 2, 39 - i, 41, 6 + i / 2, 39 - i, i % 2 == 0 ? S(Blocks.DARK_OAK_STAIRS).with(StairsBlock.FACING, Direction.NORTH) : S(Blocks.DARK_OAK_PLANKS));
        }
        c.fill(13, 12, 28, 41, 12, 28, S(Blocks.DARK_OAK_SLAB));
        c.fill(14, 6, 19, 14, 11, 37, wall);
        c.fill(40, 6, 19, 40, 11, 37, wall);
        // interior: bed, kitchen, storage, workbench
        c.set(22, 1, 31, S(Blocks.RED_BED).with(BedBlock.FACING, Direction.SOUTH).with(BedBlock.PART, BedPart.FOOT));
        c.set(22, 1, 32, S(Blocks.RED_BED).with(BedBlock.FACING, Direction.SOUTH).with(BedBlock.PART, BedPart.HEAD));
        Decor.chest(c, 16, 1, 36, Direction.NORTH, "home_start");
        c.set(17, 1, 36, S(Blocks.CHEST));
        c.set(18, 1, 36, S(Blocks.CHEST));
        c.set(34, 1, 36, S(Blocks.CRAFTING_TABLE));
        c.set(35, 1, 36, S(Blocks.FURNACE));
        c.set(36, 1, 36, S(Blocks.SMOKER));
        c.set(37, 1, 36, S(Blocks.ANVIL));
        c.set(38, 1, 36, S(Blocks.ENCHANTING_TABLE));
        c.set(16, 1, 20, S(Blocks.BOOKSHELF));
        c.set(16, 2, 20, S(Blocks.BOOKSHELF));
        c.fill(28, 0, 24, 33, 0, 29, S(Blocks.YELLOW_CARPET));
        c.fill(28, 0, 24, 33, 0, 29, S(Blocks.SPRUCE_PLANKS));
        c.fill(28, 1, 24, 33, 1, 29, S(Blocks.BLUE_CARPET));
        c.set(20, 4, 28, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
        c.set(33, 4, 28, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
        Decor.sign(c, 27, 4, 18, Direction.NORTH, "ТВОЯ ХАТА", 0xFFF3C4, 0.6f, 0xC0402010);
        // garden & free plot for building
        for (int x = 6; x < 20; x++) for (int z = 42; z < 49; z++) {
            c.set(x, 0, z, S(Blocks.FARMLAND));
            c.set(x, 1, z, S(Blocks.WHEAT).with(CropBlock.AGE, 2));
        }
        Nature.tree(c, 46, 1, 10, Nature.TreeKind.APPLE);
        Nature.tree(c, 8, 1, 10, Nature.TreeKind.CHESTNUT);
        Decor.sign(c, 36, 2, 46, Direction.NORTH, "ТУТ МОЖНА БУДУВАТИ", 0xFFFFFF, 0.4f, 0xC0118A3A);
    }

    // ------------------------------------------------------------------ Хата бабусі Галі

    static void granny(Canvas c) {
        Nature.lawn(c, 0, 0, 53, 53, 0.15f);
        c.walls(3, 1, 3, 50, 1, 50, S(Blocks.OAK_FENCE));
        c.air(25, 1, 3, 28, 1, 3);
        c.set(26, 1, 3, S(Blocks.OAK_FENCE_GATE));
        BlockState wall = S(Blocks.WHITE_CONCRETE_POWDER);
        c.fill(16, 1, 12, 38, 4, 26, wall);
        c.air(17, 1, 13, 37, 3, 25);
        c.fill(17, 0, 13, 37, 0, 25, S(Blocks.SPRUCE_PLANKS));
        c.fill(16, 1, 12, 38, 1, 12, S(Blocks.BLUE_TERRACOTTA));
        for (int x = 19; x < 36; x += 5) {
            c.set(x, 2, 12, S(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE));
            c.set(x - 1, 2, 12, S(Blocks.BLUE_TERRACOTTA));
            c.set(x + 1, 2, 12, S(Blocks.BLUE_TERRACOTTA));
        }
        Decor.door(c, 26, 1, 12, Blocks.OAK_DOOR, Direction.NORTH);
        for (int i = 0; i <= 8; i++) {
            c.fill(15, 5 + i, 11 + i, 39, 5 + i, 11 + i, S(Blocks.HAY_BLOCK));
            c.fill(15, 5 + i, 27 - i, 39, 5 + i, 27 - i, S(Blocks.HAY_BLOCK));
        }
        c.fill(16, 5, 13, 16, 12, 25, wall);
        c.fill(38, 5, 13, 38, 12, 25, wall);
        // pich (oven), icons, embroidered towel, table
        c.fill(18, 1, 22, 21, 3, 24, S(Blocks.WHITE_TERRACOTTA));
        c.set(19, 1, 22, S(Blocks.FURNACE));
        c.fill(30, 1, 18, 33, 1, 18, S(Blocks.OAK_SLAB).with(SlabBlock.TYPE, SlabType.TOP));
        c.set(31, 2, 18, S(Blocks.CAKE));
        c.set(36, 3, 24, S(Blocks.GOLD_BLOCK));
        c.set(30, 3, 25, S(Blocks.RED_WOOL));
        c.set(24, 3, 20, S(Blocks.LANTERN));
        // garden: sunflowers, beets, cherry trees
        for (int x = 6; x < 48; x++) for (int z = 32; z < 46; z++) {
            if (x % 6 == 0) continue;
            c.set(x, 0, z, S(Blocks.FARMLAND));
            c.set(x, 1, z, (z % 3 == 0 ? S(Blocks.BEETROOTS).with(net.minecraft.block.BeetrootsBlock.AGE, 3) : S(Blocks.POTATOES).with(CropBlock.AGE, 7)));
        }
        for (int x = 6; x < 48; x += 4) {
            c.set(x, 1, 6, S(Blocks.SUNFLOWER));
            c.set(x, 2, 6, S(Blocks.SUNFLOWER).with(net.minecraft.block.TallPlantBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
        }
        Nature.tree(c, 8, 1, 18, Nature.TreeKind.APPLE);
        Nature.tree(c, 44, 1, 18, Nature.TreeKind.APPLE);
        c.fill(43, 1, 28, 45, 1, 30, S(Blocks.COBBLESTONE));
        c.set(44, 1, 29, S(Blocks.WATER));
        Decor.bench(c, 26, 1, 9, Direction.NORTH);
        Decor.sign(c, 26, 5, 12, Direction.NORTH, "ХАТА БАБИ ГАЛІ", 0x8B2E16, 0.5f, 0xE0FFF3C4);
    }

    // ------------------------------------------------------------------ ГК «Мрія»

    static void garages(Canvas c) {
        Buildings.garages(c);
        c.fill(16, 1, 4, 30, 3, 10, S(Blocks.AIR));
        c.fill(16, 1, 10, 30, 4, 10, S(Blocks.LIGHT_GRAY_CONCRETE));
        c.set(18, 1, 9, S(Blocks.ANVIL));
        c.set(20, 1, 9, S(Blocks.SMITHING_TABLE));
        c.set(26, 1, 9, S(Blocks.GRINDSTONE));
        Decor.car(c, 22, 1, 5, false);
        Decor.sign(c, 22, 4, 10, Direction.NORTH, "СТО «У МИХАЛИЧА»", 0xFFFFFF, 0.6f, 0xE0303030);
    }

    // ------------------------------------------------------------------ ТЦК

    static void tck(Canvas c) {
        plaza(c, 54);
        Buildings.block(c, 8, 14, 45, 40, 3, 4, S(Blocks.GRAY_CONCRETE), S(Blocks.GREEN_CONCRETE), S(Blocks.GLASS_PANE), null, 3, true);
        Buildings.entrance(c, 27, 14, S(Blocks.GREEN_CONCRETE), Blocks.IRON_DOOR);
        Decor.sign(c, 27, 6, 14, Direction.NORTH, "ТЦК та СП", 0xFFFFFF, 1.5f, 0xE0304020);
        c.fill(12, 1, 28, 42, 1, 28, S(Blocks.SMOOTH_STONE));
        c.air(26, 1, 28, 28, 1, 28);
        for (int x = 12; x < 42; x += 3) Decor.bench(c, x, 1, 20, Direction.SOUTH);
        Decor.flag(c, 4, 1, 4, 10);
        // the legendary white minibus
        c.fill(40, 1, 4, 42, 3, 11, S(Blocks.WHITE_CONCRETE));
        c.fill(40, 2, 5, 42, 2, 10, S(Blocks.BLACK_STAINED_GLASS));
        c.fill(40, 3, 4, 42, 3, 4, S(Blocks.BLACK_STAINED_GLASS));
        Decor.sign(c, 44, 3, 8, Direction.EAST, "ЗАПРОШУЄМО НА КАВУ", 0xFFFFFF, 0.4f, 0xC0000000);
    }

    // ------------------------------------------------------------------ Полігон «Десна-3000»

    static void poligon(Canvas c) {
        int N = 118;
        for (int x = 0; x < N; x++) for (int z = 0; z < N; z++) c.set(x, 0, z, ((x * 7 + z * 13) % 5 == 0) ? S(Blocks.COARSE_DIRT) : S(Blocks.GRASS_BLOCK));
        c.walls(1, 1, 1, N - 2, 2, N - 2, S(Blocks.SPRUCE_FENCE));
        c.walls(1, 3, 1, N - 2, 3, N - 2, S(Blocks.IRON_BARS));
        c.air(55, 1, 1, 62, 3, 1);
        Decor.sign(c, 59, 5, 1, Direction.NORTH, "ПОЛІГОН «ДЕСНА-3000»", 0xFFFFFF, 1.4f, 0xE0304020);
        // barracks + HQ tent
        for (int i = 0; i < 3; i++) {
            int x1 = 8 + i * 14;
            c.fill(x1, 1, 8, x1 + 10, 3, 18, S(Blocks.GREEN_WOOL));
            c.fill(x1 + 1, 4, 9, x1 + 9, 4, 17, S(Blocks.GREEN_WOOL));
            c.air(x1 + 1, 1, 9, x1 + 9, 2, 17);
            c.air(x1 + 4, 1, 18, x1 + 6, 2, 18);
            for (int b = 0; b < 4; b++) c.set(x1 + 2 + b * 2, 1, 10, S(Blocks.GREEN_BED).with(BedBlock.PART, BedPart.HEAD).with(BedBlock.FACING, Direction.NORTH));
        }
        Decor.flag(c, 59, 1, 12, 14);
        c.fill(56, 1, 16, 62, 1, 22, S(Blocks.MUD_BRICKS));
        // obstacle course: x 14..26, z 40..100
        for (int z = 40; z <= 100; z += 8) {
            switch ((z / 8) % 4) {
                case 0 -> c.fill(14, 1, z, 26, 2, z, S(Blocks.SPRUCE_PLANKS));          // low wall
                case 1 -> { for (int x = 14; x <= 26; x += 2) c.set(x, 1, z, S(Blocks.BLACK_CONCRETE)); } // tyres
                case 2 -> { c.fill(14, 0, z - 1, 26, 0, z + 1, S(Blocks.MUD)); }       // mud pit
                default -> { c.fill(14, 3, z, 26, 3, z, S(Blocks.SPRUCE_FENCE)); c.fill(14, 1, z, 14, 2, z, S(Blocks.SPRUCE_FENCE)); c.fill(26, 1, z, 26, 2, z, S(Blocks.SPRUCE_FENCE)); }
            }
        }
        c.fill(14, 0, 102, 26, 0, 104, S(Blocks.GOLD_BLOCK));
        Decor.sign(c, 20, 2, 104, Direction.NORTH, "ФІНІШ", 0xFFD34E, 0.6f, 0xC0000000);
        Decor.sign(c, 20, 2, 38, Direction.NORTH, "СМУГА ПЕРЕШКОД — СТАРТ", 0xFFFFFF, 0.6f, 0xC0304020);
        // shooting range: targets on a berm at z 100
        c.fill(40, 1, 104, 80, 5, 110, S(Blocks.DIRT));
        for (int x = 44; x <= 76; x += 8) {
            c.set(x, 2, 103, S(Blocks.TARGET));
            c.set(x, 3, 103, S(Blocks.TARGET));
        }
        c.fill(40, 1, 70, 80, 1, 72, S(Blocks.SPRUCE_PLANKS));
        for (int x = 42; x <= 78; x += 4) c.set(x, 1, 73, S(Blocks.SANDSTONE_WALL));
        Decor.sign(c, 59, 3, 72, Direction.SOUTH, "СТРІЛЬБИЩЕ", 0xFFFFFF, 0.7f, 0xC0304020);
        // trench line + sandbags
        for (int x = 88; x < 112; x++) {
            c.fill(x, -2, 40 + (x % 7 < 3 ? 1 : 0), x, 0, 42 + (x % 7 < 3 ? 1 : 0), S(Blocks.AIR));
            c.fill(x, -3, 40, x, -3, 43, S(Blocks.SPRUCE_PLANKS));
            c.set(x, 1, 39, S(Blocks.MUD_BRICKS));
        }
        // watchtower
        for (int[] p : new int[][]{{100, 100}, {102, 100}, {100, 102}, {102, 102}}) c.fill(p[0], 1, p[1], p[0], 10, p[1], S(Blocks.SPRUCE_LOG));
        c.fill(99, 11, 99, 103, 11, 103, S(Blocks.SPRUCE_PLANKS));
        c.walls(99, 12, 99, 103, 12, 103, S(Blocks.SPRUCE_FENCE));
        c.fill(99, 14, 99, 103, 14, 103, S(Blocks.SPRUCE_SLAB));
        for (int y = 1; y <= 11; y++) c.set(101, y, 98, S(Blocks.LADDER));
        Decor.chest(c, 64, 1, 18, Direction.WEST, "military");
        for (int i = 0; i < 4; i++) Nature.tree(c, 90 + i * 6, 1, 12 + (i % 2) * 6, Nature.TreeKind.PINE);
    }

    // ------------------------------------------------------------------ Будова ЖК «Бетонний Рай»

    static void construction(Canvas c) {
        Buildings.constructionSite(c, true);
        // open arena area on the ground floor of the frame
        c.air(9, 1, 11, 39, 2, 33);
        Decor.sign(c, 26, 4, 0, Direction.NORTH, "ЖК «БЕТОННИЙ РАЙ» — ПАРК ЗНЕСЕНО", 0xFFFFFF, 0.7f, 0xE0C0392B);
        c.fill(20, 1, 2, 30, 1, 3, S(Blocks.SMOOTH_STONE));
    }

    // ------------------------------------------------------------------ Дача Барона

    static void dacha(Canvas c) {
        Nature.lawn(c, 0, 0, 53, 53, 0.05f);
        c.walls(1, 1, 1, 52, 4, 52, S(Blocks.BRICKS));
        c.air(24, 1, 1, 29, 3, 1);
        c.fill(24, 1, 1, 29, 3, 1, S(Blocks.IRON_BARS));
        c.air(26, 1, 1, 27, 2, 1);
        BlockState wall = S(Blocks.SMOOTH_QUARTZ);
        c.fill(10, 1, 36, 44, 9, 50, wall);
        c.air(11, 1, 37, 43, 8, 49);
        c.fill(10, 5, 36, 44, 5, 50, S(Blocks.SMOOTH_QUARTZ));
        for (int x = 12; x < 43; x += 3) { c.fill(x, 2, 36, x + 1, 3, 36, S(Blocks.GLASS_PANE)); c.fill(x, 6, 36, x + 1, 8, 36, S(Blocks.GLASS_PANE)); }
        for (int x = 12; x <= 42; x += 6) c.fill(x, 1, 34, x, 9, 34, S(Blocks.QUARTZ_PILLAR));
        c.fill(10, 10, 33, 44, 10, 50, S(Blocks.SMOOTH_QUARTZ_SLAB));
        Decor.door(c, 27, 1, 36, Blocks.DARK_OAK_DOOR, Direction.NORTH);
        // golden toilet (meme)
        c.set(40, 1, 46, S(Blocks.GOLD_BLOCK));
        c.set(40, 2, 46, S(Blocks.CAULDRON));
        Decor.chest(c, 14, 1, 48, Direction.SOUTH, "bank_vault");
        // pool + lions
        c.fill(16, -2, 18, 38, 0, 30, S(Blocks.LIGHT_BLUE_TERRACOTTA));
        c.fill(17, -1, 19, 37, 0, 29, S(Blocks.WATER));
        c.set(14, 1, 16, S(Blocks.GOLD_BLOCK));
        c.set(40, 1, 16, S(Blocks.GOLD_BLOCK));
        Decor.car(c, 6, 1, 8, true);
        Decor.car(c, 9, 1, 8, true);
        Nature.tree(c, 46, 1, 10, Nature.TreeKind.PINE);
        Nature.tree(c, 48, 1, 26, Nature.TreeKind.PINE);
        Decor.sign(c, 27, 5, 1, Direction.NORTH, "ПРИВАТНА ВЛАСНІСТЬ", 0xFF5555, 0.6f, 0xC0000000);
    }
}
