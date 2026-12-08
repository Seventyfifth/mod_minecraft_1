package com.socialrating.entity;

import com.socialrating.CourtSystem;
import com.socialrating.DialogueManager;
import com.socialrating.QuestManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.TrainingGroundSystem;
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
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * "Патруль ТЦК" NPC (v7.0.0):
 * - Checks military documents cleanly on-screen!
 * - Has "Бронь" -> curses grumpily on screen and lets you pass!
 * - NO "Бронь" -> packs you into Busik and sends you to the REAL built Training Ground for 1.5 - 2.5 minutes!
 */
public class TckOfficerEntity extends PathAwareEntity {
    private static final Map<UUID, Long> CHECK_COOLDOWNS = new HashMap<>();
    private static final String[] CURSE_LINES = {
            "Та твою дивізію, знову бронь від лікаря!! Гаразд, гуляй поки що, хитрун…",
            "Бляха-муха, в усіх сьогодні білі квитки! Документи в порядку, вільний!",
            "Тьху ти, бронь свіжа! Ладно, їдь далі на своєму велосипеді…"
    };

    public TckOfficerEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("§2§lПатруль ТЦК"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createTckAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 36.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.age % 25 == 0) {
            PlayerEntity nearest = this.getWorld().getClosestPlayer(this, 3.8);
            if (nearest instanceof ServerPlayerEntity sp && !sp.isCreative() && !sp.isSpectator()
                    && !CourtSystem.isInTrial(sp.getUuid()) && !TrainingGroundSystem.isOnTrainingGround(sp.getUuid())) {
                this.getNavigation().startMovingTo(sp, 1.0);
                if (this.squaredDistanceTo(sp) <= 7.5) {
                    performDocumentCheck(sp);
                }
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!this.getWorld().isClient && player instanceof ServerPlayerEntity sp) {
            ItemStack held = player.getStackInHand(hand);
            if (held.isOf(MemeItems.STATION_SHAWARMA)) {
                if (!player.isCreative()) held.decrement(1);
                CHECK_COOLDOWNS.put(sp.getUuid(), System.currentTimeMillis() + 180_000L);
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 1.1f, 1.0f);
                if (this.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.8, this.getZ(), 10, 0.4, 0.3, 0.4, 0.05);
                }
                DialogueManager.showBanner(sp, "§2ТЦК: О, ГАРЯЧА ШАУРМА!", "§f«Ням-ням… Гаразд, я тебе 3 хвилини не бачив!»");
                SocialRatingManager.addRating(sp, 30, "Дипломатія Шаурмою! +30");
                return ActionResult.SUCCESS;
            }
            CHECK_COOLDOWNS.remove(sp.getUuid());
            performDocumentCheck(sp);
        }
        return ActionResult.SUCCESS;
    }

    private void performDocumentCheck(ServerPlayerEntity sp) {
        long now = System.currentTimeMillis();
        long until = CHECK_COOLDOWNS.getOrDefault(sp.getUuid(), 0L);
        if (now < until) return;
        CHECK_COOLDOWNS.put(sp.getUuid(), now + 75_000L); // 75s chill cooldown

        if (hasDraftExemption(sp)) {
            String line = CURSE_LINES[this.random.nextInt(CURSE_LINES.length)];
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.NEUTRAL, 1.2f, 0.75f);
            if (this.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 1.8, this.getZ(), 10, 0.4, 0.3, 0.4, 0.05);
            }
            DialogueManager.showBanner(sp, "§2§lБРОНЬ СПРАЦЮВАЛА!", "§c" + line);
            SocialRatingManager.addRating(sp, 25, "Бронь спрацювала! +25");
            QuestManager.completeIfStage(sp, QuestManager.Q_PASS_TCK);
        } else {
            TrainingGroundSystem.sendToTrainingGround(sp);
        }
    }

    private static boolean hasDraftExemption(ServerPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            if (player.getInventory().getStack(i).isOf(MemeItems.DRAFT_EXEMPTION)) {
                return true;
            }
        }
        return false;
    }
}
