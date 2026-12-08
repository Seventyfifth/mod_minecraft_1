package com.socialrating;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.socialrating.block.MemeBlocks;
import com.socialrating.block.SlotMachineBlock;
import com.socialrating.entity.BouncerEntity;
import com.socialrating.entity.DoctorEntity;
import com.socialrating.entity.KolomoyskyEntity;
import com.socialrating.entity.MemeBossEntity;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.entity.TckOfficerEntity;
import com.socialrating.item.MemeItems;
import com.socialrating.network.DialoguePayloads;
import com.socialrating.network.RatingSyncPayload;
import com.socialrating.network.RpPayloads;
import com.socialrating.network.SlotPayloads;
import com.socialrating.sound.MemeSounds;
import com.socialrating.world.MemeStructures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityArgumentType;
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

        // v6.0.0 Global RP & v7.0.0 RPG Dialogue Payloads!
        PayloadTypeRegistry.playS2C().register(RpPayloads.RpStateSyncPayload.PACKET_ID, RpPayloads.RpStateSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(RpPayloads.OpenPhoneScreenPayload.PACKET_ID, RpPayloads.OpenPhoneScreenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RpPayloads.RpActionPayload.PACKET_ID, RpPayloads.RpActionPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(DialoguePayloads.OpenDialoguePayload.PACKET_ID, DialoguePayloads.OpenDialoguePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(DialoguePayloads.DialogueChoicePayload.PACKET_ID, DialoguePayloads.DialogueChoicePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SlotPayloads.SpinSlotRequestPayload.PACKET_ID, (payload, context) -> {
            context.server().execute(() -> SlotMachineBlock.handleServerSpin(context.player(), payload.pos()));
        });

        ServerPlayNetworking.registerGlobalReceiver(RpPayloads.RpActionPayload.PACKET_ID, (payload, context) -> {
            context.server().execute(() -> RpSystem.handlePhoneAction(context.player(), payload.actionType(), payload.param()));
        });

        ServerPlayNetworking.registerGlobalReceiver(DialoguePayloads.DialogueChoicePayload.PACKET_ID, (payload, context) -> {
            context.server().execute(() -> DialogueManager.handleChoice(context.player(), payload.dialogueId(), payload.choiceIndex()));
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
            SocialRatingManager.ensureCityBuiltOnFirstJoin(p);
            SocialRatingManager.syncOnJoin(p);
            DialogueManager.showBanner(p, "§6§l🇺🇦 МЕГАПОЛІС НЕЗЛАМНОСТІ", "§f1024×1024 • Відкрий Смартфон «Дія» (ПКМ)!");
        });

        // Shahed Drone Kill Reward & Legacy Boss Handler!
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity.getCustomName() != null) {
                String cname = entity.getCustomName().getString();
                if (cname.contains("Шахед") && damageSource.getAttacker() instanceof ServerPlayerEntity killer) {
                    AirRaidSystem.onDroneShotDown(killer, entity);
                } else if (!(entity instanceof MemeBossEntity) && cname.contains("ГЛАВА ПОДАТКОВОЇ")) {
                    if (damageSource.getAttacker() instanceof ServerPlayerEntity sp) {
                        QuestManager.completeIfStage(sp, QuestManager.Q_DEFEAT_BOSS);
                    }
                }
            }
        });

        // Hitting a villager or peaceful city NPC = Rating penalty + Wanted Star!
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (entity instanceof VillagerEntity || entity instanceof BouncerEntity) {
                    SocialRatingManager.addRating(sp, -100, "Напад на громадянина! -100!");
                    RpSystem.addWanted(sp, 1, "Напад на мешканця міста!");
                }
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

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            // ================= /rp COMMAND (Global RP & Multiplayer!) =================
            dispatcher.register(CommandManager.literal("rp")
                    .executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        int prof = RpSystem.getProfession(sp);
                        sp.sendMessage(Text.literal("§b§l[📱 RP ПРОФІЛЬ] §6" + RpSystem.getUah(sp) + " ₴ §7(Банк: " + RpSystem.getBankUah(sp) + " ₴) §f| Професія: §e" + RpSystem.PROF_NAMES[prof]
                                + " §f| Розшук: §c" + RpSystem.getWanted(sp) + "★ §f| Енергія: §a" + RpSystem.getEnergy(sp) + "% §f| Боси: §6" + RpSystem.countDefeatedBosses(sp) + "/4"), false);
                        return 1;
                    })
                    .then(CommandManager.literal("phone").executes(ctx -> {
                        RpSystem.openPhoneGui(ctx.getSource().getPlayerOrThrow());
                        return 1;
                    }))
                    .then(CommandManager.literal("pay")
                            .then(CommandManager.argument("target", EntityArgumentType.player())
                                    .then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 1000000))
                                            .executes(ctx -> {
                                                ServerPlayerEntity sender = ctx.getSource().getPlayerOrThrow();
                                                ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                                int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                                if (sender == target) {
                                                    sender.sendMessage(Text.literal("§cНе можна переказати самому собі!"), false);
                                                    return 0;
                                                }
                                                if (RpSystem.spendUah(sender, amt)) {
                                                    RpSystem.addUah(target, amt, "Переказ від " + sender.getName().getString());
                                                    sender.sendMessage(Text.literal("§a§l[💳 МОНО-ПЕРЕКАЗ] §fПереказано §6" + amt + " ₴ §fгравцю §e" + target.getName().getString() + "§f!"), false);
                                                    target.sendMessage(Text.literal("§a§l[💳 МОНО-ПЕРЕКАЗ] §fГравець §e" + sender.getName().getString() + " §fскинув тобі §6+" + amt + " ₴§f!"), false);
                                                } else {
                                                    sender.sendMessage(Text.literal("§cНедостатньо ₴ у гаманці!"), false);
                                                }
                                                return 1;
                                            }))))
                    .then(CommandManager.literal("prank")
                            .then(CommandManager.argument("target", EntityArgumentType.player())
                                    .executes(ctx -> {
                                        ServerPlayerEntity sender = ctx.getSource().getPlayerOrThrow();
                                        ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "target");
                                        SecretChaosManager.triggerFriendPrank(sender, target);
                                        return 1;
                                    })))
                    .then(CommandManager.literal("alarm")
                            .executes(ctx -> {
                                AirRaidSystem.startAlarm(ctx.getSource().getServer(), AirRaidSystem.MODE_SHAHED);
                                return 1;
                            })
                            .then(CommandManager.literal("drone").executes(ctx -> {
                                AirRaidSystem.startAlarm(ctx.getSource().getServer(), AirRaidSystem.MODE_SHAHED);
                                return 1;
                            }))
                            .then(CommandManager.literal("ballistic").executes(ctx -> {
                                AirRaidSystem.startAlarm(ctx.getSource().getServer(), AirRaidSystem.MODE_BALLISTIC);
                                return 1;
                            })))
                    .then(CommandManager.literal("boss")
                            .then(CommandManager.argument("num", IntegerArgumentType.integer(1, 4))
                                    .executes(ctx -> {
                                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                        int num = IntegerArgumentType.getInteger(ctx, "num") - 1;
                                        MemeBossEntity boss = MemeEntities.MEME_BOSS.create(sp.getServerWorld());
                                        if (boss != null) {
                                            var look = sp.getRotationVector();
                                            boss.configureBoss(num);
                                            boss.refreshPositionAndAngles(sp.getX() + look.x * 5.0, sp.getY() + 0.5, sp.getZ() + look.z * 5.0, sp.getYaw() + 180f, 0f);
                                            boss.setTarget(sp);
                                            sp.getServerWorld().spawnEntity(boss);
                                        }
                                        return 1;
                                    })))
            );

            // ================= /rating COMMAND =================
            dispatcher.register(CommandManager.literal("rating")
                    .executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        int r = SocialRatingManager.getRating(sp);
                        sp.sendMessage(Text.literal("§e§l[РЕЙТИНГ] §f" + r + " — §b" + SocialRatingManager.rankName(r)), false);
                        return 1;
                    })
                    .then(CommandManager.literal("kit").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.MEME_PHONE));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BOSS_COMPASS));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.SLAP_GLOVE));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.GRANNY_SLIPPER));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.TAX_HAMMER));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.GOLD_CHAIN));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.CYBER_BATTERY));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRESIDENT_MACE));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.FLIPPER_ZERO));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.HANDCUFFS));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.FAKE_PASSPORT, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ENERGY_DRINK, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.TURBO_VAPE));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BRIBE_STACK, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRIVAT_COFFEE, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.MEGAPHONE, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.STATION_SHAWARMA, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BORSCHT_BOWL, 2));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.POWERBANK, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO_TOKEN, 16));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BANDURA, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.METRO2_KEY, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRESIDENT_BIKE, 1));
                        RpSystem.addUah(sp, 2000, "Адмін-набір 6.0");
                        sp.sendMessage(Text.literal("§a§l[МЕМ-НАБІР 6.0] §fВидано ВСІ предмети, артефакти 4 Босів, Фліппер-Зеро, Кайданки + 2000 ₴!"), false);
                        return 1;
                    }))
                    .then(CommandManager.literal("tp").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        var plaza = SocialRatingManager.getCityPlazaPos();
                        if (plaza != null) {
                            sp.teleport(sp.getServerWorld(), plaza.getX() + 0.5, plaza.getY() + 0.2, plaza.getZ() + 0.5, 0f, 0f);
                            sp.sendMessage(Text.literal("§e§l[МІСТО] §fТебе повернено на Центральну Площу Незалежності!"), true);
                        } else {
                            sp.sendMessage(Text.literal("§eМісто ще не побудовано — напиши /rating build city"), false);
                        }
                        return 1;
                    }))
                    .then(CommandManager.literal("alarm")
                            .executes(ctx -> {
                                AirRaidSystem.startAlarm(ctx.getSource().getServer(), AirRaidSystem.MODE_SHAHED);
                                return 1;
                            })
                            .then(CommandManager.literal("drone").executes(ctx -> {
                                AirRaidSystem.startAlarm(ctx.getSource().getServer(), AirRaidSystem.MODE_SHAHED);
                                return 1;
                            }))
                            .then(CommandManager.literal("ballistic").executes(ctx -> {
                                AirRaidSystem.startAlarm(ctx.getSource().getServer(), AirRaidSystem.MODE_BALLISTIC);
                                return 1;
                            })))
                    .then(CommandManager.literal("boss").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        SocialRatingManager.enterMetro2BossArena(sp);
                        return 1;
                    }))
                    .then(CommandManager.literal("story").executes(ctx -> {
                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                        sp.sendMessage(Text.literal(QuestManager.getStoryBriefing(sp)), false);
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
                                MemeStructures.buildPrivatBank(sp.getServerWorld(), sp.getBlockPos().offset(sp.getHorizontalFacing(), 5));
                                return 1;
                            }))
                            .then(CommandManager.literal("kpp").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                MemeStructures.buildTaxCheckpoint(sp.getServerWorld(), sp.getBlockPos().offset(sp.getHorizontalFacing(), 5));
                                return 1;
                            }))
                            .then(CommandManager.literal("casino").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                MemeStructures.buildUndergroundCasino(sp.getServerWorld(), sp.getBlockPos().offset(sp.getHorizontalFacing(), 5));
                                return 1;
                            }))
                            .then(CommandManager.literal("court").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                MemeStructures.buildPecherskCourt(sp.getServerWorld(), sp.getBlockPos().offset(sp.getHorizontalFacing(), 5));
                                return 1;
                            }))
                            .then(CommandManager.literal("city").executes(ctx -> {
                                ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                MemeStructures.buildUkrainianCity(sp.getServerWorld(), sp.getBlockPos().offset(sp.getHorizontalFacing(), 4));
                                sp.sendMessage(Text.literal("§e§l[🇺🇦 МІСТО НЕЗЛАМНОСТІ 6.0] §fЗгенеровано мега-місто, метро, ТЕЦ-5, Квартиру, Чорний Ринок і 4 Арени Босів!"), false);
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
                        }
                        return 1;
                    }))
                    .then(CommandManager.literal("add")
                            .then(CommandManager.argument("amount", IntegerArgumentType.integer(-5000, 5000))
                                    .executes(ctx -> {
                                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                        SocialRatingManager.addRating(sp, IntegerArgumentType.getInteger(ctx, "amount"), "Рішення адміністрації");
                                        return 1;
                                    })))
                    .then(CommandManager.literal("set")
                            .then(CommandManager.argument("amount", IntegerArgumentType.integer(-5000, 50000))
                                    .executes(ctx -> {
                                        ServerPlayerEntity sp = ctx.getSource().getPlayerOrThrow();
                                        SocialRatingManager.setRating(sp, IntegerArgumentType.getInteger(ctx, "amount"), "Перерахунок рейтингу");
                                        return 1;
                                    })))
            );
        });
    }
}
