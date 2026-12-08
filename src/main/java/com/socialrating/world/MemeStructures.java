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
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * GLOBAL RP METROPOLIS v6.0.0: "Місто Незламності" (62x54)
 * - 15 Branded City Buildings (including Apartment, Power Substation ТЕЦ-5, Black Market Alley, Armored PrivatBank Vault!)
 * - Full Underground Metro ("Хрещатик" <-> "Контрактова" Powered Rail Tunnel)
 * - 4 Dedicated Multi-Phase Boss Arenas with Interactive Boss Terminals!
 * - Rebalanced Survival/RP Chests (no free endgame handouts — earn ₴, work jobs, heist, craft & defeat bosses!)
 */
public final class MemeStructures {
    private static final Set<Long> VISITED_REGIONS = new HashSet<>();
    private static final Random RNG = new Random();

    private MemeStructures() {}

    public static void clearCache() {
        VISITED_REGIONS.clear();
    }

    public static void tryNaturalExploreSpawn(ServerPlayerEntity player) {
        if (player.getWorld().getRegistryKey() != World.OVERWORLD) return;
        ServerWorld sw = player.getServerWorld();

        int regionX = Math.floorDiv(player.getBlockX(), 320);
        int regionZ = Math.floorDiv(player.getBlockZ(), 320);
        if (Math.abs(regionX) <= 1 && Math.abs(regionZ) <= 1) return;

        long key = (((long) regionX) << 32) ^ (regionZ & 0xFFFFFFFFL);
        if (!VISITED_REGIONS.add(key)) return;
        if (RNG.nextInt(100) >= 45) return;

        int sx = player.getBlockX() + (RNG.nextBoolean() ? 40 : -40);
        int sz = player.getBlockZ() + (RNG.nextBoolean() ? 40 : -40);
        int sy = sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz);
        if (sy < 62 || sy > 130) return;

        BlockState below = sw.getBlockState(new BlockPos(sx, sy - 1, sz));
        if (!below.isOf(Blocks.GRASS_BLOCK) && !below.isOf(Blocks.SAND) && !below.isOf(Blocks.DIRT)) return;

        BlockPos origin = new BlockPos(sx, sy, sz);
        int pick = RNG.nextInt(3);
        if (pick == 0) {
            buildPrivatBank(sw, origin, false);
            player.sendMessage(Text.literal("§2§l[ПОБУДОВА] §fНеподалік відкрилося §aВідділення ПриватБанку§f! (X: " + sx + ", Z: " + sz + ")"), false);
        } else if (pick == 1) {
            buildTaxCheckpoint(sw, origin);
            player.sendMessage(Text.literal("§c§l[ПОБУДОВА] §fПопереду помічено §cБлокпост Податкової§f! (X: " + sx + ", Z: " + sz + ")"), false);
        } else {
            buildUndergroundCasino(sw, origin);
            player.sendMessage(Text.literal("§6§l[ПОБУДОВА] §fУ кущах світиться §6Казино «Лас-Дніпро»§f! (X: " + sx + ", Z: " + sz + ")"), false);
        }
    }

    // ------------------------------------------------------------------
    // 1. ВІДДІЛЕННЯ ПРИВАТБАНКУ + БРОНЬОВАНИЙ СЕЙФ (8x6x8)
    // ------------------------------------------------------------------
    public static void buildPrivatBank(ServerWorld world, BlockPos origin) {
        buildPrivatBank(world, origin, false);
    }

    public static void buildPrivatBank(ServerWorld world, BlockPos origin, boolean doorSouth) {
        int W = 8, H = 6, D = 8;
        prepareFoundation(world, origin, W, H, D, Blocks.SMOOTH_STONE.getDefaultState());

        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        fill(world, origin, 1, 0, 1, W - 2, 0, D - 2, Blocks.POLISHED_DIORITE.getDefaultState());
        fill(world, origin, 3, 0, 1, 4, 0, D - 2, Blocks.LIME_CONCRETE.getDefaultState());

        int doorZ = doorSouth ? (D - 1) : 0;
        int backZ = doorSouth ? 1 : (D - 2);

        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == doorZ && (x >= 2 && x <= 5) && y <= 3) {
                        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    } else if (y == 4 && z == doorZ && (x >= 1 && x <= 6)) {
                        set(world, origin, x, y, z, MemeBlocks.SIGN_PRIVAT.getDefaultState());
                    } else if ((z == doorZ || x == 0 || x == W - 1) && (y == 2 || y == 3) && x != 0 && x != W - 1) {
                        set(world, origin, x, y, z, Blocks.LIME_STAINED_GLASS.getDefaultState());
                    } else if (y == 4) {
                        set(world, origin, x, y, z, Blocks.LIME_CONCRETE.getDefaultState());
                    } else {
                        set(world, origin, x, y, z, Blocks.WHITE_CONCRETE.getDefaultState());
                    }
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.GREEN_CONCRETE.getDefaultState());
        set(world, origin, 2, 5, 4, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 5, 5, 4, Blocks.SEA_LANTERN.getDefaultState());

        set(world, origin, 1, 1, backZ, MemeBlocks.PRIVAT_ATM.getDefaultState());
        set(world, origin, 6, 1, backZ, MemeBlocks.PRIVAT_ATM.getDefaultState());
        // Armored Heistable Bank Vault right in the back center + Espresso Coffee Machine!
        set(world, origin, 3, 1, backZ, MemeBlocks.BANK_VAULT.getDefaultState());
        set(world, origin, 2, 1, backZ, MemeBlocks.COFFEE_MACHINE.getDefaultState());
        set(world, origin, 4, 1, backZ, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(4, 1, backZ), new ItemStack[]{
                new ItemStack(Items.EMERALD, 2),
                new ItemStack(MemeItems.PRIVAT_COFFEE, 2),
                new ItemStack(Items.IRON_INGOT, 4)
        });

        KolomoyskyEntity kolo = MemeEntities.KOLOMOYSKY.create(world);
        if (kolo != null) {
            kolo.refreshPositionAndAngles(origin.getX() + 4.0, origin.getY() + 1.1, origin.getZ() + 4.0, doorSouth ? 0f : 180f, 0f);
            world.spawnEntity(kolo);
        }

        PresidentBikeEntity bike = MemeEntities.PRESIDENT_BIKE.create(world);
        if (bike != null) {
            double bikeZ = doorSouth ? (origin.getZ() + D + 1.2) : (origin.getZ() - 1.5);
            bike.refreshPositionAndAngles(origin.getX() + 2.5, origin.getY() + 1.0, bikeZ, 90f, 0f);
            world.spawnEntity(bike);
        }
    }

    // ------------------------------------------------------------------
    // 2. БЛОКПОСТ ПОДАТКОВОЇ (7x5x6)
    // ------------------------------------------------------------------
    public static void buildTaxCheckpoint(ServerWorld world, BlockPos origin) {
        int W = 7, H = 5, D = 6;
        prepareFoundation(world, origin, W, H, D, Blocks.STONE_BRICKS.getDefaultState());
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.GRAY_CONCRETE.getDefaultState());
        for (int x = 0; x < W; x++) {
            set(world, origin, x, 0, 0, (x % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE).getDefaultState());
        }
        for (int y = 1; y <= 3; y++) {
            for (int x = 0; x <= 3; x++) {
                for (int z = 2; z <= 5; z++) {
                    boolean edge = (x == 0 || x == 3 || z == 2 || z == 5);
                    if (!edge) continue;
                    if (z == 2 && x == 2 && y <= 2) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 2 && (z == 2 || x == 3)) set(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else set(world, origin, x, y, z, Blocks.STONE_BRICKS.getDefaultState());
                }
            }
        }
        fill(world, origin, 0, 4, 2, 3, 4, 5, Blocks.DARK_OAK_SLAB.getDefaultState());
        set(world, origin, 1, 3, 3, Blocks.LANTERN.getDefaultState());
        set(world, origin, 5, 1, 2, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 5, 2, 2, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 5, 3, 2, MemeBlocks.RADAR_CAMERA.getDefaultState());
        set(world, origin, 1, 1, 4, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(1, 1, 4), new ItemStack[]{
                new ItemStack(Items.EMERALD, 3),
                new ItemStack(MemeItems.SANITY_PILL, 1),
                new ItemStack(Items.IRON_SWORD, 1)
        });
        spawnHostileInspector(world, origin.add(4, 1, 4), "§c§lПодатковий Інспектор");
    }

    // ------------------------------------------------------------------
    // 3. ПІДПІЛЬНЕ КАЗИНО «ЛАС-ДНІПРО 777» (9x6x8) + LADDER TO BOSS II VAULT!
    // ------------------------------------------------------------------
    public static void buildUndergroundCasino(ServerWorld world, BlockPos origin) {
        int W = 9, H = 6, D = 8;
        prepareFoundation(world, origin, W, H, D, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        fill(world, origin, 1, 0, 1, W - 2, 0, D - 2, Blocks.RED_WOOL.getDefaultState());
        fill(world, origin, 3, 0, 1, 5, 0, D - 2, Blocks.GOLD_BLOCK.getDefaultState());

        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == 0 && (x >= 3 && x <= 5) && y <= 3) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if ((x == 0 || x == W - 1) && (z == 0 || z == D - 1)) set(world, origin, x, y, z, Blocks.GOLD_BLOCK.getDefaultState());
                    else if (y == 4 && z == 0 && (x >= 2 && x <= 6)) set(world, origin, x, y, z, MemeBlocks.SIGN_CASINO.getDefaultState());
                    else if (y == 2 || y == 3) set(world, origin, x, y, z, Blocks.PURPLE_STAINED_GLASS.getDefaultState());
                    else set(world, origin, x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        set(world, origin, 2, 5, 3, Blocks.GLOWSTONE.getDefaultState());
        set(world, origin, 6, 5, 3, Blocks.GLOWSTONE.getDefaultState());
        set(world, origin, 4, 5, 5, Blocks.GLOWSTONE.getDefaultState());

        set(world, origin, 2, 1, 6, MemeBlocks.SLOT_MACHINE.getDefaultState());
        set(world, origin, 4, 1, 6, MemeBlocks.SLOT_MACHINE.getDefaultState());
        set(world, origin, 6, 1, 6, MemeBlocks.SLOT_MACHINE.getDefaultState());
        set(world, origin, 1, 1, 3, MemeBlocks.PRIVAT_ATM.getDefaultState());
        set(world, origin, 7, 1, 3, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(7, 1, 3), new ItemStack[]{
                new ItemStack(Items.GOLD_INGOT, 4),
                new ItemStack(Items.EMERALD, 3),
                new ItemStack(MemeItems.ENERGY_DRINK, 1)
        });
        spawnFriendlyNpc(world, origin.add(2, 1, 2), "§5§lОхоронець Казино «777»");
    }

    // ------------------------------------------------------------------
    // 4. ПЕЧЕРСЬКИЙ СУД (9x6x11)
    // ------------------------------------------------------------------
    public static void buildPecherskCourt(ServerWorld world, BlockPos origin) {
        int W = 9, H = 6, D = 11;
        prepareFoundation(world, origin, W, H, D, Blocks.QUARTZ_BLOCK.getDefaultState());
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.SMOOTH_QUARTZ.getDefaultState());
        fill(world, origin, 3, 0, 1, 5, 0, 8, Blocks.BLUE_WOOL.getDefaultState());

        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == 0 && (x >= 3 && x <= 5) && y <= 3) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && z == 0 && (x >= 2 && x <= 6)) set(world, origin, x, y, z, MemeBlocks.SIGN_COURT.getDefaultState());
                    else if (y == 2 && (x == 0 || x == W - 1) && z >= 2 && z <= 8) set(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else set(world, origin, x, y, z, Blocks.QUARTZ_BRICKS.getDefaultState());
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.DARK_OAK_PLANKS.getDefaultState());
        set(world, origin, 4, 5, 4, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 2, 5, 7, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 6, 5, 7, Blocks.SEA_LANTERN.getDefaultState());

        fill(world, origin, 3, 2, 10, 5, 3, 10, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());
        fill(world, origin, 3, 1, 6, 5, 1, 6, Blocks.DARK_OAK_PLANKS.getDefaultState());

        for (int y = 1; y <= 3; y++) {
            set(world, origin, 2, y, 6, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, 2, y, 7, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, 2, y, 8, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, 2, y, 9, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, 1, y, 6, Blocks.IRON_BARS.getDefaultState());
        }

        VillagerEntity judge = EntityType.VILLAGER.create(world);
        if (judge != null) {
            judge.refreshPositionAndAngles(origin.getX() + 4.5, origin.getY() + 1.1, origin.getZ() + 8.0, 180f, 0f);
            judge.setCustomName(Text.literal("§6§lСуддя Печерського Суду"));
            judge.setCustomNameVisible(true);
            world.spawnEntity(judge);
        }
    }

    // ------------------------------------------------------------------
    // 5. UNDERGROUND BOSS ARENAS (11x6x11) with Boss Terminal & Exit Teleporter!
    // ------------------------------------------------------------------
    public static void buildMetro2BossBunker(ServerWorld world, BlockPos origin) {
        buildBossArenaRoom(world, origin, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), Blocks.RED_CONCRETE.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState());
    }

    private static void buildBossArenaRoom(ServerWorld world, BlockPos origin, BlockState wall, BlockState floor, BlockState center) {
        int W = 11, H = 6, D = 11;
        fill(world, origin, 0, 0, 0, W - 1, H, D - 1, wall);
        fill(world, origin, 1, 1, 1, W - 2, H - 1, D - 2, Blocks.AIR.getDefaultState());
        fill(world, origin, 1, 0, 1, W - 2, 0, D - 2, floor);
        fill(world, origin, 3, 0, 3, W - 4, 0, D - 4, center);
        set(world, origin, 5, H, 5, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 2, H, 2, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 8, H, 8, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 2, H, 8, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 8, H, 2, Blocks.SEA_LANTERN.getDefaultState());
        // Interactive Boss Terminal in center-north + Express Exit Teleporter!
        set(world, origin, 5, 1, 4, MemeBlocks.BOSS_TERMINAL.getDefaultState());
        set(world, origin, 5, 1, 1, MemeBlocks.METRO_TELEPORTER.getDefaultState());
    }

    // ------------------------------------------------------------------
    // 6. NEW v6.0.0 BUILDINGS: PLAYER APARTMENT, POWER SUBSTATION ТЕЦ-5, BLACK MARKET!
    // ------------------------------------------------------------------
    private static void buildPlayerApartment(ServerWorld world, BlockPos origin) {
        int W = 8, H = 5, D = 7;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.OAK_PLANKS.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == D - 1 && (x == 3 || x == 4) && y <= 2) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && z == D - 1 && x >= 2 && x <= 5) set(world, origin, x, y, z, MemeBlocks.SIGN_HOME.getDefaultState());
                    else if (y == 2 && (x == 1 || x == 6 || z == 0)) set(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else set(world, origin, x, y, z, Blocks.BRICKS.getDefaultState());
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.STONE_BRICK_SLAB.getDefaultState());
        set(world, origin, 4, 4, 3, Blocks.LANTERN.getDefaultState());
        set(world, origin, 1, 1, 1, Blocks.CRAFTING_TABLE.getDefaultState());
        set(world, origin, 2, 1, 1, Blocks.FURNACE.getDefaultState());
        set(world, origin, 3, 1, 1, MemeBlocks.COFFEE_MACHINE.getDefaultState());
        set(world, origin, 6, 1, 1, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(6, 1, 1), new ItemStack[]{
                new ItemStack(Items.BREAD, 4),
                new ItemStack(MemeItems.BOSS_COMPASS, 1),
                new ItemStack(Items.STONE_SWORD, 1),
                new ItemStack(Items.SHIELD, 1)
        });
        // Secret hidden floorboard stash under the Apartment carpet!
        set(world, origin, 1, -1, 4, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(1, -1, 4), new ItemStack[]{
                new ItemStack(MemeItems.GRANDMA_COMPOTE, 2),
                new ItemStack(MemeItems.SOVIET_CARPET, 1)
        });
        set(world, origin, 1, 1, 4, Blocks.RED_WOOL.getDefaultState());
        set(world, origin, 1, 1, 5, Blocks.WHITE_WOOL.getDefaultState());
    }

    private static void buildPowerSubstationTec5(ServerWorld world, BlockPos origin) {
        int W = 11, D = 10;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.GRAY_CONCRETE.getDefaultState());
        fill(world, origin, 2, 0, 2, W - 3, 0, D - 3, Blocks.COPPER_BLOCK.getDefaultState());
        // Electrified perimeter fence with south entrance
        for (int x = 0; x < W; x++) {
            for (int z = 0; z < D; z++) {
                boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                if (!edge) continue;
                if (z == D - 1 && x >= 4 && x <= 6) continue;
                set(world, origin, x, 1, z, Blocks.IRON_BARS.getDefaultState());
                set(world, origin, x, 2, z, Blocks.IRON_BARS.getDefaultState());
            }
        }
        // Entrance archway with glowing ТЕЦ-5 signs!
        for (int x = 3; x <= 7; x++) {
            set(world, origin, x, 3, D - 1, MemeBlocks.SIGN_TEC5.getDefaultState());
        }
        set(world, origin, 3, 1, D - 1, Blocks.IRON_BLOCK.getDefaultState());
        set(world, origin, 3, 2, D - 1, Blocks.IRON_BLOCK.getDefaultState());
        set(world, origin, 7, 1, D - 1, Blocks.IRON_BLOCK.getDefaultState());
        set(world, origin, 7, 2, D - 1, Blocks.IRON_BLOCK.getDefaultState());
        // 4 High-Voltage Transformer Coils
        int[][] coils = {{2, 2}, {8, 2}, {2, 7}, {8, 7}};
        for (int[] c : coils) {
            set(world, origin, c[0], 1, c[1], Blocks.COPPER_BLOCK.getDefaultState());
            set(world, origin, c[0], 2, c[1], Blocks.SEA_LANTERN.getDefaultState());
            set(world, origin, c[0], 3, c[1], Blocks.LIGHTNING_ROD.getDefaultState());
        }
        // Boss III Terminal right in the center!
        set(world, origin, 5, 1, 4, MemeBlocks.BOSS_TERMINAL.getDefaultState());
        set(world, origin, 5, 1, 8, MemeBlocks.GENERATOR_BLOCK.getDefaultState());
    }

    private static void buildBlackMarketAlley(ServerWorld world, BlockPos origin) {
        int W = 7, D = 7;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.DEEPSLATE_TILES.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == 0 && x >= 2 && x <= 4 && y <= 2) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 3 && z == 0 && x >= 1 && x <= 5) set(world, origin, x, y, z, MemeBlocks.SIGN_BLACKMARKET.getDefaultState());
                    else set(world, origin, x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.BLACKSTONE.getDefaultState());
        set(world, origin, 3, 4, 3, Blocks.SOUL_LANTERN.getDefaultState());
        set(world, origin, 1, 1, 5, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(1, 1, 5), new ItemStack[]{
                new ItemStack(MemeItems.MICRO_LOAN, 1),
                new ItemStack(MemeItems.ENERGY_DRINK, 2)
        });
        spawnFriendlyNpc(world, origin.add(3, 1, 3), "§8§lБарига «Тінь» (Чорний Ринок)");
    }

    // ------------------------------------------------------------------
    // 7. МЕГА-МІСТО НЕЗЛАМНОСТІ v6.0 (62x54) + UNDERGROUND METRO + 4 BOSS ARENAS + SECRET!
    // ------------------------------------------------------------------
    public static void buildUkrainianCity(ServerWorld world, BlockPos origin) {
        int CW = 62, CD = 54;
        for (int x = 0; x < CW; x++) {
            for (int z = 0; z < CD; z++) {
                for (int y = 1; y <= 11; y++) {
                    set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                }
                for (int dy = -1; dy >= -5; dy--) {
                    BlockPos p = origin.add(x, dy, z);
                    if (world.getBlockState(p).isAir() || world.getBlockState(p).isLiquid()) {
                        world.setBlockState(p, Blocks.STONE.getDefaultState(), 3);
                    }
                }
                boolean roadH = (z >= 23 && z <= 28);
                boolean roadV = (x >= 27 && x <= 32);
                boolean park = (z >= 2 && z <= 10 && x >= 11 && x <= 42);
                if (roadH || roadV) {
                    boolean zebraH = roadH && (x == 25 || x == 26 || x == 33 || x == 34) && (z % 2 == 0);
                    boolean zebraV = roadV && (z == 21 || z == 22 || z == 29 || z == 30) && (x % 2 == 0);
                    boolean dashH = roadH && !roadV && (z == 25 || z == 26) && (x % 4 < 2);
                    boolean dashV = roadV && !roadH && (x == 29 || x == 30) && (z % 4 < 2);
                    set(world, origin, x, 0, z, (zebraH || zebraV || dashH || dashV ? Blocks.WHITE_CONCRETE : Blocks.GRAY_CONCRETE).getDefaultState());
                } else if (park) {
                    set(world, origin, x, 0, z, Blocks.GRASS_BLOCK.getDefaultState());
                } else {
                    set(world, origin, x, 0, z, Blocks.SMOOTH_STONE.getDefaultState());
                }
            }
        }

        // Central Plaza Monument: Fountain + Flagpole + Пункт Незламності
        fill(world, origin, 27, 0, 23, 32, 0, 28, Blocks.SMOOTH_QUARTZ.getDefaultState());
        fill(world, origin, 28, 1, 24, 29, 1, 25, Blocks.WATER.getDefaultState());
        for (int y = 1; y <= 11; y++) {
            set(world, origin, 28, y, 24, Blocks.IRON_BARS.getDefaultState());
        }
        fill(world, origin, 29, 9, 24, 31, 10, 24, MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState());
        set(world, origin, 26, 1, 22, MemeBlocks.GENERATOR_BLOCK.getDefaultState());
        set(world, origin, 26, 2, 22, Blocks.LANTERN.getDefaultState());

        // Secret Hidden Chamber underneath Central Plaza Fountain!
        fill(world, origin, 26, -5, 22, 31, -2, 27, Blocks.QUARTZ_BRICKS.getDefaultState());
        fill(world, origin, 27, -4, 23, 30, -2, 26, Blocks.AIR.getDefaultState());
        set(world, origin, 28, -2, 24, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 29, -4, 25, Blocks.CHEST.getDefaultState());
        ItemStack secretDiamond = new ItemStack(Items.DIAMOND, 3);
        secretDiamond.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§b§lТаємний Скарб Фонтану"));
        fillChest(world, origin.add(29, -4, 25), new ItemStack[]{
                secretDiamond,
                new ItemStack(MemeItems.BANDURA, 1),
                new ItemStack(Items.GOLDEN_APPLE, 2)
        });

        // Streetlamps, Park Trees & Radar Camera
        int[][] lamps = {{5, 22}, {16, 22}, {35, 22}, {48, 22}, {58, 22}, {5, 29}, {16, 29}, {35, 29}, {48, 29}, {58, 29}};
        for (int[] lp : lamps) {
            set(world, origin, lp[0], 1, lp[1], Blocks.COBBLESTONE_WALL.getDefaultState());
            set(world, origin, lp[0], 2, lp[1], Blocks.IRON_BARS.getDefaultState());
            set(world, origin, lp[0], 3, lp[1], Blocks.IRON_BARS.getDefaultState());
            set(world, origin, lp[0], 4, lp[1], Blocks.SEA_LANTERN.getDefaultState());
        }
        set(world, origin, 13, 1, 22, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 13, 2, 22, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 13, 3, 22, MemeBlocks.RADAR_CAMERA.getDefaultState());

        for (int tx : new int[]{16, 26, 36}) {
            buildCityTree(world, origin.add(tx, 1, 5));
        }

        // ================= UNDERGROUND METRO + 3 UNDERGROUND BOSS ARENAS FIRST! =================
        buildUndergroundMetroNetwork(world, origin);
        // Boss II Underground Arena directly under Casino (x=10, y=-12, z=30)
        buildBossArenaRoom(world, origin.add(10, -12, 30), Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), Blocks.PURPLE_CONCRETE.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState());
        // Boss IV FINAL BOSS Arena directly under Pechersk Court (x=34, y=-12, z=31)
        buildBossArenaRoom(world, origin.add(34, -12, 31), Blocks.QUARTZ_BRICKS.getDefaultState(), Blocks.BLUE_CONCRETE.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState());

        // ================= NEW v6.0.0 NORTH PARK & ALLEY BUILDINGS =================
        buildPlayerApartment(world, origin.add(2, 0, 2));
        buildPowerSubstationTec5(world, origin.add(44, 0, 1));
        buildBlackMarketAlley(world, origin.add(2, 0, 40));

        // ================= NORTH AVENUE (6 Buildings, doors facing SOUTH) =================
        buildPrivatBank(world, origin.add(2, 0, 14), true);
        buildBrandedShop(world, origin.add(11, 0, 15), true,
                Blocks.BLUE_CONCRETE.getDefaultState(), Blocks.RED_CONCRETE.getDefaultState(),
                MemeBlocks.SIGN_ATB.getDefaultState(), "§9§lКасир АТБ",
                new ItemStack[]{
                        new ItemStack(Items.BREAD, 4),
                        new ItemStack(Items.APPLE, 4),
                        new ItemStack(MemeItems.ENERGY_DRINK, 1)
                });
        buildMetroPavilion(world, origin.add(19, 0, 14), true, "§2§lОхоронець Метро «Хрещатик»");
        buildBrandedShop(world, origin.add(34, 0, 15), true,
                Blocks.BLACK_CONCRETE.getDefaultState(), Blocks.WHITE_CONCRETE.getDefaultState(),
                MemeBlocks.SIGN_DIIA.getDefaultState(), "§f§lКонсультант «Дія»",
                new ItemStack[]{
                        new ItemStack(MemeItems.METRO_TOKEN, 2),
                        new ItemStack(MemeItems.BOSS_COMPASS, 1)
                });
        buildBrandedShop(world, origin.add(42, 0, 15), true,
                Blocks.RED_CONCRETE.getDefaultState(), Blocks.WHITE_CONCRETE.getDefaultState(),
                MemeBlocks.SIGN_NOVA_POSHTA.getDefaultState(), "§c§lОператор Нова Пошта",
                new ItemStack[]{
                        new ItemStack(MemeItems.NOVA_POSHTA_BOX, 1),
                        new ItemStack(Items.EMERALD, 1)
                });
        buildBrandedShop(world, origin.add(50, 0, 15), true,
                Blocks.ORANGE_CONCRETE.getDefaultState(), Blocks.YELLOW_CONCRETE.getDefaultState(),
                MemeBlocks.SIGN_SHAURMA.getDefaultState(), "§6§lАшот — Шаурма 24/7",
                new ItemStack[]{
                        new ItemStack(MemeItems.STATION_SHAWARMA, 2),
                        new ItemStack(MemeItems.BORSCHT_BOWL, 1)
                });

        // ================= SOUTH AVENUE (6 Buildings, doors facing NORTH) =================
        buildVlkClinic(world, origin.add(2, 0, 30));
        buildUndergroundCasino(world, origin.add(10, 0, 30));
        // Ladder inside Casino (x=11, z=36) leading down into Boss II Vault!
        cutBossLadderShaft(world, origin.add(11, 0, 36), Direction.NORTH);

        buildMetroPavilion(world, origin.add(20, 0, 30), false, "§2§lОхоронець Метро «Контрактова»");
        buildPecherskCourt(world, origin.add(34, 0, 30));
        // Secret Ladder inside Courtroom corner (x=41, z=38) leading down to Boss IV FINAL BUNKER!
        cutBossLadderShaft(world, origin.add(41, 0, 38), Direction.NORTH);

        buildBrandedShop(world, origin.add(44, 0, 30), false,
                Blocks.BLUE_CONCRETE.getDefaultState(), Blocks.LIGHT_BLUE_CONCRETE.getDefaultState(),
                MemeBlocks.SIGN_UZ.getDefaultState(), "§9§lПровідниця УЗ",
                new ItemStack[]{
                        new ItemStack(MemeItems.UZ_TEA, 2),
                        new ItemStack(Items.COOKED_BEEF, 3)
                });
        buildBrandedShop(world, origin.add(52, 0, 30), false,
                Blocks.QUARTZ_BRICKS.getDefaultState(), Blocks.GOLD_BLOCK.getDefaultState(),
                MemeBlocks.UKRAINE_FLAG_BLOCK.getDefaultState(), "§e§lСекретар Офісу Президента",
                new ItemStack[]{
                        new ItemStack(MemeItems.BOSS_COMPASS, 1),
                        new ItemStack(Items.EMERALD, 2)
                });

        // Save City & Metro Anchors!
        SocialRatingManager.setCityAnchors(
                origin,
                origin.add(21, -11, 14),
                origin.add(21, -11, 44),
                origin.add(11, -12, 25)
        );

        // City Street Patrols (TCK + Police)
        TckOfficerEntity tck = MemeEntities.TCK_OFFICER.create(world);
        if (tck != null) {
            tck.refreshPositionAndAngles(origin.getX() + 31.5, origin.getY() + 1.1, origin.getZ() + 27.5, 0f, 0f);
            world.spawnEntity(tck);
        }
        PoliceEntity cop = MemeEntities.POLICE.create(world);
        if (cop != null) {
            cop.refreshPositionAndAngles(origin.getX() + 24.5, origin.getY() + 1.1, origin.getZ() + 25.5, 90f, 0f);
            world.spawnEntity(cop);
        }

        // ================= v6.5.0 MYSTERY INTERACTIVE BLOCKS & HIDDEN EASTER EGG STASHES! =================
        // Interactive Mystery Blocks across the City
        set(world, origin, 33, 1, 22, MemeBlocks.MYSTERY_VENDING.getDefaultState());
        set(world, origin, 21, -11, 16, MemeBlocks.MYSTERY_VENDING.getDefaultState());
        set(world, origin, 34, 1, 22, MemeBlocks.WISH_BOX.getDefaultState());
        set(world, origin, 25, 1, 29, MemeBlocks.WISH_BOX.getDefaultState());
        set(world, origin, 21, 1, 8, MemeBlocks.CURSED_BENCH.getDefaultState());
        set(world, origin, 31, 1, 8, MemeBlocks.CURSED_BENCH.getDefaultState());
        set(world, origin, 10, 1, 8, MemeBlocks.CURSED_BENCH.getDefaultState());
        // Disco Floor Tiles in Casino & Plaza corner!
        fill(world, origin, 13, 0, 32, 15, 0, 34, MemeBlocks.DISCO_FLOOR.getDefaultState());
        fill(world, origin, 30, 0, 26, 31, 0, 27, MemeBlocks.DISCO_FLOOR.getDefaultState());
        // Secret Trap Manholes on side streets!
        set(world, origin, 9, 0, 24, MemeBlocks.TRAP_MANHOLE.getDefaultState());
        set(world, origin, 41, 0, 27, MemeBlocks.TRAP_MANHOLE.getDefaultState());
        set(world, origin, 28, 0, 39, MemeBlocks.TRAP_MANHOLE.getDefaultState());

        // 10 Hidden Secret Rooftop / Alley / Tree / Tunnel Stash Chests across the City!
        placeSecretStash(world, origin.add(14, 6, 18), new ItemStack[]{
                new ItemStack(MemeItems.SALO_CHOCOLATE, 2), new ItemStack(MemeItems.INVISIBLE_ATB_CLOAK, 1)
        });
        placeSecretStash(world, origin.add(47, 6, 33), new ItemStack[]{
                new ItemStack(MemeItems.KYIV_CAKE, 2), new ItemStack(MemeItems.NOKIA_3310, 1)
        });
        placeSecretStash(world, origin.add(53, 6, 18), new ItemStack[]{
                new ItemStack(MemeItems.BORSCHT_GRENADE, 3), new ItemStack(MemeItems.GOLDEN_SEEDS, 1)
        });
        placeSecretStash(world, origin.add(5, 6, 33), new ItemStack[]{
                new ItemStack(MemeItems.CURSED_COUPON, 1), new ItemStack(MemeItems.QUANTUM_DUMPLING, 2)
        });
        placeSecretStash(world, origin.add(26, 5, 5), new ItemStack[]{
                new ItemStack(MemeItems.PIGEON_WHISTLE, 1), new ItemStack(MemeItems.JBL_SPEAKER, 1)
        });
        placeSecretStash(world, origin.add(14, 6, 34), new ItemStack[]{
                new ItemStack(MemeItems.UNO_REVERSE, 1), new ItemStack(MemeItems.LUCKY_HRIVNIA, 1)
        });
        placeSecretStash(world, origin.add(55, 6, 33), new ItemStack[]{
                new ItemStack(MemeItems.VYSHYVANKA_AMULET, 1), new ItemStack(MemeItems.DEPUTY_BRIEFCASE, 1)
        });
        placeSecretStash(world, origin.add(24, -11, 28), new ItemStack[]{
                new ItemStack(MemeItems.SUSPICIOUS_USB, 2), new ItemStack(MemeItems.LUCKY_HRIVNIA, 1)
        });
        placeSecretStash(world, origin.add(11, 1, 22), new ItemStack[]{
                new ItemStack(MemeItems.TRAFFIC_CONE, 1)
        });
        placeSecretStash(world, origin.add(19, -11, 33), new ItemStack[]{
                new ItemStack(MemeItems.QUANTUM_DUMPLING, 2), new ItemStack(MemeItems.SUSPICIOUS_USB, 1)
        });
    }

    private static void placeSecretStash(ServerWorld world, BlockPos pos, ItemStack[] loot) {
        world.setBlockState(pos, Blocks.CHEST.getDefaultState(), 3);
        fillChest(world, pos, loot);
    }

    private static void cutBossLadderShaft(ServerWorld world, BlockPos topPos, Direction facing) {
        BlockPos backOffset = topPos.offset(facing.getOpposite());
        for (int dy = 0; dy >= -11; dy--) {
            world.setBlockState(backOffset.up(dy), Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), 3);
            world.setBlockState(topPos.up(dy), Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, facing), 3);
            if (dy == 0) {
                world.setBlockState(topPos.up(1), Blocks.AIR.getDefaultState(), 3);
            }
        }
    }

    private static void buildMetroPavilion(ServerWorld world, BlockPos origin, boolean doorSouth, String guardName) {
        int W = 7, H = 5, D = 8;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.POLISHED_GRANITE.getDefaultState());
        int doorZ = doorSouth ? (D - 1) : 0;

        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == doorZ && (x >= 2 && x <= 4) && y <= 3) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && z == doorZ && (x >= 1 && x <= 5)) set(world, origin, x, y, z, MemeBlocks.SIGN_METRO.getDefaultState());
                    else if (y == 2 || y == 3) set(world, origin, x, y, z, Blocks.LIGHT_GRAY_STAINED_GLASS.getDefaultState());
                    else set(world, origin, x, y, z, Blocks.GREEN_CONCRETE.getDefaultState());
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.GREEN_CONCRETE.getDefaultState());
        set(world, origin, 3, 5, 4, Blocks.SEA_LANTERN.getDefaultState());

        int turnstileZ = doorSouth ? 4 : 3;
        set(world, origin, 1, 1, turnstileZ, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 2, 1, turnstileZ, MemeBlocks.METRO_TURNSTILE.getDefaultState());
        set(world, origin, 3, 1, turnstileZ, MemeBlocks.METRO_TURNSTILE.getDefaultState());
        set(world, origin, 4, 1, turnstileZ, MemeBlocks.METRO_TURNSTILE.getDefaultState());
        set(world, origin, 5, 1, turnstileZ, Blocks.IRON_BARS.getDefaultState());

        int shaftZ = doorSouth ? 1 : 6;
        int wallZ = doorSouth ? 0 : 7;
        Direction ladderFacing = doorSouth ? Direction.SOUTH : Direction.NORTH;
        for (int dy = 0; dy >= -11; dy--) {
            fill(world, origin, 2, dy, shaftZ, 4, dy, shaftZ, Blocks.AIR.getDefaultState());
            set(world, origin, 3, dy, wallZ, Blocks.QUARTZ_BRICKS.getDefaultState());
            set(world, origin, 3, dy, shaftZ, Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, ladderFacing));
            if (dy % 3 == 0) set(world, origin, 1, dy, shaftZ, Blocks.SEA_LANTERN.getDefaultState());
        }

        spawnFriendlyNpc(world, origin.add(5, 1, doorSouth ? 5 : 2), guardName);
    }

    private static void buildUndergroundMetroNetwork(ServerWorld world, BlockPos cityOrigin) {
        fill(world, cityOrigin, 17, -13, 9, 27, -6, 19, Blocks.QUARTZ_BRICKS.getDefaultState());
        fill(world, cityOrigin, 18, -11, 10, 26, -7, 18, Blocks.AIR.getDefaultState());
        fill(world, cityOrigin, 18, -12, 10, 26, -12, 18, Blocks.POLISHED_GRANITE.getDefaultState());
        set(world, cityOrigin, 22, -7, 14, Blocks.SEA_LANTERN.getDefaultState());
        set(world, cityOrigin, 19, -7, 14, Blocks.SEA_LANTERN.getDefaultState());
        set(world, cityOrigin, 25, -7, 14, Blocks.SEA_LANTERN.getDefaultState());
        set(world, cityOrigin, 20, -11, 13, MemeBlocks.METRO_TELEPORTER.getDefaultState());
        set(world, cityOrigin, 19, -11, 13, MemeBlocks.SIGN_METRO.getDefaultState());

        fill(world, cityOrigin, 17, -13, 34, 27, -6, 47, Blocks.QUARTZ_BRICKS.getDefaultState());
        fill(world, cityOrigin, 18, -11, 35, 26, -7, 46, Blocks.AIR.getDefaultState());
        fill(world, cityOrigin, 18, -12, 35, 26, -12, 46, Blocks.POLISHED_GRANITE.getDefaultState());
        set(world, cityOrigin, 22, -7, 41, Blocks.SEA_LANTERN.getDefaultState());
        set(world, cityOrigin, 19, -7, 41, Blocks.SEA_LANTERN.getDefaultState());
        set(world, cityOrigin, 25, -7, 41, Blocks.SEA_LANTERN.getDefaultState());
        set(world, cityOrigin, 20, -11, 43, MemeBlocks.METRO_TELEPORTER.getDefaultState());
        set(world, cityOrigin, 19, -11, 43, MemeBlocks.SIGN_METRO.getDefaultState());

        fill(world, cityOrigin, 21, -13, 18, 26, -7, 38, Blocks.STONE_BRICKS.getDefaultState());
        fill(world, cityOrigin, 22, -11, 18, 25, -8, 38, Blocks.AIR.getDefaultState());
        for (int z = 14; z <= 43; z++) {
            set(world, cityOrigin, 23, -12, z, (z % 4 == 0 ? Blocks.REDSTONE_BLOCK : Blocks.SMOOTH_STONE).getDefaultState());
            set(world, cityOrigin, 23, -11, z, Blocks.POWERED_RAIL.getDefaultState());
            if (z % 5 == 0) {
                set(world, cityOrigin, 23, -7, z, Blocks.SEA_LANTERN.getDefaultState());
            }
        }
        MinecartEntity train = EntityType.MINECART.create(world);
        if (train != null) {
            train.refreshPositionAndAngles(cityOrigin.getX() + 23.5, cityOrigin.getY() - 10.8, cityOrigin.getZ() + 15.5, 0f, 0f);
            world.spawnEntity(train);
        }

        buildMetro2BossBunker(world, cityOrigin.add(11, -12, 25));
    }

    private static void buildBrandedShop(ServerWorld world, BlockPos origin, boolean doorSouth, BlockState mainCol, BlockState trimCol, BlockState logoBlock, String npcName, ItemStack[] loot) {
        int W = 7, H = 5, D = 7;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        int doorZ = doorSouth ? (D - 1) : 0;
        int chestZ = doorSouth ? 1 : (D - 2);

        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    boolean isFront = (z == doorZ);
                    if (isFront && (x >= 2 && x <= 4) && y <= 3) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && isFront && (x >= 1 && x <= 5)) set(world, origin, x, y, z, logoBlock);
                    else if (y == 4) set(world, origin, x, y, z, trimCol);
                    else if ((y == 2 || y == 3) && isFront) set(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    else set(world, origin, x, y, z, mainCol);
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, trimCol);
        set(world, origin, 3, 5, 3, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 3, 1, chestZ, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(3, 1, chestZ), loot);
        spawnFriendlyNpc(world, origin.add(3, 1, 3), npcName);
    }

    private static void buildVlkClinic(ServerWorld world, BlockPos origin) {
        int W = 7, H = 5, D = 7;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == 0 && (x >= 2 && x <= 4) && y <= 3) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    else if (y == 4 && z == 0 && (x >= 1 && x <= 5)) set(world, origin, x, y, z, MemeBlocks.SIGN_VLK.getDefaultState());
                    else set(world, origin, x, y, z, Blocks.WHITE_CONCRETE.getDefaultState());
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.RED_CONCRETE.getDefaultState());
        set(world, origin, 3, 5, 3, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 2, 1, 5, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(2, 1, 5), new ItemStack[]{
                new ItemStack(MemeItems.SANITY_PILL, 1),
                new ItemStack(Items.GOLDEN_APPLE, 1)
        });
        DoctorEntity doc = MemeEntities.DOCTOR.create(world);
        if (doc != null) {
            doc.refreshPositionAndAngles(origin.getX() + 3.5, origin.getY() + 1.1, origin.getZ() + 3.8, 180f, 0f);
            world.spawnEntity(doc);
        }
    }

    private static void buildCityTree(ServerWorld world, BlockPos base) {
        for (int y = 0; y < 4; y++) world.setBlockState(base.up(y), Blocks.OAK_LOG.getDefaultState(), 3);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 3; dy <= 5; dy++) {
                    if (dy == 5 && Math.abs(dx) == 1 && Math.abs(dz) == 1) continue;
                    world.setBlockState(base.add(dx, dy, dz), Blocks.OAK_LEAVES.getDefaultState(), 3);
                }
            }
        }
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

    private static void prepareFoundation(ServerWorld world, BlockPos origin, int W, int H, int D, BlockState baseBlock) {
        for (int x = -1; x <= W; x++) {
            for (int z = -1; z <= D; z++) {
                for (int y = 1; y <= H + 1; y++) set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                for (int dy = -1; dy >= -4; dy--) {
                    BlockPos p = origin.add(x, dy, z);
                    if (world.getBlockState(p).isAir() || world.getBlockState(p).isLiquid()) {
                        world.setBlockState(p, baseBlock, 3);
                    }
                }
            }
        }
    }

    private static void fill(ServerWorld world, BlockPos origin, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    world.setBlockState(origin.add(x, y, z), state, 3);
                }
            }
        }
    }

    private static void set(ServerWorld world, BlockPos origin, int x, int y, int z, BlockState state) {
        world.setBlockState(origin.add(x, y, z), state, 3);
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
