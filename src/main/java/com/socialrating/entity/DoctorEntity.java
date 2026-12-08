package com.socialrating.entity;

import com.socialrating.DialogueManager;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * "Лікар ВЛК" NPC (v7.0.0) — Opens clean RPG Clinic Dialogue with choices!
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
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 9.0f));
        this.goalSelector.add(2, new LookAroundGoal(this));
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!this.getWorld().isClient && player instanceof ServerPlayerEntity sp) {
            DialogueManager.open(sp, "doctor_npc", "§f§l🏥 ЛІКАР ВЛК [МЕДПУНКТ]", 0xFFEF4444,
                    "Добрий день! Скарги є? Можу оформити офіційну Бронь від ТЦК, вилікувати або виписати Таблетку від Деменції.",
                    "📄 Оформити Бронь від ТЦК (550 ₴ або 4 Смарагди)",
                    "❤️ Повне лікування + 60% Енергії (120 ₴)",
                    "💊 Купити Таблетку від Деменції (180 ₴)",
                    "Дякую, я здоровий");
        }
        return ActionResult.SUCCESS;
    }
}
