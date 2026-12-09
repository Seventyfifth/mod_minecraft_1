package com.socialrating.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.HashMap;
import java.util.Map;

/**
 * Dispatcher for hand-built story locations plus the registry of named anchor points inside them
 * (NPC posts, arena centres, teleport targets). Anchors are written as "landmark.name".
 */
public final class Landmarks {
    private Landmarks() {}

    /** name → {x, y, z, localYaw}. Local yaw: 0 = facing into the lot (+z), 180 = facing the front street. */
    static final Map<String, int[]> ANCHORS = new HashMap<>();

    static void A(String name, int x, int y, int z, int yaw) {
        ANCHORS.put(name, new int[]{x, y, z, yaw});
    }

    static {
        LandmarksCenter.anchors();
        LandmarksSouth.anchors();
        LandmarksNorth.anchors();
    }

    public static boolean hasAnchor(String name) { return ANCHORS.containsKey(name); }

    /** World block position of an anchor (feet position). */
    public static BlockPos anchor(String name) {
        int[] a = ANCHORS.get(name);
        if (a == null) return null;
        String lmId = name.substring(0, name.indexOf('.'));
        CityLayout.Landmark lm = CityLayout.landmark(lmId);
        if (lm == null) return null;
        return lm.toWorld(a[0], a[1], a[2]);
    }

    public static float anchorYaw(String name) {
        int[] a = ANCHORS.get(name);
        if (a == null) return 0f;
        CityLayout.Landmark lm = CityLayout.landmark(name.substring(0, name.indexOf('.')));
        return lm == null ? a[3] : lm.worldYaw(a[3]);
    }

    public static void build(Canvas c, CityLayout.Landmark lm) {
        int size = Math.max(lm.sizeX(), lm.sizeZ());
        c.frame(lm.originX(), lm.originZ(), size, lm.rot());
        switch (lm.id()) {
            case "station" -> LandmarksCenter.station(c);
            case "maidan" -> LandmarksCenter.maidan(c);
            case "privat" -> LandmarksCenter.privat(c);
            case "ashot" -> LandmarksCenter.ashot(c);
            case "police" -> LandmarksCenter.police(c);
            case "atb" -> LandmarksCenter.atb(c);
            case "diia" -> LandmarksCenter.diia(c);
            case "podatkova" -> LandmarksCenter.podatkova(c);
            case "nova_poshta" -> LandmarksCenter.novaPoshta(c);
            case "casino" -> LandmarksCenter.casino(c);
            case "hospital" -> LandmarksCenter.hospital(c);
            case "pyzata_hata" -> LandmarksCenter.pyzataHata(c);
            case "metro_vokzalna" -> LandmarksCenter.metro(c, "ВОКЗАЛЬНА", "metro_vokzalna");
            case "metro_khreshchatyk" -> LandmarksCenter.metro(c, "ХРЕЩАТИК", "metro_khreshchatyk");
            case "metro_pecherska" -> LandmarksCenter.metro(c, "ПЕЧЕРСЬКА", "metro_pecherska");
            case "metro_kontraktova" -> LandmarksCenter.metro(c, "КОНТРАКТОВА ПЛОЩА", "metro_kontraktova");
            case "metro_obolon" -> LandmarksCenter.metro(c, "ОБОЛОНЬ", "metro_obolon");
            case "metro_livoberezhna" -> LandmarksCenter.metro(c, "ЛІВОБЕРЕЖНА", "metro_livoberezhna");
            case "president" -> LandmarksSouth.president(c);
            case "court" -> LandmarksSouth.court(c);
            case "lavra" -> LandmarksSouth.lavra(c);
            case "motherland" -> LandmarksSouth.motherland(c);
            case "stadium" -> LandmarksSouth.stadium(c);
            case "home" -> LandmarksSouth.home(c);
            case "granny" -> LandmarksSouth.granny(c);
            case "garages" -> LandmarksSouth.garages(c);
            case "tck" -> LandmarksSouth.tck(c);
            case "poligon" -> LandmarksSouth.poligon(c);
            case "construction" -> LandmarksSouth.construction(c);
            case "dacha" -> LandmarksSouth.dacha(c);
            case "black_market" -> LandmarksNorth.blackMarket(c);
            case "radio" -> LandmarksNorth.radio(c);
            case "beach" -> LandmarksNorth.beach(c);
            case "collectors" -> LandmarksNorth.collectors(c);
            case "school" -> LandmarksNorth.school(c);
            case "tec5" -> LandmarksNorth.tec5(c);
            case "rynok" -> LandmarksNorth.rynok(c);
            case "mall" -> LandmarksNorth.mall(c);
            default -> Buildings.park(c);
        }
    }

    // ------------------------------------------------------------------ shared helpers

    static BlockState S(Block b) { return b.getDefaultState(); }

    /** Straight staircase going down along +z from (x1..x2, 0, z) to depth (negative y). */
    static void stairsDown(Canvas c, int x1, int x2, int z, int depth, BlockState wall) {
        for (int i = 0; i < depth; i++) {
            int y = -i;
            c.air(x1, y, z + i, x2, y + 3, z + i);
            c.fill(x1, y, z + i, x2, y, z + i, S(Blocks.STONE_BRICK_STAIRS).with(StairsBlock.FACING, Direction.NORTH));
            c.fill(x1, y - 1, z + i, x2, y - 1, z + i, S(Blocks.STONE_BRICKS));
            c.fill(x1 - 1, y, z + i, x1 - 1, y + 4, z + i, wall);
            c.fill(x2 + 1, y, z + i, x2 + 1, y + 4, z + i, wall);
            c.fill(x1, y + 4, z + i, x2, y + 4, z + i, wall);
            if (i % 5 == 2) c.set(x1 - 1, y + 2, z + i, S(Blocks.SEA_LANTERN));
        }
    }

    /** Underground hall; floor at y1, ceiling at y2. */
    static void undergroundHall(Canvas c, int x1, int y1, int z1, int x2, int y2, int z2, BlockState wall, BlockState floor) {
        c.fill(x1, y1, z1, x2, y2, z2, wall);
        c.air(x1 + 1, y1 + 1, z1 + 1, x2 - 1, y2 - 1, z2 - 1);
        c.fill(x1 + 1, y1, z1 + 1, x2 - 1, y1, z2 - 1, floor);
        for (int x = x1 + 3; x < x2 - 1; x += 5)
            for (int z = z1 + 3; z < z2 - 1; z += 5)
                c.set(x, y2, z, S(Blocks.SEA_LANTERN));
    }

    /** Counter (bar/teller desk) along x at z. */
    static void counter(Canvas c, int x1, int x2, int z, BlockState top) {
        c.fill(x1, 1, z, x2, 1, z, S(Blocks.SMOOTH_QUARTZ));
        c.fill(x1, 2, z, x2, 2, z, top);
    }

    /** Simple office desk with a chair. */
    static void desk(Canvas c, int x, int z, Direction chairSide) {
        c.fill(x - 1, 1, z, x + 1, 1, z, S(Blocks.DARK_OAK_SLAB).with(net.minecraft.block.SlabBlock.TYPE, net.minecraft.block.enums.SlabType.TOP));
        c.set(x + chairSide.getOffsetX() * 2 / 2, 1, z + chairSide.getOffsetZ(), S(Blocks.SPRUCE_STAIRS).with(StairsBlock.FACING, chairSide));
    }

    static void pillar(Canvas c, int x, int z, int y1, int y2, BlockState s) {
        c.fill(x, y1, z, x, y2, z, s);
    }

    /** Hollow public building with a window band and lights; returns nothing, front door at (door, 1, z1). */
    static void hall(Canvas c, int x1, int z1, int x2, int z2, int height, BlockState wall, BlockState glass, BlockState floor) {
        c.fill(x1, 1, z1, x2, height, z2, wall);
        c.air(x1 + 1, 1, z1 + 1, x2 - 1, height - 1, z2 - 1);
        c.fill(x1 + 1, 0, z1 + 1, x2 - 1, 0, z2 - 1, floor);
        for (int x = x1 + 2; x <= x2 - 2; x++) {
            if ((x - x1) % 4 != 0) {
                c.fill(x, 2, z1, x, height - 2, z1, glass);
                c.fill(x, 2, z2, x, height - 2, z2, glass);
            }
        }
        for (int z = z1 + 2; z <= z2 - 2; z++) {
            if ((z - z1) % 4 != 0) {
                c.fill(x1, 2, z, x1, height - 2, z, glass);
                c.fill(x2, 2, z, x2, height - 2, z, glass);
            }
        }
        for (int x = x1 + 3; x < x2 - 1; x += 5)
            for (int z = z1 + 3; z < z2 - 1; z += 5)
                c.set(x, height, z, S(Blocks.SEA_LANTERN));
    }

    static void plaza(Canvas c, int size) {
        for (int x = 0; x < size; x++)
            for (int z = 0; z < size; z++)
                c.set(x, 0, z, ((x / 3 + z / 3) & 1) == 0 ? S(Blocks.POLISHED_ANDESITE) : S(Blocks.SMOOTH_STONE));
    }
}
