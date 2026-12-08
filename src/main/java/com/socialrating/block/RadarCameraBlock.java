package com.socialrating.block;

import com.socialrating.RpSystem;
import com.socialrating.item.MemeItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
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

/**
 * Speed Trap "Камера Штрафів" + Secret Slap Glove Smash!
 */
public class RadarCameraBlock extends Block {
    public RadarCameraBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (stack.isOf(MemeItems.SLAP_GLOVE)) {
            if (!world.isClient && world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
                sw.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
                sw.playSound(null, pos, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 1.0f, 1.6f);
                sw.spawnParticles(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.05);
                sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 2));
                RpSystem.addUah(sp, 180, "Розбив камеру штрафів!");
                RpSystem.addWanted(sp, 1, "Знищення камери штрафів!");
                sp.sendMessage(Text.literal("§e§l[📸 КАМЕРУ ЗНЕСЕНО!] §fУсі водії міста аплодують тобі! +2 Смарагди + 180 ₴!"), false);
            }
            return ItemActionResult.SUCCESS;
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§c§l[КАМЕРА ШТРАФІВ] §fФіксує біг та швидку їзду на велосипеді в радіусі 8 блоків! Штраф: -35 Рейтингу."), true);
        }
        return ActionResult.SUCCESS;
    }
}
