package com.socialrating.entity;

import com.socialrating.QuestManager;
import com.socialrating.RpSystem;
import com.socialrating.SocialRatingManager;
import com.socialrating.SocialRatingMod;
import com.socialrating.item.MemeItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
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
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * 4 TRUE MULTI-PHASE RP BOSSES WITH LIVE SERVER BOSS BARS, CUSTOM 64x64 SKINS & LEGENDARY LOOT!
 * - Type 0: "👑 ГЛАВА ПОДАТКОВОЇ 3000" (Metro-2 Bunker, 200 HP) -> Drops Tax Hammer + 1500 ₴
 * - Type 1: "🕶 БАРОН 90-х «ЛЮТИЙ»" (Casino Vault, 240 HP) -> Drops Gold Chain + 2200 ₴
 * - Type 2: "⚡ ФАНТОМ БЛЕКАУТУ" (Power Substation ТЕЦ-5, 260 HP) -> Drops Cyber Battery + 2800 ₴
 * - Type 3: "🤖 КІБЕР-БЮРОКРАТ 9000" (Secret Bunker under Court, 340 HP) -> Drops President's Mace + 5000 ₴
 */
public class MemeBossEntity extends HostileEntity {
    public static final int BOSS_TAX = 0;
    public static final int BOSS_BARON = 1;
    public static final int BOSS_BLACKOUT = 2;
    public static final int BOSS_BUREAUCRAT = 3;

    private static final TrackedData<Integer> BOSS_TYPE =
            DataTracker.registerData(MemeBossEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final ServerBossBar bossBar =
            new ServerBossBar(Text.literal("БОСС"), BossBar.Color.RED, BossBar.Style.NOTCHED_10);

    private int specialCooldown = 90;
    private int currentPhase = 1;

    public MemeBossEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.experiencePoints = 120;
    }

    public static DefaultAttributeContainer.Builder createBossAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 220.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.31)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 36.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(BOSS_TYPE, BOSS_TAX);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(4, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    public int getBossType() {
        return this.dataTracker.get(BOSS_TYPE);
    }

    public void configureBoss(int type) {
        int safeType = Math.max(0, Math.min(3, type));
        this.dataTracker.set(BOSS_TYPE, safeType);
        this.currentPhase = 1;

        double maxHp;
        double dmg;
        double speed;
        String title;
        BossBar.Color color;

        switch (safeType) {
            case BOSS_BARON -> {
                maxHp = 240.0;
                dmg = 10.0;
                speed = 0.34;
                title = "§5§l🕶 БАРОН 90-х «ЛЮТИЙ» [БОСС II]";
                color = BossBar.Color.PURPLE;
                this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
            }
            case BOSS_BLACKOUT -> {
                maxHp = 260.0;
                dmg = 11.0;
                speed = 0.32;
                title = "§b§l⚡ ФАНТОМ БЛЕКАУТУ [БОСС III]";
                color = BossBar.Color.BLUE;
                this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
            }
            case BOSS_BUREAUCRAT -> {
                maxHp = 340.0;
                dmg = 12.5;
                speed = 0.30;
                title = "§6§l🤖 КІБЕР-БЮРОКРАТ 9000 [ФІНАЛЬНИЙ БОСС]";
                color = BossBar.Color.YELLOW;
                this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
            }
            default -> {
                maxHp = 200.0;
                dmg = 9.0;
                speed = 0.31;
                title = "§4§l👑 ГЛАВА ПОДАТКОВОЇ 3000 [БОСС I]";
                color = BossBar.Color.RED;
                this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_AXE));
            }
        }

        var hpAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (hpAttr != null) hpAttr.setBaseValue(maxHp);
        var dmgAttr = this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (dmgAttr != null) dmgAttr.setBaseValue(dmg);
        var spdAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (spdAttr != null) spdAttr.setBaseValue(speed);

        this.setHealth((float) maxHp);
        this.setCustomName(Text.literal(title));
        this.setCustomNameVisible(true);
        this.bossBar.setName(Text.literal(title));
        this.bossBar.setColor(color);
        this.bossBar.setPercent(1.0f);
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        float pct = Math.max(0.0f, Math.min(1.0f, this.getHealth() / this.getMaxHealth()));
        this.bossBar.setPercent(pct);

        if (!(this.getWorld() instanceof ServerWorld sw)) return;
        int type = getBossType();

        // Phase transitions!
        if (currentPhase == 1 && pct <= 0.55f) {
            currentPhase = 2;
            enterPhaseTwo(sw, type);
        } else if (type == BOSS_BUREAUCRAT && currentPhase == 2 && pct <= 0.28f) {
            currentPhase = 3;
            enterFinalPhaseThree(sw);
        }

        // Special Boss Attacks every ~4.5 seconds!
        specialCooldown--;
        if (specialCooldown <= 0) {
            specialCooldown = currentPhase >= 2 ? 75 : 105;
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && this.squaredDistanceTo(target) < 400.0) {
                performSpecialAttack(sw, type, target);
            }
        }
    }

    private void enterPhaseTwo(ServerWorld sw, int type) {
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 1));
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 240, 0));
        sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.4f, 0.7f);
        sw.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 1.2, this.getZ(), 5, 0.8, 0.5, 0.8, 0.05);

        String line = switch (type) {
            case BOSS_BARON -> "§5§l[БАРОН 90-х — ФАЗА 2!] §cБратва, заходьте! Вимикаємо світло!";
            case BOSS_BLACKOUT -> "§b§l[ФАНТОМ БЛЕКАУТУ — ФАЗА 2!] §cАВАРІЙНЕ ВІДКЛЮЧЕННЯ ВСІХ ФАЗ!!";
            case BOSS_BUREAUCRAT -> "§6§l[КІБЕР-БЮРОКРАТ — ФАЗА 2!] §cДЕ ВАША ДОВІДКА ФОРМИ №404?! ВИКЛИКАЮ ОХОРОНУ!";
            default -> "§4§l[ГЛАВА ПОДАТКОВОЇ — ФАЗА 2!] §cПЕНЯ 5000%!! ІНСПЕКТОРИ, У БІЙ!";
        };
        broadcastNearby(sw, line);

        // Summon 2 themed minions!
        for (int i = 0; i < 2; i++) {
            VindicatorEntity minion = EntityType.VINDICATOR.create(sw);
            if (minion != null) {
                double ox = (i == 0 ? 2.5 : -2.5);
                minion.refreshPositionAndAngles(this.getX() + ox, this.getY() + 0.5, this.getZ() + 1.5, this.getYaw(), 0f);
                String mName = switch (type) {
                    case BOSS_BARON -> "§5Охоронець із 90-х";
                    case BOSS_BLACKOUT -> "§bІскра Замикання";
                    case BOSS_BUREAUCRAT -> "§6Клерк-Викидайло";
                    default -> "§cПодатковий Ревізор";
                };
                minion.setCustomName(Text.literal(mName));
                minion.setCustomNameVisible(true);
                minion.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
                if (this.getTarget() != null) minion.setTarget(this.getTarget());
                sw.spawnEntity(minion);
            }
        }
    }

    private void enterFinalPhaseThree(ServerWorld sw) {
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 800, 1));
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 800, 1));
        sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 1.4f, 0.8f);
        broadcastNearby(sw, "§4§l[🤖 КІБЕР-БЮРОКРАТ — ФАЗА 3: ТОТАЛЬНА ПЕРЕВІРКА!!] §eОСТАННІЙ РИВОК!");
        strikeLightningAt(sw, this.getX(), this.getY(), this.getZ(), true);
    }

    private void performSpecialAttack(ServerWorld sw, int type, LivingEntity target) {
        List<ServerPlayerEntity> nearby = getNearbyPlayers(sw, 18.0);
        switch (type) {
            case BOSS_TAX -> {
                // Tax Shockwave + steals 30 ₴ if player is close!
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 1.2f, 0.65f);
                sw.spawnParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 4, 1.5, 0.2, 1.5, 0.05);
                for (ServerPlayerEntity sp : nearby) {
                    if (sp.squaredDistanceTo(this) < 64.0) {
                        Vec3d push = sp.getPos().subtract(this.getPos()).normalize().multiply(1.35).add(0, 0.55, 0);
                        sp.setVelocity(push);
                        sp.velocityModified = true;
                        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 1));
                        if (!sp.isCreative()) {
                            RpSystem.spendUah(sp, 25);
                        }
                    }
                }
                broadcastNearby(sw, "§c§l[ПОДАТКОВИЙ УДАР!] §fШтрафна хвиля відкинула гравців (-25 ₴)!");
            }
            case BOSS_BARON -> {
                // 90s Smoke Flashbang + Teleport behind player!
                sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 1.0, this.getZ(), 35, 1.5, 0.9, 1.5, 0.04);
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.HOSTILE, 1.1f, 0.9f);
                Vec3d behind = target.getPos().subtract(target.getRotationVector().multiply(2.4));
                this.refreshPositionAndAngles(behind.x, target.getY() + 0.2, behind.z, target.getYaw(), 0f);
                for (ServerPlayerEntity sp : nearby) {
                    if (sp.squaredDistanceTo(this) < 81.0) {
                        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 55, 0));
                    }
                }
                broadcastNearby(sw, "§5§l[🕶 ТІНЬ 90-х!] §fБарон зник у диму й опинився за спиною!");
            }
            case BOSS_BLACKOUT -> {
                // Darkness + Real Targeted Lightning Strike!
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 1.0f, 1.2f);
                for (ServerPlayerEntity sp : nearby) {
                    if (!sp.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0));
                    }
                }
                strikeLightningAt(sw, target.getX(), target.getY(), target.getZ(), false);
                broadcastNearby(sw, "§b§l[⚡ УДАР ТЕЦ-5!] §fФантом викликав блискавку! §7(Павербанк рятує від темряви!)");
            }
            case BOSS_BUREAUCRAT -> {
                // Bureaucratic Leap Slam + "Черга в ЦНАП" Slowness!
                Vec3d leap = target.getPos().subtract(this.getPos()).normalize().multiply(1.1).add(0, 0.65, 0);
                this.setVelocity(leap);
                this.velocityModified = true;
                sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 1.2f, 0.9f);
                sw.spawnParticles(ParticleTypes.SONIC_BOOM, target.getX(), target.getY() + 1.0, target.getZ(), 2, 0.4, 0.4, 0.4, 0.0);
                for (ServerPlayerEntity sp : nearby) {
                    if (sp.squaredDistanceTo(this) < 100.0) {
                        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 90, 1));
                        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 70, 1));
                    }
                }
                if (currentPhase == 3) {
                    strikeLightningAt(sw, target.getX(), target.getY(), target.getZ(), false);
                }
                broadcastNearby(sw, "§6§l[🤖 ЧЕРГА В ЦНАП!] §fКібер-Бюрократ сповільнив усіх і пішов на штурм!");
            }
        }
    }

    private void strikeLightningAt(ServerWorld sw, double x, double y, double z, boolean cosmetic) {
        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
        if (bolt != null) {
            bolt.refreshPositionAfterTeleport(x, y, z);
            bolt.setCosmetic(cosmetic);
            sw.spawnEntity(bolt);
        }
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        super.onDeath(damageSource);
        this.bossBar.clearPlayers();
        if (!(this.getWorld() instanceof ServerWorld sw)) return;

        int type = getBossType();
        List<ServerPlayerEntity> heroes = getNearbyPlayers(sw, 36.0);
        if (damageSource.getAttacker() instanceof ServerPlayerEntity killer && !heroes.contains(killer)) {
            heroes.add(killer);
        }

        sw.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.3f, 1.0f);
        sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 1.5, this.getZ(), 80, 1.8, 1.2, 1.8, 0.25);

        for (ServerPlayerEntity sp : heroes) {
            RpSystem.markBossDefeated(sp, type);
            switch (type) {
                case BOSS_TAX -> {
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.TAX_HAMMER, 1));
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.LUCKY_HRIVNIA, 1));
                    sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 6));
                    RpSystem.addUah(sp, 1500, "Перемога над Главою Податкової");
                    SocialRatingManager.addRating(sp, 300, "БОСС I ПОВАЛЕНИЙ! +300");
                    QuestManager.completeIfStage(sp, QuestManager.Q_DEFEAT_BOSS);
                    sp.sendMessage(Text.literal("§6§l[🏆 БОСС I ПОВАЛЕНИЙ!] §fВипала легенда: §cПодатковий Молот §f+ таємний артефакт + §61500 ₴§f!"), false);
                }
                case BOSS_BARON -> {
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.GOLD_CHAIN, 1));
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.JBL_SPEAKER, 1));
                    sp.getInventory().offerOrDrop(new ItemStack(Items.NETHERITE_INGOT, 1));
                    RpSystem.addUah(sp, 2200, "Перемога над Бароном 90-х");
                    SocialRatingManager.addRating(sp, 350, "БОСС II ПОВАЛЕНИЙ! +350");
                    QuestManager.completeIfStage(sp, QuestManager.Q_DEFEAT_BARON);
                    sp.sendMessage(Text.literal("§6§l[🏆 БОСС II ПОВАЛЕНИЙ!] §fВипала легенда: §eЗолотий Ланцюг Авторитета §f+ таємний артефакт + §62200 ₴§f!"), false);
                }
                case BOSS_BLACKOUT -> {
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.CYBER_BATTERY, 1));
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.SUSPICIOUS_USB, 2));
                    sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 10));
                    RpSystem.addUah(sp, 2800, "Перемога над Фантомом Блекауту");
                    SocialRatingManager.addRating(sp, 400, "БОСС III ПОВАЛЕНИЙ! +400");
                    QuestManager.completeIfStage(sp, QuestManager.Q_DEFEAT_BLACKOUT);
                    sp.sendMessage(Text.literal("§6§l[🏆 БОСС III ПОВАЛЕНИЙ!] §fВипала легенда: §bКібер-Батарея ТЕЦ §f+ таємний артефакт + §62800 ₴§f!"), false);
                }
                case BOSS_BUREAUCRAT -> {
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRESIDENT_MACE, 1));
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.DEPUTY_BRIEFCASE, 1));
                    sp.getInventory().offerOrDrop(new ItemStack(Items.NETHERITE_INGOT, 3));
                    sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 16));
                    RpSystem.addUah(sp, 5000, "Перемога над Фінальним Босом");
                    SocialRatingManager.addRating(sp, 600, "ФІНАЛЬНИЙ БОСС ПОВАЛЕНИЙ! +600");
                    QuestManager.completeIfStage(sp, QuestManager.Q_DEFEAT_BUREAUCRAT);
                    sp.sendMessage(Text.literal("§6§l[👑 ФІНАЛЬНИЙ БОСС ПОВАЛЕНИЙ!!] §fТи здобув §eБулаву Президента §f+ таємний Дипломат + §65000 ₴§f!"), false);
                }
            }
        }
    }

    private List<ServerPlayerEntity> getNearbyPlayers(ServerWorld sw, double radius) {
        Box box = this.getBoundingBox().expand(radius);
        return sw.getEntitiesByClass(ServerPlayerEntity.class, box, LivingEntity::isAlive);
    }

    private void broadcastNearby(ServerWorld sw, String msg) {
        for (ServerPlayerEntity sp : getNearbyPlayers(sw, 26.0)) {
            sp.sendMessage(Text.literal(msg), false);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("BossType", getBossType());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("BossType")) {
            configureBoss(nbt.getInt("BossType"));
        }
    }
}
