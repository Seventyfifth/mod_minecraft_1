package com.socialrating.block;

import com.socialrating.QuestManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Interactive "Турнікет Метро":
 * - Right-click with Metro Token (consumes 1) or Monobank Black Card (contactless PayPass!) -> green light,
 *   smoothly passes player through the gate onto the metro side, +10 Social Rating, completes Chapter 3!
 * - Right-click empty hand -> "Прикладіть Жетон Метро або Картку Monobank!"
 */
public class MetroTurnstileBlock extends Block {
    public MetroTurnstileBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        boolean hasToken = stack.isOf(MemeItems.METRO_TOKEN);
        boolean hasMono = stack.isOf(MemeItems.MONO_CARD);
        boolean hasFlipper = stack.isOf(MemeItems.FLIPPER_ZERO);

        if (hasToken || hasMono || hasFlipper) {
            if (!world.isClient && player instanceof ServerPlayerEntity sp) {
                if (hasToken && !player.isCreative()) {
                    stack.decrement(1);
                }
                String msg = hasFlipper ? "Злом Фліппером ✓ (Хакер!)" : (hasMono ? "Оплата Monobank PayPass ✓" : "Жетон прийнято ✓");
                passThrough(sp, pos, msg);
            }
            return ItemActionResult.SUCCESS;
        }
        return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && player instanceof ServerPlayerEntity sp) {
            world.playSound(null, pos, SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.BLOCKS, 0.9f, 0.7f);
            sp.sendMessage(Text.literal("§2§l[🚇 ТУРНІКЕТ МЕТРО] §cПрохід заблоковано! §fПриклади §aЖетон Метро§f (купи в ЦНАП «Дія») або §8Картку Monobank§f!"), true);
        }
        return ActionResult.SUCCESS;
    }

    private void passThrough(ServerPlayerEntity sp, BlockPos pos, String method) {
        ServerWorld sw = sp.getServerWorld();
        Vec3d dir = new Vec3d(pos.getX() + 0.5 - sp.getX(), 0, pos.getZ() + 0.5 - sp.getZ());
        if (dir.lengthSquared() < 0.01) {
            dir = sp.getRotationVector();
        }
        dir = new Vec3d(dir.x, 0, dir.z).normalize();
        double tx = pos.getX() + 0.5 + dir.x * 1.4;
        double tz = pos.getZ() + 0.5 + dir.z * 1.4;

        sp.teleport(sw, tx, pos.getY() + 0.1, tz, sp.getYaw(), sp.getPitch());
        sw.playSound(null, pos, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.6f);
        sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.05);
        sp.sendMessage(Text.literal("§2§l[🚇 МЕТРО] §a" + method + " §fПроходьте на платформу!"), true);
        SocialRatingManager.addRating(sp, 10, "Чесний пасажир метро! +10");
        QuestManager.completeIfStage(sp, QuestManager.Q_RIDE_METRO);
    }
}
