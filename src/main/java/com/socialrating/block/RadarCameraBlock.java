package com.socialrating.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Speed Trap "Камера Штрафів":
 * Automatically detects sprinting, elytra-flying, or bicycle-speeding players within 8 blocks
 * (handled in SocialRatingManager.onServerTick) -> blinding FLASH + -35 Social Rating fine!
 */
public class RadarCameraBlock extends Block {
    public RadarCameraBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§c§l[КАМЕРА ШТРАФІВ] §fФіксує біг та швидку їзду на велосипеді в радіусі 8 блоків! Штраф: -35 Рейтингу."), true);
        }
        return ActionResult.SUCCESS;
    }
}
