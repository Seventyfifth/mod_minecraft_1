package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.item.ModItems;
import com.socialrating.net.SrNet;
import com.socialrating.quest.Quests;
import com.socialrating.world.Landmarks;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Six metro stations: pay with a token at the turnstile, travel from the platform via the duty officer. */
public final class Metro {
    private Metro() {}

    public static final Map<String, String> STATIONS = new LinkedHashMap<>();

    static {
        STATIONS.put("metro_vokzalna", "Вокзальна");
        STATIONS.put("metro_khreshchatyk", "Хрещатик");
        STATIONS.put("metro_kontraktova", "Контрактова площа");
        STATIONS.put("metro_obolon", "Оболонь");
        STATIONS.put("metro_pecherska", "Печерська");
        STATIONS.put("metro_livoberezhna", "Лівобережна");
    }

    private static final Map<UUID, Long> PAID = new HashMap<>();

    public static void init() {
        SrNet.on("metro_go", (p, n) -> go(p, n.getString("id")));
    }

    public static void openMap(ServerPlayerEntity p, String fromNpc) {
        NbtList list = new NbtList();
        for (Map.Entry<String, String> e : STATIONS.entrySet()) {
            NbtCompound s = new NbtCompound();
            s.putString("id", e.getKey());
            s.putString("title", e.getValue());
            s.putBoolean("here", fromNpc.equals("metro_" + e.getKey().substring(6)));
            list.add(s);
        }
        NbtCompound n = new NbtCompound();
        n.put("list", list);
        SrNet.send(p, "metro", n);
    }

    private static void go(ServerPlayerEntity p, String id) {
        BlockPos hall = Landmarks.anchor(id + ".hall");
        if (hall == null || Court.jailed(p)) return;
        if (p.getY() > 58) {
            Ui.toast(p, "Метро", "Спустись на платформу", 0xFF5555);
            return;
        }
        Travel.teleport(p, hall, Landmarks.anchorYaw(id + ".hall"));
        p.playSoundToPlayer(SoundEvents.ENTITY_MINECART_RIDING, SoundCategory.PLAYERS, 0.6f, 1.2f);
        Ui.toast(p, "Ⓜ " + STATIONS.get(id), "Обережно, двері зачиняються!", 0xC0392B);
        PlayerData d = CityState.of(p);
        d.flags.add("visit:" + id);
        Quests.progressNearby(p, "event", "metro_ride", 1);
        Quests.progress(p, "event", "metro:" + id, 1);
    }

    /** Turnstile right-click: token → pass through. */
    public static void turnstile(ServerPlayerEntity p, BlockPos pos, BlockState state) {
        Direction f = state.contains(HorizontalFacingBlock.FACING) ? state.get(HorizontalFacingBlock.FACING) : Direction.SOUTH;
        boolean hasPass = PAID.getOrDefault(p.getUuid(), 0L) > p.getServerWorld().getTime();
        if (!hasPass) {
            if (!Econ.take(p, ModItems.METRO_TOKEN, 1)) {
                if (!Econ.spend(p, 20)) {
                    Ui.toast(p, "Турнікет", "Потрібен жетон або 20 ₴", 0xFF5555);
                    p.playSoundToPlayer(SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.BLOCKS, 1f, 0.5f);
                    return;
                }
            }
            PAID.put(p.getUuid(), p.getServerWorld().getTime() + 20 * 30);
        }
        // step through in whichever direction the player is facing the turnstile from
        Direction dir = p.getBlockPos().getSquaredDistance(pos.offset(f)) < p.getBlockPos().getSquaredDistance(pos.offset(f.getOpposite())) ? f.getOpposite() : f;
        BlockPos to = pos.offset(dir, 2);
        p.teleport(p.getServerWorld(), to.getX() + 0.5, to.getY(), to.getZ() + 0.5, dir.asRotation(), p.getPitch());
        p.playSoundToPlayer(SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.BLOCKS, 1f, 1.4f);
    }

    /** Jumping over the turnstile without paying = fare dodging. */
    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 5 != 0) return;
        for (ServerPlayerEntity p : server.getOverworld().getPlayers()) {
            BlockState below = p.getServerWorld().getBlockState(p.getBlockPos().down());
            BlockState at = p.getServerWorld().getBlockState(p.getBlockPos());
            if (below.isOf(com.socialrating.block.ModBlocks.METRO_TURNSTILE) || at.isOf(com.socialrating.block.ModBlocks.METRO_TURNSTILE)) {
                if (PAID.getOrDefault(p.getUuid(), 0L) <= p.getServerWorld().getTime()) {
                    PAID.put(p.getUuid(), p.getServerWorld().getTime() + 20 * 30);
                    Econ.addRating(p, -20, "зайцем через турнікет");
                    Econ.addWanted(p, 1, "безквитковий проїзд");
                    Quests.progress(p, "event", "fare_dodge", 1);
                }
            }
        }
    }
}
