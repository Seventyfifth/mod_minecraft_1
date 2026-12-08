package com.socialrating;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.socialrating.entity.KolomoyskyEntity;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import com.socialrating.item.MemeItems;
import com.socialrating.network.RatingSyncPayload;
import com.socialrating.sound.MemeSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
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
        MemeSounds.init();
        MemeEntities.init();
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
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRESIDENT_BIKE, 1));
                        sp.getInventory().offerOrDrop(new ItemStack(MemeItems.KOLOMOYSKY_SPAWN_EGG, 1));
                        sp.sendMessage(Text.literal("§a§l[МЕМ-НАБІР] §fВидано всі предмети, Велосипед «Слуга Народа» та Яйце Коломойського!"), false);
                        return 1;
                    }))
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
