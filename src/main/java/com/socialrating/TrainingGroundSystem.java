package com.socialrating;

import net.minecraft.entity.EquipmentSlot;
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

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * REAL TCK MILITARY TRAINING GROUND SYSTEM ("Полігон «Десна-3000»") — v7.0.0!
 * - When caught by TCK without Draft Exemption, player is brought to the REAL built 34x34 Training Ground!
 * - Serves 90-150 seconds (1.5 - 2.5 minutes) with a live on-screen countdown!
 * - When time completes: celebratory "ДЕМБЕЛЬ!" banner + +200 ₴ + automatic return to Central Plaza!
 */
public final class TrainingGroundSystem {
    private static final Random RNG = new Random();
    private static final Map<UUID, Integer> TICKS_LEFT = new HashMap<>();
    private static final Map<UUID, Long> DRILL_COOLDOWN = new HashMap<>();

    private TrainingGroundSystem() {}

    public static void clear() {
        TICKS_LEFT.clear();
        DRILL_COOLDOWN.clear();
    }

    public static void completeDrillBoost(ServerPlayerEntity sp) {
        if (!isOnTrainingGround(sp.getUuid())) {
            DialogueManager.showBanner(sp, "§2СЕРЖАНТ", "§f«Молодець, ти вже у запасі — тримайся в формі!»");
            return;
        }
        long now = System.currentTimeMillis();
        if (now < DRILL_COOLDOWN.getOrDefault(sp.getUuid(), 0L)) {
            DialogueManager.showBanner(sp, "§eПЕРЕПОЧИНЬ!", "§fНаступний норматив через кілька секунд!");
            return;
        }
        DRILL_COOLDOWN.put(sp.getUuid(), now + 12_000L);
        int cur = TICKS_LEFT.getOrDefault(sp.getUuid(), 0);
        TICKS_LEFT.put(sp.getUuid(), Math.max(20, cur - 300)); // -15 seconds!
        RpSystem.addUah(sp, 50, "Норматив на Полігоні!");
        sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.5f);
        DialogueManager.showBanner(sp, "§a✓ НОРМАТИВ ЗДАНО!", "§e-15 секунд до дембеля §fта §6+50 ₴§f!");
    }

    public static boolean isOnTrainingGround(UUID id) {
        return TICKS_LEFT.containsKey(id);
    }

    public static int getSecondsLeft(ServerPlayerEntity sp) {
        return Math.max(0, TICKS_LEFT.getOrDefault(sp.getUuid(), 0) / 20);
    }

    public static void sendToTrainingGround(ServerPlayerEntity sp) {
        if (isOnTrainingGround(sp.getUuid())) return;
        ServerWorld sw = sp.getServerWorld();
        BlockPos poligon = SocialRatingManager.getTrainingGroundPos();
        if (poligon == null) {
            poligon = sp.getBlockPos().add(90, 0, 90);
        }

        sp.dismountVehicle();
        sw.spawnParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 1.0, sp.getZ(), 45, 1.5, 1.0, 1.5, 0.08);
        sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 0.9f, 1.3f);

        sp.teleport(sw, poligon.getX() + 23.5, poligon.getY() + 1.2, poligon.getZ() + 12.5, 0f, 0f);
        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 35, 0));
        if (sp.getEquippedStack(EquipmentSlot.HEAD).isEmpty()) {
            sp.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        }
        if (!sp.getInventory().contains(new ItemStack(Items.BOW))) {
            sp.getInventory().offerOrDrop(new ItemStack(Items.BOW, 1));
            sp.getInventory().offerOrDrop(new ItemStack(Items.ARROW, 16));
        }

        // Random service duration: 90 to 150 seconds (1.5 to 2.5 minutes)!
        int seconds = 90 + RNG.nextInt(61);
        TICKS_LEFT.put(sp.getUuid(), seconds * 20);

        DialogueManager.showBanner(sp, "§2§l🚐 ПОЛІГОН «ДЕСНА-3000»", "§fНемає Броні! Навчання триватиме " + formatTime(seconds) + " (потім повернемо в місто!)");
        SocialRatingManager.addRating(sp, -50, "Попався ТЦК без Броні! -50");
    }

    public static void tick(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Integer>> it = TICKS_LEFT.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> e = it.next();
            ServerPlayerEntity sp = server.getPlayerManager().getPlayer(e.getKey());
            if (sp == null) {
                it.remove();
                continue;
            }
            int left = e.getValue() - 1;
            if (left <= 0) {
                it.remove();
                returnToCity(sp);
                continue;
            }
            e.setValue(left);

            // Live clean on-screen countdown every second in ActionBar (zero chat spam!)
            if (left % 20 == 0) {
                int sec = left / 20;
                sp.sendMessage(Text.literal("§2§l[🪖 ПОЛІГОН] §fДо повернення в місто: §e" + formatTime(sec) + " §7(Поговори з Сержантом або стріляй по мішенях!)"), true);
            }

            // Keep recruit on the Training Ground perimeter until demobilized!
            if (left % 40 == 0 && !sp.isCreative()) {
                BlockPos poligon = SocialRatingManager.getTrainingGroundPos();
                if (poligon != null) {
                    BlockPos center = poligon.add(24, 1, 24);
                    if (sp.getBlockPos().getSquaredDistance(center) > 1050.0) {
                        sp.teleport(sp.getServerWorld(), center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, sp.getYaw(), sp.getPitch());
                        DialogueManager.showBanner(sp, "§cСТІЙ, БОЄЦЬ!", "§fЗ полігону не втечеш! Залишилось: " + formatTime(left / 20));
                    }
                }
            }
        }
    }

    private static void returnToCity(ServerPlayerEntity sp) {
        BlockPos plaza = SocialRatingManager.getCityPlazaPos();
        if (plaza != null) {
            sp.dismountVehicle();
            sp.teleport(sp.getServerWorld(), plaza.getX() + 0.5, plaza.getY() + 0.3, plaza.getZ() + 0.5, 0f, 0f);
        }
        sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.2f);
        RpSystem.addUah(sp, 220, "Пройшов підготовку на Полігоні!");
        SocialRatingManager.addRating(sp, 50, "Повернення з Полігону! +50");
        QuestManager.completeIfStage(sp, QuestManager.Q_PASS_TCK);
        DialogueManager.showBanner(sp, "§a§l🎖 ДЕМБЕЛЬ! ТИ В МІСТІ!", "§6+220 ₴ §fта §e+50 Рейтингу! §7(Купи Бронь у Лікаря ВЛК!)");
    }

    private static String formatTime(int totalSeconds) {
        int m = totalSeconds / 60;
        int s = totalSeconds % 60;
        return m + ":" + (s < 10 ? "0" : "") + s;
    }
}
