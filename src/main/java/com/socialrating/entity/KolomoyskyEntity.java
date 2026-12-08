package com.socialrating.entity;

import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import com.socialrating.sound.MemeSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class KolomoyskyEntity extends PathAwareEntity {
    private int coffeeCooldown = 0;
    private int talkTimer = 140;

    private static final String[] IDLE_QUOTES = {
            "§2§l[Коломойский] §fКофе идёшь пить?",
            "§2§l[Коломойский] §fШо ты мне рассказываешь… лучше изумруд принеси!",
            "§2§l[Коломойский] §fНу шо там по курсу? Всё под контролем!",
            "§2§l[Коломойский] §fНе переживай ты так, сейчас всё порешаем…",
            "§2§l[Коломойский] §fДавай изумруд — покажу схему на 200%!"
    };

    public KolomoyskyEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("§2§lИгорь Коломойский §7[Олигарх]"));
        this.setCustomNameVisible(true);
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(MemeItems.PRIVAT_COFFEE));
    }

    public static DefaultAttributeContainer.Builder createKolomoyskyAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.75));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (coffeeCooldown > 0) {
                coffeeCooldown--;
            }
            if (talkTimer > 0) {
                talkTimer--;
            } else {
                talkTimer = 320 + this.random.nextInt(240);
                PlayerEntity nearest = this.getWorld().getClosestPlayer(this, 7.5);
                if (nearest instanceof ServerPlayerEntity sp) {
                    String quote = IDLE_QUOTES[this.random.nextInt(IDLE_QUOTES.length)];
                    sp.sendMessage(Text.literal(quote), false);
                    this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                            MemeSounds.KOLOMOYSKY_IDLE, SoundCategory.NEUTRAL, 1.0f, 1.0f);
                }
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }

        ItemStack held = player.getStackInHand(hand);
        if (!(player instanceof ServerPlayerEntity sp)) {
            return ActionResult.SUCCESS;
        }

        // 1. Interaction with Micro-Loan ("My bank — debt written off!")
        if (held.isOf(MemeItems.MICRO_LOAN)) {
            if (!player.isCreative()) held.decrement(1);
            SocialRatingManager.cancelCollectors(sp);
            sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 8));
            sp.sendMessage(Text.literal("§2§l[Коломойский] §fТа это ж мой банк! Списываем долг по дружбе, держи ещё 8 изумрудов!"), false);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    MemeSounds.KOLOMOYSKY_DEAL, SoundCategory.NEUTRAL, 1.1f, 1.0f);
            SocialRatingManager.addRating(sp, 100, "Списание долга по дружбе! +100");
            spawnParticles(ParticleTypes.HAPPY_VILLAGER, 20);
            return ActionResult.SUCCESS;
        }

        // 2. Interaction with Bribe Stack (Big Oligarch Deal!)
        if (held.isOf(MemeItems.BRIBE_STACK)) {
            if (!player.isCreative()) held.decrement(1);
            sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 2));
            Box area = this.getBoundingBox().expand(18.0);
            for (VindicatorEntity v : this.getWorld().getEntitiesByClass(VindicatorEntity.class, area, LivingEntity::isAlive)) {
                v.setTarget(null);
                v.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 600, 4));
                v.setCustomName(Text.literal("§2§lОхрана на зарплате ✓"));
            }
            sp.sendMessage(Text.literal("§2§l[Коломойский] §fВот это разговор делового человека! Держи 2 алмаза, вопрос закрыт!"), false);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    MemeSounds.KOLOMOYSKY_DEAL, SoundCategory.NEUTRAL, 1.15f, 1.0f);
            SocialRatingManager.addRating(sp, 400, "Деловая сделка с Олигархом! +400");
            spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, 26);
            return ActionResult.SUCCESS;
        }

        // 3. Interaction with Emerald (200% Investment Roulette!)
        if (held.isOf(Items.EMERALD)) {
            if (!player.isCreative()) held.decrement(1);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    MemeSounds.KOLOMOYSKY_DEAL, SoundCategory.NEUTRAL, 1.05f, 1.0f);
            if (this.random.nextFloat() < 0.60f) {
                sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 3));
                sp.sendMessage(Text.literal("§2§l[Коломойский] §fСхема сработала! Вот твои 3 изумруда дивидендов!"), false);
                SocialRatingManager.addRating(sp, 50, "Удачная инвестиция! +50");
                spawnParticles(ParticleTypes.HAPPY_VILLAGER, 16);
            } else {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.MICRO_LOAN, 1));
                sp.sendMessage(Text.literal("§2§l[Коломойский] §fОй, банк временно национализировали… держи взамен бумажку на Микрозайм!"), false);
                SocialRatingManager.addRating(sp, -30, "Изумруд «национализирован»!");
                spawnParticles(ParticleTypes.SMOKE, 14);
            }
            return ActionResult.SUCCESS;
        }

        // 4. Default / Empty hand: Iconic "Кофе идёшь пить?" -> Gives Privat Coffee!
        if (coffeeCooldown <= 0) {
            coffeeCooldown = 160;
            sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRIVAT_COFFEE, 1));
            sp.sendMessage(Text.literal("§2§l[Коломойский] §fКофе идёшь пить? Держи фирменный Кофе из Привата!"), false);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    MemeSounds.KOLOMOYSKY_COFFEE, SoundCategory.NEUTRAL, 1.1f, 1.0f);
            SocialRatingManager.addRating(sp, 15, "Попил кофе с Коломойским!");
            spawnParticles(ParticleTypes.HEART, 8);
        } else {
            sp.sendMessage(Text.literal("§2§l[Коломойский] §fПодожди, кофемашина греется… Принеси изумруд или пачку взяток!"), false);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    MemeSounds.KOLOMOYSKY_IDLE, SoundCategory.NEUTRAL, 1.0f, 1.0f);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean damaged = super.damage(source, amount);
        if (damaged && !this.getWorld().isClient && source.getAttacker() instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§c§l[Коломойский] §fТы шо, попутал?! Сейчас карточку заблокирую! Охрана!!"), false);
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                    MemeSounds.KOLOMOYSKY_ANGRY, SoundCategory.HOSTILE, 1.2f, 1.0f);
            SocialRatingManager.addRating(sp, -150, "Нападение на Коломойского! -150");
            SocialRatingManager.spawnCollector(sp, "§2§lОхранник Привата");
        }
        return damaged;
    }

    private void spawnParticles(net.minecraft.particle.ParticleEffect effect, int count) {
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(effect, this.getX(), this.getY() + 1.4, this.getZ(), count, 0.5, 0.5, 0.5, 0.08);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null; // Handled cleanly by proximity talkTimer so long voice clips never overlap!
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MemeSounds.KOLOMOYSKY_ANGRY;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return MemeSounds.KOLOMOYSKY_ANGRY;
    }
}
