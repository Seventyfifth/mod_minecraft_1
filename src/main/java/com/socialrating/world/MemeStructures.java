package com.socialrating.world;

import com.socialrating.SocialRatingManager;
import com.socialrating.block.MemeBlocks;
import com.socialrating.entity.DoctorEntity;
import com.socialrating.entity.KolomoyskyEntity;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PoliceEntity;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.entity.TckOfficerEntity;
import com.socialrating.item.MemeItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Builds 3 hilarious, fully furnished meme structures with NPCs, interactive custom blocks, and loot chests:
 * 1. Відділення ПриватБанку (Kolomoysky inside + 2 ATMs + parked Bicycle outside!)
 * 2. Блокпост Податкової Інспекції (Radar Camera speed-trap + 2 Inspectors + confiscated loot chest)
 * 3. Підпільне Казино «Лас-Дніпро» (3 Slot Machines + neon gold hall + jackpot chest)
 */
public final class MemeStructures {
    private static final Set<Long> VISITED_REGIONS = new HashSet<>();
    private static final Random RNG = new Random();

    private MemeStructures() {}

    public static void clearCache() {
        VISITED_REGIONS.clear();
    }

    /**
     * Periodically checks if a player explored into a fresh Overworld region (every 16x16 chunks)
     * and naturally spawns one of the 3 meme landmarks nearby on the surface!
     */
    public static void tryNaturalExploreSpawn(ServerPlayerEntity player) {
        if (player.getWorld().getRegistryKey() != World.OVERWORLD) return;
        ServerWorld sw = player.getServerWorld();

        int regionX = Math.floorDiv(player.getBlockX(), 256);
        int regionZ = Math.floorDiv(player.getBlockZ(), 256);
        // Never clutter exact world origin 0,0
        if (regionX == 0 && regionZ == 0) return;

        long key = (((long) regionX) << 32) ^ (regionZ & 0xFFFFFFFFL);
        if (!VISITED_REGIONS.add(key)) return;

        // 55% chance per new 256x256 block region so structures feel exciting & discoverable!
        if (RNG.nextInt(100) >= 55) return;

        int sx = player.getBlockX() + (RNG.nextBoolean() ? 34 : -34);
        int sz = player.getBlockZ() + (RNG.nextBoolean() ? 34 : -34);
        int sy = sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz);
        if (sy < 62 || sy > 130) return;

        BlockPos groundCheck = new BlockPos(sx, sy - 1, sz);
        BlockState below = sw.getBlockState(groundCheck);
        if (!below.isOf(Blocks.GRASS_BLOCK) && !below.isOf(Blocks.SAND) && !below.isOf(Blocks.DIRT) && !below.isOf(Blocks.SNOW_BLOCK)) {
            return;
        }

        BlockPos origin = new BlockPos(sx, sy, sz);
        int pick = RNG.nextInt(4);
        if (pick == 0) {
            buildUkrainianCity(sw, origin);
            player.sendMessage(Text.literal("§e§l[🇺🇦 МІСТО НЕЗЛАМНОСТІ] §fНеподалік знайдено сучасне українське містечко (АТБ, Нова Пошта, ПриватБанк, ВЛК, Казино, ТЦК)! (X: " + sx + ", Z: " + sz + ")"), false);
        } else if (pick == 1) {
            buildPrivatBank(sw, origin);
            player.sendMessage(Text.literal("§2§l[ПОБУДОВА] §fНеподалік відкрилося §aВідділення ПриватБанку§f! (X: " + sx + ", Z: " + sz + ")"), false);
        } else if (pick == 2) {
            buildTaxCheckpoint(sw, origin);
            player.sendMessage(Text.literal("§c§l[ПОБУДОВА] §fПопереду помічено §cБлокпост Податкової§f! (X: " + sx + ", Z: " + sz + ")"), false);
        } else {
            buildUndergroundCasino(sw, origin);
            player.sendMessage(Text.literal("§6§l[ПОБУДОВА] §fУ кущах світиться §6Казино «Лас-Дніпро»§f! (X: " + sx + ", Z: " + sz + ")"), false);
        }
    }

    // ------------------------------------------------------------------
    // 1. ВІДДІЛЕННЯ ПРИВАТБАНКУ (9x6x7) + Коломойський + 2 Банкомати + Велосипед!
    // ------------------------------------------------------------------
    public static void buildPrivatBank(ServerWorld world, BlockPos origin) {
        int W = 9, H = 6, D = 7;
        prepareFoundation(world, origin, W, H, D, Blocks.SMOOTH_STONE.getDefaultState());

        // Floor: White Concrete + Green Carpet strip
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        fill(world, origin, 1, 0, 1, W - 2, 0, D - 2, Blocks.POLISHED_DIORITE.getDefaultState());
        fill(world, origin, 3, 0, 1, 5, 0, D - 2, Blocks.LIME_CONCRETE.getDefaultState());

        // Walls: White Concrete with panoramic glass front & green accent roof trim!
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edgeX = (x == 0 || x == W - 1);
                    boolean edgeZ = (z == 0 || z == D - 1);
                    if (!edgeX && !edgeZ) continue;

                    if (z == 0 && (x >= 3 && x <= 5) && y <= 3) {
                        // Open welcoming entrance
                        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    } else if ((z == 0 || edgeX) && (y == 2 || y == 3) && x != 0 && x != W - 1) {
                        set(world, origin, x, y, z, Blocks.LIME_STAINED_GLASS.getDefaultState());
                    } else if (y == 4) {
                        set(world, origin, x, y, z, Blocks.LIME_CONCRETE.getDefaultState());
                    } else {
                        set(world, origin, x, y, z, Blocks.WHITE_CONCRETE.getDefaultState());
                    }
                }
            }
        }

        // Roof + Glowing Sea Lanterns
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.GREEN_CONCRETE.getDefaultState());
        set(world, origin, 2, 5, 3, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 6, 5, 3, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 4, 4, 0, Blocks.EMERALD_BLOCK.getDefaultState());

        // Interior: 2 Working Privat ATMs + Teller Desk + Vault Chest!
        set(world, origin, 1, 1, 5, MemeBlocks.PRIVAT_ATM.getDefaultState());
        set(world, origin, 7, 1, 5, MemeBlocks.PRIVAT_ATM.getDefaultState());
        fill(world, origin, 3, 1, 4, 5, 1, 4, Blocks.QUARTZ_SLAB.getDefaultState());
        set(world, origin, 4, 1, 5, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(4, 1, 5), new ItemStack[]{
                new ItemStack(Items.EMERALD, 12),
                new ItemStack(MemeItems.PRIVAT_COFFEE, 3),
                new ItemStack(MemeItems.BRIBE_STACK, 2),
                new ItemStack(MemeItems.MICRO_LOAN, 2),
                new ItemStack(Items.GOLDEN_APPLE, 2)
        });

        // Spawn Igor Kolomoysky right behind the bank counter!
        KolomoyskyEntity kolo = MemeEntities.KOLOMOYSKY.create(world);
        if (kolo != null) {
            kolo.refreshPositionAndAngles(origin.getX() + 4.5, origin.getY() + 1.1, origin.getZ() + 2.5, 180f, 0f);
            world.spawnEntity(kolo);
        }

        // Park a President Bicycle right outside the entrance!
        PresidentBikeEntity bike = MemeEntities.PRESIDENT_BIKE.create(world);
        if (bike != null) {
            bike.refreshPositionAndAngles(origin.getX() + 2.0, origin.getY() + 1.0, origin.getZ() - 1.5, 90f, 0f);
            world.spawnEntity(bike);
        }
    }

    // ------------------------------------------------------------------
    // 2. БЛОКПОСТ ПОДАТКОВОЇ (7x5x6) + Камера Штрафів + 2 Інспектори + Сундук конфіскату
    // ------------------------------------------------------------------
    public static void buildTaxCheckpoint(ServerWorld world, BlockPos origin) {
        int W = 7, H = 5, D = 6;
        prepareFoundation(world, origin, W, H, D, Blocks.STONE_BRICKS.getDefaultState());

        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.GRAY_CONCRETE.getDefaultState());
        // Yellow/Black hazard road stripes
        for (int x = 0; x < W; x++) {
            set(world, origin, x, 0, 0, (x % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE).getDefaultState());
        }

        // Guard Booth (left half: x=0..3, z=2..5)
        for (int y = 1; y <= 3; y++) {
            for (int x = 0; x <= 3; x++) {
                for (int z = 2; z <= 5; z++) {
                    boolean edge = (x == 0 || x == 3 || z == 2 || z == 5);
                    if (!edge) continue;
                    if (z == 2 && x == 2 && y <= 2) {
                        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    } else if (y == 2 && (z == 2 || x == 3)) {
                        set(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    } else {
                        set(world, origin, x, y, z, Blocks.STONE_BRICKS.getDefaultState());
                    }
                }
            }
        }
        fill(world, origin, 0, 4, 2, 3, 4, 5, Blocks.DARK_OAK_SLAB.getDefaultState());
        set(world, origin, 1, 3, 3, Blocks.LANTERN.getDefaultState());

        // Speed-Trap Pole with WORKING Radar Camera!
        set(world, origin, 5, 1, 2, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 5, 2, 2, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 5, 3, 2, MemeBlocks.RADAR_CAMERA.getDefaultState());
        set(world, origin, 4, 1, 2, Blocks.OAK_FENCE.getDefaultState());
        set(world, origin, 6, 1, 2, Blocks.OAK_FENCE.getDefaultState());

        // Confiscated Loot Chest inside Guard Booth
        set(world, origin, 1, 1, 4, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(1, 1, 4), new ItemStack[]{
                new ItemStack(Items.DIAMOND, 4),
                new ItemStack(MemeItems.SANITY_PILL, 2),
                new ItemStack(MemeItems.SLAP_GLOVE, 1),
                new ItemStack(MemeItems.MEGAPHONE, 1),
                new ItemStack(MemeItems.MICRO_LOAN, 2)
        });

        // 2 Tax Inspectors patrolling the checkpoint
        spawnGuard(world, origin.add(4, 1, 4), "§c§lПодатковий Інспектор");
        spawnGuard(world, origin.add(6, 1, 4), "§4§lСтарший Ревізор");
    }

    // ------------------------------------------------------------------
    // 3. ПІДПІЛЬНЕ КАЗИНО «ЛАС-ДНІПРО» (9x6x8) + 3 Автомати 777 + Джекпот-сундук!
    // ------------------------------------------------------------------
    public static void buildUndergroundCasino(ServerWorld world, BlockPos origin) {
        int W = 9, H = 6, D = 8;
        prepareFoundation(world, origin, W, H, D, Blocks.POLISHED_BLACKSTONE.getDefaultState());

        // Velvet red & gold floor
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        fill(world, origin, 1, 0, 1, W - 2, 0, D - 2, Blocks.RED_WOOL.getDefaultState());
        fill(world, origin, 3, 0, 1, 5, 0, D - 2, Blocks.GOLD_BLOCK.getDefaultState());

        // Neon Blackstone + Purple Glass + Gold Columns
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edgeX = (x == 0 || x == W - 1);
                    boolean edgeZ = (z == 0 || z == D - 1);
                    if (!edgeX && !edgeZ) continue;

                    if (z == 0 && (x >= 3 && x <= 5) && y <= 3) {
                        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    } else if ((edgeX && edgeZ)) {
                        set(world, origin, x, y, z, Blocks.GOLD_BLOCK.getDefaultState());
                    } else if (y == 2 || y == 3) {
                        set(world, origin, x, y, z, Blocks.PURPLE_STAINED_GLASS.getDefaultState());
                    } else {
                        set(world, origin, x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                    }
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        set(world, origin, 2, 5, 3, Blocks.GLOWSTONE.getDefaultState());
        set(world, origin, 6, 5, 3, Blocks.GLOWSTONE.getDefaultState());
        set(world, origin, 4, 5, 5, Blocks.GLOWSTONE.getDefaultState());

        // 3 WORKING Slot Machines along the back wall!
        set(world, origin, 2, 1, 6, MemeBlocks.SLOT_MACHINE.getDefaultState());
        set(world, origin, 4, 1, 6, MemeBlocks.SLOT_MACHINE.getDefaultState());
        set(world, origin, 6, 1, 6, MemeBlocks.SLOT_MACHINE.getDefaultState());

        // Bar + Casino Loot Chest
        set(world, origin, 1, 1, 3, MemeBlocks.PRIVAT_ATM.getDefaultState());
        set(world, origin, 7, 1, 3, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(7, 1, 3), new ItemStack[]{
                new ItemStack(Items.GOLD_INGOT, 10),
                new ItemStack(Items.EMERALD, 10),
                new ItemStack(MemeItems.TURBO_VAPE, 1),
                new ItemStack(MemeItems.MEME_PHONE, 1),
                new ItemStack(MemeItems.GRANNY_SLIPPER, 1)
        });

        spawnGuard(world, origin.add(4, 1, 2), "§5§lВишибала Казино «777»");
    }

    // ------------------------------------------------------------------
    // 4. ПЕЧЕРСЬКИЙ СУД (9x6x9) + Трибуна Судді + СІЗО-клітка + Прапор України!
    // ------------------------------------------------------------------
    public static void buildPecherskCourt(ServerWorld world, BlockPos origin) {
        int W = 9, H = 6, D = 9;
        prepareFoundation(world, origin, W, H, D, Blocks.QUARTZ_BLOCK.getDefaultState());

        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.SMOOTH_QUARTZ.getDefaultState());
        fill(world, origin, 3, 0, 1, 5, 0, 6, Blocks.BLUE_WOOL.getDefaultState());

        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == 0 && (x >= 3 && x <= 5) && y <= 3) {
                        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    } else if (y == 2 && (x == 0 || x == W - 1) && z >= 2 && z <= 6) {
                        set(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    } else {
                        set(world, origin, x, y, z, Blocks.QUARTZ_BRICKS.getDefaultState());
                    }
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.DARK_OAK_PLANKS.getDefaultState());
        set(world, origin, 4, 5, 4, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 2, 5, 6, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 6, 5, 6, Blocks.SEA_LANTERN.getDefaultState());

        // Ukrainian Flag behind Judge's Bench (z=7, x=3..5)
        fill(world, origin, 3, 3, 7, 5, 3, 7, Blocks.BLUE_CONCRETE.getDefaultState());
        fill(world, origin, 3, 2, 7, 5, 2, 7, Blocks.YELLOW_CONCRETE.getDefaultState());

        // Judge's Oak Bench
        fill(world, origin, 3, 1, 6, 5, 1, 6, Blocks.DARK_OAK_PLANKS.getDefaultState());

        // SIZO Iron-Bar Jail Cell in left corner (x=1..2, z=5..7)
        for (int y = 1; y <= 3; y++) {
            set(world, origin, 2, y, 5, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, 2, y, 6, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, 2, y, 7, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, 1, y, 5, Blocks.IRON_BARS.getDefaultState());
        }

        // Spawn Judge (Villager named "Суддя Печерського Суду")
        net.minecraft.entity.passive.VillagerEntity judge = EntityType.VILLAGER.create(world);
        if (judge != null) {
            judge.refreshPositionAndAngles(origin.getX() + 4.5, origin.getY() + 1.1, origin.getZ() + 7.2, 180f, 0f);
            judge.setCustomName(Text.literal("§6§lСуддя Печерського Суду"));
            judge.setCustomNameVisible(true);
            world.spawnEntity(judge);
        }
    }

    // ------------------------------------------------------------------
    // 5. СУЧАСНЕ УКРАЇНСЬКЕ МІСТО («Місто Незламності» — АТБ, Нова Пошта, ПриватБанк, ВЛК, Казино, Прапор, ТЦК!)
    // ------------------------------------------------------------------
    public static void buildUkrainianCity(ServerWorld world, BlockPos origin) {
        // 1. Central Asphalt Avenue (28x1x26) with crosswalk zebra stripes & streetlamps!
        int CW = 28, CD = 26;
        for (int x = 0; x < CW; x++) {
            for (int z = 0; z < CD; z++) {
                for (int y = 1; y <= 8; y++) {
                    set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                }
                for (int dy = -1; dy >= -4; dy--) {
                    BlockPos p = origin.add(x, dy, z);
                    if (world.getBlockState(p).isAir() || world.getBlockState(p).isLiquid()) {
                        world.setBlockState(p, Blocks.STONE.getDefaultState(), 3);
                    }
                }
                boolean isRoad = (z >= 10 && z <= 15);
                if (isRoad) {
                    boolean zebra = (x >= 12 && x <= 14) && (z % 2 == 0);
                    boolean dash = (z == 12 || z == 13) && (x % 4 < 2);
                    set(world, origin, x, 0, z, (zebra || dash ? Blocks.WHITE_CONCRETE : Blocks.GRAY_CONCRETE).getDefaultState());
                } else {
                    set(world, origin, x, 0, z, Blocks.SMOOTH_STONE.getDefaultState());
                }
            }
        }

        // 2. Tall Ukrainian Flagpole in the City Center (x=13, z=9)
        for (int y = 1; y <= 9; y++) {
            set(world, origin, 13, y, 9, Blocks.IRON_BARS.getDefaultState());
        }
        fill(world, origin, 14, 8, 9, 17, 9, 9, Blocks.BLUE_CONCRETE.getDefaultState());
        fill(world, origin, 14, 6, 9, 17, 7, 9, Blocks.YELLOW_CONCRETE.getDefaultState());

        // Streetlamps + Speed-Trap Radar Camera on the Avenue!
        for (int lx : new int[]{3, 24}) {
            set(world, origin, lx, 1, 9, Blocks.COBBLESTONE_WALL.getDefaultState());
            set(world, origin, lx, 2, 9, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, lx, 3, 9, Blocks.IRON_BARS.getDefaultState());
            set(world, origin, lx, 4, 9, Blocks.SEA_LANTERN.getDefaultState());
        }
        set(world, origin, 18, 1, 9, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 18, 2, 9, Blocks.IRON_BARS.getDefaultState());
        set(world, origin, 18, 3, 9, MemeBlocks.RADAR_CAMERA.getDefaultState());

        // 3. NORTH SIDE OF AVENUE: PrivatBank (x=1,z=1) + ATB Market (x=11,z=1) + Nova Poshta (x=20,z=1)
        buildPrivatBank(world, origin.add(1, 0, 1));
        buildMiniShop(world, origin.add(11, 0, 1), Blocks.BLUE_CONCRETE.getDefaultState(), Blocks.RED_CONCRETE.getDefaultState(),
                new ItemStack[]{
                        new ItemStack(MemeItems.ATB_BAG, 2),
                        new ItemStack(MemeItems.STATION_SHAWARMA, 4),
                        new ItemStack(Items.BREAD, 8),
                        new ItemStack(Items.COOKED_BEEF, 6),
                        new ItemStack(MemeItems.POWERBANK, 1)
                }); // АТБ-Маркет!
        buildMiniShop(world, origin.add(20, 0, 1), Blocks.RED_CONCRETE.getDefaultState(), Blocks.WHITE_CONCRETE.getDefaultState(),
                new ItemStack[]{
                        new ItemStack(MemeItems.MEME_PHONE, 1),
                        new ItemStack(MemeItems.TURBO_VAPE, 1),
                        new ItemStack(MemeItems.POWERBANK, 2),
                        new ItemStack(Items.EMERALD, 8),
                        new ItemStack(Items.DIAMOND, 2)
                }); // Нова Пошта!

        // 4. SOUTH SIDE OF AVENUE: VLK Clinic (x=1,z=17) + Underground Casino (x=10,z=17) + Pechersk Court (x=19,z=17)
        buildVlkClinic(world, origin.add(1, 0, 17));
        buildUndergroundCasino(world, origin.add(10, 0, 17));
        buildPecherskCourt(world, origin.add(19, 0, 17));

        // 5. Spawn City Patrols: TCK Officer & National Police!
        TckOfficerEntity tck = MemeEntities.TCK_OFFICER.create(world);
        if (tck != null) {
            tck.refreshPositionAndAngles(origin.getX() + 14.5, origin.getY() + 1.1, origin.getZ() + 12.5, 0f, 0f);
            world.spawnEntity(tck);
        }
        PoliceEntity cop = MemeEntities.POLICE.create(world);
        if (cop != null) {
            cop.refreshPositionAndAngles(origin.getX() + 7.5, origin.getY() + 1.1, origin.getZ() + 12.5, 90f, 0f);
            world.spawnEntity(cop);
        }
    }

    private static void buildMiniShop(ServerWorld world, BlockPos origin, BlockState mainCol, BlockState trimCol, ItemStack[] loot) {
        int W = 7, H = 5, D = 7;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == D - 1 && (x >= 2 && x <= 4) && y <= 3) {
                        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    } else if (y == 4) {
                        set(world, origin, x, y, z, trimCol);
                    } else if ((y == 2 || y == 3) && z == D - 1) {
                        set(world, origin, x, y, z, Blocks.GLASS.getDefaultState());
                    } else {
                        set(world, origin, x, y, z, mainCol);
                    }
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, trimCol);
        set(world, origin, 3, 5, 3, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 3, 1, 1, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(3, 1, 1), loot);
    }

    private static void buildVlkClinic(ServerWorld world, BlockPos origin) {
        int W = 8, H = 5, D = 7;
        fill(world, origin, 0, 0, 0, W - 1, 0, D - 1, Blocks.WHITE_CONCRETE.getDefaultState());
        for (int y = 1; y <= 4; y++) {
            for (int x = 0; x < W; x++) {
                for (int z = 0; z < D; z++) {
                    boolean edge = (x == 0 || x == W - 1 || z == 0 || z == D - 1);
                    if (!edge) continue;
                    if (z == 0 && (x >= 3 && x <= 4) && y <= 3) {
                        set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                    } else if (z == 0 && ((x == 1 && y == 3) || (x == 6 && y == 3))) {
                        set(world, origin, x, y, z, Blocks.RED_CONCRETE.getDefaultState());
                    } else {
                        set(world, origin, x, y, z, Blocks.WHITE_CONCRETE.getDefaultState());
                    }
                }
            }
        }
        fill(world, origin, 0, 5, 0, W - 1, 5, D - 1, Blocks.RED_CONCRETE.getDefaultState());
        set(world, origin, 4, 5, 3, Blocks.SEA_LANTERN.getDefaultState());
        set(world, origin, 2, 1, 5, Blocks.CHEST.getDefaultState());
        fillChest(world, origin.add(2, 1, 5), new ItemStack[]{
                new ItemStack(MemeItems.SANITY_PILL, 3),
                new ItemStack(Items.GOLDEN_APPLE, 2),
                new ItemStack(Items.EMERALD, 4)
        });

        DoctorEntity doc = MemeEntities.DOCTOR.create(world);
        if (doc != null) {
            doc.refreshPositionAndAngles(origin.getX() + 4.5, origin.getY() + 1.1, origin.getZ() + 4.0, 180f, 0f);
            world.spawnEntity(doc);
        }
    }

    private static void spawnGuard(ServerWorld world, BlockPos pos, String name) {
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
        // Clear interior air & pad foundation underneath if terrain slopes
        for (int x = -1; x <= W; x++) {
            for (int z = -1; z <= D; z++) {
                for (int y = 1; y <= H + 1; y++) {
                    set(world, origin, x, y, z, Blocks.AIR.getDefaultState());
                }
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
