package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.net.SrNet;
import com.socialrating.quest.Quests;
import com.socialrating.world.CityLayout;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

/** Teleport helpers, landmark discovery and the taxi (paid fast travel between discovered places). */
public final class Travel {
    private Travel() {}

    public static void init() {
        SrNet.on("taxi_go", (p, n) -> taxi(p, n.getString("id")));
    }

    public static void teleport(ServerPlayerEntity p, BlockPos pos, float yaw) {
        p.stopRiding();
        Ui.screenFx(p, "fade", 16);
        p.teleport(p.getServer().getOverworld(), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0f);
        p.playSoundToPlayer(SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.4f, 1.3f);
    }

    /** Entrance in front of a landmark: on its north street, in the middle. */
    public static BlockPos entrance(CityLayout.Landmark lm) {
        return lm.toWorld(lm.sizeX() / 2, 1, 2);
    }

    public static int price(ServerPlayerEntity p, CityLayout.Landmark lm) {
        double d = Math.sqrt(entrance(lm).getSquaredDistance(p.getBlockPos()));
        return Math.max(40, (int) (d / 6));
    }

    public static void discover(ServerPlayerEntity p, CityLayout.Landmark lm) {
        PlayerData d = CityState.of(p);
        if (d.flags.add("visit:" + lm.id())) {
            Ui.toast(p, "Нове місце", lm.title(), 0x55D6FF);
            Quests.progress(p, "event", "visit:" + lm.id(), 1);
        }
    }

    public static void openTaxi(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        NbtList list = new NbtList();
        for (CityLayout.Landmark lm : CityLayout.LANDMARKS.values()) {
            if (!d.has("visit:" + lm.id())) continue;
            NbtCompound e = new NbtCompound();
            e.putString("id", lm.id());
            e.putString("title", lm.title());
            e.putInt("price", price(p, lm));
            list.add(e);
        }
        NbtCompound n = new NbtCompound();
        n.put("list", list);
        n.putInt("money", d.uah);
        SrNet.send(p, "taxi", n);
    }

    private static void taxi(ServerPlayerEntity p, String id) {
        CityLayout.Landmark lm = CityLayout.landmark(id);
        if (lm == null || !CityState.of(p).has("visit:" + id)) return;
        if (Court.jailed(p)) return;
        int price = price(p, lm);
        if (!Econ.spend(p, price)) {
            Ui.toast(p, "Таксі", "Не вистачає " + price + " ₴", 0xFF5555);
            return;
        }
        teleport(p, entrance(lm), lm.worldYaw(0));
        Ui.toast(p, "Таксі «Шансон»", "Приїхали: " + lm.title() + " (-" + price + " ₴)", 0xFFD34E);
    }
}
