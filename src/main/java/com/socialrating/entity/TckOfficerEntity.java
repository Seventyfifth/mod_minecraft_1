package com.socialrating.entity;

import com.socialrating.CourtSystem;
import com.socialrating.QuestManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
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
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * "Патруль ТЦК" NPC:
 * - Approaches nearby players to check військово-облікові документи!
 * - If player has "Бронь" (MemeItems.DRAFT_EXEMPTION) in inventory: curses grumpily & lets them go!
 * - If NO "Бронь": packs player into a "Бусик" (smoke + siren + teleport to Training Grounds + Leather Helmet + Wooden Sword)!
 */
public class TckOfficerEntity extends PathAwareEntity {
    private static final Map<UUID, Long> CHECK_COOLDOWNS = new HashMap<>();
    private static final String[] CURSE_LINES = {
            "§2§l[ТЦК] §cТа твою дивізію, знову бронь від лікаря!! §fГаразд, гуляй поки що, хитрун…",
            "§2§l[ТЦК] §cБляха-муха, в усіх сьогодні білі квитки! §fДокументи в порядку, вільний!",
            "§2§l[ТЦК] §cТьху ти, бронь свіжа! §fЛадно, їдь далі на своєму велосипеді…"
    };

    public TckOfficerEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("§2§lПатруль ТЦК"));
        this.setCustomNameVisible(true);
    }

    public static DefaultAttributeContainer.Builder createTckAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 36.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.85));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.age % 20 == 0) {
            PlayerEntity nearest = this.getWorld().getClosestPlayer(this, 4.0);
            if (nearest instanceof ServerPlayerEntity sp && !sp.isCreative() && !sp.isSpectator() && !CourtSystem.isInTrial(sp.getUuid())) {
                // Move slightly toward player for dramatic check!
                this.getNavigation().startMovingTo(sp, 1.05);
                if (this.squaredDistanceTo(sp) <= 9.0) {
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
                // Secret Easter Egg: Bribe TCK with hot Shawarma!
                if (!player.isCreative()) held.decrement(1);
                CHECK_COOLDOWNS.put(sp.getUuid(), System.currentTimeMillis() + 180_000L);
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 1.1f, 1.0f);
                if (this.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.8, this.getZ(), 10, 0.4, 0.3, 0.4, 0.05);
                }
                sp.sendMessage(Text.literal("§2§l[ТЦК] §aО, гаряча шаурма від Ашота?! §fНям-ням… Гаразд, вважай, що я тебе 3 хвилини не бачив!"), false);
                SocialRatingManager.addRating(sp, 30, "Дипломатія Шаурмою! +30");
                return ActionResult.SUCCESS;
            }
            CHECK_COOLDOWNS.remove(sp.getUuid()); // Manual right-click forces immediate check!
            performDocumentCheck(sp);
        }
        return ActionResult.SUCCESS;
    }

    private void performDocumentCheck(ServerPlayerEntity sp) {
        long now = System.currentTimeMillis();
        long until = CHECK_COOLDOWNS.getOrDefault(sp.getUuid(), 0L);
        if (now < until) return;
        CHECK_COOLDOWNS.put(sp.getUuid(), now + 40_000L); // 40s cooldown so no infinite loop!

        if (hasDraftExemption(sp)) {
            // Player HAS Draft Exemption from Doctor -> TCK curses grumpily and lets them go!
            String line = CURSE_LINES[this.random.nextInt(CURSE_LINES.length)];
            sp.sendMessage(Text.literal(line), false);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.NEUTRAL, 1.2f, 0.75f);
            if (this.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getY() + 1.8, this.getZ(), 10, 0.4, 0.3, 0.4, 0.05);
            }
            SocialRatingManager.addRating(sp, 25, "Бронь спрацювала! ТЦК відпустили +25");
            QuestManager.completeIfStage(sp, QuestManager.Q_PASS_TCK);
        } else {
            // NO Draft Exemption -> PACKED INTO BUSIK!
            ServerWorld sw = sp.getServerWorld();
            sp.dismountVehicle();
            sw.spawnParticles(ParticleTypes.CLOUD, sp.getX(), sp.getY() + 1.0, sp.getZ(), 45, 1.5, 1.0, 1.5, 0.08);
            sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 0.9f, 1.35f);

            int destX = sp.getBlockX() + (this.random.nextBoolean() ? 55 : -55);
            int destZ = sp.getBlockZ() + (this.random.nextBoolean() ? 55 : -55);
            int destY = Math.max(64, sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, destX, destZ));

            sp.teleport(sw, destX + 0.5, destY + 0.5, destZ + 0.5, sp.getYaw(), sp.getPitch());
            sp.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 45, 0));
            sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 200, 1));
            if (sp.getEquippedStack(EquipmentSlot.HEAD).isEmpty()) {
                sp.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            }
            sp.getInventory().offerOrDrop(new ItemStack(Items.WOODEN_SWORD, 1));

            sp.sendMessage(Text.literal("§2§l[🚐 БУСИК ТЦК] §cНемає військово-облікових документів! §fТебе запакували в бусик і завезли на полігон! §7(Підказка: купи Бронь у Лікаря ВЛК!)"), false);
            SocialRatingManager.addRating(sp, -60, "Запакували в бусик! Немає броні!");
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
