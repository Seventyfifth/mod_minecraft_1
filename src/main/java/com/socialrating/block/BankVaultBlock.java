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

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Interactive "🔐 Сейф ПриватБанку" — High-Risk Multiplayer Heist!
 * Right-click with Flipper Zero to crack open:
 * - Pays 1400-2600 ₴ (more for Hackers!) + Diamonds & Emeralds!
 * - Triggers Server-Wide Bank Alarm + 4★ Wanted Level + Police SWAT Wave!
 */
public class BankVaultBlock extends Block {
    private static final Random RNG = new Random();
    private static final Map<BlockPos, Long> VAULT_COOLDOWNS = new HashMap<>();

    public BankVaultBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!stack.isOf(MemeItems.FLIPPER_ZERO)) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!world.isClient && world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
            long now = System.currentTimeMillis();
            long until = VAULT_COOLDOWNS.getOrDefault(pos, 0L);
            if (now < until && !sp.isCreative()) {
                long left = (until - now) / 1000L;
                sp.sendMessage(Text.literal("§c§l[🔐 СЕЙФ ПОРОЖНІЙ] §fІнкасатори привезуть гроші через §e" + left + " сек§f!"), false);
                return ItemActionResult.SUCCESS;
            }
            VAULT_COOLDOWNS.put(pos, now + 180_000L); // 3 minute heist cooldown

            boolean isHacker = (RpSystem.getProfession(sp) == RpSystem.PROF_HACKER);
            int lootUah = (isHacker ? 1900 : 1400) + RNG.nextInt(800);
            int diamonds = 3 + RNG.nextInt(4);
            int emeralds = 5 + RNG.nextInt(5);

            RpSystem.addUah(sp, lootUah, "ПОГРАБУВАННЯ ПРИВАТБАНКУ!");
            sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, diamonds));
            sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, emeralds));
            RpSystem.addWanted(sp, 4, "Пограбування Сейфу ПриватБанку!");
            SocialRatingManager.addRating(sp, -180, "ПОГРАБУВАННЯ БАНКУ! -180", MemeItems.ANIM_FLIPPER);
            com.socialrating.QuestManager.completeIfStage(sp, com.socialrating.QuestManager.Q_HEIST_VAULT);

            sw.playSound(null, pos, SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.BLOCKS, 1.3f, 1.35f);
            sw.playSound(null, pos, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 1.1f, 1.2f);
            sw.spawnParticles(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 4, 0.5, 0.5, 0.5, 0.05);
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 35, 0.9, 0.7, 0.9, 0.12);

            for (ServerPlayerEntity other : sw.getServer().getPlayerManager().getPlayerList()) {
                other.sendMessage(Text.literal("§4§l[🚨 ТРИВОГА ПРИВАТБАНКУ!!] §cГравець §e" + sp.getName().getString()
                        + " §cзламав Сейф на §6" + lootUah + " ₴ §cі отримав ★★★★ РОЗШУКУ! Поліція виїхала!"), false);
            }
        }
        return ItemActionResult.SUCCESS;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§2§l[🔐 СЕЙФ ПРИВАТБАНКУ] §fБроньований замок! Для злому потрібен §bФліппер-Зеро §7(продається на Чорному Ринку в підвалі!)."), false);
        }
        return ActionResult.SUCCESS;
    }
}
