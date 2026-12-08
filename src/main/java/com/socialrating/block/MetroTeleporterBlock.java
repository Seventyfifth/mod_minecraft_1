package com.socialrating.block;

import com.socialrating.SocialRatingManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * "Табло Метро-Експрес" on both underground Metro platforms ("Хрещатик" <-> "Контрактова"):
 * Right-clicking plays the classic Metro announcer line and whisks you directly to the other station!
 */
public class MetroTeleporterBlock extends Block {
    public MetroTeleporterBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            BlockPos dest = SocialRatingManager.findOppositeMetroStation(pos);
            if (dest != null) {
                ServerWorld sw = sp.getServerWorld();
                boolean goingSouth = dest.getZ() > pos.getZ();
                String stationName = goingSouth ? "«Контрактова Площа / Вокзал УЗ»" : "«Хрещатик / Центр»";
                sp.teleport(sw, dest.getX() + 0.5, dest.getY() + 0.2, dest.getZ() + 0.5, sp.getYaw(), sp.getPitch());
                sw.playSound(null, dest, SoundEvents.ENTITY_MINECART_RIDING, SoundCategory.BLOCKS, 1.0f, 1.0f);
                sw.playSound(null, dest, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, 0.8f, 1.5f);
                sw.spawnParticles(ParticleTypes.CLOUD, dest.getX() + 0.5, dest.getY() + 1.0, dest.getZ() + 0.5, 18, 0.8, 0.5, 0.8, 0.05);
                sp.sendMessage(Text.literal("§2§l[🚇 ДИКТОР МЕТРО] §f«Обережно, двері зачиняються! Станція " + stationName + "!»"), false);
            } else {
                sp.sendMessage(Text.literal("§2§l[🚇 МЕТРО] §fСідай у вагонетку на рейках — тунель веде до іншої станції та секретного Метро-2!"), true);
            }
        }
        return ActionResult.SUCCESS;
    }
}
