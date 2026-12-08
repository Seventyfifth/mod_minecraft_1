package com.socialrating.entity;

import com.socialrating.CourtSystem;
import com.socialrating.DialogueManager;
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
    private int talkTimer = 420;

    public KolomoyskyEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setCustomName(Text.literal("§2§lИгорь Коломойский §7[Олигарх]"));
        this.setCustomNameVisible(true);
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(MemeItems.PRIVAT_COFFEE));
    }

    public static DefaultAttributeContainer.Builder createKolomoyskyAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 10.0f));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.55));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (talkTimer > 0) {
                talkTimer--;
            } else {
                talkTimer = 500 + this.random.nextInt(320);
                PlayerEntity nearest = this.getWorld().getClosestPlayer(this, 7.0);
                if (nearest instanceof ServerPlayerEntity sp) {
                    sp.sendMessage(Text.literal("§2§l[Коломойский] §fКофе идёшь пить? (Нажми ПКМ!)"), true);
                    this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                            MemeSounds.KOLOMOYSKY_IDLE, SoundCategory.NEUTRAL, 0.95f, 1.0f);
                }
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (this.getWorld().isClient || !(player instanceof ServerPlayerEntity sp)) return ActionResult.SUCCESS;

        ItemStack held = player.getStackInHand(hand);

        // Special item hand-ins remain instant + on-screen banner!
        if (held.isOf(MemeItems.MICRO_LOAN)) {
            if (!player.isCreative()) held.decrement(1);
            SocialRatingManager.cancelCollectors(sp);
            sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 6));
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), MemeSounds.KOLOMOYSKY_DEAL, SoundCategory.NEUTRAL, 1.1f, 1.0f);
            DialogueManager.showBanner(sp, "§2ДОЛГ СПИСАН ПО ДРУЖБЕ!", "§fКоломойский: «Та это ж мой банк! Держи 6 изумрудов!»");
            SocialRatingManager.addRating(sp, 100, "Списание долга! +100");
            spawnParticles(ParticleTypes.HAPPY_VILLAGER, 20);
            return ActionResult.SUCCESS;
        }

        if (held.isOf(MemeItems.BRIBE_STACK)) {
            if (!player.isCreative()) held.decrement(1);
            sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 2));
            Box area = this.getBoundingBox().expand(18.0);
            for (VindicatorEntity v : this.getWorld().getEntitiesByClass(VindicatorEntity.class, area, LivingEntity::isAlive)) {
                v.setTarget(null);
                v.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 600, 4));
            }
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), MemeSounds.KOLOMOYSKY_DEAL, SoundCategory.NEUTRAL, 1.15f, 1.0f);
            DialogueManager.showBanner(sp, "§2ДЕЛОВАЯ СДЕЛКА!", "§fКоломойский: «Вот это разговор! Держи 2 алмаза!»");
            SocialRatingManager.addRating(sp, 350, "Сделка с Олигархом! +350");
            spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, 24);
            return ActionResult.SUCCESS;
        }

        // Open real RPG Dialogue Screen with choices!
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), MemeSounds.KOLOMOYSKY_COFFEE, SoundCategory.NEUTRAL, 1.0f, 1.0f);
        DialogueManager.open(sp, "kolomoysky_npc", "§2§l💼 ИГОРЬ КОЛОМОЙСКИЙ [ПРИВАТБАНК]", 0xFF10B981,
                "Здарова! Кофе идёшь пить? У меня тут в главном офисе всё по красоте. Шо будем решать сегодня?",
                "☕ Выпить фирменный Кофе из Привата (Бесплатно)",
                "💎 Инвестировать 1 Изумруд (Получить +280 ₴ и +40 Рейтинга)",
                "💬 Поговорить про банк и сейф",
                "Уйти");
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean damaged = super.damage(source, amount);
        if (damaged && !this.getWorld().isClient && source.getAttacker() instanceof ServerPlayerEntity sp) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), MemeSounds.KOLOMOYSKY_ANGRY, SoundCategory.HOSTILE, 1.25f, 1.0f);
            CourtSystem.startPoliceArrest(sp);
        }
        return damaged;
    }

    private void spawnParticles(net.minecraft.particle.ParticleEffect effect, int count) {
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(effect, this.getX(), this.getY() + 1.4, this.getZ(), count, 0.5, 0.5, 0.5, 0.08);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() { return null; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return MemeSounds.KOLOMOYSKY_ANGRY; }

    @Override
    protected SoundEvent getDeathSound() { return MemeSounds.KOLOMOYSKY_ANGRY; }
}
