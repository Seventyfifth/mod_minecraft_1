package com.socialrating.entity;

import com.socialrating.QuestManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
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
import net.minecraft.world.World;

/**
 * "Лікар ВЛК" NPC:
 * - Right-click with 4 Emeralds (or 1 Bribe Stack) -> sells "Бронь від призову" (protects from TCK!) + full heal!
 * - Right-click empty hand -> explains price and heals 4 HP.
 */
public class DoctorEntity extends PathAwareEntity {
    public DoctorEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("§f§lЛікар ВЛК §c[+]"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createDoctorAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 9.0f));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.65));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (this.getWorld().isClient) return ActionResult.SUCCESS;

        if (!(player instanceof ServerPlayerEntity sp)) return ActionResult.SUCCESS;
        ItemStack held = player.getStackInHand(hand);

        // Buy Draft Exemption with 4 Emeralds OR 1 Bribe Stack!
        boolean paidEmerald = held.isOf(Items.EMERALD) && held.getCount() >= 4;
        boolean paidBribe = held.isOf(MemeItems.BRIBE_STACK);

        if (paidEmerald || paidBribe) {
            if (!player.isCreative()) {
                held.decrement(paidEmerald ? 4 : 1);
            }
            sp.getInventory().offerOrDrop(new ItemStack(MemeItems.DRAFT_EXEMPTION, 1));
            sp.setHealth(sp.getMaxHealth());
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1.1f, 1.1f);
            if (this.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.5, this.getZ(), 12, 0.5, 0.5, 0.5, 0.08);
            }
            sp.sendMessage(Text.literal("§f§l[ЛІКАР ВЛК] §aГотово! §fОсь твоя §eБронь від призову§f (діагноз: плоскостопість 5-го ступеня)! Тримай її в інвентарі, коли зустрінеш ТЦК!"), false);
            SocialRatingManager.addRating(sp, 30, "Офіційна довідка ВЛК! +30");
            QuestManager.completeIfStage(sp, QuestManager.Q_GET_EXEMPTION);
            return ActionResult.SUCCESS;
        }

        sp.heal(4.0f);
        sp.sendMessage(Text.literal("§f§l[ЛІКАР ВЛК] §fПотрібна §eБронь від ТЦК§f? Принеси мені §a4 Смарагди§f або §a1 Пачку Хабарів§f і натисни ПКМ!"), false);
        return ActionResult.SUCCESS;
    }
}
