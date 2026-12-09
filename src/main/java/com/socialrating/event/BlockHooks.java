package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.dialogue.DialogueEngine;
import com.socialrating.item.ModItems;
import com.socialrating.mob.ShahedEntity;
import com.socialrating.net.SrNet;
import com.socialrating.quest.Quests;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-side behaviour of the interactive city blocks. */
public final class BlockHooks {
    private BlockHooks() {}

    private static final Map<UUID, Long> COOLDOWN = new HashMap<>();
    private static final Map<BlockPos, Long> VAULT_CD = new HashMap<>();
    public static final String[] SYMBOLS = {"7", "★", "♥", "♦", "♣", "₴"};

    public static void init() {
        SrNet.on("slot_spin", (p, n) -> spin(p, n.getInt("bet")));
    }

    private static boolean cool(ServerPlayerEntity p, int ticks) {
        long now = p.getServerWorld().getTime();
        Long until = COOLDOWN.get(p.getUuid());
        if (until != null && until > now) return false;
        COOLDOWN.put(p.getUuid(), now + ticks);
        return true;
    }

    public static void onUse(String kind, ServerPlayerEntity p, BlockPos pos, BlockState state) {
        ServerWorld w = p.getServerWorld();
        switch (kind) {
            case "slot_machine" -> {
                NbtCompound n = new NbtCompound();
                n.putInt("money", CityState.of(p).uah);
                SrNet.send(p, "slots", n);
            }
            case "turnstile" -> Metro.turnstile(p, pos, state);
            case "air_defense" -> {
                if (!cool(p, 50)) return;
                ShahedEntity target = null;
                double best = 120 * 120;
                for (ShahedEntity s : w.getEntitiesByClass(ShahedEntity.class, new Box(pos).expand(120), e -> e.isAlive())) {
                    double d = s.squaredDistanceTo(pos.toCenterPos());
                    if (d < best) { best = d; target = s; }
                }
                w.playSound(null, pos, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.BLOCKS, 2f, 0.6f);
                if (target == null) { Econ.actionBar(p, "§7Небо чисте."); return; }
                Vec3d from = pos.toCenterPos().add(0, 1, 0), to = target.getPos();
                for (int i = 0; i <= 30; i++) {
                    Vec3d v = from.lerp(to, i / 30.0);
                    w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, v.x, v.y, v.z, 2, 0.05, 0.05, 0.05, 0);
                }
                target.damage(w.getDamageSources().playerAttack(p), target.isMother() ? 30f : 100f);
                w.spawnParticles(ParticleTypes.EXPLOSION, to.x, to.y, to.z, 3, 0.5, 0.5, 0.5, 0);
            }
            case "atm" -> {
                PlayerData d = CityState.of(p);
                if (p.getMainHandStack().isOf(ModItems.FLIPPER_ZERO)) {
                    if (!cool(p, 200)) return;
                    if (d.orderType.equals("hacker")) {
                        Ui.toast(p, "Пентест", "Вразливість знайдено й закрито. Банк вдячний!", 0x7CFC7C);
                        Jobs.completeOrder(p);
                    } else {
                        Econ.addMoney(p, 150 + w.random.nextInt(250), "банкомат «видав» гроші");
                        Econ.addWanted(p, 2, "злам банкомату");
                        Econ.addRating(p, -50, "злам банкомату");
                    }
                    w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.1);
                    return;
                }
                Phone.open(p, "bank");
            }
            case "generator" -> {
                if (!cool(p, 40)) return;
                w.playSound(null, pos, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.BLOCKS, 1f, 0.6f);
                w.spawnParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 10, 0.2, 0.3, 0.2, 0.02);
                if (CityEvents.blackout()) CityEvents.endBlackout(p.getServer(), p);
                else {
                    Econ.actionBar(p, "§7Генератор працює. Світло є.");
                    Quests.progressNearby(p, "event", "generator", 1);
                }
            }
            case "vault" -> {
                if (!p.getMainHandStack().isOf(ModItems.FLIPPER_ZERO)) {
                    Ui.toast(p, "Сейф", "Броньовані двері. Потрібен Фліппер.", 0xAAAAAA);
                    return;
                }
                long now = w.getTime();
                Long cd = VAULT_CD.get(pos);
                if (cd != null && cd > now) {
                    Ui.toast(p, "Сейф", "Порожньо. Інкасатори приїдуть через " + (cd - now) / 1200 + " хв", 0xAAAAAA);
                    return;
                }
                VAULT_CD.put(pos.toImmutable(), now + 20L * 60 * 30);
                w.playSound(null, pos, SoundEvents.BLOCK_IRON_DOOR_OPEN, SoundCategory.BLOCKS, 1.2f, 0.6f);
                w.playSound(null, pos, SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.BLOCKS, 2f, 1.8f);
                Econ.addMoney(p, 1500 + w.random.nextInt(1500), "сейф");
                Econ.addWanted(p, 3, "пограбування банку");
                Econ.addRating(p, -120, "пограбування банку");
                Ui.banner(p, "§6§lСЕЙФ ВІДКРИТО", "§cСпрацювала сигналізація! Тікай!");
                Quests.progressNearby(p, "event", "heist", 1);
                for (int i = 0; i < 3; i++) CityEvents.spawnNear(w, p, "police", 1);
            }
            case "boss_gate" -> {
                for (String q : Quests.activeIds(p)) {
                    var s = Quests.currentStep(p, q);
                    if (s != null && s.type.equals("boss")) { Bosses.startFight(p, s.target); return; }
                }
                Ui.toast(p, "Зачинено", "Тут поки нікого немає", 0xAAAAAA);
            }
            case "mailbox" -> DialogueEngine.talk(p, "mailbox");
            default -> {}
        }
    }

    private static void spin(ServerPlayerEntity p, int bet) {
        if (bet != 10 && bet != 50 && bet != 200) return;
        if (!Econ.spend(p, bet)) {
            Ui.toast(p, "Казино", "Не вистачає ₴", 0xFF5555);
            return;
        }
        var r = p.getRandom();
        boolean lucky = Econ.count(p, ModItems.LUCKY_HRIVNIA) > 0;
        int[] reel = new int[3];
        for (int i = 0; i < 3; i++) reel[i] = r.nextInt(SYMBOLS.length);
        if (lucky && r.nextInt(6) == 0) reel[2] = reel[1];
        int win = 0;
        if (reel[0] == reel[1] && reel[1] == reel[2]) win = reel[0] == 0 ? bet * 25 : bet * 8;
        else if (reel[0] == reel[1] || reel[1] == reel[2] || reel[0] == reel[2]) win = bet * 2;
        PlayerData d = CityState.of(p);
        d.uah += win;
        NbtCompound n = new NbtCompound();
        n.putIntArray("reels", reel);
        n.putInt("win", win);
        n.putInt("money", d.uah);
        SrNet.send(p, "slot_result", n);
        Quests.progressNearby(p, "event", "casino_spin", 1);
        if (win >= bet * 8) {
            Ui.banner(p, "§6§lДЖЕКПОТ!", "§f+" + win + " ₴");
            p.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1f, 1.3f);
        }
        d.addCounter("casino_spent", bet);
        if (d.counter("casino_spent") > 3000 && d.flags.add("gambler")) Econ.addRating(p, -50, "лудоманія");
    }
}
