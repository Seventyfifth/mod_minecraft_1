package com.socialrating;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.socialrating.block.MemeBlocks;
import com.socialrating.block.SlotMachineBlock;
import com.socialrating.entity.DoctorEntity;
import com.socialrating.entity.KolomoyskyEntity;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.entity.TckOfficerEntity;
import com.socialrating.item.MemeItems;
import com.socialrating.network.RatingSyncPayload;
import com.socialrating.network.SlotPayloads;
import com.socialrating.sound.MemeSounds;
import com.socialrating.world.MemeStructures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Blocks;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class SocialRatingMod implements ModInitializer {
    public static final String MOD_ID = "socialrating";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(RatingSyncPayload.PACKET_ID, RatingSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SlotPayloads.OpenSlotScreenPayload.PACKET_ID, SlotPayloads.OpenSlotScreenPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SlotPayloads.SlotSpinResultPayload.PACKET_ID, SlotPayloads.SlotSpinResultPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SlotPayloads.SpinSlotRequestPayload.PACKET_ID, SlotPayloads.SpinSlotRequestPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SlotPayloads.SpinSlotRequestPayload.PACKET_ID, (payload, context) -> {
            context.server().execute(() -> SlotMachineBlock.handleServerSpin(context.player(), payload.pos()));
        });

        MemeSounds.init();
        MemeEntities.init();
        MemeBlocks.init();
        MemeItems.init();

        ServerLifecycleEvents.SERVER_STARTED.register(SocialRatingManager::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(SocialRatingManager::save);
        ServerTickEvents.END_SERVER_TICK.register(SocialRatingManager::onServerTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity p = handler.player;
            SocialRatingManager.syncOnJoin(p);
            p.sendMessage(Text.literal("§a§l[СОЦІАЛЬНИЙ РЕЙТИНГ 3000] §fНапиши §e/rating kit§f, щоб отримати всі 7 мемних предметів!"), false);
        });

        // Hitting a villager = HUGE Social Rating penalty!
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity sp && entity instanceof VillagerEntity) {
                SocialRatingManager.addRating(sp, -100, "Побиття шанованого жителя! -100!");
            }
            return ActionResult.PASS;
        });

        // Mining ores boosts rating, breaking beds penalizes!
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)
                        || state.isOf(Blocks.EMERALD_ORE) || state.isOf(Blocks.DEEPSLATE_EMERALD_ORE)) {
                    SocialRatingManager.addRating(sp, 25, "Внесок в економіку! +25!");
                } else if (state.isOf(Blocks.RED_BED) || state.isOf(Blocks.WHITE_BED)) {
                    SocialRatingManager.addRating(sp, -40, "Руйнування житла громадян!");
                }
            }
        });

        // /rating command (check, kit, set, add)
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("rating")
                    .executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        int r = SocialRatingManager.getRating(sp);
                        sp.sendMessage(Text.literal("§e§l[РЕЙТИНГ] §f" + r + " — §b" + SocialRatingManager.rankName(r)), false);
                        return 1;
                    })
                    .then(CommandManager.literal("kit").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.SLAP_GLOVE));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.MEME_PHONE));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.TURBO_VAPE));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BRIBE_STACK, 3));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.MICRO_LOAN, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.GRANNY_SLIPPER));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.SANITY_PILL, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRIVAT_COFFEE, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.MEGAPHONE, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.STATION_SHAWARMA, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ATB_BAG, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.POWERBANK, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRESIDENT_BIKE, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.KOLOMOYSKY_SPAWN_EGG, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.DOCTOR_SPAWN_EGG, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.TCK_SPAWN_EGG, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeBlocks.PRIVAT_ATM, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeBlocks.SLOT_MACHINE, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeBlocks.RADAR_CAMERA, 1));
                        sp.sendMessage(Text.literal("§a§l[МЕМ-НАБІР 3.0] §fВидано ВСІ предмети, блоки, Велосипед, Коломойського, Лікаря і ТЦК!"), false);
                        return 1;
                    }))
                    .then(CommandManager.literal("quest").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        sp.sendMessage(Text.literal("§b§l[АКТИВНИЙ КВЕСТ] §f" + QuestManager.getQuestLabel(sp)), false);
                        return 1;
                    }))
                    .then(CommandManager.literal("doctor").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        DoctorEntity doc = MemeEntities.DOCTOR.create(sp.getServerWorld());
                        if (doc != null) {
                            var look = sp.getRotationVector();
                            doc.refreshPositionAndAngles(sp.getX() + look.x * 2.5, sp.getY(), sp.getZ() + look.z * 2.5, sp.getYaw() + 180f, 0f);
                            sp.getServerWorld().spawnEntity(doc);
                            sp.sendMessage(Text.literal("§f§l[ЛІКАР ВЛК] §fПринеси 4 смарагди або Пачку Хабарів — випишу Бронь від ТЦК!"), false);
                        }
                        return 1;
                    }))
                    .then(CommandManager.literal("tck").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        TckOfficerEntity tck = MemeEntities.TCK_OFFICER.create(sp.getServerWorld());
                        if (tck != null) {
                            var look = sp.getRotationVector();
                            tck.refreshPositionAndAngles(sp.getX() + look.x * 3.5, sp.getY(), sp.getZ() + look.z * 3.5, sp.getYaw() + 180f, 0f);
                            sp.getServerWorld().spawnEntity(tck);
                            sp.sendMessage(Text.literal("§2§l[ТЦК] §fГромадянине, покажіть військово-облікові документи!"), false);
                        }
                        return 1;
                    }))
                    .then(CommandManager.literal("law").executes(ctx -> {
                        SocialRatingManager.cycleLaw(ctx.getSource().getServer());
                        return 1;
                    }))
                    .then(CommandManager.literal("raid").executes(ctx -> {
                        SocialRatingManager.triggerTaxRaid(ctx.getSource().getServer());
                        return 1;
                    }))
                    .then(CommandManager.literal("build")
                            .then(CommandManager.literal("privat").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                var pos = sp.getBlockPos().offset(sp.getHorizontalFacing(), 5);
                                MemeStructures.buildPrivatBank(sp.getServerWorld(), pos);
                                sp.sendMessage(Text.literal("§2§l[ПОБУДОВА] §fПобудовано Відділення ПриватБанку з Коломойським, 2 банкоматами й велосипедом!"), false);
                                return 1;
                            }))
                            .then(CommandManager.literal("kpp").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                var pos = sp.getBlockPos().offset(sp.getHorizontalFacing(), 5);
                                MemeStructures.buildTaxCheckpoint(sp.getServerWorld(), pos);
                                sp.sendMessage(Text.literal("§c§l[ПОБУДОВА] §fПобудовано Блокпост Податкової з Камерою Штрафів та Інспекторами!"), false);
                                return 1;
                            }))
                            .then(CommandManager.literal("casino").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                var pos = sp.getBlockPos().offset(sp.getHorizontalFacing(), 5);
                                MemeStructures.buildUndergroundCasino(sp.getServerWorld(), pos);
                                sp.sendMessage(Text.literal("§6§l[ПОБУДОВА] §fПобудовано Підпільне Казино «Лас-Дніпро» з 3 автоматами 777!"), false);
                                return 1;
                            }))
                            .then(CommandManager.literal("court").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                var pos = sp.getBlockPos().offset(sp.getHorizontalFacing(), 5);
                                MemeStructures.buildPecherskCourt(sp.getServerWorld(), pos);
                                sp.sendMessage(Text.literal("§6§l[ПОБУДОВА] §fПобудовано Печерський Суд із Суддею, прапором України та камерою СІЗО!"), false);
                                return 1;
                            }))
                            .then(CommandManager.literal("city").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                var pos = sp.getBlockPos().offset(sp.getHorizontalFacing(), 4);
                                MemeStructures.buildUkrainianCity(sp.getServerWorld(), pos);
                                sp.sendMessage(Text.literal("§e§l[🇺🇦 МІСТО НЕЗЛАМНОСТІ] §fЗгенеровано квартал: АТБ, Нова Пошта, ПриватБанк, ВЛК, Казино, Суд, Прапор України, ТЦК та Поліція!"), false);
                                return 1;
                            })))
                    .then(CommandManager.literal("kolomoysky").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        KolomoyskyEntity npc = MemeEntities.KOLOMOYSKY.create(sp.getServerWorld());
                        if (npc != null) {
                            var look = sp.getRotationVector();
                            npc.refreshPositionAndAngles(sp.getX() + look.x * 2.5, sp.getY(), sp.getZ() + look.z * 2.5, sp.getYaw() + 180f, 0f);
                            sp.getServerWorld().spawnEntity(npc);
                            sp.sendMessage(Text.literal("§2§l[Коломойский] §fЗдарова! Кофе идёшь пить? (Нажми ПКМ по мне!)"), false);
                        }
                        return 1;
                    }))
                    .then(CommandManager.literal("bike").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        PresidentBikeEntity bike = MemeEntities.PRESIDENT_BIKE.create(sp.getServerWorld());
                        if (bike != null) {
                            var look = sp.getRotationVector();
                            bike.refreshPositionAndAngles(sp.getX() + look.x * 2.2, sp.getY(), sp.getZ() + look.z * 2.2, sp.getYaw(), 0f);
                            sp.getServerWorld().spawnEntity(bike);
                            sp.sendMessage(Text.literal("§e§l[ВЕЛОСИПЕД] §fСідай на ПКМ — заграє «Слуга Народа» і ввімкнеться скін Зеленського!"), false);
                        }
                        return 1;
                    }))
                    .then(CommandManager.literal("add")
                            .then(CommandManager.argument("amount", IntegerArgumentType.integer(-5000, 5000))
                                    .executes(ctx -> {
                                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                        int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                        SocialRatingManager.addRating(sp, amt, "Рішення адміністрації");
                                        return 1;
                                    })))
                    .then(CommandManager.literal("set")
                            .then(CommandManager.argument("amount", IntegerArgumentType.integer(-5000, 50000))
                                    .executes(ctx -> {
                                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                        int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                        SocialRatingManager.setRating(sp, amt, "Перерахунок рейтингу");
                                        return 1;
                                    })))
            );
        });
    }
}
