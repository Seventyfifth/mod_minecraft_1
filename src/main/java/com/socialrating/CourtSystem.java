package com.socialrating;

import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PoliceEntity;
import com.socialrating.world.MemeStructures;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Police Arrest & Pechersk Court System!
 * Triggered when a player hits Igor Kolomoysky:
 * 1. Police spawn with siren flashes -> after 2.5s transport player into Pechersk Courtroom.
 * 2. Judge deliberates 3s -> bangs gavel -> rolls 1 of 3 hilarious verdicts:
 *    - 40%: Heavy Fine & Community Service (-200 Rating, confiscates up to 5 Emeralds, Slowness/Mining Fatigue)
 *    - 35%: Jail Cell (SIZO) for 18 seconds (locked inside court cage, then released!)
 *    - 25%: Acquitted! ("Справу закрито за недостатністю доказів!" -> +100 Rating + 2 Emeralds!)
 */
public final class CourtSystem {
    private static final Random RNG = new Random();
    private static final Map<UUID, PendingTrial> TRIALS = new HashMap<>();

    private static class PendingTrial {
        int stage; // 0 = police arresting (50 ticks), 1 = judge reading verdict (65 ticks), 2 = in SIZO cell (360 ticks)
        int ticksLeft;
        BlockPos returnPos;
        BlockPos courtOrigin;
    }

    private CourtSystem() {}

    public static void clear() {
        TRIALS.clear();
    }

    public static boolean isInTrial(UUID id) {
        return TRIALS.containsKey(id);
    }

    public static void startPoliceArrest(ServerPlayerEntity player) {
        if (TRIALS.containsKey(player.getUuid())) return;

        ServerWorld sw = player.getServerWorld();
        // Spawn a Police Officer with flashing siren right beside the player!
        PoliceEntity cop = MemeEntities.POLICE.create(sw);
        if (cop != null) {
            cop.refreshPositionAndAngles(player.getX() + 1.8, player.getY(), player.getZ() + 1.8, player.getYaw() + 180f, 0f);
            sw.spawnEntity(cop);
        }

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 3, false, false));
        sw.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 1.2f, 1.8f);
        player.sendMessage(Text.literal("§9§l[🚔 ПОЛІЦІЯ] §fГромадянине, ви затримані за напад на Коломойського! Веземо до Печерського Суду…"), false);

        PendingTrial trial = new PendingTrial();
        trial.stage = 0;
        trial.ticksLeft = 50; // 2.5 seconds
        trial.returnPos = player.getBlockPos();
        TRIALS.put(player.getUuid(), trial);
    }

    public static void releaseFromJailEarly(ServerPlayerEntity player) {
        PendingTrial trial = TRIALS.get(player.getUuid());
        if (trial != null && trial.stage == 2) {
            TRIALS.remove(player.getUuid());
            player.teleport(player.getServerWorld(),
                    trial.returnPos.getX() + 0.5, trial.returnPos.getY() + 0.5, trial.returnPos.getZ() + 0.5,
                    player.getYaw(), player.getPitch());
            player.sendMessage(Text.literal("§a§l[СУД] §fЗаставу внесено! Вас достроково звільнено із СІЗО!"), false);
        }
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, PendingTrial>> it = TRIALS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, PendingTrial> entry = it.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null) {
                it.remove();
                continue;
            }
            PendingTrial trial = entry.getValue();
            ServerWorld sw = player.getServerWorld();

            // Blue-Red Siren particles while being arrested!
            if (trial.stage == 0 && trial.ticksLeft % 6 == 0) {
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 2.1, player.getZ(), 8, 0.5, 0.3, 0.5, 0.05);
                sw.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.7f, (trial.ticksLeft % 12 == 0) ? 1.8f : 1.15f);
            }

            trial.ticksLeft--;
            if (trial.ticksLeft > 0) continue;

            if (trial.stage == 0) {
                // Build Pechersk Courtroom ~48 blocks away on safe surface & teleport player into defendant dock!
                int cx = player.getBlockX() + 44;
                int cz = player.getBlockZ() + 44;
                int cy = Math.max(64, sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, cx, cz));
                BlockPos courtPos = new BlockPos(cx, cy, cz);
                MemeStructures.buildPecherskCourt(sw, courtPos);
                trial.courtOrigin = courtPos;

                // Teleport player onto Defendant's Stand facing the Judge!
                player.dismountVehicle();
                player.teleport(sw, courtPos.getX() + 4.5, courtPos.getY() + 1.1, courtPos.getZ() + 3.5, 0f, 0f);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 4, false, false));

                sw.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 0.9f, 0.7f);
                player.sendMessage(Text.literal("§6§l[⚖️ ПЕЧЕРСЬКИЙ СУД] §fВстати, суд іде! Суддя розглядає вашу справу…"), false);

                trial.stage = 1;
                trial.ticksLeft = 65; // 3.25 seconds of suspense!
            } else if (trial.stage == 1) {
                // Judge bangs gavel & delivers one of 3 probabilistic verdicts!
                sw.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 1.1f, 0.55f);

                int roll = RNG.nextInt(100);
                if (roll < 40) {
                    // VERDICT 1 (40%): Heavy Fine & Community Service
                    int confiscated = removeUpToEmeralds(player, 5);
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 400, 1));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 300, 1));
                    String extra = confiscated > 0 ? (" Конфісковано " + confiscated + " смарагдів.") : "";
                    player.sendMessage(Text.literal("§c§l[ВИРОК СУДУ #1 — ШТРАФ] §fВизнати винним! Штраф -200 Рейтингу та громадські роботи!" + extra), false);
                    SocialRatingManager.addRating(player, -200, "Вирок суду: Штраф -200!");
                    QuestManager.completeIfStage(player, QuestManager.Q_SURVIVE_COURT);
                    it.remove();
                } else if (roll < 75) {
                    // VERDICT 2 (35%): SIZO Jail Cell inside courtroom for 18 seconds!
                    BlockPos c = trial.courtOrigin;
                    player.teleport(sw, c.getX() + 1.5, c.getY() + 1.1, c.getZ() + 7.5, 180f, 0f);
                    player.sendMessage(Text.literal("§4§l[ВИРОК СУДУ #2 — СІЗО] §fЗапобіжний захід: тримання під вартою 18 секунд! §7(Або вийди, використавши Пачку Хабарів!)"), false);
                    SocialRatingManager.addRating(player, -120, "Вирок суду: СІЗО! -120");
                    QuestManager.completeIfStage(player, QuestManager.Q_SURVIVE_COURT);
                    trial.stage = 2;
                    trial.ticksLeft = 360; // 18 seconds
                } else {
                    // VERDICT 3 (25%): Acquitted!
                    player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 2));
                    sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.5, player.getZ(), 24, 0.7, 0.7, 0.7, 0.1);
                    player.sendMessage(Text.literal("§a§l[ВИРОК СУДУ #3 — ВИПРАВДАНИЙ!] §fСправу закрито за недостатністю доказів! Адвокат топ! +100 Рейтингу та 2 смарагди компенсації!"), false);
                    SocialRatingManager.addRating(player, 100, "Суд виправдав тебе! +100");
                    QuestManager.completeIfStage(player, QuestManager.Q_SURVIVE_COURT);
                    it.remove();
                }
            } else if (trial.stage == 2) {
                // Released from SIZO cell!
                player.teleport(sw, trial.returnPos.getX() + 0.5, trial.returnPos.getY() + 0.5, trial.returnPos.getZ() + 0.5, player.getYaw(), player.getPitch());
                player.sendMessage(Text.literal("§a§l[СІЗО] §fТермін арешту закінчився! Ви на волі — більше не чіпайте олігархів!"), false);
                it.remove();
            }
        }
    }

    private static int removeUpToEmeralds(ServerPlayerEntity player, int max) {
        int removed = 0;
        for (int i = 0; i < player.getInventory().size() && removed < max; i++) {
            ItemStack st = player.getInventory().getStack(i);
            if (st.isOf(Items.EMERALD)) {
                int take = Math.min(max - removed, st.getCount());
                st.decrement(take);
                removed += take;
            }
        }
        return removed;
    }
}
