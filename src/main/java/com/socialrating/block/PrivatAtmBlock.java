package com.socialrating.block;

import com.socialrating.RpSystem;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Interactive "Банкомат ПриватБанку":
 * - Right-click with Emerald: deposit/cashback roulette!
 * - Smack with Slap Glove or Granny Slipper: ATM panics and spits out emeralds (but -40 rating for vandalism!)
 * - Right-click empty hand: checks VIP status & dispenses free Privat Coffee if rating >= 1200!
 */
public class PrivatAtmBlock extends Block {
    private static final Random RNG = new Random();

    public PrivatAtmBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND) {
            return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        // 0. Flipper Zero ATM Hack!
        if (stack.isOf(MemeItems.FLIPPER_ZERO)) {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (sp.getItemCooldownManager().isCoolingDown(stack.getItem())) return ItemActionResult.CONSUME;
                sp.getItemCooldownManager().set(stack.getItem(), 160);
                boolean isHacker = (RpSystem.getProfession(sp) == RpSystem.PROF_HACKER);
                if (RNG.nextInt(100) < (isHacker ? 70 : 50)) {
                    int cash = (isHacker ? 550 : 380) + RNG.nextInt(350);
                    RpSystem.addUah(sp, cash, "Злом Банкомату (Фліппер-Зеро)!");
                    RpSystem.addWanted(sp, 2, "Злом банкомату Приват24!");
                    world.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.8f);
                    if (world instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 25, 0.5, 0.5, 0.5, 0.1);
                    }
                    sp.sendMessage(Text.literal("§6§l[🐬 ХАКЕРСЬКИЙ УСПІХ!] §fБанкомат видав §a+" + cash + " ₴§f! Тікай — спрацювала сигналізація!"), false);
                } else {
                    RpSystem.addWanted(sp, 2, "Невдала спроба злому банкомату!");
                    world.playSound(null, pos, SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.BLOCKS, 1.2f, 0.6f);
                    sp.sendMessage(Text.literal("§c§l[🚨 СИГНАЛІЗАЦІЯ!] §fБанкомат заблокував Фліппер-Зеро й викликав Поліцію!"), false);
                }
            }
            return ItemActionResult.SUCCESS;
        }

        // 1. Slap / Slipper Vandalism Jackpot!
        if (stack.isOf(MemeItems.SLAP_GLOVE) || stack.isOf(MemeItems.GRANNY_SLIPPER)) {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (sp.getItemCooldownManager().isCoolingDown(stack.getItem())) {
                    return ItemActionResult.CONSUME;
                }
                sp.getItemCooldownManager().set(stack.getItem(), 80);
                int loot = 2 + RNG.nextInt(3);
                sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, loot));
                RpSystem.addUah(sp, 120, "Трусонув банкомат!");
                RpSystem.addWanted(sp, 1, "Вандалізм банкомату!");
                world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 0.9f, 1.4f);
                if (world instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.05);
                }
                sp.sendMessage(Text.literal("§2§l[БАНКОМАТ] §cПОМИЛКА 404! §fЗ переляку виплюнув §a+" + loot + " смарагдів §fі §6+120 ₴§f!"), false);
                SocialRatingManager.addRating(sp, -45, "Вандалізм банкомату! -45");
            }
            return ItemActionResult.SUCCESS;
        }

        // 2. Emerald Deposit & Cashback!
        if (stack.isOf(Items.EMERALD)) {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (!player.isCreative()) {
                    stack.decrement(1);
                }
                int roll = RNG.nextInt(100);
                if (roll < 50) {
                    int reward = SocialRatingManager.isBribeDay() ? 4 : 2;
                    sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, reward));
                    world.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.3f);
                    if (world instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 14, 0.4, 0.4, 0.4, 0.1);
                    }
                    sp.sendMessage(Text.literal("§2§l[ПРИВАТ24] §fДепозит + кешбек! Видано §a" + reward + " смарагдів§f!"), false);
                    SocialRatingManager.addRating(sp, 30, "Чесний вкладник +30");
                } else if (roll < 80) {
                    sp.getInventory().offerOrDrop(new ItemStack(Items.GOLDEN_APPLE, 1));
                    world.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.BLOCKS, 0.9f, 1.2f);
                    sp.sendMessage(Text.literal("§2§l[ПРИВАТ24] §fБонус за лояльність: §6Золоте яблуко§f!"), false);
                    SocialRatingManager.addRating(sp, 40, "VIP-кешбек Привату! +40");
                } else {
                    world.playSound(null, pos, SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.BLOCKS, 1.0f, 0.7f);
                    sp.sendMessage(Text.literal("§2§l[ПРИВАТ24] §cТермінал завис і з'їв смарагд! §7(Підказка: вдар його Лапою Ляпаса…)"), false);
                }
            }
            return ItemActionResult.SUCCESS;
        }

        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            int rating = SocialRatingManager.getRating(sp);
            world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.8f, 1.5f);
            if (rating >= 1200) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRIVAT_COFFEE, 1));
                sp.sendMessage(Text.literal("§2§l[ПРИВАТ24 VIP] §fРейтинг " + rating + "! Тримай безкоштовну §aКаву з Привату§f! (Смарагд = депозит)"), false);
            } else {
                sp.sendMessage(Text.literal("§2§l[ПРИВАТ24] §fТвій рейтинг: §e" + rating + "§f. Встав §aСмарагд§f для кешбеку або підніми рейтинг до 1200 для VIP-кави!"), false);
            }
        }
        return ActionResult.SUCCESS;
    }
}
