package com.socialrating;

import com.socialrating.entity.MemeEntities;
import com.socialrating.item.MemeItems;
import com.socialrating.network.DialoguePayloads;
import com.socialrating.sound.MemeSounds;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/**
 * Central RPG Dialogue & On-Screen Cinematic Title Manager (v7.0.0)!
 * Replaces chat spam with real RPG interactive choice screens and dramatic screen titles!
 */
public final class DialogueManager {
    private DialogueManager() {}

    /**
     * Shows a clean cinematic Title + Subtitle directly on screen (never clutters chat!).
     */
    public static void showBanner(ServerPlayerEntity sp, String title, String subtitle) {
        sp.networkHandler.sendPacket(new TitleFadeS2CPacket(8, 55, 15));
        sp.networkHandler.sendPacket(new TitleS2CPacket(Text.literal(title)));
        sp.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(subtitle)));
    }

    public static void open(ServerPlayerEntity sp, String id, String speaker, int accentColor, String body, String... choices) {
        String packed = String.join("|", choices);
        ServerPlayNetworking.send(sp, new DialoguePayloads.OpenDialoguePayload(id, speaker, accentColor, body, packed));
    }

    public static void handleChoice(ServerPlayerEntity sp, String id, int choice) {
        ServerWorld sw = sp.getServerWorld();
        switch (id) {
            case "court_trial" -> CourtSystem.handleCourtChoice(sp, choice);

            case "metro_map" -> handleMetroTravel(sp, choice);

            case "diia_npc" -> {
                if (choice == 0) {
                    if (QuestManager.getStage(sp) == QuestManager.Q_TALK_DIIA) {
                        QuestManager.completeIfStage(sp, QuestManager.Q_TALK_DIIA);
                    } else {
                        showBanner(sp, "§bАКТУАЛЬНЕ ЗАВДАННЯ", QuestManager.getQuestLabel(sp));
                        sp.sendMessage(Text.literal(QuestManager.getStoryBriefing(sp)), true);
                    }
                } else if (choice == 1) {
                    if (RpSystem.spendUah(sp, 60)) {
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 2));
                        playOk(sp);
                        showBanner(sp, "§a+2 ЖЕТОНИ МЕТРО", "§fСплачено 60 ₴ у Центрі «Дія»");
                    } else {
                        showBanner(sp, "§cНЕДОСТАТНЬО ₴", "§fПотрібно 60 ₴ (зароби у Смартфоні → Робота)");
                    }
                } else if (choice == 2) {
                    RpSystem.openPhoneGui(sp);
                }
            }

            case "kolomoysky_npc" -> {
                if (choice == 0) {
                    sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), MemeSounds.KOLOMOYSKY_COFFEE, SoundCategory.NEUTRAL, 1.0f, 1.0f);
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRIVAT_COFFEE, 1));
                    showBanner(sp, "§2КОФЕ ИЗ ПРИВАТА", "§fКоломойский: «Кофе будешь пить? Держи!»");
                } else if (choice == 1) {
                    if (RpSystem.consumeItem(sp, Items.EMERALD, 1)) {
                        sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), MemeSounds.KOLOMOYSKY_DEAL, SoundCategory.NEUTRAL, 1.0f, 1.0f);
                        RpSystem.addUah(sp, 280, "Сделка с Коломойским");
                        SocialRatingManager.addRating(sp, 40, "Деловой партнёр! +40");
                        showBanner(sp, "§aСДЕЛКА ЗАКРЫТА!", "§6+280 ₴ §fи §e+40 Рейтинга");
                    } else {
                        showBanner(sp, "§eНЕТ ИЗУМРУДА", "§fКоломойский: «Принеси Изумруд — поговорим про нефть!»");
                    }
                } else if (choice == 2) {
                    sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), MemeSounds.KOLOMOYSKY_IDLE, SoundCategory.NEUTRAL, 1.0f, 1.0f);
                    showBanner(sp, "§2КОЛОМОЙСКИЙ", "§f«Сейф сзади не трогай, а то полиция мигом приедет!»");
                }
            }

            case "doctor_npc" -> {
                if (choice == 0) {
                    if (RpSystem.spendUah(sp, 550) || RpSystem.consumeItem(sp, Items.EMERALD, 4)) {
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.DRAFT_EXEMPTION, 1));
                        playOk(sp);
                        showBanner(sp, "§aБРОНЬ ВИПИСАНО!", "§fТримай документ в інвентарі при зустрічі з ТЦК");
                        QuestManager.completeIfStage(sp, QuestManager.Q_GET_EXEMPTION);
                    } else {
                        showBanner(sp, "§cПОТРІБНО 550 ₴ АБО 4 СМАРАГДИ", "§fЗароби гроші на роботі в Смартфоні!");
                    }
                } else if (choice == 1) {
                    if (RpSystem.spendUah(sp, 120)) {
                        sp.setHealth(sp.getMaxHealth());
                        RpSystem.addEnergy(sp, 60);
                        playOk(sp);
                        showBanner(sp, "§aПОВНЕ ЗЦІЛЕННЯ", "§fЗдоров'я 100% + 60% Енергії (-120 ₴)");
                    } else {
                        showBanner(sp, "§cПОТРІБНО 120 ₴", "§fЛікування коштує 120 ₴");
                    }
                } else if (choice == 2) {
                    if (RpSystem.spendUah(sp, 180)) {
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.SANITY_PILL, 1));
                        playOk(sp);
                        showBanner(sp, "§bТАБЛЕТКА ВИДАНА", "§fЗахист від податків на 60 сек (-180 ₴)");
                    } else {
                        showBanner(sp, "§cПОТРІБНО 180 ₴", "§fНедостатньо гривень");
                    }
                }
            }

            case "blackmarket_npc" -> {
                if (choice == 0) {
                    if (RpSystem.spendUah(sp, 650)) {
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.FLIPPER_ZERO, 1));
                        playOk(sp);
                        showBanner(sp, "§aКУПЛЕНО: Фліппер-Зеро", "§6-650 ₴ §f— зламуй сейф ПриватБанку!");
                        QuestManager.completeIfStage(sp, QuestManager.Q_BUY_FLIPPER);
                    } else {
                        showBanner(sp, "§cНЕДОСТАТНЬО ₴", "§fПотрібно §6650 ₴");
                    }
                } else if (choice == 1) {
                    buyItem(sp, MemeItems.FAKE_PASSPORT, 1, 450, "Підробний Паспорт");
                } else if (choice == 2) {
                    buyItem(sp, MemeItems.BRIBE_STACK, 1, 400, "Пачка Хабарів");
                } else if (choice == 3) {
                    buyItem(sp, MemeItems.HANDCUFFS, 1, 350, "Кайданки");
                }
            }

            case "shop_atb" -> {
                if (choice == 0) buyItem(sp, MemeItems.ENERGY_DRINK, 1, 130, "Енергетик Non-Stop");
                else if (choice == 1) buyItem(sp, MemeItems.ATB_BAG, 1, 300, "Пакет АТБ");
                else if (choice == 2) buyItem(sp, MemeItems.POWERBANK, 1, 350, "Павербанк");
                else if (choice == 3) {
                    if (RpSystem.spendUah(sp, 450)) {
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_HELMET, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_CHESTPLATE, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_LEGGINGS, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_BOOTS, 1));
                        playOk(sp);
                        showBanner(sp, "§9👕 БРОНЯ «АТБ-ТАКТІКАЛ»!", "§fПовний комплект видано (-450 ₴)! Бонус: Швидкість!");
                    } else {
                        showBanner(sp, "§cНЕДОСТАТНЬО ₴", "§fПовний комплект АТБ-Тактікал коштує 450 ₴!");
                    }
                }
            }

            case "shop_ashot" -> {
                if (choice == 0) buyItem(sp, MemeItems.STATION_SHAWARMA, 1, 95, "Шаурма з Вокзалу");
                else if (choice == 1) buyItem(sp, MemeItems.BORSCHT_BOWL, 1, 140, "Борщ із Пампушками");
                else if (choice == 2) buyItem(sp, MemeItems.PRIVAT_COFFEE, 1, 80, "Кава");
            }

            case "shop_uz" -> {
                if (choice == 0) buyItem(sp, MemeItems.UZ_TEA, 1, 75, "Чай Укрзалізниці");
                else if (choice == 1) buyItem(sp, MemeItems.STATION_SHAWARMA, 1, 95, "Вокзальна Шаурма");
                else if (choice == 2) buyItem(sp, MemeItems.BANDURA, 1, 850, "Бандура Незламності");
            }

            case "shop_np" -> {
                if (choice == 0) buyItem(sp, MemeItems.NOVA_POSHTA_BOX, 1, 220, "Посилка Нової Пошти");
                else if (choice == 1) RpSystem.startCourierDelivery(sp);
            }

            case "president_office" -> {
                if (choice == 0) {
                    showBanner(sp, "§6ПОТОЧНА ГЛАВА СЮЖЕТУ", QuestManager.getQuestLabel(sp));
                    sp.sendMessage(Text.literal(QuestManager.getStoryBriefing(sp)), false);
                } else if (choice == 1) {
                    if (!sp.getInventory().contains(new ItemStack(MemeItems.BOSS_COMPASS))) {
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BOSS_COMPASS, 1));
                        playOk(sp);
                        showBanner(sp, "§6БОСС-РАДАР ВИДАНО!", "§fПереможено босів: " + RpSystem.countDefeatedBosses(sp) + "/4");
                    } else {
                        showBanner(sp, "§6БОСИ МІСТА", "§fПереможено: " + RpSystem.countDefeatedBosses(sp) + " / 4 (ПКМ по Босс-Радару!)");
                    }
                }
            }

            case "sergeant_poligon" -> {
                if (choice == 0) {
                    if (!sp.getInventory().contains(new ItemStack(Items.BOW))) {
                        sp.getInventory().offerOrDrop(new ItemStack(Items.BOW, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(Items.ARROW, 24));
                        playOk(sp);
                        showBanner(sp, "§2ЗБРОЮ ВИДАНО!", "§fСтріляй по мішенях (кожне влучання скорочує термін!)");
                    } else {
                        TrainingGroundSystem.completeDrillBoost(sp);
                    }
                } else if (choice == 1) {
                    if (RpSystem.spendUah(sp, 950)) {
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PIXEL_HELMET, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PIXEL_CHESTPLATE, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PIXEL_LEGGINGS, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PIXEL_BOOTS, 1));
                        playOk(sp);
                        showBanner(sp, "§2🪖 БРОНЯ «ММ-14 ПІКСЕЛЬ»!", "§fПовний комплект видано (-950 ₴)! Бонус: NVG + Стійкість + Сила!");
                    } else {
                        showBanner(sp, "§cПОТРІБНО 950 ₴", "§fПовний комплект Тактичної Броні «Піксель» коштує 950 ₴!");
                    }
                } else if (choice == 2) {
                    int left = TrainingGroundSystem.getSecondsLeft(sp);
                    showBanner(sp, "§eДО ДЕМБЕЛЯ: " + left + " СЕК", "§fВиконуй вправи або стріляй по мішенях!");
                }
            }

            case "bench_dialogue" -> {
                if (choice == 0) {
                    RpSystem.addEnergy(sp, 45);
                    sp.heal(8.0f);
                    playOk(sp);
                    showBanner(sp, "§aВІДПОЧИНОК НА ЛАВЦІ", "§f+45% Енергії та відновлення здоров'я!");
                } else if (choice == 1) {
                    SocialRatingManager.addRating(sp, 25, "Погодував міських голубів! +25");
                    RpSystem.addUah(sp, 40, "Знайшов під лавкою!");
                    sw.spawnParticles(ParticleTypes.HEART, sp.getX(), sp.getY() + 1.2, sp.getZ(), 10, 0.7, 0.4, 0.7, 0.05);
                    showBanner(sp, "§e🐦 ГОЛУБИ ЗАДОВОЛЕНІ!", "§f+25 Рейтингу та знайдено +40 ₴ під лавкою!");
                } else if (choice == 2) {
                    showBanner(sp, "§bАКТУАЛЬНИЙ КВЕСТ", QuestManager.getQuestLabel(sp));
                }
            }

            default -> {}
        }
    }

    private static void handleMetroTravel(ServerPlayerEntity sp, int stationIdx) {
        BlockPos dest = SocialRatingManager.getMetroStationPos(stationIdx);
        if (dest == null) {
            showBanner(sp, "§cСТАНЦІЯ НЕДОСТУПНА", "§fМісто ще будується");
            return;
        }
        String[] names = {"Хрещатик (Центр)", "Контрактова (Південь)", "Оболонь (Житловий Захід)", "Лівобережна (Вокзал / ТЕЦ-5)"};
        String stName = (stationIdx >= 0 && stationIdx < names.length) ? names[stationIdx] : "Станція Метро";

        sp.dismountVehicle();
        ServerWorld sw = sp.getServerWorld();
        sp.teleport(sw, dest.getX() + 0.5, dest.getY() + 0.2, dest.getZ() + 0.5, sp.getYaw(), 0f);
        sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_MINECART_RIDING, SoundCategory.BLOCKS, 1.0f, 1.2f);
        sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 0.9f, 1.6f);
        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + 1.0, sp.getZ(), 22, 0.7, 0.6, 0.7, 0.1);
        showBanner(sp, "§2Ⓜ " + stName, "§fОбережно, двері відчиняються! Вихід на поверхню по сходах.");
        QuestManager.completeIfStage(sp, QuestManager.Q_RIDE_METRO);
    }

    private static void buyItem(ServerPlayerEntity sp, net.minecraft.item.Item item, int count, int cost, String label) {
        if (RpSystem.spendUah(sp, cost)) {
            sp.getInventory().offerOrDrop(new ItemStack(item, count));
            playOk(sp);
            showBanner(sp, "§aКУПЛЕНО: " + label, "§6-" + cost + " ₴ §7(Залишок: " + RpSystem.getUah(sp) + " ₴)");
        } else {
            showBanner(sp, "§cНЕДОСТАТНЬО ₴", "§fПотрібно §6" + cost + " ₴ §f(у тебе: " + RpSystem.getUah(sp) + " ₴)");
        }
    }

    private static void playOk(ServerPlayerEntity sp) {
        sp.getWorld().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.PLAYERS, 1.0f, 1.15f);
    }
}
