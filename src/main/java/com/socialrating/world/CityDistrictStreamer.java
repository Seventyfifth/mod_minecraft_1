package com.socialrating.world;

import com.socialrating.SocialRatingManager;
import com.socialrating.block.MemeBlocks;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PoliceEntity;
import com.socialrating.entity.TckOfficerEntity;
import com.socialrating.item.MemeItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Properties;
import java.util.Random;
import java.util.Set;

/**
 * ULTRA-VARIED 1024x1024 KYIV METROPOLIS STREAMING ENGINE (v8.0.0)!
 * - 12 COMPLETELY DISTINCT Architectural Styles (ZERO copy-paste boxes!):
 *   Stalinka Mansions (pitched roofs), Kyiv "Comfort Town" Colorful Townhouses, Tapered Glass Skyscrapers,
 *   9-Story Panelkas with Balconies & Shelters, Golden-Domed Kyiv Churches, Skylight Shopping Malls,
 *   Street Cafes with Awnings, Illuminated Parks with Gazebos, Floodlit Stadiums, OKKO/WOG Gas Stations,
 *   Garage Cooperatives, and District Monument Squares!
 * - BRIGHT NIGHT LIGHTING EVERYWHERE: Double-headed boulevard lamps, embedded sidewalk ground lights,
 *   lit interior floors, floodlight towers & glowing shopfronts!
 */
public final class CityDistrictStreamer {
    public static final int SECTOR_SIZE = 32;
    public static final int MIN_GRID = -16;
    public static final int MAX_GRID = 15; // FULL 1024 x 1024 BLOCKS!

    private static final Set<Long> GENERATED_SECTORS = new HashSet<>();

    private CityDistrictStreamer() {}

    public static void clear() { GENERATED_SECTORS.clear(); }

    public static void markCoreGenerated() {
        for (int gx = -2; gx <= 1; gx++) {
            for (int gz = -2; gz <= 1; gz++) {
                GENERATED_SECTORS.add(pack(gx, gz));
            }
        }
    }

    public static void loadFromProps(Properties props) {
        GENERATED_SECTORS.clear();
        String raw = props.getProperty("city_sectors", "");
        if (!raw.isEmpty()) {
            for (String token : raw.split(",")) {
                try {
                    if (!token.isEmpty()) GENERATED_SECTORS.add(Long.parseLong(token));
                } catch (Exception ignored) {}
            }
        }
    }

    public static void saveToProps(Properties props) {
        if (GENERATED_SECTORS.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        for (Long k : GENERATED_SECTORS) {
            if (sb.length() > 0) sb.append(',');
            sb.append(k);
        }
        props.setProperty("city_sectors", sb.toString());
    }

    public static void tick(MinecraftServer server, int globalTick) {
        if (globalTick % 5 != 0) return;
        BlockPos origin = SocialRatingManager.getCityOrigin();
        if (origin == null) return;

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.getWorld().getRegistryKey() != World.OVERWORLD) continue;
            ServerWorld sw = player.getServerWorld();

            int pgx = Math.floorDiv(player.getBlockX() - origin.getX(), SECTOR_SIZE);
            int pgz = Math.floorDiv(player.getBlockZ() - origin.getZ(), SECTOR_SIZE);

            for (int r = 0; r <= 3; r++) {
                for (int gx = pgx - r; gx <= pgx + r; gx++) {
                    for (int gz = pgz - r; gz <= pgz + r; gz++) {
                        if (Math.abs(gx - pgx) != r && Math.abs(gz - pgz) != r) continue;
                        if (gx < MIN_GRID || gx > MAX_GRID || gz < MIN_GRID || gz > MAX_GRID) continue;

                        long key = pack(gx, gz);
                        if (GENERATED_SECTORS.add(key)) {
                            buildCitySector(sw, origin, gx, gz);
                            return;
                        }
                    }
                }
            }
        }
    }

    public static void buildCitySector(ServerWorld sw, BlockPos origin, int gx, int gz) {
        BlockPos base = origin.add(gx * SECTOR_SIZE, 0, gz * SECTOR_SIZE);
        long seed = (gx * 73856093L) ^ (gz * 19349663L) ^ 0x5A7C9E1BL;
        Random rng = new Random(seed);

        // 1. Level terrain + seamless 6-wide Lit Boulevard + Sidewalks with embedded ground lights!
        for (int x = 0; x < SECTOR_SIZE; x++) {
            for (int z = 0; z < SECTOR_SIZE; z++) {
                for (int y = 1; y <= 28; y++) {
                    BlockPos p = base.add(x, y, z);
                    if (!sw.getBlockState(p).isAir()) sw.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
                }
                for (int dy = -1; dy >= -5; dy--) {
                    BlockPos p = base.add(x, dy, z);
                    BlockState st = sw.getBlockState(p);
                    if (st.isAir() || st.isLiquid()) sw.setBlockState(p, Blocks.STONE.getDefaultState(), 2);
                }
                boolean roadX = (z < 6);
                boolean roadZ = (x < 6);
                boolean sidewalk = (!roadX && !roadZ) && (x < 8 || z < 8 || x >= 30 || z >= 30);
                if (roadX || roadZ) {
                    boolean zebra = (roadX && !roadZ && (x == 7 || x == 8) && (z % 2 == 0))
                            || (roadZ && !roadX && (z == 7 || z == 8) && (x % 2 == 0));
                    boolean dash = (roadX && !roadZ && (z == 2 || z == 3) && (x % 4 < 2))
                            || (roadZ && !roadX && (x == 2 || x == 3) && (z % 4 < 2));
                    sw.setBlockState(base.add(x, 0, z), (zebra || dash ? Blocks.WHITE_CONCRETE : Blocks.GRAY_CONCRETE).getDefaultState(), 2);
                } else if (sidewalk) {
                    boolean floorLight = ((x == 7 && z % 8 == 0) || (z == 7 && x % 8 == 0));
                    sw.setBlockState(base.add(x, 0, z), (floorLight ? Blocks.SEA_LANTERN : Blocks.SMOOTH_STONE).getDefaultState(), 2);
                } else {
                    sw.setBlockState(base.add(x, 0, z), Blocks.GRASS_BLOCK.getDefaultState(), 2);
                }
            }
        }

        // Tall Double-Headed Modern Boulevard Streetlamps!
        placeDoubleLamp(sw, base.add(6, 1, 6));
        placeDoubleLamp(sw, base.add(18, 1, 6));
        placeDoubleLamp(sw, base.add(29, 1, 6));
        placeDoubleLamp(sw, base.add(6, 1, 18));
        placeDoubleLamp(sw, base.add(6, 1, 29));

        // Perimeter Highway Wall
        if (gx == MIN_GRID) fillFast(sw, base, 0, 1, 0, 0, 5, 31, Blocks.STONE_BRICKS.getDefaultState());
        if (gx == MAX_GRID) fillFast(sw, base, 31, 1, 0, 31, 5, 31, Blocks.STONE_BRICKS.getDefaultState());
        if (gz == MIN_GRID) fillFast(sw, base, 0, 1, 0, 31, 5, 0, Blocks.STONE_BRICKS.getDefaultState());
        if (gz == MAX_GRID) fillFast(sw, base, 0, 1, 31, 31, 5, 31, Blocks.STONE_BRICKS.getDefaultState());

        // 2. Pick 1 of 12 COMPLETELY DISTINCT Architectural Quarter Styles!
        int pick = Math.floorMod(rng.nextInt(120), 120);
        if (pick < 18)       buildStalinkaMansion(sw, base, rng);
        else if (pick < 36)  buildComfortTownColorful(sw, base, rng);
        else if (pick < 52)  buildGlassSkyscraper(sw, base, rng);
        else if (pick < 68)  buildPanelkaApartment(sw, base, rng);
        else if (pick < 76)  buildGoldenDomeChurch(sw, base);
        else if (pick < 84)  buildShoppingMall(sw, base, rng);
        else if (pick < 92)  buildStreetCafeTerrace(sw, base, rng);
        else if (pick < 100) buildIlluminatedPark(sw, base, rng);
        else if (pick < 106) buildFloodlitStadium(sw, base);
        else if (pick < 111) buildGasStation(sw, base);
        else if (pick < 116) buildGarageCooperative(sw, base, rng);
        else                 buildDistrictSquare(sw, base, rng);

        // Occasional street patrol
        if (rng.nextInt(100) < 10) {
            if (rng.nextBoolean()) {
                PoliceEntity cop = MemeEntities.POLICE.create(sw);
                if (cop != null) {
                    cop.refreshPositionAndAngles(base.getX() + 7.5, base.getY() + 1.1, base.getZ() + 7.5, 0f, 0f);
                    sw.spawnEntity(cop);
                }
            } else {
                TckOfficerEntity tck = MemeEntities.TCK_OFFICER.create(sw);
                if (tck != null) {
                    tck.refreshPositionAndAngles(base.getX() + 10.5, base.getY() + 1.1, base.getZ() + 7.5, 0f, 0f);
                    sw.spawnEntity(tck);
                }
            }
        }
    }

    // STYLE 1: Classical Kyiv "Сталинка" Brick Mansion with Sandstone Cornices & Stepped Pitched Roof!
    private static void buildStalinkaMansion(ServerWorld sw, BlockPos base, Random rng) {
        BlockState wall = (rng.nextBoolean() ? Blocks.BRICKS : Blocks.TERRACOTTA).getDefaultState();
        BlockState trim = Blocks.SMOOTH_SANDSTONE.getDefaultState();
        int floors = 3 + rng.nextInt(2);
        int topY = 1 + floors * 4;
        fillFast(sw, base, 9, 0, 9, 28, 0, 22, Blocks.POLISHED_ANDESITE.getDefaultState());
        for (int f = 0; f < floors; f++) {
            int y0 = 1 + f * 4;
            for (int y = y0; y < y0 + 4; y++) {
                for (int x = 10; x <= 27; x++) {
                    for (int z = 10; z <= 21; z++) {
                        boolean edge = (x == 10 || x == 27 || z == 10 || z == 21);
                        if (!edge) continue;
                        if (f == 0 && z == 21 && x >= 17 && x <= 20 && y <= y0 + 2) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                        else if ((x == 10 || x == 27) && (z == 10 || z == 21)) sw.setBlockState(base.add(x, y, z), trim, 2);
                        else if ((y == y0 + 1 || y == y0 + 2) && (x % 3 != 0) && (z == 10 || z == 21)) sw.setBlockState(base.add(x, y, z), Blocks.GLASS_PANE.getDefaultState(), 2);
                        else if (y == y0 + 3) sw.setBlockState(base.add(x, y, z), trim, 2);
                        else sw.setBlockState(base.add(x, y, z), wall, 2);
                    }
                }
            }
            fillFast(sw, base, 11, y0 + 3, 11, 26, y0 + 3, 20, Blocks.OAK_PLANKS.getDefaultState());
            sw.setBlockState(base.add(14, y0 + 2, 15), Blocks.LANTERN.getDefaultState(), 2);
            sw.setBlockState(base.add(23, y0 + 2, 15), Blocks.LANTERN.getDefaultState(), 2);
            sw.setBlockState(base.add(18, y0 + 3, 15), Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
        // Classic Stepped Pitched Roof!
        for (int step = 0; step < 5; step++) {
            fillFast(sw, base, 10 + step, topY + step, 10 + step, 27 - step, topY + step, 21 - step, Blocks.DARK_OAK_PLANKS.getDefaultState());
        }
        // Warm Front Entry Canopy + Courtyard Bench!
        fillFast(sw, base, 16, 4, 22, 21, 4, 23, trim);
        sw.setBlockState(base.add(16, 3, 23), Blocks.LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(21, 3, 23), Blocks.LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(12, 1, 26), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        sw.setBlockState(base.add(24, 1, 13), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(24, 1, 13), rng);
    }

    // STYLE 2: Iconic Colorful Kyiv "ЖК Комфорт-Таун" — 3 Distinct Vibrant Gabled Townhouses Side-by-Side!
    private static void buildComfortTownColorful(ServerWorld sw, BlockPos base, Random rng) {
        BlockState[] walls = {
                Blocks.CYAN_CONCRETE.getDefaultState(),
                Blocks.YELLOW_CONCRETE.getDefaultState(),
                Blocks.ORANGE_CONCRETE.getDefaultState(),
                Blocks.LIME_CONCRETE.getDefaultState(),
                Blocks.PINK_CONCRETE.getDefaultState(),
                Blocks.LIGHT_BLUE_CONCRETE.getDefaultState()
        };
        fillFast(sw, base, 9, 0, 9, 28, 0, 27, Blocks.POLISHED_DIORITE.getDefaultState());
        for (int h = 0; h < 3; h++) {
            int hx1 = 10 + h * 6;
            int hx2 = hx1 + 5;
            int height = 9 + (h % 2) * 3;
            BlockState col = walls[(rng.nextInt(walls.length) + h) % walls.length];
            for (int y = 1; y <= height; y++) {
                for (int x = hx1; x <= hx2; x++) {
                    for (int z = 11; z <= 22; z++) {
                        boolean edge = (x == hx1 || x == hx2 || z == 11 || z == 22);
                        if (!edge) continue;
                        if (z == 22 && x == hx1 + 2 && y <= 2) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                        else if ((y % 4 == 2 || y % 4 == 3) && (z == 11 || z == 22) && x != hx1 && x != hx2)
                            sw.setBlockState(base.add(x, y, z), Blocks.GLASS_PANE.getDefaultState(), 2);
                        else sw.setBlockState(base.add(x, y, z), col, 2);
                    }
                }
            }
            // Bright interior & pointed colorful gable triangle roof!
            sw.setBlockState(base.add(hx1 + 2, 4, 16), Blocks.SEA_LANTERN.getDefaultState(), 2);
            sw.setBlockState(base.add(hx1 + 2, height, 16), Blocks.SEA_LANTERN.getDefaultState(), 2);
            for (int g = 0; g < 3; g++) {
                fillFast(sw, base, hx1 + g, height + 1 + g, 11, hx2 - g, height + 1 + g, 22, col);
            }
        }
        sw.setBlockState(base.add(14, 1, 25), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        sw.setBlockState(base.add(23, 1, 25), MemeBlocks.COFFEE_MACHINE.getDefaultState(), 2);
    }

    // STYLE 3: Tapered Modern Glass Skyscraper ("БЦ Гулівер / Парус") with Glowing Cyan Spire!
    private static void buildGlassSkyscraper(ServerWorld sw, BlockPos base, Random rng) {
        BlockState accent = (rng.nextBoolean() ? Blocks.CYAN_CONCRETE : Blocks.BLUE_CONCRETE).getDefaultState();
        BlockState glass = (rng.nextBoolean() ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.CYAN_STAINED_GLASS).getDefaultState();
        fillFast(sw, base, 9, 0, 9, 28, 0, 28, Blocks.POLISHED_DIORITE.getDefaultState());

        // Lower Wide Podium (y=1..12, 16x16)
        for (int y = 1; y <= 12; y++) {
            for (int x = 11; x <= 26; x++) {
                for (int z = 11; z <= 26; z++) {
                    if (x != 11 && x != 26 && z != 11 && z != 26) continue;
                    if (z == 11 && x >= 17 && x <= 20 && y <= 3) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                    else if (y % 4 == 0) sw.setBlockState(base.add(x, y, z), accent, 2);
                    else if ((x == 11 || x == 26) && (z == 11 || z == 26)) sw.setBlockState(base.add(x, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
                    else sw.setBlockState(base.add(x, y, z), glass, 2);
                }
            }
            if (y % 4 == 0) {
                fillFast(sw, base, 12, y, 12, 25, y, 25, Blocks.SMOOTH_QUARTZ.getDefaultState());
                sw.setBlockState(base.add(15, y, 15), Blocks.SEA_LANTERN.getDefaultState(), 2);
                sw.setBlockState(base.add(22, y, 22), Blocks.SEA_LANTERN.getDefaultState(), 2);
            }
        }
        // Upper Tapered Tower (y=13..22, 12x12) + Glowing Beacon Crown!
        for (int y = 13; y <= 22; y++) {
            for (int x = 13; x <= 24; x++) {
                for (int z = 13; z <= 24; z++) {
                    if (x != 13 && x != 24 && z != 13 && z != 24) continue;
                    if (y % 4 == 0 || y == 22) sw.setBlockState(base.add(x, y, z), accent, 2);
                    else sw.setBlockState(base.add(x, y, z), glass, 2);
                }
            }
            if (y == 16 || y == 20) sw.setBlockState(base.add(18, y, 18), Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
        fillFast(sw, base, 13, 23, 13, 24, 23, 24, accent);
        // Glowing Spire Antenna
        for (int sy = 24; sy <= 27; sy++) sw.setBlockState(base.add(18, sy, 18), (sy == 27 ? Blocks.SEA_LANTERN : Blocks.IRON_BARS).getDefaultState(), 2);
        sw.setBlockState(base.add(13, 1, 24), MemeBlocks.PRIVAT_ATM.getDefaultState(), 2);
    }

    // STYLE 4: Authentic Multi-Story Kyiv Panelka with Balconies, Penthouse & Underground Shelter!
    private static void buildPanelkaApartment(ServerWorld sw, BlockPos base, Random rng) {
        BlockState[] palettes = {
                Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(),
                Blocks.WHITE_TERRACOTTA.getDefaultState(),
                Blocks.SMOOTH_SANDSTONE.getDefaultState(),
                Blocks.WHITE_CONCRETE.getDefaultState()
        };
        BlockState wall = palettes[rng.nextInt(palettes.length)];
        BlockState trim = Blocks.GRAY_CONCRETE.getDefaultState();
        int floors = 4 + rng.nextInt(2);
        int H = floors * 4;
        fillFast(sw, base, 9, 0, 9, 28, 0, 21, Blocks.POLISHED_ANDESITE.getDefaultState());
        for (int f = 0; f < floors; f++) {
            int y0 = 1 + f * 4;
            for (int y = y0; y < y0 + 4; y++) {
                for (int x = 9; x <= 28; x++) {
                    for (int z = 9; z <= 21; z++) {
                        boolean edge = (x == 9 || x == 28 || z == 9 || z == 21);
                        if (!edge) continue;
                        if (f == 0 && z == 21 && (x == 18 || x == 19) && y <= y0 + 2) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                        else if ((y == y0 + 1 || y == y0 + 2) && (x % 3 != 0) && (z == 9 || z == 21)) sw.setBlockState(base.add(x, y, z), Blocks.GLASS_PANE.getDefaultState(), 2);
                        else if (y == y0 + 3) sw.setBlockState(base.add(x, y, z), trim, 2);
                        else sw.setBlockState(base.add(x, y, z), wall, 2);
                    }
                }
            }
            fillFast(sw, base, 10, y0 + 3, 10, 27, y0 + 3, 20, Blocks.OAK_PLANKS.getDefaultState());
            sw.setBlockState(base.add(14, y0 + 3, 15), Blocks.SEA_LANTERN.getDefaultState(), 2);
            sw.setBlockState(base.add(23, y0 + 3, 15), Blocks.SEA_LANTERN.getDefaultState(), 2);
            if (f >= 1) {
                fillFast(sw, base, 11, y0, 22, 15, y0, 22, Blocks.STONE_SLAB.getDefaultState());
                fillFast(sw, base, 22, y0, 22, 26, y0, 22, Blocks.STONE_SLAB.getDefaultState());
                fillFast(sw, base, 11, y0 + 1, 22, 15, y0 + 1, 22, Blocks.IRON_BARS.getDefaultState());
                fillFast(sw, base, 22, y0 + 1, 22, 26, y0 + 1, 22, Blocks.IRON_BARS.getDefaultState());
            }
        }
        fillFast(sw, base, 9, H + 1, 9, 28, H + 1, 21, Blocks.GRAY_CONCRETE.getDefaultState());
        // Elevator Penthouse on Roof + Patriot Air Defense!
        fillFast(sw, base, 16, H + 2, 13, 21, H + 4, 17, trim);
        sw.setBlockState(base.add(18, H + 5, 15), MemeBlocks.AIR_DEFENSE_TURRET.getDefaultState(), 2);
        sw.setBlockState(base.add(25, 1, 12), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(25, 1, 12), rng);
        sw.setBlockState(base.add(12, 1, 25), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        if (rng.nextInt(2) == 0) {
            MemeStructures.buildUndergroundShelter(sw, base.add(18, 0, 22));
        } else {
            buildTreeFast(sw, base.add(24, 1, 26));
        }
    }

    // STYLE 5: Iconic Kyiv Golden-Domed Church / Cathedral ("Собор із Золотим Куполом")!
    private static void buildGoldenDomeChurch(ServerWorld sw, BlockPos base) {
        fillFast(sw, base, 9, 0, 9, 28, 0, 28, Blocks.SMOOTH_QUARTZ.getDefaultState());
        for (int y = 1; y <= 9; y++) {
            for (int x = 12; x <= 25; x++) {
                for (int z = 12; z <= 25; z++) {
                    if (x != 12 && x != 25 && z != 12 && z != 25) continue;
                    if (z == 25 && x >= 17 && x <= 20 && y <= 4) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                    else if ((y >= 3 && y <= 6) && (x == 16 || x == 21 || z == 16 || z == 21))
                        sw.setBlockState(base.add(x, y, z), Blocks.BLUE_STAINED_GLASS.getDefaultState(), 2);
                    else sw.setBlockState(base.add(x, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
                }
            }
        }
        fillFast(sw, base, 12, 10, 12, 25, 10, 25, Blocks.QUARTZ_BRICKS.getDefaultState());
        // Stepped Golden Dome + Cross!
        fillFast(sw, base, 14, 11, 14, 23, 12, 23, Blocks.GOLD_BLOCK.getDefaultState());
        fillFast(sw, base, 16, 13, 16, 21, 15, 21, Blocks.GOLD_BLOCK.getDefaultState());
        fillFast(sw, base, 17, 16, 17, 20, 17, 20, Blocks.GOLD_BLOCK.getDefaultState());
        for (int cy = 18; cy <= 21; cy++) sw.setBlockState(base.add(18, cy, 18), Blocks.GOLD_BLOCK.getDefaultState(), 2);
        sw.setBlockState(base.add(17, 20, 18), Blocks.GOLD_BLOCK.getDefaultState(), 2);
        sw.setBlockState(base.add(19, 20, 18), Blocks.GOLD_BLOCK.getDefaultState(), 2);
        // Bright interior chandeliers
        sw.setBlockState(base.add(18, 9, 18), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(15, 9, 15), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(22, 9, 22), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(15, 1, 27), MemeBlocks.WISH_BOX.getDefaultState(), 2);
    }

    // STYLE 6: Glass-Skylight Shopping Mall ("ТРЦ") with Neon Trim & Shops!
    private static void buildShoppingMall(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 9, 0, 9, 28, 0, 28, Blocks.POLISHED_DIORITE.getDefaultState());
        BlockState sign = switch (rng.nextInt(4)) {
            case 0 -> MemeBlocks.SIGN_ATB.getDefaultState();
            case 1 -> MemeBlocks.SIGN_NOVA_POSHTA.getDefaultState();
            case 2 -> MemeBlocks.SIGN_DIIA.getDefaultState();
            default -> MemeBlocks.SIGN_PRIVAT.getDefaultState();
        };
        for (int y = 1; y <= 6; y++) {
            for (int x = 10; x <= 27; x++) {
                for (int z = 10; z <= 24; z++) {
                    if (x != 10 && x != 27 && z != 10 && z != 24) continue;
                    if (z == 10 && x >= 16 && x <= 21 && y <= 3) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                    else if (y == 5 && z == 10 && x >= 14 && x <= 23) sw.setBlockState(base.add(x, y, z), sign, 2);
                    else if (y == 6) sw.setBlockState(base.add(x, y, z), Blocks.SEA_LANTERN.getDefaultState(), 2);
                    else if (y >= 2 && y <= 4 && z == 10) sw.setBlockState(base.add(x, y, z), Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(), 2);
                    else sw.setBlockState(base.add(x, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
                }
            }
        }
        // Glass Skylight Atrium Roof!
        fillFast(sw, base, 10, 7, 10, 27, 7, 24, Blocks.GRAY_CONCRETE.getDefaultState());
        fillFast(sw, base, 13, 7, 13, 24, 7, 21, Blocks.GLASS.getDefaultState());
        sw.setBlockState(base.add(12, 1, 22), MemeBlocks.PRIVAT_ATM.getDefaultState(), 2);
        sw.setBlockState(base.add(15, 1, 22), MemeBlocks.MYSTERY_VENDING.getDefaultState(), 2);
        sw.setBlockState(base.add(18, 1, 22), MemeBlocks.COFFEE_MACHINE.getDefaultState(), 2);
        sw.setBlockState(base.add(24, 1, 22), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(24, 1, 22), rng);
    }

    // STYLE 7: Cozy Kyiv Street Cafe with Striped Awning & Warm Lantern Terrace!
    private static void buildStreetCafeTerrace(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 9, 0, 9, 28, 0, 28, Blocks.OAK_PLANKS.getDefaultState());
        for (int y = 1; y <= 5; y++) {
            for (int x = 11; x <= 26; x++) {
                for (int z = 10; z <= 19; z++) {
                    if (x != 11 && x != 26 && z != 10 && z != 19) continue;
                    if (z == 19 && x >= 17 && x <= 20 && y <= 3) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                    else if (y == 2 || y == 3) sw.setBlockState(base.add(x, y, z), Blocks.GLASS.getDefaultState(), 2);
                    else sw.setBlockState(base.add(x, y, z), Blocks.BRICKS.getDefaultState(), 2);
                }
            }
        }
        fillFast(sw, base, 11, 6, 10, 26, 6, 19, Blocks.DARK_OAK_PLANKS.getDefaultState());
        // Striped Red-and-White Cafe Awning Overhang!
        for (int x = 11; x <= 26; x++) {
            BlockState stripe = (x % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL).getDefaultState();
            sw.setBlockState(base.add(x, 4, 20), stripe, 2);
            sw.setBlockState(base.add(x, 4, 21), stripe, 2);
            if (x % 4 == 0) sw.setBlockState(base.add(x, 3, 21), Blocks.LANTERN.getDefaultState(), 2);
        }
        sw.setBlockState(base.add(15, 5, 14), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(22, 5, 14), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(18, 1, 12), MemeBlocks.COFFEE_MACHINE.getDefaultState(), 2);
        sw.setBlockState(base.add(14, 1, 24), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        sw.setBlockState(base.add(23, 1, 24), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
    }

    // STYLE 8: Illuminated Kyiv Park with Wooden Gazebo Pavilion & Fountain!
    private static void buildIlluminatedPark(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 17, 0, 8, 20, 0, 29, Blocks.SMOOTH_STONE.getDefaultState());
        fillFast(sw, base, 8, 0, 17, 29, 0, 20, Blocks.SMOOTH_STONE.getDefaultState());
        // Glowing Wooden Gazebo Pavilion in Center!
        fillFast(sw, base, 15, 0, 15, 22, 0, 22, Blocks.OAK_PLANKS.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            sw.setBlockState(base.add(15, y, 15), Blocks.OAK_FENCE.getDefaultState(), 2);
            sw.setBlockState(base.add(22, y, 15), Blocks.OAK_FENCE.getDefaultState(), 2);
            sw.setBlockState(base.add(15, y, 22), Blocks.OAK_FENCE.getDefaultState(), 2);
            sw.setBlockState(base.add(22, y, 22), Blocks.OAK_FENCE.getDefaultState(), 2);
        }
        fillFast(sw, base, 15, 5, 15, 22, 5, 22, Blocks.DARK_OAK_SLAB.getDefaultState());
        fillFast(sw, base, 17, 6, 17, 20, 6, 20, Blocks.DARK_OAK_PLANKS.getDefaultState());
        sw.setBlockState(base.add(18, 4, 18), Blocks.LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(19, 4, 19), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(18, 1, 18), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        buildTreeFast(sw, base.add(11, 1, 11));
        buildTreeFast(sw, base.add(26, 1, 11));
        buildTreeFast(sw, base.add(11, 1, 26));
        buildTreeFast(sw, base.add(26, 1, 26));
        if (rng.nextInt(3) == 0) MemeStructures.buildUndergroundShelter(sw, base.add(9, 0, 13));
    }

    // STYLE 9: Night-Floodlit Soccer Stadium!
    private static void buildFloodlitStadium(ServerWorld sw, BlockPos base) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.LIME_CONCRETE.getDefaultState());
        for (int x = 10; x <= 28; x++) {
            sw.setBlockState(base.add(x, 0, 10), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(x, 0, 28), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(x, 0, 19), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
        for (int z = 10; z <= 28; z++) {
            sw.setBlockState(base.add(10, 0, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(28, 0, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
        // 4 Tall Corner Floodlight Towers!
        for (int[] c : new int[][]{{9, 9}, {29, 9}, {9, 29}, {29, 29}}) {
            for (int y = 1; y <= 8; y++) sw.setBlockState(base.add(c[0], y, c[1]), Blocks.IRON_BARS.getDefaultState(), 2);
            sw.setBlockState(base.add(c[0], 9, c[1]), Blocks.SEA_LANTERN.getDefaultState(), 2);
            sw.setBlockState(base.add(c[0], 10, c[1]), Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
    }

    // STYLE 10: Bright Illuminated Gas Station (OKKO / WOG)
    private static void buildGasStation(ServerWorld sw, BlockPos base) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.GRAY_CONCRETE.getDefaultState());
        fillFast(sw, base, 11, 5, 11, 25, 5, 21, Blocks.LIME_CONCRETE.getDefaultState());
        fillFast(sw, base, 12, 5, 12, 24, 5, 20, Blocks.YELLOW_CONCRETE.getDefaultState());
        for (int lx : new int[]{14, 18, 22}) {
            sw.setBlockState(base.add(lx, 5, 14), Blocks.SEA_LANTERN.getDefaultState(), 2);
            sw.setBlockState(base.add(lx, 5, 18), Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
        for (int y = 1; y <= 4; y++) {
            sw.setBlockState(base.add(12, y, 12), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(24, y, 12), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(12, y, 20), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(24, y, 20), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
        sw.setBlockState(base.add(16, 1, 16), Blocks.RED_CONCRETE.getDefaultState(), 2);
        sw.setBlockState(base.add(20, 1, 16), Blocks.LIME_CONCRETE.getDefaultState(), 2);
        sw.setBlockState(base.add(18, 1, 25), MemeBlocks.COFFEE_MACHINE.getDefaultState(), 2);
        sw.setBlockState(base.add(26, 3, 9), MemeBlocks.RADAR_CAMERA.getDefaultState(), 2);
    }

    // STYLE 11: Ukrainian Garage Cooperative with Pitched Roofs & Yard Floodlights!
    private static void buildGarageCooperative(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.COBBLESTONE.getDefaultState());
        for (int g = 0; g < 3; g++) {
            int gx = 10 + g * 6;
            for (int y = 1; y <= 4; y++) {
                for (int x = gx; x <= gx + 4; x++) {
                    for (int z = 12; z <= 22; z++) {
                        if (x != gx && x != gx + 4 && z != 12 && z != 22) continue;
                        if (z == 12 && x >= gx + 1 && x <= gx + 3 && y <= 3)
                            sw.setBlockState(base.add(x, y, z), (g == 1 ? Blocks.AIR : Blocks.IRON_BLOCK).getDefaultState(), 2);
                        else sw.setBlockState(base.add(x, y, z), Blocks.BRICKS.getDefaultState(), 2);
                    }
                }
            }
            fillFast(sw, base, gx, 5, 12, gx + 4, 5, 22, Blocks.STONE_SLAB.getDefaultState());
            sw.setBlockState(base.add(gx + 2, 4, 11), Blocks.LANTERN.getDefaultState(), 2);
        }
        sw.setBlockState(base.add(18, 1, 20), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(18, 1, 20), rng);
        sw.setBlockState(base.add(12, 0, 26), MemeBlocks.TRAP_MANHOLE.getDefaultState(), 2);
    }

    // STYLE 12: Illuminated District Flag Square!
    private static void buildDistrictSquare(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.SMOOTH_QUARTZ.getDefaultState());
        fillFast(sw, base, 17, 0, 17, 21, 0, 21, Blocks.SEA_LANTERN.getDefaultState());
        for (int y = 1; y <= 11; y++) sw.setBlockState(base.add(19, y, 19), Blocks.IRON_BARS.getDefaultState(), 2);
        fillFast(sw, base, 20, 9, 19, 22, 10, 19, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());
        sw.setBlockState(base.add(14, 1, 19), MemeBlocks.WISH_BOX.getDefaultState(), 2);
        sw.setBlockState(base.add(24, 1, 19), MemeBlocks.MYSTERY_VENDING.getDefaultState(), 2);
        sw.setBlockState(base.add(19, 1, 25), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        if (rng.nextBoolean()) fillFast(sw, base, 17, 0, 12, 21, 0, 14, MemeBlocks.DISCO_FLOOR.getDefaultState());
    }

    private static void fillRandomApartmentChest(ServerWorld sw, BlockPos pos, Random rng) {
        BlockEntity be = sw.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            ItemStack[] pool = {
                    new ItemStack(Items.BREAD, 2), new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.EMERALD, 1),
                    new ItemStack(MemeItems.METRO_TOKEN, 1), new ItemStack(MemeItems.ENERGY_DRINK, 1),
                    new ItemStack(MemeItems.SALO_CHOCOLATE, 1), new ItemStack(MemeItems.LUCKY_HRIVNIA, 1),
                    new ItemStack(MemeItems.QUANTUM_DUMPLING, 1), new ItemStack(MemeItems.SUSPICIOUS_USB, 1),
                    new ItemStack(MemeItems.ATB_BOOTS, 1)
            };
            chest.setStack(2, pool[rng.nextInt(pool.length)]);
            if (rng.nextInt(3) == 0) chest.setStack(6, pool[rng.nextInt(pool.length)]);
            chest.markDirty();
        }
    }

    private static void placeDoubleLamp(ServerWorld sw, BlockPos base) {
        sw.setBlockState(base, Blocks.COBBLESTONE_WALL.getDefaultState(), 2);
        sw.setBlockState(base.up(1), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(2), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(3), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(4), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.up(4).east(), Blocks.LANTERN.getDefaultState(), 2);
    }

    private static void buildTreeFast(ServerWorld sw, BlockPos base) {
        for (int y = 0; y < 4; y++) sw.setBlockState(base.up(y), Blocks.OAK_LOG.getDefaultState(), 2);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 3; dy <= 5; dy++) {
                    if (dy == 5 && Math.abs(dx) == 1 && Math.abs(dz) == 1) continue;
                    sw.setBlockState(base.add(dx, dy, dz), Blocks.OAK_LEAVES.getDefaultState(), 2);
                }
            }
        }
    }

    private static void fillFast(ServerWorld sw, BlockPos origin, int x1, int y1, int z1, int x2, int y2, int z2, BlockState st) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    sw.setBlockState(origin.add(x, y, z), st, 2);
                }
            }
        }
    }

    private static long pack(int gx, int gz) {
        return (((long) gx) << 32) ^ (gz & 0xFFFFFFFFL);
    }
}
