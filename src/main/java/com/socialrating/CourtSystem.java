package com.socialrating;

import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PoliceEntity;
import com.socialrating.item.MemeItems;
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
 * GRAND PECHERSK COURTROOM RPG TRIAL SYSTEM (v7.0.0)!
 * - Uses the HUGE permanent 17x9x17 Pechersk Court Palace in the city (never spawns random floating courts!)
 * - Everything shown cleanly ON SCREEN via Cinematic Titles & Interactive RPG Choice Dialogue!
 * - 4 Real Player Choices: Hire Top Lawyer, Bribe Judge, Self-Defense Speech, or Dash for Escape!
 */
public final class CourtSystem {
    private static final Random RNG = new Random();
    private static final Map<UUID, PendingTrial> TRIALS = new HashMap<>();

    private static class PendingTrial {
        int stage; // 0 = police transit (45t), 1 = waiting for player choice in RPG Dialogue, 2 = SIZO jail (360t)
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
        PoliceEntity cop = MemeEntities.POLICE.create(sw);
        if (cop != null) {
            cop.refreshPositionAndAngles(player.getX() + 1.8, player.getY(), player.getZ() + 1.8, player.getYaw() + 180f, 0f);
            sw.spawnEntity(cop);
        }

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 3, false, false));
        sw.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 1.2f, 1.8f);
        DialogueManager.showBanner(player, "§9§l🚔 ЗАТРИМАННЯ ПОЛІЦІЄЮ!", "§fВеземо до Палацу Правосуддя (Печерський Суд)…");

        PendingTrial trial = new PendingTrial();
        trial.stage = 0;
        trial.ticksLeft = 48;
        trial.returnPos = player.getBlockPos();
        TRIALS.put(player.getUuid(), trial);
    }

    public static void handleCourtChoice(ServerPlayerEntity player, int choice) {
        PendingTrial trial = TRIALS.get(player.getUuid());
        if (trial == null || trial.stage != 1) return;

        ServerWorld sw = player.getServerWorld();
        sw.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 1.1f, 0.55f);

        switch (choice) {
            case 0 -> { // Hire Top Lawyer (350 ₴) -> 85% Acquittal!
                if (RpSystem.spendUah(player, 350)) {
                    if (RNG.nextInt(100) < 85) {
                        finishAcquitted(player, "Топ-Адвокат розгромив обвинувачення! Справу закрито!");
                    } else {
                        finishFine(player, "Адвокат старався, але Суддя виписав мінімальний штраф -100 Рейтингу!");
                    }
                    TRIALS.remove(player.getUuid());
                } else {
                    DialogueManager.showBanner(player, "§cНЕДОСТАТНЬО ₴ ДЛЯ АДВОКАТА!", "§fДоведеться захищатися самостійно…");
                    rollSelfDefense(player, trial);
                }
            }
            case 1 -> { // Bribe Judge (Bribe Stack or 600 ₴) -> 85% instant dismissal, 15% plot twist!
                boolean paid = RpSystem.consumeItem(player, MemeItems.BRIBE_STACK, 1) || RpSystem.spendUah(player, 600);
                if (paid) {
                    if (RNG.nextInt(100) < 85) {
                        RpSystem.clearWanted(player, "Суддя «не побачив складу злочину»!");
                        finishAcquitted(player, "Суддя посміхнувся й закрив справу за «благодійний внесок»!");
                        TRIALS.remove(player.getUuid());
                    } else {
                        DialogueManager.showBanner(player, "§4§lСЮРПРИЗ! СУДДЯ ЧЕСНИЙ!", "§cЗа спробу підкупу — прямим рейсом у СІЗО!");
                        putInSizo(player, trial);
                    }
                } else {
                    DialogueManager.showBanner(player, "§cНЕМАЄ ХАБАРА / 600 ₴!", "§fСуддя розлютився і перейшов до вироку!");
                    rollSelfDefense(player, trial);
                }
            }
            case 3 -> { // Try to Escape! 35% epic escape, 65% SIZO + Wanted!
                if (RNG.nextInt(100) < 35) {
                    BlockPos plaza = SocialRatingManager.getCityPlazaPos();
                    if (plaza != null) {
                        player.teleport(sw, plaza.getX() + 0.5, plaza.getY() + 0.3, plaza.getZ() + 0.5, 0f, 0f);
                    }
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 240, 2));
                    RpSystem.addWanted(player, 2, "Втеча із зали Печерського Суду!");
                    DialogueManager.showBanner(player, "§e§l🏃 ЕПІЧНА ВТЕЧА!", "§fТи вискочив із зали суду! +2★ Розшуку!");
                    QuestManager.completeIfStage(player, QuestManager.Q_SURVIVE_COURT);
                    TRIALS.remove(player.getUuid());
                } else {
                    RpSystem.addWanted(player, 1, "Невдала втеча з суду!");
                    DialogueManager.showBanner(player, "§4§lВТЕЧА НЕ ВДАЛАСЯ!", "§cОхорона затримала тебе — СІЗО на 20 секунд!");
                    putInSizo(player, trial);
                }
            }
            default -> { // Choice 2: Free Self-Defense Speech!
                rollSelfDefense(player, trial);
            }
        }
    }

    private static void rollSelfDefense(ServerPlayerEntity player, PendingTrial trial) {
        int roll = RNG.nextInt(100);
        if (roll < 40) {
            finishFine(player, "Штраф -150 Рейтингу та громадські роботи!");
            TRIALS.remove(player.getUuid());
        } else if (roll < 75) {
            putInSizo(player, trial);
        } else {
            finishAcquitted(player, "Твоя промова розчулила зал! Виправданий + 200 ₴!");
            TRIALS.remove(player.getUuid());
        }
    }

    private static void finishFine(ServerPlayerEntity player, String subtitle) {
        RpSystem.spendUah(player, 150);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 240, 1));
        DialogueManager.showBanner(player, "§c§l⚖️ ВИРОК: ШТРАФ!", "§f" + subtitle);
        SocialRatingManager.addRating(player, -150, "Вирок Печерського Суду: Штраф");
        QuestManager.completeIfStage(player, QuestManager.Q_SURVIVE_COURT);
    }

    private static void finishAcquitted(ServerPlayerEntity player, String subtitle) {
        RpSystem.addUah(player, 200, "Компенсація від Суду!");
        player.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.5, player.getZ(), 24, 0.7, 0.7, 0.7, 0.1);
        DialogueManager.showBanner(player, "§a§l⚖️ ВИПРАВДАНИЙ!", "§f" + subtitle);
        SocialRatingManager.addRating(player, 100, "Суд виправдав тебе! +100");
        QuestManager.completeIfStage(player, QuestManager.Q_SURVIVE_COURT);
    }

    private static void putInSizo(ServerPlayerEntity player, PendingTrial trial) {
        BlockPos c = trial.courtOrigin;
        player.teleport(player.getServerWorld(), c.getX() + 2.5, c.getY() + 1.1, c.getZ() + 12.5, 180f, 0f);
        DialogueManager.showBanner(player, "§4§l⚖️ ВИРОК: СІЗО (20 СЕК)!", "§fТримання під вартою! (Або використай Пачку Хабарів!)");
        SocialRatingManager.addRating(player, -100, "Вирок Суду: СІЗО!");
        QuestManager.completeIfStage(player, QuestManager.Q_SURVIVE_COURT);
        trial.stage = 2;
        trial.ticksLeft = 400;
    }

    public static void releaseFromJailEarly(ServerPlayerEntity player) {
        PendingTrial trial = TRIALS.get(player.getUuid());
        if (trial != null && trial.stage == 2) {
            TRIALS.remove(player.getUuid());
            BlockPos plaza = SocialRatingManager.getCityPlazaPos();
            BlockPos dest = plaza != null ? plaza : trial.returnPos;
            player.teleport(player.getServerWorld(), dest.getX() + 0.5, dest.getY() + 0.5, dest.getZ() + 0.5, player.getYaw(), player.getPitch());
            DialogueManager.showBanner(player, "§a§lЗАСТАВУ ВНЕСЕНО!", "§fВас достроково звільнено із СІЗО!");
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

            if (trial.stage == 0 && trial.ticksLeft % 6 == 0) {
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 2.1, player.getZ(), 8, 0.5, 0.3, 0.5, 0.05);
                sw.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.7f, (trial.ticksLeft % 12 == 0) ? 1.8f : 1.15f);
            }

            if (trial.stage == 2 && trial.ticksLeft % 20 == 0) {
                player.sendMessage(Text.literal("§c§l[СІЗО] §fДо звільнення: §e" + (trial.ticksLeft / 20) + " сек"), true);
            }

            trial.ticksLeft--;
            if (trial.ticksLeft > 0) continue;

            if (trial.stage == 0) {
                // Teleport straight into the HUGE Permanent City Pechersk Court Palace!
                BlockPos courtPos = SocialRatingManager.getCourtPos();
                if (courtPos == null) {
                    int cx = player.getBlockX() + 30;
                    int cz = player.getBlockZ() + 30;
                    int cy = Math.max(64, sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, cx, cz));
                    courtPos = new BlockPos(cx, cy, cz);
                    MemeStructures.buildPecherskCourt(sw, courtPos);
                }
                trial.courtOrigin = courtPos;

                player.dismountVehicle();
                player.teleport(sw, courtPos.getX() + 8.5, courtPos.getY() + 1.2, courtPos.getZ() + 6.5, 0f, 0f);
                sw.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 1.0f, 0.7f);

                DialogueManager.showBanner(player, "§6§l⚖️ ПЕЧЕРСЬКИЙ СУД", "§fВстати, суд іде! Обери лінію захисту на екрані!");
                DialogueManager.open(player, "court_trial", "§6§l⚖️ СУДДЯ ПЕЧЕРСЬКОГО СУДУ", 0xFFFACC15,
                        "Громадянине " + player.getName().getString() + "! Вас звинувачують у нападі на шанованого олігарха та порушенні громадського порядку. Якою буде ваша лінія захисту?",
                        "Винайняти Топ-Адвоката (350 ₴ — 85% виправдання)",
                        "«Благодійний внесок» Судді (Хабар або 600 ₴)",
                        "Захищатися самому: «Це все попередники!» (Безкоштовно)",
                        "Рвонути до дверей — спробувати втекти з суду!");

                trial.stage = 1;
                trial.ticksLeft = 600; // 30s timeout if player closes screen without picking
            } else if (trial.stage == 1) {
                // Player closed dialogue without choosing -> default verdict
                rollSelfDefense(player, trial);
                if (trial.stage == 1) it.remove();
            } else if (trial.stage == 2) {
                BlockPos plaza = SocialRatingManager.getCityPlazaPos();
                BlockPos dest = plaza != null ? plaza : trial.returnPos;
                player.teleport(sw, dest.getX() + 0.5, dest.getY() + 0.5, dest.getZ() + 0.5, player.getYaw(), player.getPitch());
                DialogueManager.showBanner(player, "§a§lВИ НА ВОЛІ!", "§fТермін у СІЗО завершився — ласкаво просимо назад на Площу!");
                it.remove();
            }
        }
    }
}
