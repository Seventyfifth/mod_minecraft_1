package com.socialrating.block;

import com.socialrating.QuestManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import com.socialrating.network.SlotPayloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
 * Interactive Visual 3-Reel Casino "Три Сімки" Slot Machine!
 * Right-clicking opens the full animated SlotMachineScreen GUI on the client;
 * clicking SPIN sends SpinSlotRequestPayload to server for cheat-proof multiplayer rolls!
 */
public class SlotMachineBlock extends Block {
    private static final Random RNG = new Random();

    public SlotMachineBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(sp, new SlotPayloads.OpenSlotScreenPayload(pos));
        }
        return ItemActionResult.SUCCESS;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            ServerPlayNetworking.send(sp, new SlotPayloads.OpenSlotScreenPayload(pos));
        }
        return ActionResult.SUCCESS;
    }

    /**
     * Server-side spin handler invoked when the player clicks SPIN inside SlotMachineScreen!
     * Symbol IDs: 0 = "7", 1 = "💎", 2 = "🍀", 3 = "☕", 4 = "💀", 5 = "🤡"
     */
    public static void handleServerSpin(ServerPlayerEntity sp, BlockPos pos) {
        // Consume 1 Emerald or 1 Gold Ingot (free in Creative!)
        if (!sp.isCreative()) {
            boolean paid = takeOne(sp, Items.EMERALD) || takeOne(sp, Items.GOLD_INGOT);
            if (!paid) {
                ServerPlayNetworking.send(sp, new SlotPayloads.SlotSpinResultPayload(
                        4, 5, 4, 0, "Потрібен 1 Смарагд або 1 Золотий злиток!"
                ));
                return;
            }
        }

        QuestManager.completeIfStage(sp, QuestManager.Q_SPIN_CASINO);

        int roll = RNG.nextInt(100);
        int r1, r2, r3, tier;
        String msg;

        ServerWorld sw = sp.getServerWorld();
        if (roll < 14) {
            // MEGA JACKPOT 7-7-7!
            r1 = 0; r2 = 0; r3 = 0; tier = 3;
            msg = "МЕГА ДЖЕКПОТ 7-7-7! +8 Алмазів + 1 Незерит!";
            sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 8));
            sp.getInventory().offerOrDrop(new ItemStack(Items.NETHERITE_INGOT, 1));
            sw.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 1.0f, 1.0f);
            sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 45, 0.7, 0.8, 0.7, 0.2);
            SocialRatingManager.addRating(sp, 150, "ДЖЕКПОТ 7-7-7! +150");
        } else if (roll < 30) {
            // DIAMOND TRIPLE!
            r1 = 1; r2 = 1; r3 = 1; tier = 2;
            msg = "АЛМАЗНИЙ ВИГРАШ! +3 Алмази та +60 Рейтингу!";
            sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 3));
            sw.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.BLOCKS, 1.0f, 1.3f);
            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 22, 0.5, 0.5, 0.5, 0.1);
            SocialRatingManager.addRating(sp, 60, "Алмази в Казино! +60");
        } else if (roll < 54) {
            // LUCKY CLOVER / COFFEE WIN!
            int sym = RNG.nextBoolean() ? 2 : 3;
            r1 = sym; r2 = sym; r3 = sym; tier = 2;
            msg = "ВИГРАШ! +3 Смарагди та Золоте яблуко!";
            sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 3));
            sp.getInventory().offerOrDrop(new ItemStack(Items.GOLDEN_APPLE, 1));
            sw.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.4f);
            SocialRatingManager.addRating(sp, 30, "Фарт у Казино! +30");
        } else {
            // LOSS (ensure 3 reels aren't all equal)
            r1 = 2 + RNG.nextInt(4);
            r2 = 3 + RNG.nextInt(3);
            r3 = (r1 == r2) ? ((r1 + 1) % 6) : RNG.nextInt(6);
            tier = 1;
            msg = "Програш (-35 Рейтингу)! Ще один спін — і відіграєшся!";
            sw.playSound(null, pos, SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.BLOCKS, 0.9f, 0.8f);
            if (RNG.nextInt(4) == 0) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.MICRO_LOAN, 1));
                msg = "Програш! Автомат підсунув тобі Мікрозайм під 1000%…";
            }
            SocialRatingManager.addRating(sp, -35, "Програв у слоти -35");
        }

        ServerPlayNetworking.send(sp, new SlotPayloads.SlotSpinResultPayload(r1, r2, r3, tier, msg));
    }

    private static boolean takeOne(ServerPlayerEntity sp, net.minecraft.item.Item item) {
        for (int i = 0; i < sp.getInventory().size(); i++) {
            ItemStack st = sp.getInventory().getStack(i);
            if (st.isOf(item) && st.getCount() >= 1) {
                st.decrement(1);
                return true;
            }
        }
        return false;
    }
}
