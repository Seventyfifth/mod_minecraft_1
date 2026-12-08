package com.socialrating.world;

import com.socialrating.SocialRatingManager;
import com.socialrating.block.MemeBlocks;
import com.socialrating.entity.BouncerEntity;
import com.socialrating.entity.DoctorEntity;
import com.socialrating.entity.KolomoyskyEntity;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PoliceEntity;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.entity.TckOfficerEntity;
import com.socialrating.item.MemeItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * ULTRA-ARCHITECTURAL KYIV METROPOLIS CORE (v8.0.0):
 * - Every landmark has a UNIQUE architectural silhouette (pediments, arches, domes, awnings, pitched roofs, skylights!)
 * - Grand Kyiv Metro Stations with 3D Blue-and-Yellow Subway Train Cars parked at vaulted marble platforms!
 * - Huge 48x48 Floodlit Military Training Ground ("Полігон «Десна-3000»") with parked Military Busik & Armory!
 * - Bright Night Lighting across every boulevard, plaza, rooftop, shelter & interior!
 */
public final class MemeStructures {
    private MemeStructures() {}

    public static void clearCache() { CityDistrictStreamer.clear(); }

    public static void tryNaturalExploreSpawn(ServerPlayerEntity player) {}

    // ------------------------------------------------------------------
    // 1. GRAND PRIVATBANK HQ (15x10x13) — Stepped Emerald-Glass Tower + Protruding Atrium Canopy!
    // ------------------------------------------------------------------
    public static void buildPrivatBank(ServerWorld world, BlockPos origin) {
        buildPrivatBank(world, origin, true);
    }

    public static void buildPrivatBank(ServerWorld world, BlockPos origin, boolean doorSouth) {
        int W = 15, H = 8, D = 13;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        fillFast(world, origin, 1, 0, 1, W - 2, 0, D - 2, Blocks.POLISHED_DIORITE.getDefaultState());
        fillFast(world, origin, 6, 0, 1, 8, 0, D - 2, Blocks.LIME_CONCRETE.getDefaultState());

        int doorZ = doorSouth ? (D - 1) : 0;
        int backZ = doorSouth ? 1 : (D - 2);

        for (int y = 1; y <= H - 2; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == doorZ && x >= 5 && x <= 9 && y <= 4) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 5 && z == doorZ && x >= 3 && x <= 11) setFast(world, origin, x, y, z, MemeBlocks.SIGN_PRIVAT.getDefaultState());
                    else if ((y >= 2 && y <= 4) && x != 0 && x != W - 1 && z != 0 && z != D - 1)
                        setFast(world, origin, x, y, z, Blocks.LIME_STAINED_GLASS.getDefaultState());
                    else if (y == H - 2) setFast(world, origin, x, y, z, Blocks.SEA_LANTERN.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.WHITE_CONCRETE.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 0, H - 1, 0, W - 1, H - 1, D - 1, Blocks.GREEN_CONCRETE.getDefaultState());
        // Upper Stepped Glass Crown Penthouse (unique modern bank silhouette!)
        fillFast(world, origin, 3, H, 3, W - 4, H + 2, D - 4, Blocks.LIME_STAINED_GLASS.getDefaultState());
        fillFast(world, origin, 3, H + 3, 3, W - 4, H + 3, D - 4, Blocks.GREEN_CONCRETE.getDefaultState());
        setFast(world, origin, 7, H + 2, 6, Blocks.SEA_LANTERN.getDefaultState());
        // Protruding Illuminated Glass Entry Canopy!
        int canopyZ = doorSouth ? D : -1;
        fillFast(world, origin, 4, 4, canopyZ, 10, 4, canopyZ, Blocks.LIME_STAINED_GLASS.getDefaultState());
        setFast(world, origin, 5, 4, canopyZ, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 9, 4, canopyZ, Blocks.SEA_LANTERN.getDefaultState());

        // Bright interior chandeliers
        for (int lx : new int[]{3, 7, 11}) {
            setFast(world, origin, lx, H - 1, 4, Blocks.SEA_LANTERN.getDefaultState());
            setFast(world, origin, lx, H - 1, 8, Blocks.SEA_LANTERN.getDefaultState());
        }
        setFast(world, origin, 2, 1, backZ, MemeBlocks.PRIVAT_ATM.getDefaultState());
        setFast(world, origin, 4, 1, backZ, MemeBlocks.PRIVAT_ATM.getDefaultState());
        setFast(world, origin, 12, 1, backZ, MemeBlocks.COFFEE_MACHINE.getDefaultState());
        setFast(world, origin, 7, 1, backZ, MemeBlocks.BANK_VAULT.getDefaultState());
        setFast(world, origin, 9, 1, backZ, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(9, 1, backZ), new ItemStack[]{
                new ItemStack(Items.EMERALD, 2), new ItemStack(MemeItems.PRIVAT_COFFEE, 2), new ItemStack(Items.IRON_INGOT, 4)
        });

        KolomoyskyEntity kolo = MemeEntities.KOLOMOYSKY.create(world);
        if (kolo != null) {
            kolo.refreshPositionAndAngles(origin.getX() + 7.5, origin.getY() + 1.1, origin.getZ() + 6.5, doorSouth ? 0f : 180f, 0f);
            world.spawnEntity(kolo);
        }
        PresidentBikeEntity bike = MemeEntities.PRESIDENT_BIKE.create(world);
        if (bike != null) {
            double bz = doorSouth ? (origin.getZ() + D + 2.0) : (origin.getZ() - 2.0);
            bike.refreshPositionAndAngles(origin.getX() + 3.5, origin.getY() + 1.0, bz, 90f, 0f);
            world.spawnEntity(bike);
        }
    }

    // ------------------------------------------------------------------
    // 2. GRAND NEOCLASSICAL PECHERSK COURT PALACE (17x12x17) — Columns + Triangular Pediment Roof!
    // ------------------------------------------------------------------
    public static void buildPecherskCourt(ServerWorld world, BlockPos origin) {
        int W = 17, H = 9, D = 17;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.SMOOTH_QUARTZ.getDefaultState());
        fillFast(world, origin, 6, 0, 1, 10, 0, 13, Blocks.BLUE_WOOL.getDefaultState());

        for (int y = 1; y <= H - 2; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == 0 && x >= 6 && x <= 10 && y <= 4) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 6 && z == 0 && x >= 4 && x <= 12) setFast(world, origin, x, y, z, MemeBlocks.SIGN_COURT.getDefaultState());
                    else if ((y >= 2 && y <= 4) && (x == 0 || x == W - 1) && z >= 3 && z <= 13) setFast(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.QUARTZ_BRICKS.getDefaultState());
                }
            }
        }
        // Classical Front Portico Columns standing proudly in front!
        for (int cx : new int[]{1, 4, 12, 15}) {
            for (int y = 1; y <= 7; y++) setFast(world, origin, cx, y, -1, Blocks.QUARTZ_PILLAR.getDefaultState());
            setFast(world, origin, cx, 1, -2, Blocks.LANTERN.getDefaultState());
        }
        // Grand Triangular Stepped Neoclassical Pediment Roof!
        fillFast(world, origin, 0, H - 1, -1, W - 1, H - 1, D - 1, Blocks.SMOOTH_QUARTZ.getDefaultState());
        for (int step = 0; step < 5; step++) {
            fillFast(world, origin, step + 1, H + step, 0, W - 2 - step, H + step, D - 1, Blocks.DARK_OAK_PLANKS.getDefaultState());
            fillFast(world, origin, step + 1, H + step, -1, W - 2 - step, H + step, -1, Blocks.SMOOTH_QUARTZ.getDefaultState());
        }
        setFast(world, origin, 8, H + 2, -1, Blocks.GOLD_BLOCK.getDefaultState());

        for (int lx : new int[]{3, 8, 13}) {
            for (int lz : new int[]{3, 8, 13}) setFast(world, origin, lx, H - 1, lz, Blocks.SEA_LANTERN.getDefaultState());
        }
        for (int py = 1; py <= H - 2; py++) {
            setFast(world, origin, 4, py, 4, Blocks.QUARTZ_PILLAR.getDefaultState());
            setFast(world, origin, 12, py, 4, Blocks.QUARTZ_PILLAR.getDefaultState());
            setFast(world, origin, 4, py, 9, Blocks.QUARTZ_PILLAR.getDefaultState());
            setFast(world, origin, 12, py, 9, Blocks.QUARTZ_PILLAR.getDefaultState());
        }
        fillFast(world, origin, 5, 3, 16, 11, 6, 16, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());
        fillFast(world, origin, 5, 1, 11, 11, 2, 11, Blocks.DARK_OAK_PLANKS.getDefaultState());
        fillFast(world, origin, 6, 1, 12, 10, 1, 14, Blocks.SMOOTH_QUARTZ.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            for (int z = 11; z <= 15; z++) setFast(world, origin, 4, y, z, Blocks.IRON_BARS.getDefaultState());
            for (int x = 1; x <= 4; x++) setFast(world, origin, x, y, 11, Blocks.IRON_BARS.getDefaultState());
        }

        VillagerEntity judge = EntityType.VILLAGER.create(world);
        if (judge != null) {
            judge.refreshPositionAndAngles(origin.getX() + 8.5, origin.getY() + 2.1, origin.getZ() + 13.5, 180f, 0f);
            judge.setCustomName(Text.literal("§6§lСуддя Печерського Суду"));
            judge.setCustomNameVisible(true);
            world.spawnEntity(judge);
        }
    }

    // ------------------------------------------------------------------
    // 3. ART-DECO NEON CASINO "ЛАС-ДНІПРО 777" (15x10x13) — Stepped Gold Marquee Arch!
    // ------------------------------------------------------------------
    public static void buildUndergroundCasino(ServerWorld world, BlockPos origin) {
        int W = 15, H = 8, D = 13;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        fillFast(world, origin, 1, 0, 1, W - 2, 0, D - 2, Blocks.RED_WOOL.getDefaultState());
        fillFast(world, origin, 5, 0, 3, 9, 0, 7, MemeBlocks.DISCO_FLOOR.getDefaultState());

        for (int y = 1; y <= H - 2; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == 0 && x >= 5 && x <= 9 && y <= 4) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if ((x == 0 || x == W - 1) && (z == 0 || z == D - 1)) setFast(world, origin, x, y, z, Blocks.GOLD_BLOCK.getDefaultState());
                    else if (y == 5 && z == 0 && x >= 4 && x <= 10) setFast(world, origin, x, y, z, MemeBlocks.SIGN_CASINO.getDefaultState());
                    else if (y == 6 && z == 0 && x % 2 == 0) setFast(world, origin, x, y, z, Blocks.GLOWSTONE.getDefaultState());
                    else if (y == 2 || y == 3) setFast(world, origin, x, y, z, Blocks.PURPLE_STAINED_GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 0, H - 1, 0, W - 1, H - 1, D - 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        // Stepped Neon Art-Deco Marquee Crown!
        fillFast(world, origin, 2, H, 0, W - 3, H, 2, Blocks.GOLD_BLOCK.getDefaultState());
        fillFast(world, origin, 4, H + 1, 0, W - 5, H + 1, 2, Blocks.PURPLE_CONCRETE.getDefaultState());
        fillFast(world, origin, 6, H + 2, 0, W - 7, H + 2, 1, Blocks.GLOWSTONE.getDefaultState());
        for (int lx : new int[]{3, 7, 11}) {
            setFast(world, origin, lx, H - 1, 4, Blocks.GLOWSTONE.getDefaultState());
            setFast(world, origin, lx, H - 1, 9, Blocks.GLOWSTONE.getDefaultState());
        }
        for (int sx : new int[]{3, 5, 7, 9, 11}) setFast(world, origin, sx, 1, 11, MemeBlocks.SLOT_MACHINE.getDefaultState());
        setFast(world, origin, 1, 1, 5, MemeBlocks.PRIVAT_ATM.getDefaultState());
        setFast(world, origin, 13, 1, 5, MemeBlocks.MYSTERY_VENDING.getDefaultState());
        spawnFriendlyNpc(world, origin.add(3, 1, 3), "§5§lОхоронець Казино «777»");
    }

    // ------------------------------------------------------------------
    // 4. ARCHED RAILWAY TERMINAL "УКРЗАЛІЗНИЦЯ" (17x11x13) — Curved Glass Barrel-Vault Roof!
    // ------------------------------------------------------------------
    private static void buildUzRailwayStation(ServerWorld world, BlockPos origin) {
        int W = 17, H = 7, D = 13;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.POLISHED_ANDESITE.getDefaultState());
        for (int y = 1; y <= H - 1; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == 0 && x >= 6 && x <= 10 && y <= 4) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 5 && z == 0 && x >= 5 && x <= 11) setFast(world, origin, x, y, z, MemeBlocks.SIGN_UZ.getDefaultState());
                    else if (y >= 2 && y <= 4 && z == 0) setFast(world, origin, x, y, z, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.BLUE_CONCRETE.getDefaultState());
                }
            }
        }
        // Iconic Curved Arched Barrel-Vault Glass Skylight Roof!
        fillFast(world, origin, 0, H, 0, W - 1, H, D - 1, Blocks.LIGHT_BLUE_CONCRETE.getDefaultState());
        fillFast(world, origin, 2, H + 1, 0, W - 3, H + 1, D - 1, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState());
        fillFast(world, origin, 4, H + 2, 0, W - 5, H + 2, D - 1, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState());
        fillFast(world, origin, 6, H + 3, 0, W - 7, H + 3, D - 1, Blocks.SEA_LANTERN.getDefaultState());
        // Interior benches, lights & Conductor!
        setFast(world, origin, 3, 1, 6, MemeBlocks.CURSED_BENCH.getDefaultState());
        setFast(world, origin, 13, 1, 6, MemeBlocks.CURSED_BENCH.getDefaultState());
        setFast(world, origin, 8, 1, 11, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(8, 1, 11), new ItemStack[]{new ItemStack(MemeItems.UZ_TEA, 2), new ItemStack(Items.COOKED_BEEF, 3)});
        spawnFriendlyNpc(world, origin.add(8, 1, 7), "§9§lПровідниця УЗ");
    }

    // ------------------------------------------------------------------
    // 5. PRESIDENT'S PALACE ON BANKOVA (17x12x13) — Classical Colonnade + Golden Dome!
    // ------------------------------------------------------------------
    private static void buildPresidentOffice(ServerWorld world, BlockPos origin) {
        int W = 17, H = 8, D = 13;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.SMOOTH_QUARTZ.getDefaultState());
        fillFast(world, origin, 7, 0, 1, 9, 0, 11, Blocks.RED_WOOL.getDefaultState());
        for (int y = 1; y <= H - 1; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == 0 && x >= 6 && x <= 10 && y <= 4) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 5 && z == 0 && x >= 5 && x <= 11) setFast(world, origin, x, y, z, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());
                    else if (y == H - 1) setFast(world, origin, x, y, z, Blocks.GOLD_BLOCK.getDefaultState());
                    else if (y == 2 || y == 3) setFast(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.QUARTZ_BRICKS.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 0, H, 0, W - 1, H, D - 1, Blocks.SMOOTH_QUARTZ.getDefaultState());
        // Majestic Golden Central Dome!
        fillFast(world, origin, 5, H + 1, 3, 11, H + 2, 9, Blocks.GOLD_BLOCK.getDefaultState());
        fillFast(world, origin, 7, H + 3, 5, 9, H + 4, 7, Blocks.GOLD_BLOCK.getDefaultState());
        setFast(world, origin, 8, H + 5, 6, Blocks.SEA_LANTERN.getDefaultState());
        for (int lx : new int[]{3, 8, 13}) setFast(world, origin, lx, H - 1, 6, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 8, 1, 11, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(8, 1, 11), new ItemStack[]{new ItemStack(MemeItems.BOSS_COMPASS, 1), new ItemStack(Items.EMERALD, 2)});
        spawnFriendlyNpc(world, origin.add(8, 1, 7), "§e§lСекретар Офісу Президента");
    }

    // ------------------------------------------------------------------
    // 6. GRAND KYIV METRO STATION WITH PARKED 3D BLUE-AND-YELLOW SUBWAY TRAIN CAR!
    // ------------------------------------------------------------------
    private static void buildCleanMetroStation(ServerWorld world, BlockPos origin, boolean doorSouth, String guardName) {
        int W = 15, D = 14;
        // 1. Grand Vaulted Marble Underground Hall (y = -9..-2) with Golden Arches & Parked 3D Train Car!
        fillFast(world, origin, 0, -9, 0, W - 1, -2, D - 1, Blocks.QUARTZ_BRICKS.getDefaultState());
        fillFast(world, origin, 1, -7, 1, W - 2, -3, D - 2, Blocks.AIR.getDefaultState());
        fillFast(world, origin, 1, -8, 1, W - 2, -8, D - 2, Blocks.POLISHED_GRANITE.getDefaultState());
        // Bright Chandelier Vault Lighting!
        for (int lx : new int[]{3, 7, 11}) {
            setFast(world, origin, lx, -3, 3, Blocks.SEA_LANTERN.getDefaultState());
            setFast(world, origin, lx, -3, 7, Blocks.SEA_LANTERN.getDefaultState());
            setFast(world, origin, lx, -3, 10, Blocks.SEA_LANTERN.getDefaultState());
        }
        // Recessed Subway Track Trench on East side (x=11..13) + PARKED 3D BLUE-AND-YELLOW KYIV METRO TRAIN!
        fillFast(world, origin, 10, -8, 1, 13, -8, D - 2, Blocks.GRAVEL.getDefaultState());
        for (int z = 1; z < D - 1; z++) setFast(world, origin, 12, -7, z, Blocks.RAIL.getDefaultState());
        // 3D Subway Train Car (x=11..13, z=2..11, y=-7..-4)
        fillFast(world, origin, 11, -7, 2, 13, -7, 11, Blocks.BLUE_CONCRETE.getDefaultState());
        fillFast(world, origin, 11, -6, 2, 13, -6, 11, Blocks.YELLOW_CONCRETE.getDefaultState());
        fillFast(world, origin, 11, -5, 2, 13, -5, 11, Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState());
        fillFast(world, origin, 11, -4, 2, 13, -4, 11, Blocks.WHITE_CONCRETE.getDefaultState());
        // Open Train Doors & Lit Cab Interior!
        fillFast(world, origin, 11, -7, 5, 12, -5, 7, Blocks.AIR.getDefaultState());
        setFast(world, origin, 12, -4, 6, Blocks.SEA_LANTERN.getDefaultState());

        // Glowing 4-Station Metro Picker Board right beside the Train Doors!
        setFast(world, origin, 9, -7, 6, MemeBlocks.METRO_TELEPORTER.getDefaultState());
        setFast(world, origin, 9, -6, 5, MemeBlocks.SIGN_METRO.getDefaultState());
        setFast(world, origin, 9, -6, 7, MemeBlocks.SIGN_METRO.getDefaultState());
        setFast(world, origin, 2, -7, 2, MemeBlocks.MYSTERY_VENDING.getDefaultState());
        setFast(world, origin, 2, -7, 10, MemeBlocks.CURSED_BENCH.getDefaultState());

        // 2. Modern Glass-Domed Surface Metro Pavilion
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.POLISHED_GRANITE.getDefaultState());
        int doorZ = doorSouth ? (D - 1) : 0;
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == doorZ && x >= 4 && x <= 10 && y <= 3) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && z == doorZ && x >= 3 && x <= 11) setFast(world, origin, x, y, z, MemeBlocks.SIGN_METRO.getDefaultState());
                    else if (y == 2 || y == 3) setFast(world, origin, x, y, z, Blocks.LIGHT_GRAY_STAINED_GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.GREEN_CONCRETE.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.GREEN_CONCRETE.getDefaultState());
        fillFast(world, origin, 3, 5, 3, W - 4, 5, D - 4, Blocks.GLASS.getDefaultState());
        setFast(world, origin, 7, 5, 7, Blocks.SEA_LANTERN.getDefaultState());

        // 3. Clean Turnstiles + Illuminated 3-Wide Walkable Escalator Staircase!
        int turnZ = doorSouth ? 11 : 2;
        for (int x = 1; x <= W - 2; x++) {
            setFast(world, origin, x, 1, turnZ, (x >= 4 && x <= 10 ? MemeBlocks.METRO_TURNSTILE : Blocks.IRON_BARS).getDefaultState());
        }
        Direction stairFacing = doorSouth ? Direction.SOUTH : Direction.NORTH;
        for (int step = 0; step < 8; step++) {
            int sz = doorSouth ? (9 - step) : (4 + step);
            int sy = -step;
            if (sz < 1 || sz > D - 2) continue;
            fillFast(world, origin, 4, sy + 1, sz, 6, sy + 4, sz, Blocks.AIR.getDefaultState());
            BlockState stair = Blocks.STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, stairFacing);
            for (int sx = 4; sx <= 6; sx++) setFast(world, origin, sx, sy, sz, stair);
            if (step % 2 == 0) {
                setFast(world, origin, 3, sy + 1, sz, Blocks.SEA_LANTERN.getDefaultState());
                setFast(world, origin, 7, sy + 1, sz, Blocks.SEA_LANTERN.getDefaultState());
            }
        }
        spawnFriendlyNpc(world, origin.add(11, 1, doorSouth ? 12 : 1), guardName);
    }

    // ------------------------------------------------------------------
    // 7. HUGE 48x48 FLOODLIT MILITARY TRAINING GROUND ("Полігон «Десна-3000»") + 3D BUSIK!
    // ------------------------------------------------------------------
    public static void buildMilitaryTrainingGround(ServerWorld world, BlockPos origin) {
        int S = 48;
        for (int x = 0; x < S; x++) {
            for (int z = 0; z < S; z++) {
                for (int y = 1; y <= 16; y++) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                for (int dy = -1; dy >= -4; dy--) {
                    BlockPos p = origin.add(x, dy, z);
                    if (world.getBlockState(p).isAir() || world.getBlockState(p).isLiquid())
                        world.setBlockState(p, Blocks.DIRT.getDefaultState(), 2);
                }
                boolean path = (x >= 21 && x <= 26) || (z >= 21 && z <= 26);
                setFast(world, origin, x, 0, z, (path ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).getDefaultState());
            }
        }
        // High Military Fence + 4 Tall Night Floodlight Towers!
        for (int i = 0; i < S; i++) {
            for (int y = 1; y <= 3; y++) {
                setFast(world, origin, i, y, 0, Blocks.IRON_BARS.getDefaultState());
                setFast(world, origin, i, y, S - 1, Blocks.IRON_BARS.getDefaultState());
                setFast(world, origin, 0, y, i, Blocks.IRON_BARS.getDefaultState());
                setFast(world, origin, S - 1, y, i, Blocks.IRON_BARS.getDefaultState());
            }
        }
        for (int[] c : new int[][]{{2, 2}, {S - 3, 2}, {2, S - 3}, {S - 3, S - 3}}) {
            for (int y = 1; y <= 10; y++) setFast(world, origin, c[0], y, c[1], Blocks.IRON_BARS.getDefaultState());
            fillFast(world, origin, c[0] - 1, 11, c[1] - 1, c[0] + 1, 11, c[1] + 1, Blocks.SEA_LANTERN.getDefaultState());
        }
        // Command Headquarters & Armory Building (x=4..16, z=4..14)
        fillFast(world, origin, 4, 0, 4, 16, 0, 14, Blocks.OAK_PLANKS.getDefaultState());
        for (int y = 1; y <= 5; y++) {
            for (int x = 4; x <= 16; x++) {
                for (int z = 4; z <= 14; z++) {
                    if (x != 4 && x != 16 && z != 4 && z != 14) continue;
                    if (z == 14 && x >= 9 && x <= 11 && y <= 3) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 2 || y == 3) setFast(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.GREEN_CONCRETE.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 4, 6, 4, 16, 6, 14, Blocks.DARK_OAK_PLANKS.getDefaultState());
        setFast(world, origin, 10, 5, 9, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 6, 1, 6, MemeBlocks.COFFEE_MACHINE.getDefaultState());
        setFast(world, origin, 14, 1, 6, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(14, 1, 6), new ItemStack[]{
                new ItemStack(Items.BOW, 2), new ItemStack(Items.ARROW, 32), new ItemStack(MemeItems.ENERGY_DRINK, 2), new ItemStack(MemeItems.PIXEL_BOOTS, 1)
        });

        // Illuminated 7-Target Shooting Range (x=28..44, z=4..16)!
        fillFast(world, origin, 28, 1, 4, 44, 4, 4, Blocks.HAY_BLOCK.getDefaultState());
        for (int tx : new int[]{29, 31, 33, 35, 37, 39, 41}) {
            setFast(world, origin, tx, 2, 5, Blocks.TARGET.getDefaultState());
            setFast(world, origin, tx, 4, 5, Blocks.SEA_LANTERN.getDefaultState());
        }
        fillFast(world, origin, 28, 1, 15, 44, 1, 15, Blocks.OAK_SLAB.getDefaultState());

        // Multi-Stage Obstacle Course + Sandbag Trenches (x=4..42, z=30..42)
        for (int hx : new int[]{7, 13, 19, 25, 31, 37}) {
            fillFast(world, origin, hx, 1, 31, hx, 1, 41, Blocks.OAK_FENCE.getDefaultState());
            setFast(world, origin, hx, 2, 31, Blocks.LANTERN.getDefaultState());
        }
        // Parked 3D Olive-Green Military Busik near Entrance (x=5..12, z=22..25)!
        fillFast(world, origin, 5, 1, 22, 12, 3, 25, Blocks.GREEN_CONCRETE.getDefaultState());
        fillFast(world, origin, 6, 2, 22, 11, 2, 25, Blocks.BLACK_STAINED_GLASS.getDefaultState());
        setFast(world, origin, 6, 1, 22, Blocks.BLACK_WOOL.getDefaultState());
        setFast(world, origin, 11, 1, 22, Blocks.BLACK_WOOL.getDefaultState());
        setFast(world, origin, 6, 1, 25, Blocks.BLACK_WOOL.getDefaultState());
        setFast(world, origin, 11, 1, 25, Blocks.BLACK_WOOL.getDefaultState());
        setFast(world, origin, 12, 2, 23, Blocks.GLOWSTONE.getDefaultState());

        // Tall Center Flagpole + Drill Sergeant Quartermaster!
        for (int y = 1; y <= 13; y++) setFast(world, origin, 23, y, 23, Blocks.IRON_BARS.getDefaultState());
        fillFast(world, origin, 24, 10, 23, 27, 12, 23, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());
        spawnFriendlyNpc(world, origin.add(22, 1, 16), "§2§lСержант Полігону «Десна-3000»");
    }

    // ------------------------------------------------------------------
    // 8. FULL 128x128 DOWNTOWN CORE (CONNECTED SEAMLESSLY TO 1024x1024 METROPOLIS!)
    // ------------------------------------------------------------------
    public static void buildUkrainianCity(ServerWorld world, BlockPos center) {
        for (int x = -64; x <= 63; x++) {
            for (int z = -64; z <= 63; z++) {
                for (int y = 1; y <= 18; y++) {
                    BlockPos p = center.add(x, y, z);
                    if (!world.getBlockState(p).isAir()) world.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
                }
                for (int dy = -1; dy >= -5; dy--) {
                    BlockPos p = center.add(x, dy, z);
                    BlockState st = world.getBlockState(p);
                    if (st.isAir() || st.isLiquid()) world.setBlockState(p, Blocks.STONE.getDefaultState(), 2);
                }
                boolean mainH = (z >= -4 && z <= 3);
                boolean mainV = (x >= -4 && x <= 3);
                boolean gridH = (Math.floorMod(z, 32) < 6);
                boolean gridV = (Math.floorMod(x, 32) < 6);
                boolean maidan = (x >= -11 && x <= 11 && z >= -11 && z <= 11);

                if (maidan) {
                    boolean borderLight = (Math.abs(x) == 11 || Math.abs(z) == 11) && ((x + z) % 4 == 0);
                    setFast(world, center, x, 0, z, (borderLight ? Blocks.SEA_LANTERN : Blocks.SMOOTH_QUARTZ).getDefaultState());
                } else if (mainH || mainV || gridH || gridV) {
                    boolean dash = ((mainH || gridH) && !(mainV || gridV) && (Math.floorMod(z, 32) == 2 || z == 0) && (Math.floorMod(x, 4) < 2))
                            || ((mainV || gridV) && !(mainH || gridH) && (Math.floorMod(x, 32) == 2 || x == 0) && (Math.floorMod(z, 4) < 2));
                    setFast(world, center, x, 0, z, (dash ? Blocks.WHITE_CONCRETE : Blocks.GRAY_CONCRETE).getDefaultState());
                } else {
                    boolean floorLight = (Math.floorMod(x, 12) == 0 && Math.floorMod(z, 12) == 0);
                    setFast(world, center, x, 0, z, (floorLight ? Blocks.SEA_LANTERN : Blocks.SMOOTH_STONE).getDefaultState());
                }
            }
        }

        // GRAND ILLUMINATED MAIDAN INDEPENDENCE SQUARE!
        fillFast(world, center, -3, 0, -3, 3, 0, 3, Blocks.QUARTZ_BRICKS.getDefaultState());
        fillFast(world, center, -2, 0, -2, 2, 0, 2, Blocks.SEA_LANTERN.getDefaultState());
        fillFast(world, center, -2, 1, -2, 2, 1, 2, Blocks.WATER.getDefaultState());
        for (int y = 1; y <= 15; y++) setFast(world, center, 0, y, 0, Blocks.IRON_BARS.getDefaultState());
        fillFast(world, center, 1, 12, 0, 4, 14, 0, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());

        setFast(world, center, -8, 1, -8, MemeBlocks.GENERATOR_BLOCK.getDefaultState());
        setFast(world, center, 8, 1, -8, MemeBlocks.MYSTERY_VENDING.getDefaultState());
        setFast(world, center, 8, 1, 8, MemeBlocks.WISH_BOX.getDefaultState());
        setFast(world, center, -8, 1, 8, MemeBlocks.CURSED_BENCH.getDefaultState());
        fillFast(world, center, 5, 0, 5, 7, 0, 7, MemeBlocks.DISCO_FLOOR.getDefaultState());

        // Secret Chamber underneath Maidan Fountain!
        fillFast(world, center, -3, -5, -3, 3, -2, 3, Blocks.QUARTZ_BRICKS.getDefaultState());
        fillFast(world, center, -2, -4, -2, 2, -2, 2, Blocks.AIR.getDefaultState());
        setFast(world, center, 0, -2, 0, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, center, 1, -4, 1, Blocks.CHEST.getDefaultState());
        ItemStack secretDiamond = new ItemStack(Items.DIAMOND, 3);
        secretDiamond.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§b§lТаємний Скарб Майдану"));
        fillChest(world, center.add(1, -4, 1), new ItemStack[]{secretDiamond, new ItemStack(MemeItems.BANDURA, 1), new ItemStack(MemeItems.KYIV_CAKE, 2)});

        // Dense Bright Boulevard Streetlamps every 12 blocks!
        for (int pos : new int[]{-54, -42, -30, -18, 18, 30, 42, 54}) {
            placeDoubleLamp(world, center.add(pos, 1, -6));
            placeDoubleLamp(world, center.add(pos, 1, 6));
            placeDoubleLamp(world, center.add(-6, 1, pos));
            placeDoubleLamp(world, center.add(6, 1, pos));
        }
        setFast(world, center, -20, 1, -6, Blocks.IRON_BARS.getDefaultState());
        setFast(world, center, -20, 2, -6, Blocks.IRON_BARS.getDefaultState());
        setFast(world, center, -20, 3, -6, MemeBlocks.RADAR_CAMERA.getDefaultState());
        setFast(world, center, -18, 0, 2, MemeBlocks.TRAP_MANHOLE.getDefaultState());
        setFast(world, center, 22, 0, -2, MemeBlocks.TRAP_MANHOLE.getDefaultState());

        // 4 GRAND KYIV METRO STATIONS WITH PARKED 3D SUBWAY TRAINS!
        buildCleanMetroStation(world, center.add(8, 0, -26), true, "§2§lОхоронець Метро «Хрещатик»");
        buildCleanMetroStation(world, center.add(8, 0, 12), false, "§2§lОхоронець Метро «Контрактова»");
        buildCleanMetroStation(world, center.add(-58, 0, -26), true, "§2§lОхоронець Метро «Оболонь»");
        buildCleanMetroStation(world, center.add(42, 0, -26), true, "§2§lОхоронець Метро «Лівобережна»");

        // UNDERGROUND BOSS ARENAS
        buildMetro2BossBunker(world, center.add(-25, -13, -25));
        buildBossArenaRoom(world, center.add(-28, -13, 12), Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), Blocks.PURPLE_CONCRETE.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState());
        buildBossArenaRoom(world, center.add(22, -13, 12), Blocks.QUARTZ_BRICKS.getDefaultState(), Blocks.BLUE_CONCRETE.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState());

        // UNIQUE ARCHITECTURAL DOWNTOWN LANDMARKS!
        buildPrivatBank(world, center.add(-28, 0, -26), true);
        buildAwningShop(world, center.add(-48, 0, -26), 15, 7, 13, true,
                Blocks.BLUE_CONCRETE.getDefaultState(), Blocks.RED_CONCRETE.getDefaultState(),
                Blocks.BLUE_WOOL.getDefaultState(), Blocks.RED_WOOL.getDefaultState(),
                MemeBlocks.SIGN_ATB.getDefaultState(), "§9§lКасир АТБ",
                new ItemStack[]{new ItemStack(Items.BREAD, 4), new ItemStack(MemeItems.ENERGY_DRINK, 1)});
        buildPlayerApartment(world, center.add(-28, 0, -54));

        buildAwningShop(world, center.add(24, 0, -26), 15, 8, 13, true,
                Blocks.BLACK_CONCRETE.getDefaultState(), Blocks.CYAN_CONCRETE.getDefaultState(),
                Blocks.CYAN_STAINED_GLASS.getDefaultState(), Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState(),
                MemeBlocks.SIGN_DIIA.getDefaultState(), "§f§lКонсультант «Дія»",
                new ItemStack[]{new ItemStack(MemeItems.METRO_TOKEN, 2), new ItemStack(MemeItems.BOSS_COMPASS, 1)});
        buildAwningShop(world, center.add(24, 0, -54), 13, 7, 11, true,
                Blocks.RED_CONCRETE.getDefaultState(), Blocks.WHITE_CONCRETE.getDefaultState(),
                Blocks.RED_WOOL.getDefaultState(), Blocks.WHITE_WOOL.getDefaultState(),
                MemeBlocks.SIGN_NOVA_POSHTA.getDefaultState(), "§c§lОператор Нова Пошта",
                new ItemStack[]{new ItemStack(MemeItems.NOVA_POSHTA_BOX, 1)});
        buildAwningShop(world, center.add(8, 0, -54), 13, 7, 11, true,
                Blocks.ORANGE_CONCRETE.getDefaultState(), Blocks.YELLOW_CONCRETE.getDefaultState(),
                Blocks.ORANGE_WOOL.getDefaultState(), Blocks.WHITE_WOOL.getDefaultState(),
                MemeBlocks.SIGN_SHAURMA.getDefaultState(), "§6§lАшот — Шаурма 24/7",
                new ItemStack[]{new ItemStack(MemeItems.STATION_SHAWARMA, 2), new ItemStack(MemeItems.BORSCHT_BOWL, 1)});
        buildPowerSubstationTec5(world, center.add(40, 0, -56));

        buildUndergroundCasino(world, center.add(-28, 0, 12));
        cutBossLadderShaft(world, center.add(-26, 0, 23), Direction.NORTH);
        buildVlkClinic(world, center.add(-48, 0, 12));
        buildBlackMarketAlley(world, center.add(-48, 0, 38));

        buildPecherskCourt(world, center.add(22, 0, 12));
        cutBossLadderShaft(world, center.add(37, 0, 26), Direction.NORTH);
        buildUzRailwayStation(world, center.add(42, 0, 12));
        buildPresidentOffice(world, center.add(42, 0, 38));

        // HIDDEN STASHES ACROSS ROOFTOPS!
        placeSecretStash(world, center.add(-41, 7, -20), new ItemStack[]{new ItemStack(MemeItems.SALO_CHOCOLATE, 2), new ItemStack(MemeItems.INVISIBLE_ATB_CLOAK, 1)});
        placeSecretStash(world, center.add(50, 9, 18), new ItemStack[]{new ItemStack(MemeItems.KYIV_CAKE, 2), new ItemStack(MemeItems.NOKIA_3310, 1)});
        placeSecretStash(world, center.add(14, 7, -49), new ItemStack[]{new ItemStack(MemeItems.BORSCHT_GRENADE, 3), new ItemStack(MemeItems.GOLDEN_SEEDS, 1)});
        placeSecretStash(world, center.add(-42, 7, 17), new ItemStack[]{new ItemStack(MemeItems.CURSED_COUPON, 1), new ItemStack(MemeItems.QUANTUM_DUMPLING, 2)});
        placeSecretStash(world, center.add(-21, 8, 18), new ItemStack[]{new ItemStack(MemeItems.UNO_REVERSE, 1), new ItemStack(MemeItems.LUCKY_HRIVNIA, 1)});
        placeSecretStash(world, center.add(50, 9, 44), new ItemStack[]{new ItemStack(MemeItems.VYSHYVANKA_AMULET, 1), new ItemStack(MemeItems.DEPUTY_BRIEFCASE, 1)});
        placeSecretStash(world, center.add(-18, 1, -6), new ItemStack[]{new ItemStack(MemeItems.TRAFFIC_CONE, 1), new ItemStack(MemeItems.PIGEON_WHISTLE, 1)});
        placeSecretStash(world, center.add(-42, 7, 43), new ItemStack[]{new ItemStack(MemeItems.JBL_SPEAKER, 1), new ItemStack(MemeItems.SUSPICIOUS_USB, 2)});

        // KYIV SHELTERS & PATRIOT ППО POSTS!
        buildUndergroundShelter(world, center.add(-14, 0, -14));
        buildUndergroundShelter(world, center.add(12, 0, 12));
        buildUndergroundShelter(world, center.add(-38, 0, 2));
        buildUndergroundShelter(world, center.add(34, 0, -14));
        setFast(world, center, -21, 11, -20, MemeBlocks.AIR_DEFENSE_TURRET.getDefaultState());
        setFast(world, center, 31, 8, -20, MemeBlocks.AIR_DEFENSE_TURRET.getDefaultState());
        setFast(world, center, 30, 14, 20, MemeBlocks.AIR_DEFENSE_TURRET.getDefaultState());
        setFast(world, center, 50, 12, 44, MemeBlocks.AIR_DEFENSE_TURRET.getDefaultState());

        // HUGE 48x48 FLOODLIT POLIGON OUTSIDE EAST RING (+540, 0)!
        BlockPos poligonPos = center.add(540, 0, -24);
        buildMilitaryTrainingGround(world, poligonPos);

        CityDistrictStreamer.markCoreGenerated();

        SocialRatingManager.setCityAnchorsV7(
                center,
                center.add(14, -7, -20),   // Metro 0: Хрещатик
                center.add(14, -7, 18),    // Metro 1: Контрактова
                center.add(-52, -7, -20),  // Metro 2: Оболонь
                center.add(48, -7, -20),   // Metro 3: Лівобережна
                center.add(-25, -13, -25), // Boss I Metro-2
                center.add(22, 0, 12),     // Pechersk Court Palace
                poligonPos                 // 48x48 Poligon
        );

        for (int[] xy : new int[][]{{14, 4}, {-14, -4}}) {
            TckOfficerEntity tck = MemeEntities.TCK_OFFICER.create(world);
            if (tck != null) {
                tck.refreshPositionAndAngles(center.getX() + xy[0] + 0.5, center.getY() + 1.1, center.getZ() + xy[1] + 0.5, 0f, 0f);
                world.spawnEntity(tck);
            }
        }
        for (int[] xy : new int[][]{{-10, 8}, {10, -8}}) {
            PoliceEntity cop = MemeEntities.POLICE.create(world);
            if (cop != null) {
                cop.refreshPositionAndAngles(center.getX() + xy[0] + 0.5, center.getY() + 1.1, center.getZ() + xy[1] + 0.5, 90f, 0f);
                world.spawnEntity(cop);
            }
        }
    }

    public static void buildTaxCheckpoint(ServerWorld world, BlockPos origin) {
        int W = 9, D = 8;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.GRAY_CONCRETE.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x <= 4; x++) {
                for (int z = 2; z <= 6; z++) {
                    if (x != 0 && x != 4 && z != 2 && z != 6) continue;
                    if (z == 2 && x == 2 && y <= 2) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.STONE_BRICKS.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 0, 5, 2, 4, 5, 6, Blocks.DARK_OAK_SLAB.getDefaultState());
        setFast(world, origin, 7, 3, 2, MemeBlocks.RADAR_CAMERA.getDefaultState());
        spawnHostileInspector(world, origin.add(6, 1, 5), "§c§lПодатковий Інспектор");
    }

    public static void buildMetro2BossBunker(ServerWorld world, BlockPos origin) {
        buildBossArenaRoom(world, origin, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), Blocks.RED_CONCRETE.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState());
    }

    private static void buildBossArenaRoom(ServerWorld world, BlockPos origin, BlockState wall, BlockState floor, BlockState center) {
        int W = 15, H = 7, D = 15;
        fillFast(world, origin, 0, 0, 0, W - 1, H, D - 1, wall);
        fillFast(world, origin, 1, 1, 1, W - 2, H - 1, D - 2, Blocks.AIR.getDefaultState());
        fillFast(world, origin, 1, 0, 1, W - 2, 0, D - 2, floor);
        fillFast(world, origin, 4, 0, 4, W - 5, 0, D - 5, center);
        for (int lx : new int[]{3, 7, 11}) {
            for (int lz : new int[]{3, 7, 11}) setFast(world, origin, lx, H, lz, Blocks.SEA_LANTERN.getDefaultState());
        }
        setFast(world, origin, 7, 1, 5, MemeBlocks.BOSS_TERMINAL.getDefaultState());
        setFast(world, origin, 7, 1, 1, MemeBlocks.METRO_TELEPORTER.getDefaultState());
    }

    private static void buildPlayerApartment(ServerWorld world, BlockPos origin) {
        int W = 13, H = 9, D = 11;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.OAK_PLANKS.getDefaultState());
        for (int y = 1; y <= H - 2; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == D - 1 && x >= 5 && x <= 7 && y <= 3) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && z == D - 1 && x >= 3 && x <= 9) setFast(world, origin, x, y, z, MemeBlocks.SIGN_HOME.getDefaultState());
                    else if ((y == 2 || y == 6) && (x % 3 == 1)) setFast(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.BRICKS.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 1, 4, 1, W - 2, 4, D - 2, Blocks.OAK_PLANKS.getDefaultState());
        // Cozy Pitched Gable Dark-Oak Roof!
        for (int step = 0; step < 4; step++) {
            fillFast(world, origin, step, H - 1 + step, step, W - 1 - step, H - 1 + step, D - 1 - step, Blocks.DARK_OAK_PLANKS.getDefaultState());
        }
        // Working Indoor Staircase to 2nd floor!
        for (int s = 0; s < 4; s++) {
            setFast(world, origin, 10, 1 + s, 4 + s, Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH));
            setFast(world, origin, 10, 4, 4 + s, Blocks.AIR.getDefaultState());
        }
        setFast(world, origin, 4, 4, 5, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 8, 4, 5, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 6, 8, 5, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 2, 1, 2, Blocks.CRAFTING_TABLE.getDefaultState());
        setFast(world, origin, 3, 1, 2, Blocks.FURNACE.getDefaultState());
        setFast(world, origin, 4, 1, 2, MemeBlocks.COFFEE_MACHINE.getDefaultState());
        setFast(world, origin, 10, 1, 2, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(10, 1, 2), new ItemStack[]{
                new ItemStack(Items.BREAD, 4), new ItemStack(MemeItems.BOSS_COMPASS, 1), new ItemStack(Items.STONE_SWORD, 1), new ItemStack(Items.SHIELD, 1)
        });
        setFast(world, origin, 2, -1, 7, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(2, -1, 7), new ItemStack[]{new ItemStack(MemeItems.GRANDMA_COMPOTE, 2), new ItemStack(MemeItems.SOVIET_CARPET, 1)});
        fillFast(world, origin, 2, 1, 7, 3, 1, 8, Blocks.RED_WOOL.getDefaultState());
    }

    private static void buildPowerSubstationTec5(ServerWorld world, BlockPos origin) {
        int W = 17, D = 15;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.GRAY_CONCRETE.getDefaultState());
        fillFast(world, origin, 3, 0, 3, W - 4, 0, D - 4, Blocks.COPPER_BLOCK.getDefaultState());
        for (int x = 0; x < W; x++) {
            for (int z = 0; z < D; z++) {
                if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                if (z == D - 1 && x >= 6 && x <= 10) continue;
                setFast(world, origin, x, 1, z, Blocks.IRON_BARS.getDefaultState());
                setFast(world, origin, x, 2, z, Blocks.IRON_BARS.getDefaultState());
            }
        }
        for (int x = 5; x <= 11; x++) setFast(world, origin, x, 4, D - 1, MemeBlocks.SIGN_TEC5.getDefaultState());
        for (int y = 1; y <= 3; y++) {
            setFast(world, origin, 5, y, D - 1, Blocks.IRON_BLOCK.getDefaultState());
            setFast(world, origin, 11, y, D - 1, Blocks.IRON_BLOCK.getDefaultState());
        }
        for (int[] c : new int[][]{{3, 3}, {13, 3}, {3, 11}, {13, 11}}) {
            setFast(world, origin, c[0], 1, c[1], Blocks.COPPER_BLOCK.getDefaultState());
            setFast(world, origin, c[0], 2, c[1], Blocks.SEA_LANTERN.getDefaultState());
            setFast(world, origin, c[0], 3, c[1], Blocks.SEA_LANTERN.getDefaultState());
            setFast(world, origin, c[0], 4, c[1], Blocks.LIGHTNING_ROD.getDefaultState());
        }
        setFast(world, origin, 8, 1, 6, MemeBlocks.BOSS_TERMINAL.getDefaultState());
        setFast(world, origin, 8, 1, 12, MemeBlocks.GENERATOR_BLOCK.getDefaultState());
    }

    private static void buildBlackMarketAlley(ServerWorld world, BlockPos origin) {
        int W = 11, H = 7, D = 11;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.DEEPSLATE_TILES.getDefaultState());
        for (int y = 1; y <= H - 2; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == 0 && x >= 4 && x <= 6 && y <= 3) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && z == 0 && x >= 2 && x <= 8) setFast(world, origin, x, y, z, MemeBlocks.SIGN_BLACKMARKET.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 0, H - 1, 0, W - 1, H - 1, D - 1, Blocks.BLACKSTONE.getDefaultState());
        setFast(world, origin, 3, H - 2, 5, Blocks.SOUL_LANTERN.getDefaultState());
        setFast(world, origin, 7, H - 2, 5, Blocks.SOUL_LANTERN.getDefaultState());
        setFast(world, origin, 5, H - 1, 5, Blocks.SEA_LANTERN.getDefaultState());
        spawnFriendlyNpc(world, origin.add(5, 1, 5), "§8§lБарига «Тінь» (Чорний Ринок)");
    }

    private static void buildAwningShop(ServerWorld world, BlockPos origin, int W, int H, int D, boolean doorSouth,
                                        BlockState mainCol, BlockState trimCol, BlockState awnA, BlockState awnB,
                                        BlockState logoBlock, String npcName, ItemStack[] loot) {
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        int doorZ = doorSouth ? (D - 1) : 0;
        int awnZ = doorSouth ? D : -1;
        int chestZ = doorSouth ? 2 : (D - 3);
        int midX = W / 2;

        for (int y = 1; y <= H - 2; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    boolean isFront = (z == doorZ);
                    if (isFront && Math.abs(x - midX) <= 2 && y <= 3) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 5 && isFront && Math.abs(x - midX) <= 4) setFast(world, origin, x, y, z, logoBlock);
                    else if (y == H - 2) setFast(world, origin, x, y, z, trimCol);
                    else if ((y == 2 || y == 3) && isFront) setFast(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, mainCol);
                }
            }
        }
        // Protruding Striped Storefront Awning with Warm Hanging Lanterns!
        for (int x = 1; x < W - 1; x++) {
            setFast(world, origin, x, 4, awnZ, (x % 2 == 0 ? awnA : awnB));
            if (x % 4 == 1) setFast(world, origin, x, 3, awnZ, Blocks.LANTERN.getDefaultState());
        }
        fillFast(world, origin, 0, H - 1, 0, W - 1, H - 1, D - 1, trimCol);
        setFast(world, origin, midX - 3, H - 1, D / 2, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, midX, H - 1, D / 2, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, midX + 3, H - 1, D / 2, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, midX, 1, chestZ, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(midX, 1, chestZ), loot);
        spawnFriendlyNpc(world, origin.add(midX, 1, D / 2), npcName);
    }

    private static void buildVlkClinic(ServerWorld world, BlockPos origin) {
        int W = 13, H = 7, D = 11;
        fillFast(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        for (int y = 1; y <= H - 2; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    if (x != 0 && x != W - 1 && z != 0 && z != D - 1) continue;
                    if (z == 0 && x >= 4 && x <= 8 && y <= 3) setFast(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 5 && z == 0 && x >= 3 && x <= 9) setFast(world, origin, x, y, z, MemeBlocks.SIGN_VLK.getDefaultState());
                    else if (y == 2 && (x == 0 || x == W - 1)) setFast(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else setFast(world, origin, x, y, z, Blocks.WHITE_CONCRETE.getDefaultState());
                }
            }
        }
        fillFast(world, origin, 0, H - 1, 0, W - 1, H - 1, D - 1, Blocks.RED_CONCRETE.getDefaultState());
        // Giant Rooftop 3D Red Cross Beacon Emblem!
        fillFast(world, origin, 5, H, 1, 7, H + 2, 1, Blocks.WHITE_CONCRETE.getDefaultState());
        setFast(world, origin, 6, H + 1, 0, Blocks.RED_CONCRETE.getDefaultState());
        setFast(world, origin, 6, H + 2, 0, Blocks.RED_CONCRETE.getDefaultState());
        setFast(world, origin, 6, H, 0, Blocks.RED_CONCRETE.getDefaultState());
        setFast(world, origin, 5, H + 1, 0, Blocks.RED_CONCRETE.getDefaultState());
        setFast(world, origin, 7, H + 1, 0, Blocks.RED_CONCRETE.getDefaultState());

        setFast(world, origin, 4, H - 1, 5, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 8, H - 1, 5, Blocks.SEA_LANTERN.getDefaultState());
        DoctorEntity doc = MemeEntities.DOCTOR.create(world);
        if (doc != null) {
            doc.refreshPositionAndAngles(origin.getX() + 6.5, origin.getY() + 1.1, origin.getZ() + 6.5, 180f, 0f);
            world.spawnEntity(doc);
        }
    }

    public static void buildUndergroundShelter(ServerWorld world, BlockPos origin) {
        fillFast(world, origin, 0, -7, 0, 8, -2, 8, Blocks.STONE_BRICKS.getDefaultState());
        fillFast(world, origin, 1, -6, 1, 7, -3, 7, Blocks.AIR.getDefaultState());
        fillFast(world, origin, 1, -7, 1, 7, -7, 7, Blocks.POLISHED_ANDESITE.getDefaultState());
        setFast(world, origin, 2, -3, 4, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 6, -3, 4, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 4, -3, 6, Blocks.SEA_LANTERN.getDefaultState());
        setFast(world, origin, 1, -6, 6, MemeBlocks.CURSED_BENCH.getDefaultState());
        setFast(world, origin, 3, -6, 6, MemeBlocks.CURSED_BENCH.getDefaultState());
        setFast(world, origin, 6, -6, 6, MemeBlocks.GENERATOR_BLOCK.getDefaultState());
        setFast(world, origin, 6, -6, 2, MemeBlocks.COFFEE_MACHINE.getDefaultState());
        setFast(world, origin, 1, -6, 2, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(1, -6, 2), new ItemStack[]{
                new ItemStack(Items.BREAD, 4), new ItemStack(MemeItems.POWERBANK, 1), new ItemStack(MemeItems.UZ_TEA, 2)
        });
        fillFast(world, origin, 2, 1, 0, 6, 3, 2, Blocks.STONE_BRICKS.getDefaultState());
        fillFast(world, origin, 3, 1, 0, 5, 2, 2, Blocks.AIR.getDefaultState());
        setFast(world, origin, 3, 3, 0, MemeBlocks.SIGN_SHELTER.getDefaultState());
        setFast(world, origin, 4, 3, 0, MemeBlocks.SIGN_SHELTER.getDefaultState());
        setFast(world, origin, 5, 3, 0, MemeBlocks.SIGN_SHELTER.getDefaultState());
        BlockState stair = Blocks.STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH);
        for (int step = 0; step < 6; step++) {
            int sz = 1 + step;
            int sy = -step;
            fillFast(world, origin, 3, sy + 1, sz, 5, sy + 3, sz, Blocks.AIR.getDefaultState());
            for (int sx = 3; sx <= 5; sx++) setFast(world, origin, sx, sy, sz, stair);
            if (step % 2 == 0) setFast(world, origin, 2, sy + 1, sz, Blocks.LANTERN.getDefaultState());
        }
    }

    private static void cutBossLadderShaft(ServerWorld world, BlockPos topPos, Direction facing) {
        BlockPos backOffset = topPos.offset(facing.getOpposite());
        for (int dy = 0; dy >= -12; dy--) {
            world.setBlockState(backOffset.up(dy), Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), 2);
            world.setBlockState(topPos.up(dy), Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, facing), 2);
            if (dy == 0) world.setBlockState(topPos.up(1), Blocks.AIR.getDefaultState(), 2);
        }
    }

    private static void placeSecretStash(ServerWorld world, BlockPos pos, ItemStack[] loot) {
        world.setBlockState(pos, Blocks.CHEST.getDefaultState(), 2);
        fillChest(world, pos, loot);
    }

    private static void placeDoubleLamp(ServerWorld sw, BlockPos base) {
        sw.setBlockState(base, Blocks.COBBLESTONE_WALL.getDefaultState(), 2);
        sw.setBlockState(base.up(1), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(2), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(3), Blocks.IRON_BARS.getDefaultState(), 2);
        sw.setBlockState(base.up(4), Blocks.SEA_LANTERN.getDefaultState(), 2);
        sw.setBlockState(base.up(4).east(), Blocks.LANTERN.getDefaultState(), 2);
    }

    private static void spawnFriendlyNpc(ServerWorld world, BlockPos pos, String name) {
        BouncerEntity npc = MemeEntities.BOUNCER.create(world);
        if (npc == null) return;
        npc.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 180f, 0f);
        npc.setCustomName(Text.literal(name));
        npc.setCustomNameVisible(true);
        world.spawnEntity(npc);
    }

    private static void spawnHostileInspector(ServerWorld world, BlockPos pos, String name) {
        VindicatorEntity guard = EntityType.VINDICATOR.create(world);
        if (guard == null) return;
        guard.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 180f, 0f);
        guard.setCustomName(Text.literal(name));
        guard.setCustomNameVisible(true);
        guard.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        guard.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
        world.spawnEntity(guard);
    }

    private static void fillFast(ServerWorld world, BlockPos origin, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    world.setBlockState(origin.add(x, y, z), state, 2);
                }
            }
        }
    }

    private static void setFast(ServerWorld world, BlockPos origin, int x, int y, int z, BlockState state) {
        world.setBlockState(origin.add(x, y, z), state, 2);
    }

    private static void fillChest(ServerWorld world, BlockPos pos, ItemStack[] loot) {
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            for (int i = 0; i < loot.length && i < chest.size(); i++) {
                chest.setStack(i * 2, loot[i]);
            }
            chest.markDirty();
        }
    }
}
