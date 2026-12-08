package com.socialrating.item;

import com.socialrating.CourtSystem;
import com.socialrating.QuestManager;
import com.socialrating.RpSystem;
import com.socialrating.SecretChaosManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.SocialRatingMod;
import com.socialrating.block.MemeBlocks;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public final class MemeItems {
    // Client first-person animation IDs (used by HeldItemRendererMixin!)
    public static final int ANIM_SLAP = 1;
    public static final int ANIM_PHONE_SWIPE = 2;
    public static final int ANIM_VAPE_PUFF = 3;
    public static final int ANIM_BRIBE_RAIN = 4;
    public static final int ANIM_LOAN_SIGN = 5;
    public static final int ANIM_SLIPPER_THROW = 6;
    public static final int ANIM_PILL_GULP = 7;
    public static final int ANIM_COFFEE_SIP = 8;
    public static final int ANIM_MEGAPHONE = 9;
    public static final int ANIM_SHAWARMA = 10;
    public static final int ANIM_ATB_BAG = 11;
    public static final int ANIM_POWERBANK = 12;
    public static final int ANIM_BORSCHT = 13;
    public static final int ANIM_PARCEL = 14;
    public static final int ANIM_MONO_CARD = 15;
    public static final int ANIM_MACE = 16;
    public static final int ANIM_UZ_TEA = 17;
    public static final int ANIM_BANDURA = 18;
    public static final int ANIM_FLIPPER = 19;
    public static final int ANIM_HANDCUFFS = 20;
    public static final int ANIM_ENERGY_DRINK = 21;
    public static final int ANIM_TAX_HAMMER = 22;
    public static final int ANIM_GOLD_CHAIN = 23;
    public static final int ANIM_CYBER_BATTERY = 24;

    private static final Random RNG = new Random();

    public static final Item SLAP_GLOVE = register("slap_glove", new MemeItemBase(ANIM_SLAP, 25, (world, user, stack) -> {
        Vec3d look = user.getRotationVector();
        Box area = user.getBoundingBox().expand(4.5).offset(look.multiply(2.0));
        List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, area, e -> e != user && e.isAlive());
        int hitCount = 0;
        for (LivingEntity e : targets) {
            Vec3d knock = look.multiply(2.4).add(0, 1.35, 0);
            e.setVelocity(knock);
            e.velocityModified = true;
            if (e instanceof ServerPlayerEntity friend && world instanceof ServerWorld sw) {
                // Funny non-lethal friend prank slap in multiplayer!
                friend.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 70, 0));
                friend.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 70, 0));
                for (ServerPlayerEntity all : sw.getServer().getPlayerManager().getPlayerList()) {
                    all.sendMessage(Text.literal("§6§l[👋 ЛЯПАС!] §e" + user.getName().getString()
                            + " §fпрописав КОСМІЧНИЙ ЛЯПАС гравцю §b" + friend.getName().getString() + "§f!"), false);
                }
            } else {
                e.damage(world.getDamageSources().playerAttack(user), 9.0f);
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 1));
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 16, 2));
            }
            hitCount++;
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.85f, 1.55f);
        if (world instanceof ServerWorld sw) {
            Vec3d p = user.getEyePos().add(look.multiply(2.0));
            sw.spawnParticles(ParticleTypes.EXPLOSION, p.x, p.y, p.z, 3, 0.4, 0.4, 0.4, 0.05);
            sw.spawnParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 24, 0.8, 0.6, 0.8, 0.35);
        }
        if (user instanceof ServerPlayerEntity sp) {
            if (hitCount > 0) {
                sp.sendMessage(Text.literal("§6§l[ЛЯПАС] §fВиписано космічний ляпас (" + hitCount + " цілей)!"), true);
                SocialRatingManager.addRating(sp, 10, "Справедливий ляпас!", ANIM_SLAP);
            } else {
                sp.sendMessage(Text.literal("§e§l[ЛЯПАС] §fЛяпас по повітрю — але виглядало епічно!"), true);
                SocialRatingManager.triggerClientAnim(sp, ANIM_SLAP);
            }
        }
    }));

    // SMARTPHONE "Дія / Моно / Робота / Магазин / Таксі" — Opens Zero-Blur Phone GUI!
    public static final Item MEME_PHONE = register("meme_phone", new MemeItemBase(ANIM_PHONE_SWIPE, 15, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.8f, 1.7f);
        if (user instanceof ServerPlayerEntity sp) {
            if (sp.isSneaking()) {
                RpSystem.spinTikTokFromPhone(sp);
            } else {
                SocialRatingManager.triggerClientAnim(sp, ANIM_PHONE_SWIPE);
                RpSystem.openPhoneGui(sp);
            }
        }
    }));

    public static final Item TURBO_VAPE = register("turbo_vape", new MemeItemBase(ANIM_VAPE_PUFF, 35, (world, user, stack) -> {
        Vec3d look = user.getRotationVector();
        user.setVelocity(user.getVelocity().x + look.x * 0.7, 1.05, user.getVelocity().z + look.z * 0.7);
        user.velocityModified = true;
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 90, 0));

        Box area = user.getBoundingBox().expand(6.0);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive())) {
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 120, 0));
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 2));
        }

        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 1.0f, 0.7f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, user.getX(), user.getY() + 1.2, user.getZ(), 55, 2.2, 1.2, 2.2, 0.04);
            sw.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getY() + 0.8, user.getZ(), 40, 1.8, 0.9, 1.8, 0.08);
        }
        if (user instanceof ServerPlayerEntity sp) {
            if (CourtSystem.isInTrial(sp.getUuid())) {
                sp.sendMessage(Text.literal("§6§l[⚖️ СУДДЯ] §cКХЕ-КХЕ!! ХТО ПАРИТЬ ВЕЙП У ЗАЛІ ПЕЧЕРСЬКОГО СУДУ?!"), false);
            } else {
                sp.sendMessage(Text.literal("§7§l[ТУРБО-ВЕЙП 9000] §fДимова завіса зі смаком «Гаражний Кавун»!"), true);
            }
            SocialRatingManager.addRating(sp, -20, "Диміти в громадському місці!", ANIM_VAPE_PUFF);
        }
    }));

    public static final Item BRIBE_STACK = register("bribe_stack", new MemeItemBase(ANIM_BRIBE_RAIN, 40, (world, user, stack) -> {
        if (!user.isCreative()) {
            stack.decrement(1);
        }
        Box area = user.getBoundingBox().expand(14.0);
        int bribed = 0;
        for (VindicatorEntity v : world.getEntitiesByClass(VindicatorEntity.class, area, LivingEntity::isAlive)) {
            v.setTarget(null);
            v.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 400, 4));
            v.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 400, 4));
            v.setCustomName(Text.literal("§a§lПідкуплений Колектор ✓"));
            bribed++;
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.PLAYERS, 1.2f, 1.1f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, user.getX(), user.getY() + 1.4, user.getZ(), 36, 1.6, 1.0, 1.6, 0.12);
        }
        if (user instanceof ServerPlayerEntity sp) {
            CourtSystem.releaseFromJailEarly(sp);
            if (RpSystem.getWanted(sp) > 0) {
                RpSystem.clearWanted(sp, "Пачка хабарів закрила всі справи!");
            }
            String extra = bribed > 0 ? " (" + bribed + " колекторів заспокоєно)" : "";
            sp.sendMessage(Text.literal("§a§l[ХАБАР] §fПитання вирішено по-тихому" + extra + "!"), false);
            SocialRatingManager.addRating(sp, 250, "Щедрий «благодійний внесок»!", ANIM_BRIBE_RAIN);
        }
    }));

    public static final Item MICRO_LOAN = register("micro_loan", new MemeItemBase(ANIM_LOAN_SIGN, 60, (world, user, stack) -> {
        if (!user.isCreative()) {
            stack.decrement(1);
        }
        user.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 10));
        user.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 2));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 0.75f);

        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addUah(sp, 1000, "Мікрозайм під 1000%!");
            sp.sendMessage(Text.literal("§c§l[ШВИДКОГРОШІ 1000%] §fВидано 1000 ₴ + 10 Смарагдів! Колектори прибудуть через 20 секунд…"), false);
            SocialRatingManager.addRating(sp, -350, "Взяв мікрозайм під 1000%!", ANIM_LOAN_SIGN);
            SocialRatingManager.scheduleCollectors(sp, 400);
        }
    }));

    public static final Item GRANNY_SLIPPER = register("granny_slipper", new MemeItemBase(ANIM_SLIPPER_THROW, 20, (world, user, stack) -> {
        Vec3d start = user.getEyePos();
        Vec3d dir = user.getRotationVector().normalize();
        LivingEntity bestTarget = null;
        double bestDist = 24.0;

        for (double d = 1.5; d <= 22.0; d += 1.0) {
            Vec3d pt = start.add(dir.multiply(d));
            if (world instanceof ServerWorld sw && ((int) d) % 2 == 0) {
                sw.spawnParticles(ParticleTypes.SWEEP_ATTACK, pt.x, pt.y, pt.z, 1, 0, 0, 0, 0);
            }
            List<LivingEntity> hits = world.getEntitiesByClass(LivingEntity.class, Box.of(pt, 2.4, 2.4, 2.4), e -> e != user && e.isAlive());
            if (!hits.isEmpty()) {
                bestTarget = hits.get(0);
                bestDist = d;
                break;
            }
        }

        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0f, 1.4f);
        if (bestTarget != null) {
            if (bestTarget instanceof ChickenEntity || bestTarget instanceof PigEntity) {
                // Secret Easter Egg: Turbo Granny Farm Animal!
                bestTarget.setCustomName(Text.literal("§e§l⚡ Турбо-Звір Бабусі"));
                bestTarget.setCustomNameVisible(true);
                bestTarget.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 600, 3));
                bestTarget.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 600, 0));
                if (user instanceof ServerPlayerEntity sp) {
                    sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 1));
                    sp.sendMessage(Text.literal("§e§l[ТАПОК] §fЗ переляку знесла Смарагд і полетіла на турбо-тязі!"), true);
                }
            } else {
                bestTarget.damage(world.getDamageSources().playerAttack(user), 14.0f);
                bestTarget.setVelocity(dir.x * 1.4, 0.95, dir.z * 1.4);
                bestTarget.velocityModified = true;
                bestTarget.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0));
            }
            world.playSound(null, bestTarget.getX(), bestTarget.getY(), bestTarget.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.3f, 0.8f);
            if (world instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.EXPLOSION, bestTarget.getX(), bestTarget.getY() + 1.0, bestTarget.getZ(), 2, 0.2, 0.2, 0.2, 0.05);
            }
            if (user instanceof ServerPlayerEntity sp) {
                sp.sendMessage(Text.literal("§c§l[ТАПОК БАБУСІ] §fПРЯМЕ ВЛУЧАННЯ з " + (int) bestDist + " м! А НУ СЮДИ, РОЗБИШАКО!"), true);
                SocialRatingManager.addRating(sp, 15, "Виховний тапок!", ANIM_SLIPPER_THROW);
            }
        } else if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§e§l[ТАПОК БАБУСІ] §fТапок просвистів повз і повернувся бумерангом!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_SLIPPER_THROW);
        }
    }));

    public static final Item SANITY_PILL = register("sanity_pill", new MemeItemBase(ANIM_PILL_GULP, 60, (world, user, stack) -> {
        if (!user.isCreative()) {
            stack.decrement(1);
        }
        user.clearStatusEffects();
        user.setHealth(user.getMaxHealth());
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 600, 0));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1.0f, 1.3f);

        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 40);
            SocialRatingManager.grantImmunity(sp, 1200);
            int cur = SocialRatingManager.getRating(sp);
            if (cur < 1000) {
                SocialRatingManager.addRating(sp, 1000 - cur, "Таблетка подіяла! Імунітет 60 с!", ANIM_PILL_GULP);
            } else {
                SocialRatingManager.addRating(sp, 50, "Абсолютний спокій +50!", ANIM_PILL_GULP);
            }
            sp.sendMessage(Text.literal("§b§l[ТАБЛЕТКА] §fПодатки та колектори відступили на 60 секунд! +40% Енергії!"), false);
        }
    }));

    public static final Item PRIVAT_COFFEE = register("privat_coffee", new MemeItemBase(ANIM_COFFEE_SIP, 30, (world, user, stack) -> {
        if (!user.isCreative()) {
            stack.decrement(1);
        }
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 400, 1));
        user.getHungerManager().add(6, 0.8f);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1.0f, 1.05f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, user.getX(), user.getY() + 1.5, user.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
        }
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 45);
            sp.sendMessage(Text.literal("§2§l[КАВА З ПРИВАТУ] §fЗаряд енергії олігарха! +45% Енергії, Швидкість II + Поспіх II!"), true);
            SocialRatingManager.addRating(sp, 25, "Смачна кава з Привату! +25", ANIM_COFFEE_SIP);
            QuestManager.completeIfStage(sp, QuestManager.Q_DRINK_COFFEE);
        }
    }));

    public static final Item DRAFT_EXEMPTION = register("draft_exemption", new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                sp.sendMessage(Text.literal("§e§l[БРОНЬ ВІД ПРИЗОВУ] §fПросто тримай цей документ в інвентарі — патруль ТЦК побачить його й відпустить тебе!"), true);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    });

    public static final Item STATION_SHAWARMA = register("station_shawarma", new MemeItemBase(ANIM_SHAWARMA, 35, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        user.getHungerManager().add(12, 1.0f);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 360, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 360, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 1.0f, 1.0f);
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 40);
            int roll = RNG.nextInt(100);
            if (roll < 7) {
                // Rare Secret Mutant Shawarma!
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 300, 4));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 300, 0));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 300, 0));
                sp.sendMessage(Text.literal("§a§l[☢️ ШАУРМА-МУТАНТ!] §eСоус був із зони відчуження! Супер-стрибок V на 15 секунд!"), false);
            } else if (roll < 28) {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 110, 0));
                sp.sendMessage(Text.literal("§6§l[ШАУРМА З ВОКЗАЛУ] §cОй… соус був вчорашній! §fАле +40% Енергії, Сила II і Швидкість II працюють!"), false);
            } else {
                sp.sendMessage(Text.literal("§6§l[ШАУРМА З ВОКЗАЛУ] §aНеймовірний смак! §f+40% Енергії, Сила II + Швидкість II!"), true);
            }
            SocialRatingManager.addRating(sp, 20, "Вокзальна шаурма! +20", ANIM_SHAWARMA);
            QuestManager.completeIfStage(sp, QuestManager.Q_EAT_FOOD);
        }
    }));

    public static final Item BORSCHT_BOWL = register("borscht_bowl", new MemeItemBase(ANIM_BORSCHT, 30, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        user.getHungerManager().add(16, 1.2f);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 1.0f, 1.1f);
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 60);
            sp.sendMessage(Text.literal("§c§l[🍲 БОРЩ ІЗ ПАМПУШКАМИ] §fСправжня козацька сила! +60% Енергії + Золоті серця!"), true);
            SocialRatingManager.addRating(sp, 40, "Український борщ! +40", ANIM_BORSCHT);
            QuestManager.completeIfStage(sp, QuestManager.Q_EAT_FOOD);
        }
    }));

    public static final Item NOVA_POSHTA_BOX = register("nova_poshta_box", new MemeItemBase(ANIM_PARCEL, 30, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.9f, 1.25f);
        if (user instanceof ServerPlayerEntity sp) {
            int roll = RNG.nextInt(100);
            if (roll < 12) {
                sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 3));
                RpSystem.addUah(sp, 500, "Джекпот Нової Пошти!");
                sp.sendMessage(Text.literal("§c§l[📦 НОВА ПОШТА] §6ЕКСПРЕС-ДЖЕКПОТ! §fУ посилці: §6500 ₴§f + 3 Алмази!"), false);
                SocialRatingManager.addRating(sp, 80, "Посилка мрії! +80", ANIM_PARCEL);
            } else if (roll < 55) {
                sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 3));
                RpSystem.addUah(sp, 220, "Посилка Нової Пошти");
                sp.sendMessage(Text.literal("§c§l[📦 НОВА ПОШТА] §aПосилка прийшла! §fВсередині 3 Смарагди та §6+220 ₴§f!"), false);
                SocialRatingManager.addRating(sp, 35, "Отримав посилку Нової Пошти! +35", ANIM_PARCEL);
            } else if (roll < 82) {
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.BORSCHT_BOWL, 2));
                sp.getInventory().offerOrDrop(new ItemStack(MemeItems.ENERGY_DRINK, 1));
                sp.sendMessage(Text.literal("§c§l[📦 НОВА ПОШТА] §eПосилка від бабусі! §f2 Борщі з пампушками та Енергетик Non-Stop!"), false);
                SocialRatingManager.addRating(sp, 40, "Турбота бабусі! +40", ANIM_PARCEL);
            } else {
                sp.getInventory().offerOrDrop(new ItemStack(Items.BRICK, 1));
                sp.sendMessage(Text.literal("§c§l[📦 НОВА ПОШТА] §7Ой… з OLX приїхала цеглина замість Айфона!"), false);
                SocialRatingManager.addRating(sp, -15, "Скам з OLX (-15)", ANIM_PARCEL);
            }
            QuestManager.completeIfStage(sp, QuestManager.Q_OPEN_PARCEL);
        }
    }));

    public static final Item MONO_CARD = register("mono_card", new MemeItemBase(ANIM_MONO_CARD, 900, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_CAT_PURREOW, SoundCategory.PLAYERS, 1.1f, 1.15f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, user.getX(), user.getY() + 1.4, user.getZ(), 20, 0.7, 0.7, 0.7, 0.1);
        }
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addUah(sp, 250, "Кешбек з Банки Monobank!");
            sp.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 1));
            sp.sendMessage(Text.literal("§8§l[💳 MONOBANK] §fМяу! Збір на Банку закрито: §6+250 ₴§f, §a+1 Смарагд§f та §e+40 Рейтингу§f!"), false);
            SocialRatingManager.addRating(sp, 40, "Кешбек від Кота Mono! +40", ANIM_MONO_CARD);
        }
    }));

    public static final Item PRESIDENT_MACE = register("president_mace", new MemeItemBase(ANIM_MACE, 80, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 400, 2));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 1));

        if (world instanceof ServerWorld sw) {
            Box area = user.getBoundingBox().expand(12.0);
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive() && ent instanceof HostileEntity)) {
                LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
                if (bolt != null) {
                    bolt.refreshPositionAfterTeleport(e.getX(), e.getY(), e.getZ());
                    sw.spawnEntity(bolt);
                }
            }
            sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, user.getX(), user.getY() + 1.5, user.getZ(), 50, 1.4, 1.0, 1.4, 0.2);
            sw.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.0f);
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§6§l[🏆 БУЛАВА ПРЕЗИДЕНТА] §eСЛАВА УКРАЇНІ! §fУсіх ворогів навколо вражено блискавкою!"), false);
            SocialRatingManager.addRating(sp, 60, "Сила Булави Президента! +60", ANIM_MACE);
            if (SocialRatingManager.getRating(sp) >= 1800) {
                QuestManager.completeIfStage(sp, QuestManager.Q_FINALE_INAUGURATION);
            } else if (QuestManager.getStage(sp) == QuestManager.Q_FINALE_INAUGURATION) {
                sp.sendMessage(Text.literal("§e§l[ФІНАЛ СЮЖЕТУ] §fДля Інавгурації потрібно 1800+ Соціального Рейтингу (зараз: " + SocialRatingManager.getRating(sp) + ")!"), false);
            }
        }
    }));

    public static final Item METRO_TOKEN = register("metro_token", new Item(new Item.Settings().maxCount(64)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                sp.sendMessage(Text.literal("§2§l[🚇 ЖЕТОН МЕТРО] §fПриклади ПКМ до §aТурнікета Метро§f на станції «Хрещатик» або «Контрактова»!"), true);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    });

    public static final Item UZ_TEA = register("uz_tea", new MemeItemBase(ANIM_UZ_TEA, 30, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        user.getHungerManager().add(8, 1.0f);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 600, 0));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1.0f, 1.15f);
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 50);
            sp.sendMessage(Text.literal("§9§l[🫖 ЧАЙ УКРЗАЛІЗНИЦІ] §fЛегендарний чай у підстаканнику! +50% Енергії + Регенерація II!"), true);
            SocialRatingManager.addRating(sp, 35, "Чай у підстаканнику УЗ! +35", ANIM_UZ_TEA);
            QuestManager.completeIfStage(sp, QuestManager.Q_DRINK_UZ_TEA);
        }
    }));

    public static final Item BANDURA = register("bandura", new MemeItemBase(ANIM_BANDURA, 60, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.3f, 1.15f);
        Box area = user.getBoundingBox().expand(10.0);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            if (e instanceof PlayerEntity p) {
                p.heal(10.0f);
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 1));
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 300, 0));
            } else if (e instanceof HostileEntity) {
                Vec3d push = e.getPos().subtract(user.getPos()).normalize().multiply(1.7).add(0, 0.55, 0);
                e.setVelocity(push);
                e.velocityModified = true;
                e.damage(world.getDamageSources().playerAttack(user), 8.0f);
            }
        }
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.NOTE, user.getX(), user.getY() + 1.5, user.getZ(), 24, 2.0, 0.8, 2.0, 0.8);
        }
        if (user instanceof ServerPlayerEntity sp) {
            SecretChaosManager.onBanduraPlayed(sp);
            sp.sendMessage(Text.literal("§e§l[🎸 БАНДУРА НЕЗЛАМНОСТІ] §fКозацький акорд зцілив союзників і відкинув ворогів!"), true);
            SocialRatingManager.addRating(sp, 30, "Музика Незламності! +30", ANIM_BANDURA);
        }
    }));

    public static final Item METRO2_KEY = register("metro2_key", new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                SocialRatingManager.enterMetro2BossArena(sp);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    });

    public static final Item ATB_BAG = register("atb_bag", new MemeItemBase(ANIM_ATB_BAG, 45, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 300, 1));
        ItemStack[] groceries = {
                new ItemStack(Items.BREAD, 2),
                new ItemStack(Items.COOKED_BEEF, 2),
                new ItemStack(Items.APPLE, 3),
                new ItemStack(PRIVAT_COFFEE, 1)
        };
        ItemStack drop = groceries[RNG.nextInt(groceries.length)];
        user.getInventory().offerOrDrop(drop);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§9§l[ПАКЕТ АТБ] §fБезрозмірний пакет витримає все! Стійкість II + бонус із полиці АТБ!"), true);
            SocialRatingManager.addRating(sp, 20, "Пакет АТБ — сила! +20", ANIM_ATB_BAG);
        }
    }));

    public static final Item POWERBANK = register("powerbank", new MemeItemBase(ANIM_POWERBANK, 60, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 2400, 0));
        user.removeStatusEffect(StatusEffects.DARKNESS);
        if (!world.isClient && world.getBlockState(user.getBlockPos()).isAir()
                && world.getBlockState(user.getBlockPos().down()).isSolidBlock(world, user.getBlockPos().down())) {
            world.setBlockState(user.getBlockPos(), Blocks.TORCH.getDefaultState(), 3);
        }
        Box area = user.getBoundingBox().expand(7.0);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive() && ent instanceof HostileEntity)) {
            Vec3d push = e.getPos().subtract(user.getPos()).normalize().multiply(1.1).add(0, 0.4, 0);
            e.setVelocity(push);
            e.velocityModified = true;
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.6f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.2, user.getZ(), 28, 1.2, 0.8, 1.2, 0.12);
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§e§l[🔋 ПАВЕРБАНК] §fСвітло є! Нічний зір на 2 хв + захист від Блекауту!"), true);
            SocialRatingManager.addRating(sp, 25, "Незламний Павербанк! +25", ANIM_POWERBANK);
            QuestManager.completeIfStage(sp, QuestManager.Q_BLACKOUT);
        }
    }));

    public static final Item MEGAPHONE = register("megaphone", new MemeItemBase(ANIM_MEGAPHONE, 50, (world, user, stack) -> {
        String[] slogans = {
                "ОБІЦЯЮ ЗНИЗИТИ ЦІНИ НА АЛМАЗИ В 10 РАЗІВ!",
                "КОЖНОМУ ЖИТЕЛЮ — ПО ВЕЛОСИПЕДУ І КАВІ!",
                "ЦЕ НЕ Я, ЦЕ ПОПЕРЕДНИКИ ВИННІ!",
                "ПІДНІМАЄМО СОЦІАЛЬНИЙ РЕЙТИНГ ДО НЕБЕС!"
        };
        String slogan = slogans[RNG.nextInt(slogans.length)];

        Box area = user.getBoundingBox().expand(9.5);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive())) {
            Vec3d push = e.getPos().subtract(user.getPos()).normalize().multiply(1.85).add(0, 0.65, 0);
            e.setVelocity(push);
            e.velocityModified = true;
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120, 0));
        }

        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.9f, 1.35f);
        if (world instanceof ServerWorld sw) {
            Vec3d front = user.getEyePos().add(user.getRotationVector().multiply(2.0));
            sw.spawnParticles(ParticleTypes.SONIC_BOOM, front.x, front.y, front.z, 2, 0.5, 0.3, 0.5, 0.0);
            for (ServerPlayerEntity p : sw.getServer().getPlayerManager().getPlayerList()) {
                p.sendMessage(Text.literal("§6§l[📢 МЕГАФОН " + user.getName().getString() + "] §e«" + slogan + "»"), false);
            }
        }
        if (user instanceof ServerPlayerEntity sp) {
            int bonus = SocialRatingManager.isBribeDay() ? 70 : 35;
            SocialRatingManager.addRating(sp, bonus, "Потужна агітація! +" + bonus, ANIM_MEGAPHONE);
            QuestManager.completeIfStage(sp, QuestManager.Q_MEGAPHONE);
        }
    }));

    // =========================================================================
    // v6.0.0 NEW RP, BLACK MARKET & MULTI-PHASE BOSS LEGENDARY ITEMS!
    // =========================================================================

    public static final Item FLIPPER_ZERO = register("flipper_zero", new MemeItemBase(ANIM_FLIPPER, 35, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.PLAYERS, 1.0f, 1.9f);
        if (user instanceof ServerPlayerEntity sp) {
            SocialRatingManager.triggerClientAnim(sp, ANIM_FLIPPER);
            sp.sendMessage(Text.literal("§6§l[🐬 ФЛІППЕР-ЗЕРО] §fНатисни ПКМ по §aБанкомату Привату§f, §cСейфу ПриватБанку§f або §eТурнікету Метро§f для злому!"), true);
        }
    }));

    public static final Item HANDCUFFS = register("handcuffs", new MemeItemBase(ANIM_HANDCUFFS, 35, (world, user, stack) -> {
        Vec3d look = user.getRotationVector();
        Box area = user.getBoundingBox().expand(3.5).offset(look.multiply(1.8));
        List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, area, e -> e != user && e.isAlive());
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_ANVIL_PLACE, SoundCategory.PLAYERS, 0.8f, 1.8f);
        if (user instanceof ServerPlayerEntity sp) {
            if (targets.isEmpty()) {
                sp.sendMessage(Text.literal("§9§l[⛓ КАЙДАНКИ] §fПідійди ближче до гравця або моба, щоб надіти кайданки!"), true);
                SocialRatingManager.triggerClientAnim(sp, ANIM_HANDCUFFS);
                return;
            }
            LivingEntity t = targets.get(0);
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 6));
            t.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 2));
            if (t instanceof ServerPlayerEntity arrested && world instanceof ServerWorld sw) {
                int stars = RpSystem.getWanted(arrested);
                if (stars > 0 && RpSystem.getProfession(sp) == RpSystem.PROF_POLICE) {
                    int bounty = stars * 250;
                    RpSystem.clearWanted(arrested, "Затриманий поліцейським " + sp.getName().getString() + "!");
                    RpSystem.addUah(sp, bounty, "Премія за арешт (" + stars + "★)!");
                    SocialRatingManager.addRating(sp, 60, "Затримання злочинця! +60", ANIM_HANDCUFFS);
                } else {
                    SocialRatingManager.triggerClientAnim(sp, ANIM_HANDCUFFS);
                }
                for (ServerPlayerEntity all : sw.getServer().getPlayerManager().getPlayerList()) {
                    all.sendMessage(Text.literal("§9§l[⛓ ЗАТРИМАННЯ!] §b" + sp.getName().getString()
                            + " §fнаклав кайданки на §e" + arrested.getName().getString() + " §7(6 сек)!"), false);
                }
            } else {
                sp.sendMessage(Text.literal("§9§l[⛓ КАЙДАНКИ] §fЦіль знерухомлена на 6 секунд!"), true);
                SocialRatingManager.triggerClientAnim(sp, ANIM_HANDCUFFS);
            }
        }
    }));

    public static final Item FAKE_PASSPORT = register("fake_passport", new MemeItemBase(ANIM_MONO_CARD, 40, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 400, 0));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.9f, 1.3f);
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.clearWanted(sp, "Підробний паспорт спрацював! Нова особистість + Невидимість 20 сек!");
            SocialRatingManager.triggerClientAnim(sp, ANIM_MONO_CARD);
        }
    }));

    public static final Item ENERGY_DRINK = register("energy_drink", new MemeItemBase(ANIM_ENERGY_DRINK, 30, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        boolean hadCoffee = user.hasStatusEffect(StatusEffects.SPEED) && user.hasStatusEffect(StatusEffects.HASTE);
        user.getHungerManager().add(4, 0.5f);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1.0f, 1.4f);
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 80);
            if (hadCoffee) {
                // Secret Overdose Combo: Coffee + Non-Stop!
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 4));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 300, 2));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0));
                if (world instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + 1.2, sp.getZ(), 40, 0.8, 0.8, 0.8, 0.15);
                }
                sp.sendMessage(Text.literal("§c§l[⚡ КАФЕЇНОВИЙ ОВЕРДРАЙВ!!] §eКава + Non-Stop = СЕРЦЕ 240 УДАРІВ/ХВ! ТУРБО-ШВИДКІСТЬ V!"), false);
            } else {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 2));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 400, 1));
                sp.sendMessage(Text.literal("§b§l[⚡ NON-STOP] §f+80% Енергії + Швидкість III!"), true);
            }
            SocialRatingManager.triggerClientAnim(sp, ANIM_ENERGY_DRINK);
        }
    }));

    // BOSS I LEGENDARY DROP: Податковий Молот!
    public static final Item TAX_HAMMER = register("tax_hammer", new MemeItemBase(ANIM_TAX_HAMMER, 30, (world, user, stack) -> {
        Vec3d look = user.getRotationVector();
        Box area = user.getBoundingBox().expand(5.5).offset(look.multiply(2.0));
        int hits = 0;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive())) {
            e.damage(world.getDamageSources().playerAttack(user), 16.0f);
            e.setVelocity(look.x * 1.4, 0.95, look.z * 1.4);
            e.velocityModified = true;
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2));
            hits++;
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 1.3f, 0.65f);
        if (world instanceof ServerWorld sw) {
            Vec3d p = user.getPos().add(look.multiply(2.2));
            sw.spawnParticles(ParticleTypes.EXPLOSION, p.x, p.y + 0.6, p.z, 4, 1.0, 0.3, 1.0, 0.05);
        }
        if (user instanceof ServerPlayerEntity sp) {
            if (hits > 0) RpSystem.addUah(sp, hits * 25, "Стягнуто податок Молотом!");
            sp.sendMessage(Text.literal("§4§l[🔨 ПОДАТКОВИЙ МОЛОТ] §fУдарна хвиля влучила по " + hits + " цілях!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_TAX_HAMMER);
        }
    }));

    // BOSS II LEGENDARY DROP: Золотий Ланцюг Авторитета!
    public static final Item GOLD_CHAIN = register("gold_chain", new MemeItemBase(ANIM_GOLD_CHAIN, 100, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 500, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 500, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 500, 2));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.2f, 0.9f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, user.getX(), user.getY() + 1.4, user.getZ(), 32, 0.8, 0.8, 0.8, 0.15);
        }
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addUah(sp, 100, "Повага на районі (Золотий Ланцюг)");
            sp.sendMessage(Text.literal("§6§l[⛓ ЗОЛОТИЙ ЛАНЦЮГ] §fАура Авторитета! Сила II + Стійкість II + Золоті Серця!"), true);
            SocialRatingManager.addRating(sp, 35, "Авторитет 90-х! +35", ANIM_GOLD_CHAIN);
        }
    }));

    // BOSS III LEGENDARY DROP: Кібер-Батарея ТЕЦ!
    public static final Item CYBER_BATTERY = register("cyber_battery", new MemeItemBase(ANIM_CYBER_BATTERY, 45, (world, user, stack) -> {
        user.removeStatusEffect(StatusEffects.DARKNESS);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 3600, 0));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 1));
        if (world instanceof ServerWorld sw) {
            Vec3d start = user.getEyePos();
            Vec3d dir = user.getRotationVector().normalize();
            Vec3d strikePos = start.add(dir.multiply(12.0));
            for (double d = 2.0; d <= 18.0; d += 1.0) {
                Vec3d pt = start.add(dir.multiply(d));
                List<LivingEntity> hits = sw.getEntitiesByClass(LivingEntity.class, Box.of(pt, 2.2, 2.2, 2.2), e -> e != user && e.isAlive());
                if (!hits.isEmpty()) {
                    strikePos = hits.get(0).getPos();
                    hits.get(0).damage(sw.getDamageSources().playerAttack(user), 12.0f);
                    break;
                }
            }
            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(sw);
            if (bolt != null) {
                bolt.refreshPositionAfterTeleport(strikePos.x, strikePos.y, strikePos.z);
                sw.spawnEntity(bolt);
            }
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.3, user.getZ(), 30, 0.8, 0.8, 0.8, 0.15);
        }
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 100);
            sp.sendMessage(Text.literal("§b§l[⚡ КІБЕР-БАТАРЕЯ ТЕЦ] §fЕнергія 100% + Блискавка високої напруги!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_CYBER_BATTERY);
        }
    }));

    // BOSS RADAR COMPASS: Shows coordinates & completion status of all 4 Multi-Phase Boss Arenas!
    public static final Item BOSS_COMPASS = register("boss_compass", new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                BlockPos o = SocialRatingManager.getCityOrigin();
                int mask = RpSystem.getBossesMask(sp);
                String b1 = ((mask & 1) != 0 ? "§a✓" : "§c✗") + " §f1. Глава Податкової: §7Бункер Метро-2 (Ключ Метро-2)";
                String b2 = ((mask & 2) != 0 ? "§a✓" : "§c✗") + " §f2. Барон 90-х: §7Підвал під Казино 777"
                        + (o != null ? " (X:" + (o.getX() - 21) + " Z:" + (o.getZ() + 18) + ")" : "");
                String b3 = ((mask & 4) != 0 ? "§a✓" : "§c✗") + " §f3. Фантом Блекауту: §7Підстанція ТЕЦ-5"
                        + (o != null ? " (X:" + (o.getX() + 48) + " Z:" + (o.getZ() - 48) + ")" : "");
                String b4 = ((mask & 8) != 0 ? "§a✓" : "§c✗") + " §f4. Кібер-Бюрократ [ФІНАЛ]: §7Підвал під Печерським Судом"
                        + (o != null ? " (X:" + (o.getX() + 30) + " Z:" + (o.getZ() + 20) + ")" : "");
                sp.sendMessage(Text.literal("§6§l[🧭 БОСС-РАДАР: " + RpSystem.countDefeatedBosses(sp) + "/4]"), false);
                sp.sendMessage(Text.literal(b1), false);
                sp.sendMessage(Text.literal(b2), false);
                sp.sendMessage(Text.literal(b3), false);
                sp.sendMessage(Text.literal(b4), false);
            }
            return TypedActionResult.success(user.getStackInHand(hand), world.isClient());
        }
    });

    // =========================================================================
    // v6.5.0: 18 SECRET MYSTERY ITEMS & HIDDEN CITY ARTIFACTS!
    // =========================================================================

    public static final Item SALO_CHOCOLATE = register("salo_chocolate", new MemeItemBase(ANIM_SHAWARMA, 35, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        user.getHungerManager().add(14, 1.2f);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 800, 0));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 500, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 260, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.PLAYERS, 1.0f, 1.0f);
        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 55);
            if (RNG.nextInt(4) == 0) {
                PigEntity pig = EntityType.PIG.create(sw);
                if (pig != null) {
                    pig.refreshPositionAndAngles(sp.getX() + 1.5, sp.getY(), sp.getZ() + 1.5, sp.getYaw(), 0f);
                    pig.setCustomName(Text.literal("§d§lСвинка-Талісман"));
                    pig.setCustomNameVisible(true);
                    pig.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 1200, 0));
                    sw.spawnEntity(pig);
                }
            }
            sp.sendMessage(Text.literal("§6§l[🍫 ШОКОЛАД ІЗ САЛОМ] §fБожественне поєднання! +55% Енергії, Вогнестійкість і Регенерація!"), false);
            SocialRatingManager.addRating(sp, 35, "Козацький делікатес! +35", ANIM_SHAWARMA);
        }
    }));

    public static final Item GRANDMA_COMPOTE = register("grandma_compote", new MemeItemBase(ANIM_UZ_TEA, 40, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        user.clearStatusEffects();
        user.getHungerManager().add(20, 1.5f);
        user.heal(16.0f);
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 900, 2));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1.0f, 1.1f);
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 100);
            sp.sendMessage(Text.literal("§c§l[🍒 3-ЛІТРОВИЙ КОМПОТ БАБУСІ] §f100% Енергії, повне зцілення та щит золотих сердець!"), false);
            SocialRatingManager.addRating(sp, 40, "Бабусин компот! +40", ANIM_UZ_TEA);
        }
    }));

    public static final Item NOKIA_3310 = register("nokia_3310", new MemeItemBase(ANIM_TAX_HAMMER, 30, (world, user, stack) -> {
        Vec3d look = user.getRotationVector().normalize();
        Vec3d hitCenter = user.getEyePos().add(look.multiply(2.8));
        if (world instanceof ServerWorld sw) {
            BlockPos bp = BlockPos.ofFloored(hitCenter);
            var st = sw.getBlockState(bp);
            float hard = st.getHardness(sw, bp);
            if (!st.isAir() && hard >= 0.0f && hard <= 5.0f) {
                sw.breakBlock(bp, true, user);
            }
            Box area = Box.of(hitCenter, 4.5, 3.5, 4.5);
            for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive())) {
                e.damage(sw.getDamageSources().playerAttack(user), 17.0f);
                e.setVelocity(look.x * 1.9, 0.9, look.z * 1.9);
                e.velocityModified = true;
            }
            sw.playSound(null, hitCenter.x, hitCenter.y, hitCenter.z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 1.3f, 0.55f);
            sw.spawnParticles(ParticleTypes.EXPLOSION, hitCenter.x, hitCenter.y, hitCenter.z, 3, 0.4, 0.4, 0.4, 0.05);
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§9§l[📱 NOKIA 3310] §fНевбиваємий удар! Пробиває бетон і ворогів!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_TAX_HAMMER);
        }
    }));

    public static final Item JBL_SPEAKER = register("jbl_speaker", new MemeItemBase(ANIM_BANDURA, 80, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.5f, 0.9f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.NOTE, user.getX(), user.getY() + 1.5, user.getZ(), 45, 3.5, 1.2, 3.5, 1.0);
            Box area = user.getBoundingBox().expand(11.0);
            for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, area, LivingEntity::isAlive)) {
                e.setVelocity(e.getVelocity().x, 0.55, e.getVelocity().z);
                e.velocityModified = true;
                if (e instanceof PlayerEntity pl) {
                    pl.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 1));
                    pl.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 300, 1));
                } else if (e instanceof HostileEntity) {
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 2));
                }
            }
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§d§l[🔊 КОЛОНКА JBL НА МАКСИМУМ!] §fБАСИ КАЧАЮТЬ УВЕСЬ РАЙОН! Усі підстрибнули в ритмі!"), false);
            SocialRatingManager.triggerClientAnim(sp, ANIM_BANDURA);
        }
    }));

    public static final Item GOLDEN_SEEDS = register("golden_seeds", new MemeItemBase(ANIM_BRIBE_RAIN, 25, (world, user, stack) -> {
        Vec3d start = user.getEyePos();
        Vec3d dir = user.getRotationVector().normalize();
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0f, 1.8f);
        if (world instanceof ServerWorld sw) {
            for (double d = 1.5; d <= 14.0; d += 1.5) {
                Vec3d pt = start.add(dir.multiply(d));
                sw.spawnParticles(ParticleTypes.CRIT, pt.x, pt.y, pt.z, 5, 0.35, 0.25, 0.35, 0.1);
                for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, Box.of(pt, 2.2, 2.2, 2.2), ent -> ent != user && ent.isAlive())) {
                    e.damage(sw.getDamageSources().playerAttack(user), 9.0f);
                    e.setVelocity(dir.x * 1.1, 0.4, dir.z * 1.1);
                    e.velocityModified = true;
                }
            }
        }
        if (user instanceof ServerPlayerEntity sp) {
            RpSystem.addEnergy(sp, 25);
            sp.sendMessage(Text.literal("§e§l[🌻 ЗОЛОТІ СЄМОЧКИ] §fЧерга лушпинням на 14 метрів + 25% Енергії!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_BRIBE_RAIN);
        }
    }));

    public static final Item CURSED_COUPON = register("cursed_coupon", new MemeItemBase(ANIM_LOAN_SIGN, 100, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 1.2f, 0.6f);
        Box area = user.getBoundingBox().expand(12.0);
        int frozen = 0;
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive())) {
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 5));
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 140, 0));
            frozen++;
        }
        if (user instanceof ServerPlayerEntity sp && world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.SMOKE, sp.getX(), sp.getY() + 1.2, sp.getZ(), 35, 3.0, 0.8, 3.0, 0.05);
            for (ServerPlayerEntity p : sw.getServer().getPlayerManager().getPlayerList()) {
                if (p.squaredDistanceTo(sp) < 256.0) {
                    p.sendMessage(Text.literal("§f§l[🏥 ТАЛОНЧИК №404] §c«Я ТІЛЬКИ СПИТАТИ!!» §fЧергу заморожено (" + frozen + " цілей)!"), false);
                }
            }
            SocialRatingManager.triggerClientAnim(sp, ANIM_LOAN_SIGN);
        }
    }));

    public static final Item VYSHYVANKA_AMULET = register("vyshyvanka_amulet", new MemeItemBase(ANIM_GOLD_CHAIN, 140, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.2f);
        Box area = user.getBoundingBox().expand(10.0);
        for (PlayerEntity pl : world.getEntitiesByClass(PlayerEntity.class, area, LivingEntity::isAlive)) {
            pl.clearStatusEffects();
            pl.heal(12.0f);
            pl.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 600, 2));
            pl.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 2));
        }
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, user.getX(), user.getY() + 1.5, user.getZ(), 45, 1.4, 1.0, 1.4, 0.2);
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§c§l[🛡 ОБЕРІГ-ВИШИВАНКА] §fПотужний захисний щит для тебе й друзів на 30 секунд!"), false);
            SocialRatingManager.addRating(sp, 35, "Сила Оберегу! +35", ANIM_GOLD_CHAIN);
        }
    }));

    public static final Item KYIV_CAKE = register("kyiv_cake", new MemeItemBase(ANIM_BORSCHT, 45, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.1f, 1.35f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.HEART, user.getX(), user.getY() + 1.5, user.getZ(), 30, 2.2, 1.0, 2.2, 0.1);
            for (ServerPlayerEntity p : sw.getServer().getPlayerManager().getPlayerList()) {
                if (p.squaredDistanceTo(user) < 225.0) {
                    p.getHungerManager().add(16, 1.2f);
                    p.heal(14.0f);
                    RpSystem.addEnergy(p, 65);
                    p.sendMessage(Text.literal("§e§l[🎂 КИЇВСЬКИЙ ТОРТ!] §f" + user.getName().getString() + " пригостив усіх легендарним тортом! +65% Енергії!"), false);
                }
            }
        }
        if (user instanceof ServerPlayerEntity sp) {
            SocialRatingManager.addRating(sp, 50, "Щедрий Київський Торт! +50", ANIM_BORSCHT);
        }
    }));

    public static final Item PIGEON_WHISTLE = register("pigeon_whistle", new MemeItemBase(ANIM_MEGAPHONE, 120, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.1f, 2.0f);
        if (world instanceof ServerWorld sw) {
            for (int i = 0; i < 4; i++) {
                ParrotEntity p = EntityType.PARROT.create(sw);
                if (p != null) {
                    p.refreshPositionAndAngles(user.getX() + (RNG.nextDouble() - 0.5) * 3.0, user.getY() + 1.8, user.getZ() + (RNG.nextDouble() - 0.5) * 3.0, user.getYaw(), 0f);
                    p.setCustomName(Text.literal("§f§lБойовий Голуб #" + (i + 1)));
                    p.setCustomNameVisible(true);
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 500, 0));
                    sw.spawnEntity(p);
                }
            }
            for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, user.getBoundingBox().expand(8.0), ent -> ent instanceof HostileEntity)) {
                e.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 120, 0));
                e.damage(sw.getDamageSources().playerAttack(user), 6.0f);
            }
        }
        user.setVelocity(user.getVelocity().x, 0.72, user.getVelocity().z);
        user.velocityModified = true;
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§7§l[🐦 ПОВЕЛИТЕЛЬ ГОЛУБІВ] §fЕскадрилья бойових голубів осліпила ворогів!"), false);
            SocialRatingManager.triggerClientAnim(sp, ANIM_MEGAPHONE);
        }
    }));

    public static final Item SUSPICIOUS_USB = register("suspicious_usb", new MemeItemBase(ANIM_FLIPPER, 80, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.PLAYERS, 1.0f, 1.6f);
        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            int roll = RNG.nextInt(5);
            switch (roll) {
                case 0 -> {
                    RpSystem.addUah(sp, 350, "Крипто-майнер із флешки!");
                    sp.sendMessage(Text.literal("§a§l[💾 ФЛЕШКА] §fВсередині був крипто-гаманець! §6+350 ₴§f!"), false);
                }
                case 1 -> {
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 400, 3));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 400, 2));
                    sp.sendMessage(Text.literal("§b§l[💾 ФЛЕШКА] §fТи завантажив +64 ГБ ОЗП прямо в ноги! Швидкість IV!"), false);
                }
                case 2 -> {
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 65, 0));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 90, 0));
                    sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.PLAYERS, 1.3f, 0.4f);
                    sp.sendMessage(Text.literal("§9§l[💾 СИНИЙ ЕКРАН СМЕРТІ] §fERROR 0x0000MEME! Перезавантаження очей (3 сек)…"), false);
                }
                case 3 -> {
                    sp.setVelocity(0, 1.85, 0);
                    sp.velocityModified = true;
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 160, 0));
                    sp.sendMessage(Text.literal("§d§l[💾 ФЛЕШКА] §fЗавантажено хмарне сховище! Тебе відправило в хмари!"), false);
                }
                default -> {
                    IronGolemEntity guard = EntityType.IRON_GOLEM.create(sw);
                    if (guard != null) {
                        guard.refreshPositionAndAngles(sp.getX() + 2.0, sp.getY(), sp.getZ() + 2.0, sp.getYaw(), 0f);
                        guard.setCustomName(Text.literal("§a§lАнтивірус-Охоронець 3000"));
                        guard.setCustomNameVisible(true);
                        guard.setPlayerCreated(true);
                        sw.spawnEntity(guard);
                    }
                    sp.sendMessage(Text.literal("§a§l[💾 ФЛЕШКА] §fВстановлено Залізний Антивірус-Охоронець!"), false);
                }
            }
            SocialRatingManager.triggerClientAnim(sp, ANIM_FLIPPER);
        }
    }));

    public static final Item INVISIBLE_ATB_CLOAK = register("invisible_cloak_atb", new MemeItemBase(ANIM_ATB_BAG, 120, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 360, 0, false, false));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 360, 1, false, false));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1.5f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getY() + 1.0, user.getZ(), 24, 0.6, 0.8, 0.6, 0.05);
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§9§l[🧥 ПЛАЩ ІЗ ПАКЕТІВ АТБ] §fРежим ніндзя-невидимки активовано на 18 секунд!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_ATB_BAG);
        }
    }));

    public static final Item UNO_REVERSE = register("uno_reverse_card", new MemeItemBase(ANIM_MONO_CARD, 90, (world, user, stack) -> {
        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            List<LivingEntity> list = sw.getEntitiesByClass(LivingEntity.class, sp.getBoundingBox().expand(14.0), e -> e != sp && e.isAlive());
            if (list.isEmpty()) {
                sp.sendMessage(Text.literal("§c§l[🔄 UNO REVERSE] §fНемає нікого в радіусі 14 блоків для обміну!"), true);
                return;
            }
            LivingEntity target = list.get(0);
            Vec3d myPos = sp.getPos();
            Vec3d theirPos = target.getPos();
            sp.teleport(sw, theirPos.x, theirPos.y + 0.1, theirPos.z, sp.getYaw(), sp.getPitch());
            target.refreshPositionAndAngles(myPos.x, myPos.y + 0.1, myPos.z, target.getYaw(), target.getPitch());
            sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.2f, 1.2f);
            sw.spawnParticles(ParticleTypes.PORTAL, sp.getX(), sp.getY() + 1.0, sp.getZ(), 30, 0.5, 0.8, 0.5, 0.2);
            sp.sendMessage(Text.literal("§c§l[🔄 UNO REVERSE!!] §eТи помінявся місцями з §f" + target.getName().getString() + "§e!"), false);
            if (target instanceof ServerPlayerEntity friend) {
                friend.sendMessage(Text.literal("§c§l[🔄 UNO REVERSE!!] §e" + sp.getName().getString() + " кинув UNO Reverse і помінявся з тобою місцями!"), false);
            }
            SocialRatingManager.triggerClientAnim(sp, ANIM_MONO_CARD);
        }
    }));

    public static final Item SOVIET_CARPET = register("soviet_carpet", new MemeItemBase(ANIM_ATB_BAG, 40, (world, user, stack) -> {
        Vec3d look = user.getRotationVector().normalize();
        user.setVelocity(look.x * 1.65, 0.95, look.z * 1.65);
        user.velocityModified = true;
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 130, 0));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0f, 0.7f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getY(), user.getZ(), 26, 0.9, 0.2, 0.9, 0.05);
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§c§l[🧞 КИЛИМ ЗІ СТІНИ] §fЛетимо над Хрещатиком, як Аладдін!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_ATB_BAG);
        }
    }));

    public static final Item BORSCHT_GRENADE = register("borscht_grenade", new MemeItemBase(ANIM_SLIPPER_THROW, 50, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        Vec3d center = user.getEyePos().add(user.getRotationVector().normalize().multiply(5.0));
        if (world instanceof ServerWorld sw) {
            sw.playSound(null, center.x, center.y, center.z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.9f, 1.4f);
            sw.spawnParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 4, 1.2, 0.8, 1.2, 0.05);
            sw.spawnParticles(ParticleTypes.HEART, center.x, center.y + 0.5, center.z, 20, 1.5, 0.8, 1.5, 0.1);
            for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, Box.of(center, 9.0, 6.0, 9.0), LivingEntity::isAlive)) {
                if (e instanceof PlayerEntity pl) {
                    pl.heal(10.0f);
                    pl.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 200, 1));
                } else {
                    e.damage(sw.getDamageSources().playerAttack(user), 13.0f);
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 140, 2));
                    e.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 140, 1));
                }
            }
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§c§l[💣 ГРАНАТА-БОРЩ] §fСметанний вибух зцілив друзів і залив ворогів борщем!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_SLIPPER_THROW);
        }
    }));

    public static final Item LUCKY_HRIVNIA = register("lucky_hrivnia", new MemeItemBase(ANIM_BRIBE_RAIN, 60, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0f, 1.7f);
        if (user instanceof ServerPlayerEntity sp) {
            if (RNG.nextBoolean()) {
                RpSystem.addUah(sp, 200, "Орел на монеті 1996!");
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 600, 2));
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 1));
                sp.sendMessage(Text.literal("§e§l[🪙 ОРЕЛ! 1 ГРИВНЯ 1996] §aДжекпот! +200 ₴ та Удача III!"), false);
            } else {
                RpSystem.spendUah(sp, 50);
                sp.sendMessage(Text.literal("§7§l[🪙 РЕШКА…] §cМонета покотилась у каналізацію… (-50 ₴)"), false);
            }
            SocialRatingManager.triggerClientAnim(sp, ANIM_BRIBE_RAIN);
        }
    }));

    public static final Item TRAFFIC_CONE = register("traffic_cone_hat", new MemeItemBase(ANIM_MACE, 60, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 500, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 500, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 1.0f, 0.9f);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, user.getBoundingBox().expand(5.5), ent -> ent != user && ent.isAlive())) {
            Vec3d push = e.getPos().subtract(user.getPos()).normalize().multiply(1.4).add(0, 0.5, 0);
            e.setVelocity(push);
            e.velocityModified = true;
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§6§l[🚧 ДОРОЖНІЙ КОНУС] §fУВАГА, РЕМОНТ ДОРІГ! Усіх розсунуто + Стійкість II!"), true);
            SocialRatingManager.triggerClientAnim(sp, ANIM_MACE);
        }
    }));

    public static final Item DEPUTY_BRIEFCASE = register("deputy_briefcase", new MemeItemBase(ANIM_BRIBE_RAIN, 900, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.1f, 1.1f);
        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            RpSystem.addUah(sp, 300, "Тендер із Дипломата!");
            sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, sp.getX(), sp.getY() + 1.4, sp.getZ(), 32, 1.0, 0.8, 1.0, 0.15);
            IronGolemEntity bodyguard = EntityType.IRON_GOLEM.create(sw);
            if (bodyguard != null) {
                bodyguard.refreshPositionAndAngles(sp.getX() + 2.0, sp.getY(), sp.getZ() + 2.0, sp.getYaw(), 0f);
                bodyguard.setCustomName(Text.literal("§6§lОхоронець Тендеру"));
                bodyguard.setCustomNameVisible(true);
                bodyguard.setPlayerCreated(true);
                sw.spawnEntity(bodyguard);
            }
            sp.sendMessage(Text.literal("§6§l[💼 ДИПЛОМАТ ДЕПУТАТА] §fТендер освоєно: §a+300 ₴ §fта викликано особистого охоронця!"), false);
            SocialRatingManager.addRating(sp, 30, "Успішний тендер! +30", ANIM_BRIBE_RAIN);
        }
    }));

    public static final Item QUANTUM_DUMPLING = register("quantum_dumpling", new MemeItemBase(ANIM_SHAWARMA, 35, (world, user, stack) -> {
        if (!user.isCreative()) stack.decrement(1);
        if (world instanceof ServerWorld sw && user instanceof ServerPlayerEntity sp) {
            double ang = RNG.nextDouble() * Math.PI * 2.0;
            double dist = 14.0 + RNG.nextDouble() * 14.0;
            int tx = (int) Math.round(sp.getX() + Math.cos(ang) * dist);
            int tz = (int) Math.round(sp.getZ() + Math.sin(ang) * dist);
            int ty = Math.max(64, sw.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, tx, tz));
            sp.teleport(sw, tx + 0.5, ty + 0.3, tz + 0.5, sp.getYaw(), sp.getPitch());
            sp.setHealth(sp.getMaxHealth());
            sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0));
            sp.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 300, 2));
            sw.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.2f, 1.3f);
            sw.spawnParticles(ParticleTypes.PORTAL, sp.getX(), sp.getY() + 1.0, sp.getZ(), 45, 0.8, 1.0, 0.8, 0.25);
            sp.sendMessage(Text.literal("§d§l[🥟 КВАНТОВИЙ ВАРЕНИК] §fТебе телепортувало крізь простір із повним здоров'ям!"), false);
            SocialRatingManager.triggerClientAnim(sp, ANIM_SHAWARMA);
        }
    }));

    // =========================================================================
    // v8.0.0: 3 FULL CUSTOM UKRAINIAN ARMOR SETS (12 WEARABLE ARMOR PIECES!)
    // =========================================================================
    public static final Item ATB_HELMET = register("atb_helmet",
            new ArmorItem(MemeArmorMaterials.ATB_TACTICAL, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(18))));
    public static final Item ATB_CHESTPLATE = register("atb_chestplate",
            new ArmorItem(MemeArmorMaterials.ATB_TACTICAL, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(18))));
    public static final Item ATB_LEGGINGS = register("atb_leggings",
            new ArmorItem(MemeArmorMaterials.ATB_TACTICAL, ArmorItem.Type.LEGGINGS, new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(18))));
    public static final Item ATB_BOOTS = register("atb_boots",
            new ArmorItem(MemeArmorMaterials.ATB_TACTICAL, ArmorItem.Type.BOOTS, new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(18))));

    public static final Item PIXEL_HELMET = register("pixel_helmet",
            new ArmorItem(MemeArmorMaterials.ZSU_PIXEL, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(34))));
    public static final Item PIXEL_CHESTPLATE = register("pixel_chestplate",
            new ArmorItem(MemeArmorMaterials.ZSU_PIXEL, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(34))));
    public static final Item PIXEL_LEGGINGS = register("pixel_leggings",
            new ArmorItem(MemeArmorMaterials.ZSU_PIXEL, ArmorItem.Type.LEGGINGS, new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(34))));
    public static final Item PIXEL_BOOTS = register("pixel_boots",
            new ArmorItem(MemeArmorMaterials.ZSU_PIXEL, ArmorItem.Type.BOOTS, new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(34))));

    public static final Item OLIGARCH_HELMET = register("oligarch_helmet",
            new ArmorItem(MemeArmorMaterials.OLIGARCH_CYBER, ArmorItem.Type.HELMET, new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(45))));
    public static final Item OLIGARCH_CHESTPLATE = register("oligarch_chestplate",
            new ArmorItem(MemeArmorMaterials.OLIGARCH_CYBER, ArmorItem.Type.CHESTPLATE, new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(45))));
    public static final Item OLIGARCH_LEGGINGS = register("oligarch_leggings",
            new ArmorItem(MemeArmorMaterials.OLIGARCH_CYBER, ArmorItem.Type.LEGGINGS, new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(45))));
    public static final Item OLIGARCH_BOOTS = register("oligarch_boots",
            new ArmorItem(MemeArmorMaterials.OLIGARCH_CYBER, ArmorItem.Type.BOOTS, new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(45))));

    public static final Item KOLOMOYSKY_SPAWN_EGG = register("kolomoysky_spawn_egg",
            new SpawnEggItem(MemeEntities.KOLOMOYSKY, 0x1E293B, 0x10B981, new Item.Settings()));

    public static final Item POLICE_SPAWN_EGG = register("police_spawn_egg",
            new SpawnEggItem(MemeEntities.POLICE, 0x1E3A8A, 0x38BDF8, new Item.Settings()));

    public static final Item DOCTOR_SPAWN_EGG = register("doctor_spawn_egg",
            new SpawnEggItem(MemeEntities.DOCTOR, 0xF8FAFC, 0xEF4444, new Item.Settings()));

    public static final Item TCK_SPAWN_EGG = register("tck_spawn_egg",
            new SpawnEggItem(MemeEntities.TCK_OFFICER, 0x3F6212, 0xA3E635, new Item.Settings()));

    public static final Item PRESIDENT_BIKE = register("president_bike", new Item(new Item.Settings().maxCount(1)) {
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && world instanceof ServerWorld sw) {
                PresidentBikeEntity bike = MemeEntities.PRESIDENT_BIKE.create(sw);
                if (bike != null) {
                    Vec3d look = user.getRotationVector();
                    bike.refreshPositionAndAngles(user.getX() + look.x * 2.0, user.getY() + 0.1, user.getZ() + look.z * 2.0, user.getYaw(), 0f);
                    sw.spawnEntity(bike);
                    if (!user.isCreative()) {
                        stack.decrement(1);
                    }
                    sw.playSound(null, bike.getX(), bike.getY(), bike.getZ(), SoundEvents.BLOCK_ANVIL_PLACE, SoundCategory.PLAYERS, 0.5f, 1.5f);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    });

    public static final ItemGroup MEME_TAB = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(SocialRatingMod.MOD_ID, "meme_tab"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(SLAP_GLOVE))
                    .displayName(Text.translatable("itemGroup.socialrating.meme_tab"))
                    .entries((displayContext, entries) -> {
                        entries.add(MEME_PHONE);
                        entries.add(BOSS_COMPASS);
                        entries.add(SLAP_GLOVE);
                        entries.add(GRANNY_SLIPPER);
                        entries.add(TAX_HAMMER);
                        entries.add(GOLD_CHAIN);
                        entries.add(CYBER_BATTERY);
                        entries.add(PRESIDENT_MACE);
                        entries.add(FLIPPER_ZERO);
                        entries.add(HANDCUFFS);
                        entries.add(FAKE_PASSPORT);
                        entries.add(ENERGY_DRINK);
                        entries.add(TURBO_VAPE);
                        entries.add(BRIBE_STACK);
                        entries.add(MICRO_LOAN);
                        entries.add(SANITY_PILL);
                        entries.add(PRIVAT_COFFEE);
                        entries.add(MEGAPHONE);
                        entries.add(DRAFT_EXEMPTION);
                        entries.add(STATION_SHAWARMA);
                        entries.add(BORSCHT_BOWL);
                        entries.add(NOVA_POSHTA_BOX);
                        entries.add(MONO_CARD);
                        entries.add(ATB_BAG);
                        entries.add(POWERBANK);
                        entries.add(METRO_TOKEN);
                        entries.add(UZ_TEA);
                        entries.add(BANDURA);
                        entries.add(METRO2_KEY);
                        entries.add(PRESIDENT_BIKE);
                        entries.add(SALO_CHOCOLATE);
                        entries.add(GRANDMA_COMPOTE);
                        entries.add(NOKIA_3310);
                        entries.add(JBL_SPEAKER);
                        entries.add(GOLDEN_SEEDS);
                        entries.add(CURSED_COUPON);
                        entries.add(VYSHYVANKA_AMULET);
                        entries.add(KYIV_CAKE);
                        entries.add(PIGEON_WHISTLE);
                        entries.add(SUSPICIOUS_USB);
                        entries.add(INVISIBLE_ATB_CLOAK);
                        entries.add(UNO_REVERSE);
                        entries.add(SOVIET_CARPET);
                        entries.add(BORSCHT_GRENADE);
                        entries.add(LUCKY_HRIVNIA);
                        entries.add(TRAFFIC_CONE);
                        entries.add(DEPUTY_BRIEFCASE);
                        entries.add(QUANTUM_DUMPLING);
                        entries.add(ATB_HELMET);
                        entries.add(ATB_CHESTPLATE);
                        entries.add(ATB_LEGGINGS);
                        entries.add(ATB_BOOTS);
                        entries.add(PIXEL_HELMET);
                        entries.add(PIXEL_CHESTPLATE);
                        entries.add(PIXEL_LEGGINGS);
                        entries.add(PIXEL_BOOTS);
                        entries.add(OLIGARCH_HELMET);
                        entries.add(OLIGARCH_CHESTPLATE);
                        entries.add(OLIGARCH_LEGGINGS);
                        entries.add(OLIGARCH_BOOTS);
                        entries.add(KOLOMOYSKY_SPAWN_EGG);
                        entries.add(POLICE_SPAWN_EGG);
                        entries.add(DOCTOR_SPAWN_EGG);
                        entries.add(TCK_SPAWN_EGG);
                        entries.add(MemeBlocks.PRIVAT_ATM);
                        entries.add(MemeBlocks.BANK_VAULT);
                        entries.add(MemeBlocks.BOSS_TERMINAL);
                        entries.add(MemeBlocks.COFFEE_MACHINE);
                        entries.add(MemeBlocks.MYSTERY_VENDING);
                        entries.add(MemeBlocks.CURSED_BENCH);
                        entries.add(MemeBlocks.DISCO_FLOOR);
                        entries.add(MemeBlocks.WISH_BOX);
                        entries.add(MemeBlocks.TRAP_MANHOLE);
                        entries.add(MemeBlocks.SLOT_MACHINE);
                        entries.add(MemeBlocks.RADAR_CAMERA);
                        entries.add(MemeBlocks.METRO_TURNSTILE);
                        entries.add(MemeBlocks.METRO_TELEPORTER);
                        entries.add(MemeBlocks.GENERATOR_BLOCK);
                        entries.add(MemeBlocks.UKRAINE_FLAG_BLOCK);
                        entries.add(MemeBlocks.SIGN_PRIVAT);
                        entries.add(MemeBlocks.SIGN_ATB);
                        entries.add(MemeBlocks.SIGN_NOVA_POSHTA);
                        entries.add(MemeBlocks.SIGN_COURT);
                        entries.add(MemeBlocks.SIGN_VLK);
                        entries.add(MemeBlocks.SIGN_CASINO);
                        entries.add(MemeBlocks.SIGN_SHAURMA);
                        entries.add(MemeBlocks.SIGN_METRO);
                        entries.add(MemeBlocks.SIGN_DIIA);
                        entries.add(MemeBlocks.SIGN_UZ);
                        entries.add(MemeBlocks.SIGN_TEC5);
                        entries.add(MemeBlocks.SIGN_BLACKMARKET);
                        entries.add(MemeBlocks.SIGN_HOME);
                        entries.add(MemeBlocks.SIGN_SHELTER);
                        entries.add(MemeBlocks.AIR_DEFENSE_TURRET);
                    })
                    .build()
    );

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(SocialRatingMod.MOD_ID, name), item);
    }

    public static void init() {
        MemeArmorMaterials.init();
    }

    @FunctionalInterface
    public interface MemeAction {
        void run(World world, PlayerEntity user, ItemStack stack);
    }

    public static class MemeItemBase extends Item {
        private final int animId;
        private final int cooldownTicks;
        private final MemeAction action;

        public MemeItemBase(int animId, int cooldownTicks, MemeAction action) {
            super(new Item.Settings().maxCount(16));
            this.animId = animId;
            this.cooldownTicks = cooldownTicks;
            this.action = action;
        }

        public int getAnimId() {
            return animId;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient) {
                action.run(world, user, stack);
                user.getItemCooldownManager().set(this, cooldownTicks);
            }
            return TypedActionResult.success(stack, world.isClient());
        }
    }
}
