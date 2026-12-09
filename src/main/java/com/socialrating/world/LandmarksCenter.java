package com.socialrating.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.util.math.Direction;

import static com.socialrating.world.Landmarks.*;

/** Central Kyiv: station, Maidan, banks, shops, casino, hospital, metro. */
final class LandmarksCenter {
    private LandmarksCenter() {}

    static void anchors() {
        // station (118 x 118, tracks at x 28 / 38, platform 30..36)
        A("station.spawn", 33, 2, 58, 270);
        A("station.conductor", 32, 2, 66, 90);
        A("station.cashier", 66, 1, 44, 90);
        A("station.tolik", 84, 1, 70, 180);
        A("station.taxi", 111, 1, 76, 270);
        A("station.exit", 110, 1, 59, 270);
        A("station.gopnik_spot", 112, 1, 100, 0);
        // maidan (118)
        A("maidan.center", 59, 1, 48, 0);
        A("maidan.stage", 59, 3, 104, 180);
        A("maidan.veteran", 72, 1, 56, 90);
        A("maidan.musician", 36, 1, 66, 90);
        A("maidan.activist", 78, 1, 93, 180);
        A("maidan.generator", 46, 1, 98, 0);
        A("maidan.pigeon_lady", 28, 1, 40, 0);
        A("maidan.hotel", 59, 1, 20, 0);
        // single-cell shops (54)
        A("privat.teller", 20, 1, 24, 180);
        A("privat.kolomoysky", 27, 1, 40, 180);
        A("privat.vault", 27, -6, 44, 180);
        A("privat.guard", 34, 1, 14, 180);
        A("ashot.ashot", 27, 1, 24, 180);
        A("ashot.table", 20, 1, 12, 180);
        A("police.officer", 27, 1, 22, 180);
        A("police.captain", 40, 1, 37, 180);
        A("police.cell", 12, 1, 40, 0);
        A("atb.cashier", 16, 1, 20, 180);
        A("atb.guard", 36, 1, 14, 180);
        A("diia.consultant", 27, 1, 26, 180);
        A("diia.queue", 20, 1, 16, 0);
        A("podatkova.inspector", 27, 1, 30, 180);
        A("podatkova.arena", 27, -12, 42, 180);
        A("podatkova.arena_entry", 40, -12, 27, 0);
        A("nova_poshta.operator", 27, 1, 24, 180);
        A("casino.croupier", 27, 1, 30, 180);
        A("casino.bouncer", 30, 1, 8, 180);
        A("casino.arena", 27, -11, 40, 180);
        A("casino.arena_entry", 39, -11, 28, 0);
        A("hospital.doctor", 21, 1, 24, 180);
        A("hospital.vlk", 36, 1, 26, 180);
        A("pyzata_hata.cook", 27, 1, 30, 180);
        for (String m : new String[]{"metro_vokzalna", "metro_khreshchatyk", "metro_pecherska", "metro_kontraktova", "metro_obolon", "metro_livoberezhna"}) {
            A(m + ".turnstile", 27, 1, 16, 180);
            A(m + ".hall", 27, -15, 40, 0);
            A(m + ".duty", 22, -15, 46, 90);
        }
        A("metro_khreshchatyk.metro2", 27, -15, 51, 0);
    }

    // ------------------------------------------------------------------ Центральний вокзал

    static void station(Canvas c) {
        int N = 118;
        plaza(c, N);
        // rail bed
        c.fill(0, 0, 0, 49, 0, N - 1, S(Blocks.GRAVEL));
        Streets.track(c, 28, 0, N - 1);
        Streets.track(c, 38, 0, N - 1);
        // island platform 30..36
        c.fill(30, 1, 4, 36, 1, N - 5, S(Blocks.SMOOTH_STONE));
        c.fill(30, 1, 4, 30, 1, N - 5, S(Blocks.YELLOW_CONCRETE));
        c.fill(36, 1, 4, 36, 1, N - 5, S(Blocks.YELLOW_CONCRETE));
        for (int z = 10; z < N - 8; z += 10) {
            c.fill(33, 2, z, 33, 6, z, S(Blocks.POLISHED_BLACKSTONE_WALL));
            c.set(33, 5, z + 5, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
            Decor.bench(c, 34, 2, z + 3, Direction.EAST);
        }
        c.fill(29, 7, 6, 37, 7, N - 7, S(Blocks.SMOOTH_STONE_SLAB));
        c.fill(31, 7, 6, 35, 7, N - 7, S(Blocks.LIGHT_BLUE_STAINED_GLASS));
        Decor.sign(c, 33, 4, 50, Direction.EAST, "КИЇВ-ПАСАЖИРСЬКИЙ", 0xFFFFFF, 0.8f, 0xE01E5AA8);
        Decor.sign(c, 33, 4, 66, Direction.WEST, "ПЛАТФОРМА 1", 0xFFFFFF, 0.6f, 0xE01E5AA8);
        // the Intercity train on track 28: dark blue with a yellow stripe
        for (int car = 0; car < 4; car++) {
            int z1 = 8 + car * 26, z2 = z1 + 23;
            c.fill(27, 2, z1, 29, 6, z2, S(Blocks.BLUE_CONCRETE));
            c.fill(27, 3, z1, 29, 3, z2, S(Blocks.YELLOW_CONCRETE));
            c.fill(27, 7, z1, 29, 7, z2, S(Blocks.LIGHT_GRAY_CONCRETE));
            c.air(28, 2, z1 + 1, 28, 5, z2 - 1);
            for (int z = z1 + 2; z < z2 - 1; z += 3) {
                c.set(27, 5, z, S(Blocks.GLASS_PANE));
                c.set(29, 5, z, S(Blocks.GLASS_PANE));
                c.set(28, 2, z, S(Blocks.BLUE_WOOL));
            }
            // open door towards the platform
            c.air(29, 2, z1 + 11, 29, 4, z1 + 12);
            c.set(28, 6, z1 + 6, S(Blocks.SEA_LANTERN));
            c.set(28, 6, z1 + 17, S(Blocks.SEA_LANTERN));
        }
        c.fill(27, 2, 112, 29, 5, 115, S(Blocks.BLUE_CONCRETE));
        c.fill(27, 4, 115, 29, 5, 115, S(Blocks.BLACK_STAINED_GLASS));
        // crossing from the platform to the hall
        for (int x = 37; x <= 52; x++) c.fill(x, 0, 56, x, 0, 61, S(Blocks.SPRUCE_PLANKS));
        c.fill(37, 1, 56, 49, 1, 61, S(Blocks.AIR));
        Streets.track(c, 38, 56, 61);
        // station hall: plinth, tall windows, cornice and a dark hipped roof
        BlockState wall = S(Blocks.SMOOTH_SANDSTONE), trim = S(Blocks.CUT_SANDSTONE), roof = S(Blocks.DEEPSLATE_TILES);
        c.fill(54, 1, 28, 100, 16, 90, wall);
        c.air(55, 1, 29, 99, 15, 89);
        c.fill(55, 0, 29, 99, 0, 89, S(Blocks.POLISHED_GRANITE));
        c.walls(54, 1, 28, 100, 2, 90, S(Blocks.POLISHED_GRANITE));
        for (int z = 31; z < 88; z += 4) {
            c.fill(54, 4, z, 54, 12, z + 1, S(Blocks.GLASS));
            c.fill(54, 13, z, 54, 13, z + 1, trim);
        }
        for (int x = 57; x < 98; x += 4) {
            c.fill(x, 4, 28, x + 1, 12, 28, S(Blocks.GLASS));
            c.fill(x, 4, 90, x + 1, 12, 90, S(Blocks.GLASS));
        }
        for (int z = 30; z < 90; z += 4) { c.fill(54, 3, z, 54, 15, z, trim); c.fill(100, 3, z, 100, 15, z, trim); }
        c.walls(53, 16, 27, 101, 16, 91, trim);
        c.walls(53, 17, 27, 101, 17, 91, S(Blocks.SMOOTH_SANDSTONE_SLAB));
        for (int i = 0; i < 9; i++) c.walls(54 + i, 17 + i, 28 + i, 100 - i, 17 + i, 90 - i, roof);
        c.fill(63, 25, 37, 91, 25, 81, roof);
        for (int z = 40; z < 80; z += 8) c.fill(66, 26, z, 88, 26, z, S(Blocks.DEEPSLATE_TILE_SLAB));
        // grand arched portico facing the city (east)
        c.fill(100, 1, 44, 106, 24, 74, wall);
        c.air(100, 1, 45, 105, 23, 73);
        c.fill(101, 0, 45, 106, 0, 73, S(Blocks.POLISHED_GRANITE));
        for (int y = 1; y <= 23; y++)
            for (int z = 45; z <= 73; z++) {
                double d = Math.hypot(z - 59, Math.max(0, y - 11));
                if (d <= 12.5 && d > 11.2) c.set(106, y, z, trim);
                else if (d <= 11.2) c.set(106, y, z, (z - 59) % 4 == 0 || (y - 11) % 5 == 0 ? trim : S(Blocks.LIGHT_BLUE_STAINED_GLASS));
            }
        c.air(106, 1, 56, 106, 5, 62);
        c.air(100, 1, 46, 100, 20, 72);
        for (int z : new int[]{44, 74}) {
            c.fill(101, 1, z - (z == 44 ? 0 : 3), 106, 30, z + (z == 44 ? 3 : 0), wall);
            c.fill(101, 31, z - (z == 44 ? 0 : 3), 106, 31, z + (z == 44 ? 3 : 0), trim);
            c.blob(103, 33, z + (z == 44 ? 1 : -1), 2.2, 2.5, 2.2, S(Blocks.GOLD_BLOCK));
            c.fill(103, 36, z + (z == 44 ? 1 : -1), 103, 38, z + (z == 44 ? 1 : -1), S(Blocks.GOLD_BLOCK));
            for (int y = 6; y < 30; y += 6) c.set(106, y, z + (z == 44 ? 1 : -1), S(Blocks.GLASS));
        }
        c.fill(100, 24, 47, 106, 29, 71, wall);
        c.fill(100, 30, 47, 106, 30, 71, trim);
        // clock on the attic
        c.fill(107, 25, 57, 107, 29, 61, S(Blocks.WHITE_CONCRETE));
        c.fill(107, 27, 59, 107, 29, 59, S(Blocks.BLACK_CONCRETE));
        c.fill(107, 27, 59, 107, 27, 61, S(Blocks.BLACK_CONCRETE));
        Decor.flag(c, 103, 31, 59, 8);
        // interior lights
        for (int x = 60; x < 98; x += 6) for (int z = 34; z < 88; z += 6) c.set(x, 15, z, S(Blocks.SEA_LANTERN));
        // chandeliers hanging down into the hall
        for (int x = 63; x < 96; x += 12) for (int z = 40; z < 88; z += 12) {
            c.fill(x, 10, z, x, 14, z, S(Blocks.CHAIN));
            c.set(x, 9, z, S(Blocks.PEARLESCENT_FROGLIGHT));
            for (Direction dd : Direction.Type.HORIZONTAL) {
                c.set(x + dd.getOffsetX(), 9, z + dd.getOffsetZ(), S(Blocks.GOLD_BLOCK));
                c.set(x + dd.getOffsetX(), 8, z + dd.getOffsetZ(), S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
            }
            c.set(x, 8, z, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
        }
        // wall sconces along the long walls
        for (int z = 32; z < 90; z += 8) {
            c.set(55, 4, z, S(Blocks.CHISELED_SANDSTONE));
            c.set(55, 5, z, S(Blocks.LANTERN));
            c.set(99, 4, z, S(Blocks.CHISELED_SANDSTONE));
            c.set(99, 5, z, S(Blocks.LANTERN));
        }
        for (int z = 48; z < 72; z += 6) c.set(103, 22, z, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
        c.air(54, 1, 56, 54, 4, 61);
        // ticket office (каса)
        c.fill(60, 1, 40, 72, 4, 40, S(Blocks.DARK_OAK_PLANKS));
        c.fill(61, 2, 40, 71, 3, 40, S(Blocks.GLASS_PANE));
        c.fill(60, 1, 36, 72, 1, 39, S(Blocks.AIR));
        Decor.sign(c, 66, 5, 40, Direction.SOUTH, "КАСИ", 0xFFFFFF, 0.8f, 0xE01E5AA8);
        // waiting benches
        for (int x = 62; x < 96; x += 6) for (int z = 64; z < 86; z += 5) Decor.bench(c, x, 1, z, Direction.NORTH);
        // departure board
        Decor.sign(c, 77, 10, 89, Direction.NORTH, "ВІДПРАВЛЕННЯ\nЛЬВІВ ... 07:40 ... ЗАТРИМКА\nОДЕСА ... 09:15 ... ВЧАСНО\nХАРКІВ ... 11:02 ... ВЧАСНО\nПЕРЕМИШЛЬ ... 13:37 ... ВЧАСНО", 0xFFD34E, 0.6f, 0xF0101820);
        // facade signs
        Decor.sign(c, 106, 17, 59, Direction.EAST, "ВОКЗАЛ", 0xFFFFFF, 2.0f, 0x00000000);
        Decor.sign(c, 106, 30, 59, Direction.EAST, "КИЇВ-ПАСАЖИРСЬКИЙ", 0xFFD34E, 1.4f, 0x00000000);
        // station square with fountain, taxis, marshrutkas
        Decor.fountain(c, 112, 0, 36, 4);
        Decor.fountain(c, 112, 0, 84, 4);
        Decor.car(c, 110, 1, 68, true);
        Decor.car(c, 113, 1, 70, true);
        Decor.sign(c, 115, 3, 74, Direction.EAST, "ТАКСІ", 0x111111, 0.7f, 0xF0FFD34E);
        Decor.marshrutka(c, 112, 1, 92);
        Decor.busStop(c, 104, 1, 98);
        Decor.kiosk(c, 104, 1, 20, Direction.EAST, "ПИРІЖКИ", S(Blocks.ORANGE_CONCRETE));
        Decor.kiosk(c, 110, 1, 20, Direction.EAST, "SIM-КАРТИ", S(Blocks.RED_CONCRETE));
        for (int z = 4; z < N; z += 16) Streets.lamp(c, 109, z, Direction.EAST);
        Nature.tree(c, 112, 1, 8, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 112, 1, 112, Nature.TreeKind.CHESTNUT);
    }

    // ------------------------------------------------------------------ Майдан

    static void maidan(Canvas c) {
        int N = 118;
        for (int x = 0; x < N; x++)
            for (int z = 0; z < N; z++) {
                double d = Math.hypot(x - 59, z - 48);
                BlockState s = (d < 22 && ((int) d) % 4 == 0) ? S(Blocks.POLISHED_GRANITE)
                        : (((x / 4 + z / 4) & 1) == 0 ? S(Blocks.POLISHED_ANDESITE) : S(Blocks.SMOOTH_STONE));
                c.set(x, 0, z, s);
            }
        // Independence column
        c.fill(54, 1, 43, 64, 2, 53, S(Blocks.POLISHED_GRANITE));
        c.fill(56, 3, 45, 62, 6, 51, S(Blocks.SMOOTH_QUARTZ));
        c.cylinder(59, 7, 48, 2.2, 44, S(Blocks.QUARTZ_PILLAR), false);
        c.fill(57, 45, 46, 61, 45, 50, S(Blocks.SMOOTH_QUARTZ));
        // golden Berehynia on top (stylised)
        c.fill(59, 46, 48, 59, 51, 48, S(Blocks.GOLD_BLOCK));
        c.fill(58, 46, 48, 60, 48, 48, S(Blocks.GOLD_BLOCK));
        c.fill(57, 51, 48, 61, 51, 48, S(Blocks.GOLD_BLOCK));
        c.fill(56, 52, 48, 56, 54, 48, S(Blocks.GOLD_BLOCK));
        c.fill(62, 52, 48, 62, 54, 48, S(Blocks.GOLD_BLOCK));
        c.set(59, 52, 48, S(Blocks.GOLD_BLOCK));
        c.set(59, 53, 48, S(Blocks.GOLD_BLOCK));
        // fountains
        Decor.fountain(c, 30, 0, 30, 6);
        Decor.fountain(c, 88, 0, 30, 6);
        // Globus glass domes
        for (int cx : new int[]{36, 82}) {
            c.shell(cx, 0, 80, 9, 7, S(Blocks.LIGHT_BLUE_STAINED_GLASS));
            int door = cx < 59 ? cx + 9 : cx - 9;     // entrance facing the column
            c.air(door - 1, 1, 78, door + 1, 3, 82);
            c.fill(door - 1, 0, 78, door + 1, 0, 82, S(Blocks.POLISHED_GRANITE));
            c.set(cx, 7, 80, S(Blocks.SEA_LANTERN));
            Decor.fountain(c, cx, 0, 80, 2);
            for (Direction dd : Direction.Type.HORIZONTAL)
                Decor.bench(c, cx + dd.getOffsetX() * 5, 1, 80 + dd.getOffsetZ() * 5, dd.getOpposite());
            Decor.sign(c, door, 4, 80, cx < 59 ? Direction.EAST : Direction.WEST, "ТЦ «ГЛОБУС»", 0xFFFFFF, 0.6f, 0xC01E5AA8);
        }
        // Solomiya's petition table
        c.set(80, 1, 93, S(Blocks.OAK_FENCE));
        c.set(80, 2, 93, S(Blocks.OAK_PRESSURE_PLATE));
        c.set(81, 1, 93, S(Blocks.OAK_FENCE));
        c.set(81, 2, 93, S(Blocks.WHITE_CARPET));
        Decor.flag(c, 83, 1, 94, 6);
        Decor.sign(c, 80, 4, 93, Direction.NORTH, "ПІДПИШИ ПЕТИЦІЮ!", 0xFFD34E, 0.5f, 0xC0000000);
        c.set(46, 1, 98, com.socialrating.block.ModBlocks.GENERATOR.getDefaultState());
        // stage for the inauguration finale
        c.fill(44, 1, 98, 74, 2, 112, S(Blocks.BLACK_CONCRETE));
        c.fill(44, 3, 112, 74, 14, 112, S(Blocks.BLACK_CONCRETE));
        c.fill(46, 5, 111, 72, 13, 111, S(Blocks.BLUE_CONCRETE));
        c.fill(46, 5, 111, 72, 8, 111, S(Blocks.YELLOW_CONCRETE));
        for (int x = 44; x <= 74; x += 10) c.fill(x, 3, 98, x, 14, 98, S(Blocks.POLISHED_BLACKSTONE_WALL));
        c.walls(44, 15, 98, 74, 15, 112, S(Blocks.BLACK_CONCRETE));
        for (int x = 50; x < 74; x += 6) c.fill(x, 15, 98, x, 15, 112, S(Blocks.BLACK_CONCRETE));
        for (int x = 46; x <= 72; x += 4) { c.set(x, 14, 99, S(Blocks.CHAIN)); c.set(x, 13, 99, S(Blocks.SHROOMLIGHT)); }
        for (int x : new int[]{41, 76}) { c.fill(x, 1, 100, x + 1, 9, 102, S(Blocks.BLACK_CONCRETE)); c.fill(x, 3, 100, x + 1, 8, 100, S(Blocks.GRAY_CONCRETE)); }
        for (int i = 0; i < 3; i++) c.fill(54 + i, 1 + i, 97 - i, 64 - i, 1 + i, 97 - i, S(Blocks.POLISHED_BLACKSTONE_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
        Decor.sign(c, 59, 10, 111, Direction.NORTH, "МАЙДАН НЕЗАЛЕЖНОСТІ", 0xFFFFFF, 2.0f, 0x00000000);
        // hotel "Україна" on the north side
        BlockState hw = S(Blocks.SMOOTH_SANDSTONE);
        c.fill(30, 1, 2, 88, 34, 16, hw);
        c.air(31, 1, 3, 87, 33, 15);
        for (int f = 0; f < 8; f++) {
            int y = 2 + f * 4;
            for (int x = 32; x < 87; x += 3) c.fill(x, y, 16, x + 1, y + 1, 16, S(Blocks.GLASS_PANE));
            if (f > 0) c.fill(31, f * 4, 3, 87, f * 4, 15, S(Blocks.SMOOTH_STONE));
        }
        c.fill(52, 35, 6, 66, 44, 14, hw);
        c.fill(56, 45, 8, 62, 52, 12, S(Blocks.CUT_SANDSTONE));
        c.fill(59, 53, 10, 59, 62, 10, S(Blocks.LIGHTNING_ROD));
        Decor.sign(c, 59, 30, 16, Direction.SOUTH, "ГОТЕЛЬ УКРАЇНА", 0xFFFFFF, 2.0f, 0x00000000);
        c.air(56, 1, 16, 62, 4, 16);
        // flags along the square
        for (int x = 10; x < N; x += 20) Decor.flag(c, x, 1, 22, 10);
        // lamps, benches, trees, flower beds
        for (int x = 6; x < N; x += 14) {
            Streets.lamp(c, x, 64, Direction.SOUTH);
            Decor.bench(c, x + 4, 1, 66, Direction.NORTH);
        }
        for (int z = 26; z < 96; z += 12) {
            Nature.tree(c, 4, 1, z, Nature.TreeKind.CHESTNUT);
            Nature.tree(c, 113, 1, z, Nature.TreeKind.CHESTNUT);
        }
        Nature.flowerBed(c, 16, 50, 26, 58);
        Nature.flowerBed(c, 92, 50, 102, 58);
        // big screen
        // two steel legs, framed panel, lit back
        for (int z : new int[]{85, 95}) {
            c.fill(102, 1, z, 102, 13, z, S(Blocks.POLISHED_DEEPSLATE_WALL));
            c.set(102, 1, z - 1, S(Blocks.POLISHED_DEEPSLATE));
            c.set(102, 1, z + 1, S(Blocks.POLISHED_DEEPSLATE));
        }
        c.fill(102, 14, 83, 102, 22, 97, S(Blocks.GRAY_CONCRETE));      // frame
        c.fill(101, 15, 84, 101, 21, 96, S(Blocks.BLACK_STAINED_GLASS)); // panel
        c.fill(102, 15, 84, 102, 21, 96, S(Blocks.SEA_LANTERN));        // backlight
        c.fill(102, 23, 86, 102, 23, 94, S(Blocks.GRAY_CONCRETE));
        c.set(102, 24, 90, S(Blocks.OCHRE_FROGLIGHT));
        Decor.sign(c, 100, 18, 90, Direction.WEST, "НОВИНИ: СОЦІАЛЬНИЙ РЕЙТИНГ\nЗРІС НА 3000%!", 0x55FFFF, 1.2f, 0xF0000000);
        Decor.kiosk(c, 16, 1, 96, Direction.EAST, "КАВА", S(Blocks.BROWN_CONCRETE));
        Decor.kiosk(c, 98, 1, 70, Direction.WEST, "МОРОЗИВО", S(Blocks.LIGHT_BLUE_CONCRETE));
    }

    // ------------------------------------------------------------------ ПриватБанк

    static void privat(Canvas c) {
        plaza(c, 54);
        BlockState wall = S(Blocks.WHITE_CONCRETE), green = S(Blocks.LIME_CONCRETE), glass = S(Blocks.GREEN_STAINED_GLASS);
        hall(c, 6, 8, 47, 48, 8, wall, glass, S(Blocks.POLISHED_DIORITE));
        Buildings.glassBox(c, 6, 8, 47, 30, 8, 6, glass, wall);
        c.walls(6, 8, 8, 47, 8, 30, green);
        c.walls(6, 33, 8, 47, 33, 30, green);
        Decor.sign(c, 26, 28, 8, Direction.NORTH, "ПриватБанк", 0xFFFFFF, 2.0f, 0xE02E8B57);
        c.air(24, 1, 8, 29, 4, 8);
        Decor.door(c, 26, 1, 8, Blocks.IRON_DOOR, Direction.NORTH);
        Decor.door(c, 27, 1, 8, Blocks.IRON_DOOR, Direction.NORTH);
        // teller counter + ATMs
        c.fill(8, 1, 26, 34, 1, 26, S(Blocks.SMOOTH_QUARTZ));
        c.fill(8, 2, 26, 34, 2, 26, S(Blocks.LIME_STAINED_GLASS_PANE));
        for (int x = 10; x < 34; x += 6) c.set(x, 2, 26, S(Blocks.AIR));
        for (int x = 40; x <= 45; x += 2) c.set(x, 1, 12, com.socialrating.block.ModBlocks.ATM.getDefaultState());
        Decor.sign(c, 42, 4, 12, Direction.SOUTH, "БАНКОМАТИ 24/7", 0xFFFFFF, 0.5f, 0xE0118A3A);
        // the oligarch's office at the back
        c.fill(16, 1, 34, 38, 6, 34, S(Blocks.DARK_OAK_PLANKS));
        c.air(26, 1, 34, 27, 2, 34);
        c.fill(17, 0, 35, 37, 0, 47, S(Blocks.RED_CARPET));
        c.fill(22, 1, 42, 32, 1, 42, S(Blocks.DARK_OAK_SLAB).with(SlabBlock.TYPE, SlabType.TOP));
        c.set(27, 1, 44, S(Blocks.DARK_OAK_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
        c.set(24, 2, 42, S(Blocks.FLOWER_POT));
        c.set(30, 2, 42, S(Blocks.BREWING_STAND));
        c.fill(17, 1, 47, 37, 6, 47, S(Blocks.BOOKSHELF));
        c.set(20, 2, 36, S(Blocks.JUKEBOX));
        Decor.sign(c, 27, 4, 47, Direction.NORTH, "БЕНЯ — ЦЕ БРЕНД", 0xFFD34E, 0.5f, 0xC0000000);
        c.fill(18, 6, 36, 36, 6, 46, S(Blocks.GLOWSTONE));
        // the vault in the basement
        stairsDown(c, 40, 41, 30, 7, S(Blocks.POLISHED_DEEPSLATE));
        undergroundHall(c, 18, -7, 37, 44, -1, 51, S(Blocks.POLISHED_DEEPSLATE), S(Blocks.POLISHED_BLACKSTONE));
        c.air(40, -6, 37, 41, -4, 37);
        c.fill(19, -6, 49, 43, -3, 50, S(Blocks.GOLD_BLOCK));
        c.fill(19, -6, 38, 21, -4, 40, S(Blocks.IRON_BLOCK));
        c.set(27, -6, 40, com.socialrating.block.ModBlocks.VAULT_DOOR.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, Direction.NORTH));
        Decor.chest(c, 30, -6, 47, Direction.NORTH, "bank_vault");
        Decor.chest(c, 24, -6, 47, Direction.NORTH, "bank_vault");
        Nature.tree(c, 3, 1, 4, Nature.TreeKind.POPLAR);
        Nature.tree(c, 50, 1, 4, Nature.TreeKind.POPLAR);
    }

    // ------------------------------------------------------------------ Шаурма у Ашота

    static void ashot(Canvas c) {
        plaza(c, 54);
        BlockState wall = S(Blocks.ORANGE_TERRACOTTA);
        hall(c, 12, 14, 42, 34, 6, wall, S(Blocks.GLASS_PANE), S(Blocks.SPRUCE_PLANKS));
        c.fill(12, 6, 14, 42, 6, 34, S(Blocks.RED_TERRACOTTA));
        c.air(25, 1, 14, 28, 3, 14);
        counter(c, 16, 38, 22, S(Blocks.SMOOTH_STONE_SLAB));
        c.set(27, 1, 22, S(Blocks.AIR));
        c.set(27, 2, 22, S(Blocks.AIR));
        c.fill(16, 1, 26, 22, 1, 26, S(Blocks.SMOKER));
        c.fill(30, 1, 26, 36, 1, 26, S(Blocks.SMOKER));
        c.fill(23, 1, 30, 29, 3, 30, S(Blocks.IRON_BLOCK));
        c.set(26, 3, 28, S(Blocks.CAMPFIRE));
        Decor.sign(c, 27, 6, 14, Direction.NORTH, "ШАУРМА 24/7  «У АШОТА»", 0xFFFFFF, 1.3f, 0xE0C0392B);
        Decor.sign(c, 27, 4, 30, Direction.NORTH, "ШАУРМА ВЕЛ. — 120₴\nСИРНА — 140₴\nБОРЩ — 90₴\nКАВА — 40₴", 0xFFFFFF, 0.5f, 0xF0202020);
        // outdoor tables under a canopy
        c.fill(10, 4, 4, 44, 4, 12, S(Blocks.RED_CARPET));
        for (int x = 12; x < 44; x += 4) c.fill(x, 1, 4, x, 3, 4, S(Blocks.SPRUCE_FENCE));
        c.fill(10, 3, 4, 44, 3, 12, S(Blocks.SPRUCE_SLAB).with(SlabBlock.TYPE, SlabType.TOP));
        c.air(10, 1, 5, 44, 2, 12);
        for (int x = 14; x < 42; x += 7) {
            Decor.table(c, x, 1, 8);
            Decor.stool(c, x - 1, 1, 8);
            Decor.stool(c, x + 1, 1, 8);
        }
        c.set(20, 2, 8, S(Blocks.CANDLE).with(net.minecraft.block.CandleBlock.LIT, true));
        Decor.marshrutka(c, 46, 1, 40);
        Decor.car(c, 4, 1, 40, true);
        Decor.bin(c, 44, 1, 14);
    }

    // ------------------------------------------------------------------ Поліція

    static void police(Canvas c) {
        plaza(c, 54);
        BlockState wall = S(Blocks.WHITE_CONCRETE);
        Buildings.block(c, 6, 10, 47, 46, 3, 4, wall, S(Blocks.BLUE_CONCRETE), S(Blocks.GLASS_PANE), null, 3, true);
        c.fill(6, 4, 10, 47, 4, 10, S(Blocks.BLUE_CONCRETE));
        c.fill(6, 5, 10, 47, 5, 10, S(Blocks.YELLOW_CONCRETE));
        Buildings.entrance(c, 27, 10, S(Blocks.BLUE_CONCRETE), Blocks.IRON_DOOR);
        Decor.sign(c, 27, 7, 10, Direction.NORTH, "ПОЛІЦІЯ", 0xFFFFFF, 2.0f, 0xE01E5AA8);
        c.fill(10, 1, 24, 44, 1, 24, S(Blocks.SMOOTH_QUARTZ));
        c.air(26, 1, 24, 28, 1, 24);
        // cells
        for (int i = 0; i < 3; i++) {
            int x1 = 8 + i * 6;
            c.fill(x1, 1, 34, x1 + 4, 3, 44, S(Blocks.IRON_BARS));
            c.air(x1 + 1, 1, 35, x1 + 3, 3, 44);
            c.fill(x1 + 1, 1, 44, x1 + 3, 1, 44, S(Blocks.SPRUCE_SLAB));
        }
        c.fill(36, 1, 35, 44, 1, 36, S(Blocks.DARK_OAK_PLANKS));   // captain's desk, he stands behind it
        for (int i = 0; i < 3; i++) policeCar(c, 4 + i * 6, 1, 49);
        Decor.flag(c, 2, 1, 2, 10);
    }

    static void policeCar(Canvas c, int x, int y, int z) {
        c.fill(x, y, z, x + 3, y, z + 1, S(Blocks.WHITE_CONCRETE));
        c.fill(x, y + 1, z, x, y + 1, z + 1, S(Blocks.WHITE_CARPET));
        c.fill(x + 1, y + 1, z, x + 2, y + 1, z + 1, S(Blocks.TINTED_GLASS));
        c.fill(x + 3, y + 1, z, x + 3, y + 1, z + 1, S(Blocks.WHITE_CARPET));
        c.set(x + 1, y + 2, z, S(Blocks.BLUE_STAINED_GLASS));
        c.set(x + 2, y + 2, z, S(Blocks.RED_STAINED_GLASS));
    }

    // ------------------------------------------------------------------ АТБ

    static void atb(Canvas c) {
        plaza(c, 54);
        BlockState blue = S(Blocks.BLUE_CONCRETE);
        hall(c, 4, 10, 49, 44, 7, S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), S(Blocks.SMOOTH_QUARTZ));
        c.fill(4, 5, 10, 49, 7, 10, blue);
        c.fill(4, 7, 10, 49, 7, 44, S(Blocks.GRAY_CONCRETE));
        Decor.sign(c, 26, 5, 10, Direction.NORTH, "АТБ", 0xFF2020, 3.0f, 0xF0FFD400);
        c.air(22, 1, 10, 31, 3, 10);
        // tills
        for (int x = 10; x < 24; x += 5) {
            c.fill(x, 1, 18, x + 2, 1, 18, S(Blocks.SMOOTH_STONE));
            c.set(x, 2, 18, S(Blocks.IRON_TRAPDOOR));
        }
        // shelves
        BlockState[] goods = {S(Blocks.YELLOW_WOOL), S(Blocks.RED_WOOL), S(Blocks.ORANGE_WOOL), S(Blocks.LIME_WOOL), S(Blocks.WHITE_WOOL), S(Blocks.BROWN_WOOL)};
        for (int row = 0; row < 4; row++) {
            int z = 24 + row * 5;
            c.fill(8, 1, z, 44, 1, z, S(Blocks.BARREL));
            for (int x = 8; x <= 44; x++) c.set(x, 2, z, goods[Math.floorMod(x + row * 3, goods.length)]);
            c.fill(8, 3, z, 44, 3, z, S(Blocks.SMOOTH_STONE_SLAB));
        }
        c.fill(46, 1, 22, 48, 3, 42, S(Blocks.WHITE_CONCRETE));
        c.fill(46, 1, 23, 46, 3, 41, S(Blocks.LIGHT_BLUE_STAINED_GLASS));
        Decor.sign(c, 26, 6, 44, Direction.NORTH, "АКЦІЯ: ЗГУЩЕНКА -50%", 0xFFFFFF, 0.6f, 0xE0E01010);
        for (int i = 0; i < 6; i++) Decor.car(c, 4 + i * 8, 1, 2, false);
    }

    // ------------------------------------------------------------------ Дія

    static void diia(Canvas c) {
        plaza(c, 54);
        hall(c, 8, 12, 45, 44, 9, S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), S(Blocks.SMOOTH_QUARTZ));
        c.fill(8, 9, 12, 45, 9, 44, S(Blocks.BLACK_CONCRETE));
        Decor.sign(c, 26, 6, 12, Direction.NORTH, "Дія", 0x111111, 3.5f, 0xF0FFFFFF);
        Decor.sign(c, 26, 3, 12, Direction.NORTH, "ДЕРЖАВА У СМАРТФОНІ", 0x111111, 0.6f, 0x00000000);
        c.air(24, 1, 12, 29, 4, 12);
        for (int i = 0; i < 4; i++) {
            int x = 12 + i * 8;
            c.fill(x, 1, 30, x + 3, 1, 30, S(Blocks.WHITE_CONCRETE));
            c.set(x + 1, 2, 30, S(Blocks.BLACK_STAINED_GLASS_PANE));
            c.set(x + 1, 1, 32, S(Blocks.QUARTZ_STAIRS).with(StairsBlock.FACING, Direction.SOUTH));
            Decor.sign(c, x + 1, 4, 30, Direction.NORTH, "ВІКНО " + (i + 1), 0x111111, 0.4f, 0xF0FFFFFF);
        }
        for (int x = 14; x < 40; x += 3) Decor.bench(c, x, 1, 18, Direction.NORTH);
        Decor.sign(c, 40, 5, 22, Direction.WEST, "ЕЛЕКТРОННА ЧЕРГА: №228", 0xFFFFFF, 0.5f, 0xF0000000);
        Nature.tree(c, 3, 1, 3, Nature.TreeKind.BIRCH);
        Nature.tree(c, 50, 1, 3, Nature.TreeKind.BIRCH);
    }

    // ------------------------------------------------------------------ Податкова (boss 1 arena below)

    static void podatkova(Canvas c) {
        plaza(c, 54);
        BlockState wall = S(Blocks.GRAY_CONCRETE);
        Buildings.block(c, 6, 10, 47, 40, 6, 4, wall, S(Blocks.LIGHT_GRAY_CONCRETE), S(Blocks.GRAY_STAINED_GLASS_PANE), S(Blocks.LIGHT_GRAY_CONCRETE), 3, true);
        Buildings.entrance(c, 27, 10, S(Blocks.POLISHED_ANDESITE_SLAB), Blocks.IRON_DOOR);
        Decor.sign(c, 27, 7, 10, Direction.NORTH, "ДЕРЖАВНА ПОДАТКОВА СЛУЖБА", 0xFFFFFF, 1.0f, 0xE0303030);
        for (int x = 8; x < 46; x += 6) c.fill(x, 1, 10, x, 24, 10, S(Blocks.POLISHED_ANDESITE));
        c.fill(10, 1, 28, 36, 1, 28, S(Blocks.SMOOTH_STONE));
        c.fill(10, 2, 28, 36, 2, 28, S(Blocks.GLASS_PANE));
        c.air(26, 1, 28, 28, 2, 28);
        for (int x = 12; x < 36; x += 4) c.fill(x, 1, 36, x + 1, 3, 36, S(Blocks.BOOKSHELF));
        Decor.sign(c, 27, 4, 28, Direction.NORTH, "ЗДАЙ ДЕКЛАРАЦІЮ — СПИ СПОКІЙНО", 0xFFFFFF, 0.5f, 0xC0000000);
        // stairs to the archive / arena
        stairsDown(c, 40, 41, 12, 13, S(Blocks.DEEPSLATE_BRICKS));
        arena(c, 12, -13, 25, 44, -3, 52, S(Blocks.DEEPSLATE_TILES), S(Blocks.POLISHED_DEEPSLATE));
        c.air(40, -12, 25, 41, -9, 25);
        for (int z = 30; z < 50; z += 6) {
            c.fill(14, -12, z, 15, -9, z + 2, S(Blocks.BOOKSHELF));
            c.fill(41, -12, z + 2, 42, -9, z + 3, S(Blocks.BOOKSHELF));
        }
        Decor.sign(c, 27, -6, 50, Direction.NORTH, "АРХІВ. ВХІД ЗАБОРОНЕНО", 0xFF5555, 0.8f, 0xC0000000);
    }

    /** Boss arena: big room with pillars and light, floor at y1. */
    static void arena(Canvas c, int x1, int y1, int z1, int x2, int y2, int z2, BlockState wall, BlockState floor) {
        undergroundHall(c, x1, y1, z1, x2, y2, z2, wall, floor);
        for (int x = x1 + 6; x < x2 - 3; x += 10)
            for (int z = z1 + 8; z < z2 - 3; z += 12)
                c.fill(x, y1 + 1, z, x + 1, y2 - 1, z + 1, wall);
    }

    // ------------------------------------------------------------------ Нова Пошта

    static void novaPoshta(Canvas c) {
        plaza(c, 54);
        BlockState red = S(Blocks.RED_CONCRETE);
        hall(c, 8, 12, 45, 42, 7, S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), S(Blocks.SMOOTH_STONE));
        c.fill(8, 5, 12, 45, 7, 12, red);
        c.fill(8, 7, 12, 45, 7, 42, red);
        Decor.sign(c, 26, 5, 12, Direction.NORTH, "НОВА ПОШТА", 0xFFFFFF, 2.0f, 0x00000000);
        c.air(24, 1, 12, 29, 3, 12);
        c.fill(12, 1, 26, 42, 1, 26, S(Blocks.WHITE_CONCRETE));
        c.air(27, 1, 26, 27, 1, 26);
        for (int z = 30; z < 41; z += 3) for (int x = 10; x < 44; x += 3) c.fill(x, 1, z, x + 1, 1 + (x + z) % 3, z, S(Blocks.BROWN_WOOL));
        // parcel terminals (поштомати)
        c.fill(2, 1, 20, 3, 3, 34, S(Blocks.RED_CONCRETE));
        for (int z = 21; z < 34; z += 2) c.set(3, 2, z, S(Blocks.IRON_TRAPDOOR));
        Decor.sign(c, 3, 4, 27, Direction.WEST, "ПОШТОМАТ", 0xFFFFFF, 0.5f, 0xE0D01010);
        Decor.car(c, 44, 1, 46, false);
    }

    // ------------------------------------------------------------------ Казино (boss 2 arena below)

    static void casino(Canvas c) {
        for (int x = 0; x < 54; x++) for (int z = 0; z < 54; z++) c.set(x, 0, z, S(Blocks.BLACK_CONCRETE));
        BlockState wall = S(Blocks.PURPLE_CONCRETE);
        hall(c, 6, 10, 47, 46, 10, wall, S(Blocks.MAGENTA_STAINED_GLASS), S(Blocks.RED_CARPET));
        c.fill(7, 0, 11, 46, 0, 45, S(Blocks.BLACK_CONCRETE));
        for (int x = 7; x < 47; x++) for (int z = 11; z < 46; z++) if ((x + z) % 2 == 0) c.set(x, 0, z, S(Blocks.RED_CONCRETE));
        c.walls(6, 10, 10, 47, 10, 46, S(Blocks.GLOWSTONE));
        for (int x = 6; x <= 47; x += 3) c.set(x, 11, 10, S(Blocks.SHROOMLIGHT));
        Decor.sign(c, 26, 12, 10, Direction.NORTH, "ЛАС-ДНІПРО 777", 0xFFD34E, 3.0f, 0x00000000);
        c.air(24, 1, 10, 29, 4, 10);
        c.fill(24, 1, 6, 29, 1, 9, S(Blocks.RED_CARPET));
        // slot machine rows (custom slot block placed by the generator hook)
        for (int x = 10; x < 44; x += 3) {
            c.set(x, 1, 16, com.socialrating.block.ModBlocks.SLOT_MACHINE.getDefaultState());
            c.set(x, 1, 44, com.socialrating.block.ModBlocks.SLOT_MACHINE.getDefaultState().with(net.minecraft.block.HorizontalFacingBlock.FACING, Direction.NORTH));
        }
        // roulette / card tables
        for (int i = 0; i < 2; i++) {
            int tx = 16 + i * 18;
            c.fill(tx - 2, 1, 26, tx + 2, 1, 30, S(Blocks.GREEN_CONCRETE));
            c.set(tx, 2, 28, S(Blocks.LODESTONE));
        }
        // bar
        c.fill(10, 1, 38, 22, 1, 38, S(Blocks.DARK_OAK_PLANKS));
        c.fill(10, 2, 38, 22, 2, 38, S(Blocks.DARK_OAK_SLAB));
        c.fill(10, 1, 41, 22, 3, 41, S(Blocks.BOOKSHELF));
        // VIP door to the basement
        c.fill(37, 1, 13, 42, 5, 13, S(Blocks.BLACKSTONE));
        c.air(39, 1, 13, 40, 2, 13);
        Decor.sign(c, 40, 4, 13, Direction.SOUTH, "VIP", 0xFFD34E, 0.8f, 0xE0000000);
        stairsDown(c, 39, 40, 14, 12, S(Blocks.BLACKSTONE));
        // the Baron's vault (arena)
        arena(c, 10, -12, 26, 46, -2, 52, S(Blocks.POLISHED_BLACKSTONE_BRICKS), S(Blocks.RED_CONCRETE));
        c.air(39, -11, 26, 40, -9, 26);
        for (int x = 12; x < 45; x += 4) c.set(x, -11, 50, S(Blocks.GOLD_BLOCK));
        Decor.sign(c, 27, -6, 52, Direction.NORTH, "КАБІНЕТ БАРОНА", 0xFFD34E, 0.8f, 0xC0000000);
        Decor.car(c, 2, 1, 46, true);
        Decor.car(c, 49, 1, 46, true);
    }

    // ------------------------------------------------------------------ Лікарня / ВЛК

    static void hospital(Canvas c) {
        Nature.lawn(c, 0, 0, 53, 53, 0.1f);
        Buildings.block(c, 4, 10, 49, 30, 4, 4, S(Blocks.WHITE_CONCRETE), S(Blocks.LIGHT_BLUE_CONCRETE), S(Blocks.GLASS_PANE), null, 2, true);
        Buildings.entrance(c, 27, 10, S(Blocks.WHITE_CONCRETE), Blocks.IRON_DOOR);
        c.fill(25, 11, 10, 29, 11, 10, S(Blocks.RED_CONCRETE));
        c.fill(27, 9, 10, 27, 13, 10, S(Blocks.RED_CONCRETE));
        Decor.sign(c, 27, 6, 10, Direction.NORTH, "МІСЬКА ЛІКАРНЯ №1 • ВЛК", 0xFFFFFF, 0.9f, 0xE0C0392B);
        c.fill(8, 1, 22, 46, 1, 22, S(Blocks.WHITE_CONCRETE));
        c.air(19, 1, 22, 21, 1, 22);
        c.air(35, 1, 22, 37, 1, 22);
        for (int x = 8; x < 46; x += 5) c.fill(x, 1, 26, x + 2, 1, 26, S(Blocks.WHITE_BED));
        Decor.sign(c, 36, 4, 22, Direction.NORTH, "ВЛК", 0xFFFFFF, 0.6f, 0xE0118A3A);
        Decor.sign(c, 20, 4, 22, Direction.NORTH, "ТЕРАПЕВТ", 0xFFFFFF, 0.6f, 0xE01E5AA8);
        // ambulance
        c.fill(40, 1, 40, 42, 2, 45, S(Blocks.YELLOW_CONCRETE));
        c.fill(40, 3, 40, 42, 3, 45, S(Blocks.WHITE_CONCRETE));
        c.set(41, 4, 41, S(Blocks.BLUE_STAINED_GLASS));
        Nature.tree(c, 10, 1, 40, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 20, 1, 44, Nature.TreeKind.BIRCH);
        Decor.bench(c, 15, 1, 38, Direction.SOUTH);
    }

    // ------------------------------------------------------------------ Пузата Хата

    static void pyzataHata(Canvas c) {
        plaza(c, 54);
        BlockState wall = S(Blocks.WHITE_TERRACOTTA);
        hall(c, 8, 12, 45, 42, 6, wall, S(Blocks.GLASS_PANE), S(Blocks.SPRUCE_PLANKS));
        for (int i = 0; i <= 6; i++) {
            c.fill(7, 6 + i, 11 + i, 46, 6 + i, 11 + i, S(Blocks.HAY_BLOCK));
            c.fill(7, 6 + i, 43 - i, 46, 6 + i, 43 - i, S(Blocks.HAY_BLOCK));
        }
        c.fill(7, 13, 18, 46, 13, 36, S(Blocks.HAY_BLOCK));
        c.fill(8, 2, 12, 45, 2, 12, S(Blocks.RED_TERRACOTTA));
        Decor.sign(c, 26, 4, 12, Direction.NORTH, "ПУЗАТА ХАТА", 0x8B2E16, 1.4f, 0xF0FFF3C4);
        c.air(25, 1, 12, 28, 3, 12);
        counter(c, 14, 40, 26, S(Blocks.SPRUCE_SLAB));
        c.air(27, 1, 26, 27, 2, 26);
        for (int x = 14; x < 42; x += 3) c.set(x, 2, 26, S(Blocks.CAKE));
        for (int x = 12; x < 44; x += 6) for (int z = 16; z < 24; z += 4) {
            Decor.table(c, x, 1, z);
            Decor.stool(c, x - 1, 1, z);
            Decor.stool(c, x + 1, 1, z);
        }
        c.fill(10, 1, 38, 20, 3, 40, S(Blocks.BRICKS));
        c.set(15, 1, 38, S(Blocks.FURNACE));
        c.set(15, 4, 39, S(Blocks.CAMPFIRE));
    }

    // ------------------------------------------------------------------ Метро (6 stations)

    static void metro(Canvas c, String name, String id) {
        plaza(c, 54);
        // pavilion
        BlockState wall = S(Blocks.POLISHED_GRANITE);
        c.fill(18, 1, 8, 36, 6, 22, wall);
        c.air(19, 1, 9, 35, 5, 21);
        c.fill(19, 0, 9, 35, 0, 21, S(Blocks.POLISHED_ANDESITE));
        c.fill(18, 2, 8, 36, 4, 8, S(Blocks.GLASS_PANE));
        c.air(25, 1, 8, 29, 3, 8);
        c.fill(17, 7, 7, 37, 7, 23, S(Blocks.SMOOTH_STONE_SLAB));
        for (int x = 20; x < 35; x += 5) c.set(x, 5, 15, S(Blocks.SEA_LANTERN));
        Decor.sign(c, 27, 5, 8, Direction.NORTH, "Ⓜ  " + name, 0xFFFFFF, 1.0f, 0xE0C0392B);
        c.fill(27, 8, 7, 27, 10, 7, S(Blocks.RED_CONCRETE));
        // turnstiles row
        for (int x = 20; x <= 34; x += 2) if (x != 26 && x != 28) c.fill(x, 1, 17, x, 1, 17, S(Blocks.IRON_BLOCK));
        c.fill(26, 1, 17, 28, 1, 17, com.socialrating.block.ModBlocks.METRO_TURNSTILE.getDefaultState());
        // underground hall: platform with two tracks
        BlockState hallWall = S(Blocks.SMOOTH_QUARTZ);
        c.fill(6, -17, 36, 48, -9, 53, hallWall);
        c.air(7, -16, 37, 47, -10, 52);
        c.fill(7, -16, 37, 47, -16, 52, S(Blocks.POLISHED_GRANITE));
        c.fill(16, -16, 37, 38, -16, 52, S(Blocks.POLISHED_DIORITE));
        c.fill(16, -16, 37, 16, -16, 52, S(Blocks.YELLOW_CONCRETE));
        c.fill(38, -16, 37, 38, -16, 52, S(Blocks.YELLOW_CONCRETE));
        c.fill(7, -17, 37, 15, -17, 52, S(Blocks.GRAVEL));
        c.fill(39, -17, 37, 47, -17, 52, S(Blocks.GRAVEL));
        c.fill(7, -16, 37, 15, -16, 52, S(Blocks.AIR));
        c.fill(39, -16, 37, 47, -16, 52, S(Blocks.AIR));
        for (int z = 37; z <= 52; z++) {
            c.set(11, -16, z, S(Blocks.RAIL));
            c.set(43, -16, z, S(Blocks.RAIL));
        }
        // columns + chandeliers
        for (int z = 40; z < 52; z += 5) {
            c.fill(20, -15, z, 20, -10, z, S(Blocks.QUARTZ_PILLAR));
            c.fill(34, -15, z, 34, -10, z, S(Blocks.QUARTZ_PILLAR));
            c.set(27, -11, z, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
        }
        for (int x = 9; x < 46; x += 6) c.set(x, -9, 44, S(Blocks.SEA_LANTERN));
        // escalator down (wide stairs)
        stairsDown(c, 25, 29, 22, 16, S(Blocks.POLISHED_DIORITE));
        for (int i = 0; i < 16; i++) {
            c.set(24, -i + 1, 22 + i, S(Blocks.POLISHED_BLACKSTONE_WALL));
            c.set(30, -i + 1, 22 + i, S(Blocks.POLISHED_BLACKSTONE_WALL));
        }
        Decor.sign(c, 16, -12, 44, Direction.WEST, name, 0xFFFFFF, 1.0f, 0xE0303030);
        Decor.sign(c, 38, -12, 44, Direction.EAST, name, 0xFFFFFF, 1.0f, 0xE0303030);
        Decor.sign(c, 27, -11, 52, Direction.NORTH, "СХЕМА МЕТРО: ПКМ ПО ЧЕРГОВІЙ", 0xFFFFFF, 0.5f, 0xE0C0392B);
        for (int z = 41; z < 52; z += 5) Decor.bench(c, 27, -15, z, Direction.EAST);
        if (id.equals("metro_khreshchatyk")) {
            // sealed service door to Metro-2
            c.fill(25, -15, 52, 29, -12, 53, S(Blocks.IRON_BLOCK));
            c.fill(26, -15, 52, 28, -13, 52, S(Blocks.POLISHED_DEEPSLATE));
            Decor.sign(c, 27, -12, 52, Direction.NORTH, "МЕТРО-2 • СЛУЖБОВИЙ ВХІД", 0xFF5555, 0.5f, 0xE0000000);
        }
        // the station also works as a bomb shelter
        Decor.sign(c, 27, 3, 22, Direction.NORTH, "УКРИТТЯ ↓", 0xFFFFFF, 0.8f, 0xE0118A3A);
        Nature.tree(c, 6, 1, 6, Nature.TreeKind.CHESTNUT);
        Nature.tree(c, 47, 1, 6, Nature.TreeKind.CHESTNUT);
        Decor.kiosk(c, 40, 1, 26, Direction.NORTH, "ЖЕТОНИ / КАВА", S(Blocks.RED_CONCRETE));
    }
}
