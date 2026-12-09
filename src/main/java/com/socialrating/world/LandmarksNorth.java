package com.socialrating.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LanternBlock;
import net.minecraft.util.math.Direction;

import static com.socialrating.world.Landmarks.*;

/** Podil, Obolon and the left bank. */
final class LandmarksNorth {
    private LandmarksNorth() {}

    static void anchors() {
        A("black_market.shadow", 27, 1, 36, 180);
        A("black_market.hacker", 12, 1, 26, 90);
        A("radio.dj", 27, 1, 32, 180);
        A("beach.fisher", 44, 1, 26, 270);
        A("beach.lifeguard", 22, 1, 18, 270);
        A("collectors.clerk", 27, 1, 22, 180);
        A("collectors.arena", 27, 1, 42, 180);
        A("collectors.arena_entry", 27, 1, 33, 0);
        A("school.teacher", 26, 1, 12, 180);
        A("tec5.engineer", 66, 1, 16, 180);
        A("tec5.arena", 86, 1, 62, 180);
        A("tec5.arena_entry", 64, 1, 62, 270);
        A("rynok.lyuda", 30, 1, 30, 180);
        A("rynok.vasya", 60, 1, 52, 180);
        A("rynok.dispatcher", 80, 1, 74, 180);
        A("rynok.arena", 94, 1, 96, 180);
        A("mall.guard", 27, 1, 22, 180);
        A("mall.cinema", 27, 1, 40, 180);
    }

    // ------------------------------------------------------------------ Чорний ринок «Тінь» (Podil back alley)

    static void blackMarket(Canvas c) {
        for (int x = 0; x < 54; x++) for (int z = 0; z < 54; z++) c.set(x, 0, z, ((x + z) % 4 == 0) ? S(Blocks.COBBLESTONE) : S(Blocks.STONE_BRICKS));
        // two old buildings forming a narrow alley
        Buildings.block(c, 2, 2, 18, 50, 3, 4, S(Blocks.BRICKS), S(Blocks.STONE_BRICKS), S(Blocks.GLASS_PANE), null, 3, false);
        Buildings.block(c, 36, 2, 51, 50, 4, 4, S(Blocks.YELLOW_TERRACOTTA), S(Blocks.WHITE_CONCRETE), S(Blocks.GLASS_PANE), null, 3, false);
        // alley clutter
        for (int z = 6; z < 50; z += 7) {
            c.fill(20, 1, z, 21, 2, z + 1, S(Blocks.BARREL));
            c.set(34, 1, z + 3, S(Blocks.CAULDRON));
            c.set(27, 6, z, S(Blocks.CHAIN));
            c.set(27, 5, z, S(Blocks.LANTERN).with(LanternBlock.HANGING, true));
        }
        for (int z = 4; z < 50; z += 3) c.set(19 + (z % 16), 6, z, S(Blocks.CHAIN));
        // the Shadow's booth at the end
        c.fill(20, 1, 40, 34, 5, 48, S(Blocks.BLACK_WOOL));
        c.air(21, 1, 40, 33, 4, 47);
        c.fill(22, 1, 38, 32, 1, 38, S(Blocks.DARK_OAK_PLANKS));
        c.fill(22, 2, 38, 32, 2, 38, S(Blocks.DARK_OAK_SLAB));
        c.air(26, 1, 38, 28, 2, 38);
        c.set(24, 3, 44, S(Blocks.REDSTONE_LAMP));
        c.set(27, 4, 44, S(Blocks.SOUL_LANTERN));
        Decor.chest(c, 22, 1, 46, Direction.EAST, "black_market");
        Decor.sign(c, 27, 5, 40, Direction.NORTH, "ТІНЬ", 0xAAAAAA, 1.0f, 0xC0000000);
        // hacker nook in the left building
        c.air(16, 1, 22, 18, 2, 30);
        for (int z = 22; z < 30; z += 2) c.set(14, 2, z, S(Blocks.BLACK_STAINED_GLASS_PANE));
        c.set(14, 1, 26, S(Blocks.REDSTONE_BLOCK));
        Decor.sign(c, 18, 3, 26, Direction.EAST, "РЕМОНТ ТЕЛЕФОНІВ", 0x55FF55, 0.4f, 0xC0000000);
        // graffiti-like posters
        Decor.sign(c, 18, 2, 10, Direction.EAST, "ТУТ БУВ ВАСЯ", 0xFF55FF, 0.6f, 0x00000000);
        Decor.sign(c, 36, 2, 16, Direction.WEST, "КУПЛЮ ВОЛОССЯ", 0xFFFF55, 0.5f, 0x00000000);
    }

    // ------------------------------------------------------------------ Радіо «Мемне FM»

    static void radio(Canvas c) {
        plaza(c, 54);
        Buildings.block(c, 8, 12, 45, 44, 4, 4, S(Blocks.WHITE_CONCRETE), S(Blocks.ORANGE_CONCRETE), S(Blocks.GLASS_PANE), null, 2, true);
        Buildings.entrance(c, 27, 12, S(Blocks.ORANGE_CONCRETE), Blocks.IRON_DOOR);
        Decor.sign(c, 27, 6, 12, Direction.NORTH, "РАДІО «МЕМНЕ FM» 103.7", 0xFFFFFF, 1.0f, 0xE0E67E22);
        // studio
        c.fill(16, 1, 36, 38, 3, 36, S(Blocks.GLASS));
        c.air(26, 1, 36, 27, 2, 36);
        c.fill(20, 1, 38, 34, 1, 38, S(Blocks.NOTE_BLOCK));
        c.fill(20, 2, 38, 34, 2, 38, S(Blocks.JUKEBOX));
        Decor.sign(c, 27, 3, 42, Direction.NORTH, "● В ЕФІРІ", 0xFF3333, 0.6f, 0xE0000000);
        // antenna mast
        for (int y = 17; y <= 60; y++) {
            c.set(26, y, 28, S(Blocks.IRON_BARS));
            c.set(28, y, 28, S(Blocks.IRON_BARS));
            if (y % 4 == 0) c.fill(26, y, 28, 28, y, 28, S(Blocks.IRON_BARS));
        }
        c.set(27, 61, 28, S(Blocks.REDSTONE_BLOCK));
        c.set(27, 62, 28, S(Blocks.SHROOMLIGHT));
    }

    // ------------------------------------------------------------------ Оболонська набережна

    static void beach(Canvas c) {
        for (int x = 0; x < 54; x++) for (int z = 0; z < 54; z++) c.set(x, 0, z, x > 32 ? S(Blocks.SAND) : S(Blocks.GRASS_BLOCK));
        for (int x = 0; x < 54; x++) for (int z = 0; z < 54; z++) if (x > 46) c.set(x, 0, z, S(Blocks.WATER));
        for (int z = 0; z < 54; z++) { c.set(30, 0, z, S(Blocks.POLISHED_ANDESITE)); c.set(31, 0, z, S(Blocks.POLISHED_ANDESITE)); }
        for (int z = 4; z < 54; z += 10) Streets.lamp(c, 29, z, Direction.EAST);
        // umbrellas
        for (int i = 0; i < 6; i++) {
            int x = 36 + (i % 2) * 6, z = 6 + i * 8;
            c.fill(x, 1, z, x, 3, z, S(Blocks.SPRUCE_FENCE));
            c.disk(x, 4, z, 2, 2, i % 2 == 0 ? S(Blocks.RED_CARPET) : S(Blocks.YELLOW_CARPET));
            c.set(x + 1, 1, z, S(Blocks.WHITE_CARPET));
        }
        // lifeguard tower
        for (int[] p : new int[][]{{22, 16}, {24, 16}, {22, 18}, {24, 18}}) c.fill(p[0], 1, p[1], p[0], 4, p[1], S(Blocks.SPRUCE_FENCE));
        c.fill(21, 5, 15, 25, 5, 19, S(Blocks.SPRUCE_PLANKS));
        c.fill(21, 6, 15, 25, 6, 19, S(Blocks.RED_WOOL));
        c.air(22, 6, 16, 24, 6, 18);
        // pier with a fisherman spot
        c.fill(44, 0, 24, 53, 0, 27, S(Blocks.SPRUCE_PLANKS));
        c.fill(53, -4, 24, 53, -1, 24, S(Blocks.SPRUCE_LOG));
        Decor.kiosk(c, 10, 1, 10, Direction.EAST, "ПИВО «ОБОЛОНЬ»", S(Blocks.YELLOW_CONCRETE));
        Decor.kiosk(c, 10, 1, 30, Direction.EAST, "КУКУРУДЗА", S(Blocks.LIME_CONCRETE));
        Nature.tree(c, 6, 1, 20, Nature.TreeKind.WILLOW);
        Nature.tree(c, 6, 1, 44, Nature.TreeKind.WILLOW);
        Nature.tree(c, 20, 1, 40, Nature.TreeKind.POPLAR);
        for (int z = 8; z < 50; z += 12) Decor.bench(c, 28, 1, z, Direction.EAST);
    }

    // ------------------------------------------------------------------ МФО «Швидкі Гроші» (boss: collector)

    static void collectors(Canvas c) {
        Buildings.panel(c, 9);
        // clear the ground floor of the panel block into an office + back room
        c.air(5, 1, 13, 48, 2, 24);
        c.fill(5, 0, 13, 48, 0, 24, S(Blocks.GRAY_CARPET));
        c.fill(10, 1, 13, 40, 2, 13, S(Blocks.GLASS_PANE));
        Decor.sign(c, 27, 3, 12, Direction.NORTH, "МФО «ШВИДКІ ГРОШІ» • 0% ПЕРШИЙ КРЕДИТ*", 0x111111, 0.7f, 0xF0FFD400);
        c.fill(14, 1, 20, 40, 1, 20, S(Blocks.BLACK_CONCRETE));
        // back room arena outside behind the building
        c.fill(6, 1, 30, 48, 6, 52, S(Blocks.GRAY_CONCRETE));
        c.air(7, 1, 31, 47, 5, 51);
        c.fill(7, 0, 31, 47, 0, 51, S(Blocks.POLISHED_BLACKSTONE));
        for (int x = 10; x < 46; x += 6) c.set(x, 5, 41, S(Blocks.REDSTONE_LAMP));
        for (int x = 10; x < 46; x += 6) c.set(x, 6, 41, S(Blocks.REDSTONE_BLOCK));
        c.air(26, 1, 30, 28, 3, 30);
        c.fill(8, 1, 48, 46, 2, 50, S(Blocks.IRON_BLOCK));
        Decor.sign(c, 27, 4, 30, Direction.NORTH, "КІМНАТА ПЕРЕГОВОРІВ", 0xFF5555, 0.6f, 0xC0000000);
        c.fill(7, 0, 25, 47, 0, 29, S(Blocks.GRAY_CONCRETE_POWDER));
    }

    // ------------------------------------------------------------------ Школа

    static void school(Canvas c) {
        Buildings.school(c);
    }

    // ------------------------------------------------------------------ ТЕЦ-5 (boss: blackout phantom)

    static void tec5(Canvas c) {
        int N = 118;
        for (int x = 0; x < N; x++) for (int z = 0; z < N; z++) c.set(x, 0, z, S(Blocks.GRAY_CONCRETE_POWDER));
        c.walls(0, 1, 0, N - 1, 3, N - 1, S(Blocks.LIGHT_GRAY_CONCRETE));
        c.air(60, 1, 0, 70, 3, 0);
        Decor.sign(c, 65, 5, 0, Direction.NORTH, "ТЕЦ-5 • КИЇВТЕПЛОЕНЕРГО", 0xFFFFFF, 1.2f, 0xE0303030);
        // two cooling towers (hyperboloids)
        for (int[] t : new int[][]{{26, 30}, {26, 86}}) {
            for (int y = 1; y <= 52; y++) {
                double r = 9.0 * Math.sqrt(1 + Math.pow((y - 38) / 22.0, 2));
                c.cylinder(t[0], y, t[1], r, y, S(Blocks.LIGHT_GRAY_CONCRETE), true);
                if (y % 9 == 0) c.cylinder(t[0], y, t[1], r, y, S(Blocks.WHITE_CONCRETE), true);
            }
            c.cylinder(t[0], 53, t[1], 10.5, 53, S(Blocks.RED_CONCRETE), true);
        }
        // turbine hall (arena)
        c.fill(56, 1, 30, 112, 22, 94, S(Blocks.BRICKS));
        c.air(57, 1, 31, 111, 21, 93);
        c.fill(57, 0, 31, 111, 0, 93, S(Blocks.POLISHED_ANDESITE));
        for (int z = 33; z < 93; z += 4) c.fill(56, 8, z, 56, 18, z + 1, S(Blocks.GLASS_PANE));
        c.fill(56, 22, 30, 112, 22, 94, S(Blocks.IRON_BLOCK));
        for (int x = 62; x < 110; x += 8) for (int z = 36; z < 92; z += 8) c.set(x, 21, z, S(Blocks.SEA_LANTERN));
        for (int i = 0; i < 3; i++) {
            int tz = 42 + i * 18;
            c.fill(74, 1, tz, 104, 4, tz + 6, S(Blocks.CYAN_TERRACOTTA));
            c.fill(76, 5, tz + 1, 102, 6, tz + 5, S(Blocks.LIGHT_GRAY_CONCRETE));
        }
        c.air(56, 1, 59, 56, 5, 65);
        Decor.sign(c, 56, 7, 62, Direction.WEST, "ТУРБІННИЙ ЦЕХ", 0xFFD34E, 0.8f, 0xC0000000);
        // chimneys with red/white stripes
        for (int[] p : new int[][]{{98, 14}, {108, 14}}) {
            for (int y = 1; y <= 70; y++) c.cylinder(p[0], y, p[1], 3.2, y, ((y / 6) % 2 == 0) ? S(Blocks.RED_TERRACOTTA) : S(Blocks.WHITE_TERRACOTTA), true);
            c.set(p[0], 71, p[1], S(Blocks.REDSTONE_LAMP));
        }
        // transformer yard
        for (int x = 60; x < 110; x += 10) {
            c.fill(x, 1, 102, x + 4, 4, 108, S(Blocks.GRAY_CONCRETE));
            c.fill(x + 1, 5, 103, x + 3, 7, 107, S(Blocks.IRON_BARS));
        }
        // engineer's booth
        c.fill(60, 1, 10, 72, 4, 20, S(Blocks.WHITE_CONCRETE));
        c.air(61, 1, 11, 71, 3, 19);
        c.fill(60, 2, 10, 72, 3, 10, S(Blocks.GLASS_PANE));
        c.air(66, 1, 20, 67, 2, 20);
        c.set(64, 3, 14, S(Blocks.SEA_LANTERN));
        Decor.chest(c, 70, 1, 18, Direction.WEST, "factory");
    }

    // ------------------------------------------------------------------ Троєщинський ринок (boss: marshrutka king)

    static void rynok(Canvas c) {
        int N = 118;
        for (int x = 0; x < N; x++) for (int z = 0; z < N; z++) c.set(x, 0, z, ((x * 3 + z) % 9 == 0) ? S(Blocks.CRACKED_STONE_BRICKS) : S(Blocks.ANDESITE));
        Decor.sign(c, 30, 6, 2, Direction.NORTH, "ТРОЄЩИНСЬКИЙ РИНОК", 0xFFFFFF, 1.6f, 0xE0C0392B);
        BlockState[] awn = {S(Blocks.RED_WOOL), S(Blocks.BLUE_WOOL), S(Blocks.GREEN_WOOL), S(Blocks.YELLOW_WOOL), S(Blocks.WHITE_WOOL), S(Blocks.ORANGE_WOOL)};
        BlockState[] goods = {S(Blocks.MELON), S(Blocks.PUMPKIN), S(Blocks.HAY_BLOCK), S(Blocks.RED_WOOL), S(Blocks.WHITE_WOOL), S(Blocks.BROWN_MUSHROOM_BLOCK), S(Blocks.DRIED_KELP_BLOCK)};
        String[] labels = {"ФРУКТИ", "КРОСІВКИ «ADIDOS»", "ЧОХЛИ", "САЛО", "ДИСКИ", "ШУБИ", "ЗАПЧАСТИНИ", "КУРКА", "РИБА", "СІМ-КАРТИ"};
        int k = 0;
        for (int row = 0; row < 5; row++) {
            int z = 10 + row * 12;
            for (int x = 6; x < 64; x += 7) {
                BlockState a = awn[(x + row) % awn.length];
                c.fill(x, 1, z, x + 4, 1, z, S(Blocks.SPRUCE_PLANKS));
                c.fill(x, 2, z, x + 4, 2, z, goods[(x * 3 + row) % goods.length]);
                c.fill(x, 1, z, x, 3, z, S(Blocks.IRON_BARS));
                c.fill(x + 4, 1, z, x + 4, 3, z, S(Blocks.IRON_BARS));
                c.fill(x, 4, z - 1, x + 4, 4, z + 2, a);
                if ((x / 7 + row) % 3 == 0) Decor.sign(c, x + 2, 3, z, Direction.NORTH, labels[k++ % labels.length], 0xFFFFFF, 0.35f, 0xC0000000);
            }
        }
        // shipping containers turned into shops
        for (int i = 0; i < 4; i++) {
            BlockState col = c.pick(new BlockState[]{S(Blocks.BLUE_CONCRETE), S(Blocks.RED_CONCRETE), S(Blocks.GREEN_CONCRETE), S(Blocks.BROWN_CONCRETE)});
            int x1 = 70 + i * 11;
            c.fill(x1, 1, 8, x1 + 8, 3, 13, col);
            c.air(x1 + 1, 1, 9, x1 + 7, 2, 12);
            c.air(x1 + 2, 1, 13, x1 + 6, 2, 13);
            c.set(x1 + 4, 3, 10, S(Blocks.SEA_LANTERN));
        }
        // covered market hall with more stalls
        c.fill(6, 1, 70, 58, 9, 112, S(Blocks.LIGHT_GRAY_CONCRETE));
        c.air(7, 1, 71, 57, 8, 111);
        c.fill(7, 9, 71, 57, 9, 111, S(Blocks.GLASS));
        for (int x = 6; x <= 58; x += 6) c.fill(x, 9, 70, x, 9, 112, S(Blocks.GRAY_CONCRETE));
        c.air(28, 1, 70, 36, 5, 70);
        Decor.sign(c, 32, 7, 70, Direction.NORTH, "КРИТИЙ РИНОК", 0xFFFFFF, 1.0f, 0xE0C0392B);
        for (int row = 0; row < 5; row++) {
            int z = 76 + row * 8;
            for (int x = 10; x < 54; x += 6) {
                BlockState a2 = awn[(x / 6 + row) % awn.length];
                c.fill(x, 1, z, x + 3, 1, z + 1, S(Blocks.SPRUCE_PLANKS));
                c.fill(x, 2, z, x + 3, 2, z + 1, goods[(x + row * 2) % goods.length]);
                c.fill(x, 4, z, x + 3, 4, z + 1, a2);
                c.fill(x, 1, z, x, 3, z, S(Blocks.IRON_BARS));
            }
        }
        for (int x = 12; x < 56; x += 8) for (int z = 74; z < 112; z += 10) c.set(x, 8, z, S(Blocks.SEA_LANTERN));
        // extra outdoor stalls between the rows and the containers
        for (int z = 14; z < 60; z += 12) for (int x = 70; x < 112; x += 9) {
            c.fill(x, 1, z + 10, x + 5, 1, z + 11, S(Blocks.SPRUCE_PLANKS));
            c.fill(x, 4, z + 9, x + 5, 4, z + 12, awn[(x + z) % awn.length]);
            c.fill(x, 1, z + 9, x, 3, z + 9, S(Blocks.IRON_BARS));
            c.fill(x + 5, 1, z + 9, x + 5, 3, z + 9, S(Blocks.IRON_BARS));
            c.fill(x + 1, 2, z + 10, x + 4, 2, z + 10, goods[(x * 7 + z) % goods.length]);
        }
        for (int x = 4; x < 118; x += 16) Nature.tree(c, x, 1, 66, Nature.TreeKind.POPLAR);
        // marshrutka depot (arena)
        c.walls(66, 1, 66, 116, 2, 116, S(Blocks.IRON_BARS));
        c.air(76, 1, 66, 84, 2, 66);
        for (int i = 0; i < 6; i++) Decor.marshrutka(c, 70 + i * 7, 1, 106);
        Decor.sign(c, 80, 4, 66, Direction.NORTH, "ДЕПО МАРШРУТОК • №1 — №999", 0xFFD34E, 0.7f, 0xE0000000);
        for (int x = 70; x < 114; x += 12) Streets.lamp(c, x, 90, Direction.SOUTH);
        // kiosks around
        Decor.kiosk(c, 8, 1, 80, Direction.EAST, "ШАУРМА", S(Blocks.ORANGE_CONCRETE));
        Decor.kiosk(c, 8, 1, 90, Direction.EAST, "ОБМІН ВАЛЮТ", S(Blocks.GREEN_CONCRETE));
        Decor.kiosk(c, 8, 1, 100, Direction.EAST, "ЛОТО", S(Blocks.PURPLE_CONCRETE));
        for (int i = 0; i < 5; i++) Decor.car(c, 20 + i * 6, 1, 100, true);
    }

    // ------------------------------------------------------------------ ТРЦ «Гідропарк Плаза»

    static void mall(Canvas c) {
        Buildings.mall(c, "ГІДРОПАРК ПЛАЗА");
        Decor.sign(c, 26, 4, 18, Direction.NORTH, "КІНО • ФУДКОРТ • ЕЛЕКТРОНІКА", 0xFFFFFF, 0.6f, 0xC0000000);
    }
}
