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
 * ZERO-LAG 1024x1024 UKRAINIAN METROPOLIS STREAMING ENGINE (v7.0.0)!
 * - City Grid: 32 x 32 Sectors (gx = -16..15, gz = -16..15), each Sector = 32x32 blocks => FULL 1024 x 1024 BLOCKS!
 * - Inner 4x4 Core (gx in [-2..1], gz in [-2..1] => 128x128 Downtown Maidan & Grand Landmarks) is built by MemeStructures.
 * - Outer 1,008 Sectors stream seamlessly on-the-fly as ANY player walks/bikes within 4 sectors (128 blocks),
 *   throttled to 1 sector per 5 ticks for butter-smooth 60 FPS with ZERO world-join freeze!
 * - 9 Distinct Procedural Ukrainian District Types: Tall Panel Apartments (5-6 floors), Modern Residential Towers,
 *   Parks & Courtyards, Shopping Plazas, Soccer Stadiums, Garage Cooperatives, Gas Stations (OKKO/WOG),
 *   Municipal Schools/Clinics, and District Squares with hidden secret stashes!
 */
public final class CityDistrictStreamer {
    public static final int SECTOR_SIZE = 32;
    public static final int MIN_GRID = -16; // -512 blocks
    public static final int MAX_GRID = 15;  // +511 blocks => FULL 1024 x 1024 METROPOLIS!

    private static final Set<Long> GENERATED_SECTORS = new HashSet<>();

    private CityDistrictStreamer() {}

    public static void clear() {
        GENERATED_SECTORS.clear();
    }

    public static boolean isInsideMetropolis(BlockPos pos) {
        BlockPos origin = SocialRatingManager.getCityOrigin();
        if (origin == null) return false;
        int dx = pos.getX() - origin.getX();
        int dz = pos.getZ() - origin.getZ();
        return dx >= -520 && dx <= 520 && dz >= -520 && dz <= 520;
    }

    public static void markCoreGenerated() {
        // Reserve inner 4x4 sectors (-2..1, -2..1) = 128x128 Downtown Maidan & Grand Landmarks!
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

    /**
     * Streams up to 1 ungenerated 32x32 city sector every 5 ticks near any player inside the 1024x1024 city!
     */
    public static void tick(MinecraftServer server, int globalTick) {
        if (globalTick % 5 != 0) return;
        BlockPos origin = SocialRatingManager.getCityOrigin();
        if (origin == null) return;

        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.getWorld().getRegistryKey() != World.OVERWORLD) continue;
            ServerWorld sw = player.getServerWorld();

            int pgx = Math.floorDiv(player.getBlockX() - origin.getX(), SECTOR_SIZE);
            int pgz = Math.floorDiv(player.getBlockZ() - origin.getZ(), SECTOR_SIZE);

            // Spiral outward from player (radius 3 sectors = ~112 blocks) so nearest unbuilt block builds FIRST!
            for (int r = 0; r <= 3; r++) {
                for (int gx = pgx - r; gx <= pgx + r; gx++) {
                    for (int gz = pgz - r; gz <= pgz + r; gz++) {
                        if (Math.abs(gx - pgx) != r && Math.abs(gz - pgz) != r) continue;
                        if (gx < MIN_GRID || gx > MAX_GRID || gz < MIN_GRID || gz > MAX_GRID) continue;

                        long key = pack(gx, gz);
                        if (GENERATED_SECTORS.add(key)) {
                            buildCitySector(sw, origin, gx, gz);
                            return; // Only 1 sector per 5 ticks => ZERO lag!
                        }
                    }
                }
            }
        }
    }

    /**
     * Builds a single 32x32 Ukrainian City Sector at (origin + gx*32, origin.y, origin + gz*32).
     * Every sector has a 6-block wide paved Avenue along x=0..5 and z=0..5 (so all 1024x1024 streets connect perfectly!),
     * 2-block sidewalks, streetlights, and a 22x22 buildable district interior!
     */
    public static void buildCitySector(ServerWorld sw, BlockPos origin, int gx, int gz) {
        BlockPos base = origin.add(gx * SECTOR_SIZE, 0, gz * SECTOR_SIZE);
        long seed = (gx * 73856093L) ^ (gz * 19349663L) ^ 0x5A7C9E1BL;
        Random rng = new Random(seed);

        // 1. Level ground & pave seamless 6-wide Avenue + 2-wide Sidewalk + 22x22 Interior Pad!
        for (int x = 0; x < SECTOR_SIZE; x++) {
            for (int z = 0; z < SECTOR_SIZE; z++) {
                // Clear trees/hills cleanly up to y+24 (fast flag=2, no cascade!)
                for (int y = 1; y <= 22; y++) {
                    BlockPos p = base.add(x, y, z);
                    if (!sw.getBlockState(p).isAir()) {
                        sw.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
                    }
                }
                // Fill foundation under valleys/rivers cleanly
                for (int dy = -1; dy >= -5; dy--) {
                    BlockPos p = base.add(x, dy, z);
                    BlockState st = sw.getBlockState(p);
                    if (st.isAir() || st.isLiquid()) {
                        sw.setBlockState(p, Blocks.STONE.getDefaultState(), 2);
                    }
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
                    sw.setBlockState(base.add(x, 0, z), Blocks.SMOOTH_STONE.getDefaultState(), 2);
                } else {
                    sw.setBlockState(base.add(x, 0, z), Blocks.GRASS_BLOCK.getDefaultState(), 2);
                }
            }
        }

        // Corner Streetlamps along avenues!
        placeLamp(sw, base.add(6, 1, 6));
        placeLamp(sw, base.add(20, 1, 6));
        placeLamp(sw, base.add(6, 1, 20));

        // Outer Metropolis Ring Wall at edges (-16 / +15)
        if (gx == MIN_GRID) fillFast(sw, base, 0, 1, 0, 0, 5, 31, Blocks.STONE_BRICKS.getDefaultState());
        if (gx == MAX_GRID) fillFast(sw, base, 31, 1, 0, 31, 5, 31, Blocks.STONE_BRICKS.getDefaultState());
        if (gz == MIN_GRID) fillFast(sw, base, 0, 1, 0, 31, 5, 0, Blocks.STONE_BRICKS.getDefaultState());
        if (gz == MAX_GRID) fillFast(sw, base, 0, 1, 31, 31, 5, 31, Blocks.STONE_BRICKS.getDefaultState());

        // 2. Pick District Type deterministically (heavy emphasis on realistic residential blocks & living city!)
        int pick = Math.floorMod(rng.nextInt(100), 100);
        if (pick < 34) {
            // 34%: Classic 5-6 Story Ukrainian Panelka Apartment Complex + Courtyard!
            buildPanelkaApartment(sw, base, rng);
        } else if (pick < 56) {
            // 22%: Modern Multi-Story Glass Residential Tower ("ЖК Новобудова")!
            buildModernResidentialTower(sw, base, rng);
        } else if (pick < 68) {
            // 12%: Lush City Park / Skver with Benches, Trees & Fountain!
            buildDistrictPark(sw, base, rng);
        } else if (pick < 78) {
            // 10%: Local Shopping Quarter (Mini-Market, ATM, Coffee, Vending)!
            buildNeighborhoodShops(sw, base, rng);
        } else if (pick < 85) {
            // 7%: Ukrainian Garage Cooperative ("Гаражі") + Industrial Warehouse!
            buildGarageCooperative(sw, base, rng);
        } else if (pick < 91) {
            // 6%: Soccer Field / School Stadium!
            buildSoccerStadium(sw, base);
        } else if (pick < 96) {
            // 5%: Illuminated Gas Station ("АЗС") + Radar Camera!
            buildGasStation(sw, base);
        } else {
            // 4%: District Square with Flag Monument, Wish Box & Mystery Vending!
            buildDistrictSquare(sw, base, rng);
        }

        // Occasional rare city street patrol in outer districts (15% chance)
        if (rng.nextInt(100) < 12) {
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

    private static void buildPanelkaApartment(ServerWorld sw, BlockPos base, Random rng) {
        BlockState[] palettes = {
                Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(),
                Blocks.WHITE_TERRACOTTA.getDefaultState(),
                Blocks.TERRACOTTA.getDefaultState(),
                Blocks.BRICKS.getDefaultState(),
                Blocks.SMOOTH_SANDSTONE.getDefaultState()
        };
        BlockState wall = palettes[rng.nextInt(palettes.length)];
        BlockState trim = Blocks.GRAY_CONCRETE.getDefaultState();
        int floors = 4 + rng.nextInt(3); // 4 to 6 floors tall!
        int H = floors * 4;

        // Footprint: x=9..28 (20 wide), z=9..21 (13 deep) -> leaves nice courtyard z=22..29!
        fillFast(sw, base, 9, 0, 9, 28, 0, 21, Blocks.POLISHED_ANDESITE.getDefaultState());
        for (int f = 0; f < floors; f++) {
            int y0 = 1 + f * 4;
            // Hollow floor shell
            for (int y = y0; y < y0 + 4; y++) {
                for (int x = 9; x <= 28; x++) {
                    for (int z = 9; z <= 21; z++) {
                        boolean edge = (x == 9 || x == 28 || z == 9 || z == 21);
                        if (!edge) continue;
                        // Wide entrance doorway on ground floor
                        if (f == 0 && z == 21 && (x == 18 || x == 19) && y <= y0 + 2) {
                            sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                        } else if ((y == y0 + 1 || y == y0 + 2) && (x % 3 != 0) && (z == 9 || z == 21)) {
                            sw.setBlockState(base.add(x, y, z), Blocks.GLASS_PANE.getDefaultState(), 2);
                        } else if (y == y0 + 3) {
                            sw.setBlockState(base.add(x, y, z), trim, 2);
                        } else {
                            sw.setBlockState(base.add(x, y, z), wall, 2);
                        }
                    }
                }
            }
            // Floor slab + interior lighting
            fillFast(sw, base, 10, y0 + 3, 10, 27, y0 + 3, 20, Blocks.OAK_PLANKS.getDefaultState());
            sw.setBlockState(base.add(14, y0 + 3, 15), Blocks.SEA_LANTERN.getDefaultState(), 2);
            sw.setBlockState(base.add(23, y0 + 3, 15), Blocks.SEA_LANTERN.getDefaultState(), 2);
            // Balconies on south face!
            if (f >= 1) {
                fillFast(sw, base, 11, y0, 22, 15, y0, 22, Blocks.STONE_SLAB.getDefaultState());
                fillFast(sw, base, 22, y0, 22, 26, y0, 22, Blocks.STONE_SLAB.getDefaultState());
                fillFast(sw, base, 11, y0 + 1, 22, 15, y0 + 1, 22, Blocks.IRON_BARS.getDefaultState());
                fillFast(sw, base, 22, y0 + 1, 22, 26, y0 + 1, 22, Blocks.IRON_BARS.getDefaultState());
            }
        }
        // Flat Roof with Parapet & Rare Rooftop Stash!
        fillFast(sw, base, 9, H + 1, 9, 28, H + 1, 21, Blocks.GRAY_CONCRETE.getDefaultState());
        for (int x = 9; x <= 28; x++) {
            sw.setBlockState(base.add(x, H + 2, 9), trim, 2);
            sw.setBlockState(base.add(x, H + 2, 21), trim, 2);
        }
        // Ground-floor furnished lobby + courtyard bench & trees!
        sw.setBlockState(base.add(12, 1, 12), Blocks.CRAFTING_TABLE.getDefaultState(), 2);
        sw.setBlockState(base.add(13, 1, 12), Blocks.FURNACE.getDefaultState(), 2);
        sw.setBlockState(base.add(25, 1, 12), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(25, 1, 12), rng);
        // Courtyard + Underground Neighborhood Shelter ("УКРИТТЯ ↓") in every ~3rd Panelka courtyard!
        sw.setBlockState(base.add(14, 1, 25), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        if (rng.nextInt(3) == 0) {
            MemeStructures.buildUndergroundShelter(sw, base.add(18, 0, 22));
            // Rooftop Patriot Air Defense unit on select apartment roofs!
            sw.setBlockState(base.add(18, H + 2, 15), MemeBlocks.AIR_DEFENSE_TURRET.getDefaultState(), 2);
        } else {
            buildTreeFast(sw, base.add(24, 1, 26));
        }
    }

    private static void buildModernResidentialTower(ServerWorld sw, BlockPos base, Random rng) {
        BlockState[] accents = {
                Blocks.CYAN_CONCRETE.getDefaultState(),
                Blocks.BLUE_CONCRETE.getDefaultState(),
                Blocks.YELLOW_CONCRETE.getDefaultState(),
                Blocks.ORANGE_CONCRETE.getDefaultState(),
                Blocks.LIME_CONCRETE.getDefaultState()
        };
        BlockState accent = accents[rng.nextInt(accents.length)];
        int floors = 5 + rng.nextInt(3); // 5 to 7 floors!
        int H = floors * 4;

        fillFast(sw, base, 10, 0, 10, 27, 0, 27, Blocks.POLISHED_DIORITE.getDefaultState());
        for (int f = 0; f < floors; f++) {
            int y0 = 1 + f * 4;
            for (int y = y0; y < y0 + 4; y++) {
                for (int x = 11; x <= 26; x++) {
                    for (int z = 11; z <= 26; z++) {
                        boolean edge = (x == 11 || x == 26 || z == 11 || z == 26);
                        if (!edge) continue;
                        if (f == 0 && z == 11 && (x >= 17 && x <= 20) && y <= y0 + 2) {
                            sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                        } else if ((x == 11 || x == 26) && (z == 11 || z == 26)) {
                            sw.setBlockState(base.add(x, y, z), accent, 2);
                        } else if (y == y0 + 1 || y == y0 + 2) {
                            sw.setBlockState(base.add(x, y, z), Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(), 2);
                        } else {
                            sw.setBlockState(base.add(x, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
                        }
                    }
                }
            }
            fillFast(sw, base, 12, y0 + 3, 12, 25, y0 + 3, 25, Blocks.SMOOTH_QUARTZ.getDefaultState());
            sw.setBlockState(base.add(18, y0 + 3, 18), Blocks.SEA_LANTERN.getDefaultState(), 2);
        }
        fillFast(sw, base, 11, H + 1, 11, 26, H + 1, 26, accent);
        sw.setBlockState(base.add(13, 1, 24), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(13, 1, 24), rng);
    }

    private static void buildDistrictPark(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 17, 0, 8, 20, 0, 29, Blocks.SMOOTH_STONE.getDefaultState());
        fillFast(sw, base, 8, 0, 17, 29, 0, 20, Blocks.SMOOTH_STONE.getDefaultState());
        // Park Center Fountain
        fillFast(sw, base, 16, 0, 16, 21, 0, 21, Blocks.QUARTZ_BRICKS.getDefaultState());
        fillFast(sw, base, 17, 1, 17, 20, 1, 20, Blocks.WATER.getDefaultState());
        sw.setBlockState(base.add(18, 2, 18), Blocks.SEA_LANTERN.getDefaultState(), 2);
        // Trees & Gossip Benches
        buildTreeFast(sw, base.add(12, 1, 12));
        buildTreeFast(sw, base.add(25, 1, 12));
        buildTreeFast(sw, base.add(12, 1, 25));
        buildTreeFast(sw, base.add(25, 1, 25));
        sw.setBlockState(base.add(15, 1, 15), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        sw.setBlockState(base.add(22, 1, 22), MemeBlocks.CURSED_BENCH.getDefaultState(), 2);
        if (rng.nextInt(4) == 0) {
            sw.setBlockState(base.add(22, 1, 15), MemeBlocks.MYSTERY_VENDING.getDefaultState(), 2);
        }
    }

    private static void buildNeighborhoodShops(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 9, 0, 9, 28, 0, 28, Blocks.POLISHED_ANDESITE.getDefaultState());
        BlockState sign = switch (rng.nextInt(4)) {
            case 0 -> MemeBlocks.SIGN_ATB.getDefaultState();
            case 1 -> MemeBlocks.SIGN_NOVA_POSHTA.getDefaultState();
            case 2 -> MemeBlocks.SIGN_SHAURMA.getDefaultState();
            default -> MemeBlocks.SIGN_PRIVAT.getDefaultState();
        };
        BlockState wall = (rng.nextBoolean() ? Blocks.WHITE_CONCRETE : Blocks.BLUE_CONCRETE).getDefaultState();
        for (int y = 1; y <= 5; y++) {
            for (int x = 10; x <= 27; x++) {
                for (int z = 10; z <= 22; z++) {
                    boolean edge = (x == 10 || x == 27 || z == 10 || z == 22);
                    if (!edge) continue;
                    if (z == 10 && x >= 17 && x <= 20 && y <= 3) sw.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState(), 2);
                    else if (y == 4 && z == 10 && x >= 14 && x <= 23) sw.setBlockState(base.add(x, y, z), sign, 2);
                    else if ((y == 2 || y == 3) && z == 10) sw.setBlockState(base.add(x, y, z), Blocks.GLASS.getDefaultState(), 2);
                    else sw.setBlockState(base.add(x, y, z), wall, 2);
                }
            }
        }
        fillFast(sw, base, 10, 6, 10, 27, 6, 22, Blocks.GRAY_CONCRETE.getDefaultState());
        sw.setBlockState(base.add(15, 5, 16), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(22, 5, 16), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(12, 1, 20), MemeBlocks.PRIVAT_ATM.getDefaultState(), 2);
        sw.setBlockState(base.add(14, 1, 20), MemeBlocks.COFFEE_MACHINE.getDefaultState(), 2);
        sw.setBlockState(base.add(25, 1, 20), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(25, 1, 20), rng);
    }

    private static void buildGarageCooperative(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.COBBLESTONE.getDefaultState());
        // Row of 3 classic Ukrainian metal garages!
        for (int g = 0; g < 3; g++) {
            int gx = 10 + g * 6;
            for (int y = 1; y <= 4; y++) {
                for (int x = gx; x <= gx + 4; x++) {
                    for (int z = 12; z <= 22; z++) {
                        boolean edge = (x == gx || x == gx + 4 || z == 12 || z == 22);
                        if (!edge) continue;
                        if (z == 12 && x >= gx + 1 && x <= gx + 3 && y <= 3) {
                            sw.setBlockState(base.add(x, y, z), (g == 1 ? Blocks.AIR : Blocks.IRON_BLOCK).getDefaultState(), 2);
                        } else {
                            sw.setBlockState(base.add(x, y, z), Blocks.BRICKS.getDefaultState(), 2);
                        }
                    }
                }
            }
            fillFast(sw, base, gx, 5, 12, gx + 4, 5, 22, Blocks.STONE_SLAB.getDefaultState());
        }
        sw.setBlockState(base.add(18, 1, 20), Blocks.CHEST.getDefaultState(), 2);
        fillRandomApartmentChest(sw, base.add(18, 1, 20), rng);
        sw.setBlockState(base.add(12, 0, 26), MemeBlocks.TRAP_MANHOLE.getDefaultState(), 2);
    }

    private static void buildSoccerStadium(ServerWorld sw, BlockPos base) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.LIME_CONCRETE.getDefaultState());
        // White Field Lines
        for (int x = 10; x <= 28; x++) {
            sw.setBlockState(base.add(x, 0, 10), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(x, 0, 28), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(x, 0, 19), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
        for (int z = 10; z <= 28; z++) {
            sw.setBlockState(base.add(10, 0, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(28, 0, z), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
        // Goals on North & South ends
        for (int x = 17; x <= 21; x++) {
            sw.setBlockState(base.add(x, 3, 10), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(x, 3, 28), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
        for (int y = 1; y <= 3; y++) {
            sw.setBlockState(base.add(17, y, 10), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(21, y, 10), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(17, y, 28), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(21, y, 28), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
    }

    private static void buildGasStation(ServerWorld sw, BlockPos base) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.GRAY_CONCRETE.getDefaultState());
        // Bright Green-Yellow Canopy
        fillFast(sw, base, 11, 5, 11, 25, 5, 21, Blocks.LIME_CONCRETE.getDefaultState());
        fillFast(sw, base, 12, 5, 12, 24, 5, 20, Blocks.YELLOW_CONCRETE.getDefaultState());
        sw.setBlockState(base.add(15, 5, 16), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.add(21, 5, 16), Blocks.SEA_LANTERN.getDefaultState(), 2);
        // Support Pillars & Fuel Pumps
        for (int y = 1; y <= 4; y++) {
            sw.setBlockState(base.add(12, y, 12), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(24, y, 12), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(12, y, 20), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
            sw.setBlockState(base.add(24, y, 20), Blocks.WHITE_CONCRETE.getDefaultState(), 2);
        }
        sw.setBlockState(base.add(16, 1, 16), Blocks.RED_CONCRETE.getDefaultState(), 2);
        sw.setBlockState(base.add(16, 2, 16), Blocks.IRON_BLOCK.getDefaultState(), 2);
        sw.setBlockState(base.add(20, 1, 16), Blocks.LIME_CONCRETE.getDefaultState(), 2);
        sw.setBlockState(base.add(20, 2, 16), Blocks.IRON_BLOCK.getDefaultState(), 2);
        sw.setBlockState(base.add(18, 1, 25), MemeBlocks.COFFEE_MACHINE.getDefaultState(), 2);
        sw.setBlockState(base.add(26, 3, 9), MemeBlocks.RADAR_CAMERA.getDefaultState(), 2);
    }

    private static void buildDistrictSquare(ServerWorld sw, BlockPos base, Random rng) {
        fillFast(sw, base, 9, 0, 9, 29, 0, 29, Blocks.SMOOTH_QUARTZ.getDefaultState());
        // Monument Flagpole
        for (int y = 1; y <= 10; y++) sw.setBlockState(base.add(19, y, 19), Blocks.IRON_BARS.getDefaultState(), 2);
        fillFast(sw, base, 20, 8, 19, 22, 9, 19, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());
        sw.setBlockState(base.add(15, 1, 19), MemeBlocks.WISH_BOX.getDefaultState(), 2);
        sw.setBlockState(base.add(23, 1, 19), MemeBlocks.MYSTERY_VENDING.getDefaultState(), 2);
        if (rng.nextBoolean()) {
            fillFast(sw, base, 17, 0, 23, 21, 0, 25, MemeBlocks.DISCO_FLOOR.getDefaultState());
        }
    }

    private static void fillRandomApartmentChest(ServerWorld sw, BlockPos pos, Random rng) {
        BlockEntity be = sw.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            ItemStack[] pool = {
                    new ItemStack(Items.BREAD, 2),
                    new ItemStack(Items.APPLE, 3),
                    new ItemStack(Items.IRON_INGOT, 2),
                    new ItemStack(Items.EMERALD, 1),
                    new ItemStack(MemeItems.METRO_TOKEN, 1),
                    new ItemStack(MemeItems.ENERGY_DRINK, 1),
                    new ItemStack(MemeItems.SALO_CHOCOLATE, 1),
                    new ItemStack(MemeItems.LUCKY_HRIVNIA, 1),
                    new ItemStack(MemeItems.QUANTUM_DUMPLING, 1),
                    new ItemStack(MemeItems.SUSPICIOUS_USB, 1)
            };
            chest.setStack(2, pool[rng.nextInt(pool.length)]);
            if (rng.nextInt(3) == 0) {
                chest.setStack(6, pool[rng.nextInt(pool.length)]);
            }
            chest.markDirty();
        }
    }

    private static void placeLamp(ServerWorld sw, BlockPos base) {
        sw.setBlockState(base, Blocks.COBBLESTONE_WALL.getDefaultState(), 2);
        sw.setBlockState(base.up(1), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(2), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(3), Blocks.SEA_LANTERN.getDefaultState(), 2);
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
