package com.socialrating.block;

import com.socialrating.SocialRatingManager;
import com.socialrating.entity.MemeBossEntity;
import com.socialrating.entity.MemeEntities;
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
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interactive "💀 Термінал Виклику Босса":
 * Placed inside all 4 Boss Arenas so solo players or a team of friends can summon & replay any of the 4 RP Bosses!
 * Automatically detects which Boss Arena it's in (or cycles if placed manually by player!).
 */
public class BossTerminalBlock extends Block {
    private static final Map<BlockPos, Long> COOLDOWNS = new HashMap<>();

    public BossTerminalBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (!world.isClient && world instanceof ServerWorld sw && player instanceof ServerPlayerEntity sp) {
            // Check if a boss is already alive right here!
            List<MemeBossEntity> existing = sw.getEntitiesByClass(MemeBossEntity.class, Box.of(pos.toCenterPos(), 26, 14, 26), e -> e.isAlive());
            if (!existing.isEmpty()) {
                sp.sendMessage(Text.literal("§c§l[💀 ТЕРМІНАЛ БОССА] §fБосс уже на арені! Спочатку переможи його!"), true);
                return ActionResult.SUCCESS;
            }

            long now = System.currentTimeMillis();
            long until = COOLDOWNS.getOrDefault(pos, 0L);
            if (now < until && !sp.isCreative()) {
                long left = (until - now) / 1000L;
                sp.sendMessage(Text.literal("§e§l[💀 ТЕРМІНАЛ] §fПерезарядка арени: §c" + left + " сек§f!"), true);
                return ActionResult.SUCCESS;
            }
            COOLDOWNS.put(pos, now + 45_000L);

            int bossType = detectBossType(pos);
            MemeBossEntity boss = MemeEntities.MEME_BOSS.create(sw);
            if (boss != null) {
                boss.configureBoss(bossType);
                boss.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 2.5, 180f, 0f);
                boss.setTarget(sp);
                sw.spawnEntity(boss);

                sw.playSound(null, pos, SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.4f, 0.7f);
                sw.spawnParticles(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 2.5, 4, 0.8, 0.6, 0.8, 0.05);
                for (ServerPlayerEntity other : sw.getServer().getPlayerManager().getPlayerList()) {
                    if (other.squaredDistanceTo(sp) < 2500.0) {
                        other.sendMessage(Text.literal("§4§l[💀 ВИКЛИК БОССА!] §fГравець §e" + sp.getName().getString()
                                + " §fвикликав боса " + boss.getCustomName().getString() + "§f! Допоможіть у бою!"), false);
                    }
                }
            }
        }
        return ActionResult.SUCCESS;
    }

    private static int detectBossType(BlockPos pos) {
        BlockPos origin = SocialRatingManager.getCityOrigin();
        if (origin != null) {
            BlockPos arenaTax = origin.add(-25, -13, -25);
            BlockPos arenaBaron = origin.add(-28, -13, 12);
            BlockPos arenaBlackout = origin.add(40, 0, -56);
            BlockPos arenaBureaucrat = origin.add(22, -13, 12);

            double d0 = pos.getSquaredDistance(arenaTax);
            double d1 = pos.getSquaredDistance(arenaBaron);
            double d2 = pos.getSquaredDistance(arenaBlackout);
            double d3 = pos.getSquaredDistance(arenaBureaucrat);

            double min = Math.min(Math.min(d0, d1), Math.min(d2, d3));
            if (min < 400.0) {
                if (min == d0) return MemeBossEntity.BOSS_TAX;
                if (min == d1) return MemeBossEntity.BOSS_BARON;
                if (min == d2) return MemeBossEntity.BOSS_BLACKOUT;
                return MemeBossEntity.BOSS_BUREAUCRAT;
            }
        }
        return Math.floorMod(pos.getX() + pos.getZ(), 4);
    }
}
