package com.socialrating;

import com.socialrating.item.MemeItems;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 5-Step Story Quest Chain displayed right on the HUD!
 */
public final class QuestManager {
    public static final int Q_DRINK_COFFEE = 0;
    public static final int Q_RIDE_BIKE = 1;
    public static final int Q_GET_EXEMPTION = 2;
    public static final int Q_SPIN_CASINO = 3;
    public static final int Q_USE_UA_ITEM = 4;
    public static final int Q_ALL_DONE = 5;

    private static final Map<UUID, Integer> PROGRESS = new HashMap<>();

    private QuestManager() {}

    public static void clear() {
        PROGRESS.clear();
    }

    public static int getStage(ServerPlayerEntity player) {
        return PROGRESS.getOrDefault(player.getUuid(), 0);
    }

    public static String getQuestLabel(ServerPlayerEntity player) {
        return switch (getStage(player)) {
            case Q_DRINK_COFFEE -> "1/5: Випий Каву з Привату";
            case Q_RIDE_BIKE -> "2/5: Поїдь на Велосипеді";
            case Q_GET_EXEMPTION -> "3/5: Отримай Бронь у Лікаря ВЛК";
            case Q_SPIN_CASINO -> "4/5: Крутни слоти в Казино 777";
            case Q_USE_UA_ITEM -> "5/5: Використай Пакет АТБ/Шаурму/Павербанк";
            default -> "Усі квести пройдено! (Легенда)";
        };
    }

    public static void completeIfStage(ServerPlayerEntity player, int requiredStage) {
        int current = getStage(player);
        if (current != requiredStage) return;

        int next = current + 1;
        PROGRESS.put(player.getUuid(), next);

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.9f, 1.15f);

        switch (requiredStage) {
            case Q_DRINK_COFFEE -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 4));
                player.sendMessage(Text.literal("§a§l[КВЕСТ 1/5 ВИКОНАНО!] §fНагорода: +4 Смарагди та +100 Рейтингу!"), false);
                SocialRatingManager.addRating(player, 100, "Квест: Кава з Олігархом! +100");
            }
            case Q_RIDE_BIKE -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 2));
                player.sendMessage(Text.literal("§a§l[КВЕСТ 2/5 ВИКОНАНО!] §fНагорода: +2 Алмази та +120 Рейтингу!"), false);
                SocialRatingManager.addRating(player, 120, "Квест: Народний Президент! +120");
            }
            case Q_GET_EXEMPTION -> {
                player.getInventory().offerOrDrop(new ItemStack(MemeItems.BRIBE_STACK, 2));
                player.sendMessage(Text.literal("§a§l[КВЕСТ 3/5 ВИКОНАНО!] §fНагорода: 2 Пачки Хабарів та +150 Рейтингу!"), false);
                SocialRatingManager.addRating(player, 150, "Квест: Імунітет ВЛК! +150");
            }
            case Q_SPIN_CASINO -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.GOLDEN_APPLE, 2));
                player.sendMessage(Text.literal("§a§l[КВЕСТ 4/5 ВИКОНАНО!] §fНагорода: 2 Золоті яблука та +100 Рейтингу!"), false);
                SocialRatingManager.addRating(player, 100, "Квест: Фарт у Лас-Дніпро! +100");
            }
            case Q_USE_UA_ITEM -> {
                player.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 5));
                player.getInventory().offerOrDrop(new ItemStack(Items.NETHERITE_INGOT, 1));
                player.sendMessage(Text.literal("§6§l[УСІ 5 КВЕСТІВ ПРОЙДЕНО!] §eТи — Легенда Сучасної України! Нагорода: 5 Алмазів + Незерит + 300 Рейтингу!"), false);
                SocialRatingManager.addRating(player, 300, "ФІНАЛЬНИЙ КВЕСТ! +300");
            }
            default -> {}
        }
    }
}
