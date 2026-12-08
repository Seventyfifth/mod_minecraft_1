package com.socialrating.block;

import com.socialrating.QuestManager;
import com.socialrating.RpSystem;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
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
 * "Пункт Незламності (Генератор)" + Secret Powerbank Super-Overcharge Combo!
 */
public class GeneratorBlock extends Block {
    public GeneratorBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand == Hand.MAIN_HAND && stack.isOf(MemeItems.POWERBANK) && player.isSneaking()) {
            if (!world.isClient && world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
                sw.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.BLOCKS, 1.2f, 1.4f);
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 50, 1.8, 1.2, 1.8, 0.15);
                for (ServerPlayerEntity p : sw.getServer().getPlayerManager().getPlayerList()) {
                    if (p.squaredDistanceTo(sp) < 256.0) {
                        RpSystem.addEnergy(p, 100);
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 600, 1));
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 3600, 0));
                        p.sendMessage(Text.literal("§b§l[⚡ МЕГА-ПЕРЕЗАРЯДКА СТАРЛІНК!] §f" + sp.getName().getString()
                                + " розігнав Генератор на 300%! Усім поруч: 100% Енергії + Стійкість II!"), false);
                    }
                }
            }
            return ItemActionResult.SUCCESS;
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            sp.removeStatusEffect(StatusEffects.DARKNESS);
            sp.removeStatusEffect(StatusEffects.BLINDNESS);
            sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 2400, 0));
            sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 0));
            sp.heal(8.0f);
            RpSystem.addEnergy(sp, 50);
            world.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 0.9f, 1.4f);
            if (world instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 22, 0.6, 0.5, 0.6, 0.1);
            }
            sp.sendMessage(Text.literal("§e§l[⚡ ПУНКТ НЕЗЛАМНОСТІ] §fСвітло є, Старлінк працює! +50% Енергії та Нічний зір!"), false);
            SocialRatingManager.addRating(sp, 20, "Пункт Незламності! +20");
            QuestManager.completeIfStage(sp, QuestManager.Q_BLACKOUT);
        }
        return ActionResult.SUCCESS;
    }
}
