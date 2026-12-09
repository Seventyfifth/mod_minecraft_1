package com.socialrating.mob;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.event.Court;
import com.socialrating.event.Poligon;
import com.socialrating.npc.SkinHolder;
import com.socialrating.quest.Quests;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * Human enemies of the city. One entity type, many variants: gopnik, collector, bandit, bureaucrat,
 * worker, marauder, saboteur, driver, police (hunts wanted players, arrests instead of killing) and
 * tck (catches players without a draft exemption – no damage, sends to the training ground).
 */
public class ThugEntity extends HostileEntity implements SkinHolder {
    private static final TrackedData<String> VARIANT = DataTracker.registerData(ThugEntity.class, TrackedDataHandlerRegistry.STRING);

    public record Variant(String id, String name, double hp, double dmg, double speed, String weapon, int moneyMin, int moneyMax, boolean slim) {}

    public static final java.util.Map<String, Variant> VARIANTS = new java.util.LinkedHashMap<>();

    private static void v(String id, String name, double hp, double dmg, double speed, String weapon, int mn, int mx) {
        VARIANTS.put(id, new Variant(id, name, hp, dmg, speed, weapon, mn, mx, false));
    }

    static {
        v("gopnik", "Гопник", 20, 3, 0.29, "stick", 15, 45);
        v("collector", "Колектор", 26, 4, 0.30, "bat", 30, 70);
        v("bandit", "Бандит 90-х", 28, 5, 0.29, "iron_sword", 40, 90);
        v("bureaucrat", "Бюрократ", 22, 3, 0.25, "paper", 20, 50);
        v("worker", "Будівельник забудовника", 30, 5, 0.27, "iron_shovel", 30, 60);
        v("marauder", "Мародер", 24, 4, 0.31, "iron_axe", 25, 65);
        v("saboteur", "Диверсант", 32, 6, 0.30, "iron_sword", 50, 110);
        v("driver", "Водій маршрутки", 26, 4, 0.30, "stick", 25, 55);
        v("police", "Поліцейський", 30, 3, 0.31, "stick", 0, 0);
        v("tck", "Патруль ТЦК", 40, 0, 0.32, "", 0, 0);
    }

    private int specialCooldown = 0;
    private int lifeTicks = 0;

    public ThugEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 5;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.29)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(VARIANT, "gopnik");
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
        this.goalSelector.add(6, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 10f));
        this.goalSelector.add(8, new LookAroundGoal(this));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, this::wantsToAttack));
    }

    private boolean wantsToAttack(LivingEntity e) {
        if (!(e instanceof ServerPlayerEntity sp) || sp.isCreative() || sp.isSpectator()) return false;
        return switch (variant()) {
            case "police" -> CityState.of(sp).wanted > 0;
            case "tck" -> Poligon.tckWants(sp);
            default -> true;
        };
    }

    public String variant() { return this.dataTracker.get(VARIANT); }

    public Variant def() { return VARIANTS.getOrDefault(variant(), VARIANTS.get("gopnik")); }

    public ThugEntity setVariant(String id) {
        this.dataTracker.set(VARIANT, id);
        Variant v = def();
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(v.hp());
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(Math.max(0.5, v.dmg()));
        this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(v.speed());
        this.setHealth((float) v.hp());
        this.setCustomName(Text.literal(v.name()));
        this.setCustomNameVisible(false);
        ItemStack w = switch (v.weapon()) {
            case "stick" -> new ItemStack(Items.STICK);
            case "bat" -> new ItemStack(com.socialrating.item.ModItems.BASEBALL_BAT);
            case "iron_sword" -> new ItemStack(Items.IRON_SWORD);
            case "iron_shovel" -> new ItemStack(Items.IRON_SHOVEL);
            case "iron_axe" -> new ItemStack(Items.IRON_AXE);
            case "paper" -> new ItemStack(Items.PAPER);
            default -> ItemStack.EMPTY;
        };
        this.equipStack(EquipmentSlot.MAINHAND, w);
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0f);
        return this;
    }

    @Override
    public String skinName() { return "thug_" + variant(); }

    @Override
    public boolean slimSkin() { return false; }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        lifeTicks++;
        if (specialCooldown > 0) specialCooldown--;
        LivingEntity t = getTarget();
        if (t instanceof ServerPlayerEntity sp && specialCooldown == 0 && squaredDistanceTo(sp) < 4.0) {
            if (variant().equals("tck")) {
                specialCooldown = 200;
                Poligon.caughtByTck(sp, this);
            }
        }
        // police and TCK give up after a while; everyone despawns when nobody is around
        if (lifeTicks > 20 * 180 && (variant().equals("police") || variant().equals("tck")) && t == null) discard();
    }

    @Override
    public boolean tryAttack(Entity target) {
        if (variant().equals("tck")) return false;
        if (variant().equals("police") && target instanceof ServerPlayerEntity sp) {
            // police beat until the suspect is weak, then arrest
            if (sp.getHealth() <= 6f) {
                Court.arrest(sp);
                setTarget(null);
                return true;
            }
        }
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity le) {
            switch (variant()) {
                case "bureaucrat" -> le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
                case "collector" -> {
                    if (le instanceof ServerPlayerEntity sp && CityState.of(sp).uah > 0) {
                        int steal = Math.min(CityState.of(sp).uah, 15);
                        Econ.addMoney(sp, -steal, "колектор забрав");
                    }
                }
                case "gopnik" -> {
                    if (random.nextInt(4) == 0) le.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 60, 0));
                }
                default -> {}
            }
        }
        return hit;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (getWorld() instanceof ServerWorld && source.getAttacker() instanceof ServerPlayerEntity killer) {
            Variant v = def();
            if (v.moneyMax() > 0) Econ.addMoney(killer, v.moneyMin() + random.nextInt(v.moneyMax() - v.moneyMin() + 1), v.name());
            if (variant().equals("police")) {
                Econ.addWanted(killer, 2, "Напад на поліцейського");
                Econ.addRating(killer, -60, "Напад на поліцейського");
            } else if (variant().equals("tck")) {
                Econ.addRating(killer, -30, "Опір ТЦК");
            } else {
                Econ.addRating(killer, 4, "Місто стало безпечнішим");
            }
            Quests.progressNearby(killer, "kill", "thug:" + variant(), 1);
            Quests.progressNearby(killer, "kill", "thug:any", 1);
            com.socialrating.event.Jobs.onThugKilled(killer);
            if (random.nextInt(5) == 0) {
                ItemStack loot = switch (variant()) {
                    case "gopnik" -> new ItemStack(com.socialrating.item.ModItems.SUNFLOWER_SEEDS);
                    case "bandit" -> new ItemStack(com.socialrating.item.ModItems.GOLD_CHAIN);
                    case "bureaucrat" -> new ItemStack(Items.PAPER, 3);
                    case "collector" -> new ItemStack(com.socialrating.item.ModItems.NOKIA_3310);
                    default -> new ItemStack(com.socialrating.item.ModItems.FIRST_AID);
                };
                dropStack(loot);
            }
        }
    }

    @Override
    public boolean shouldSave() { return false; }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) { return distanceSquared > 96 * 96; }

    @Override
    protected SoundEvent getAmbientSound() { return variant().equals("police") ? null : SoundEvents.ENTITY_PILLAGER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_PILLAGER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_PILLAGER_DEATH; }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("Variant", variant());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Variant")) setVariant(nbt.getString("Variant"));
    }
}
