package com.socialrating.item;

import com.socialrating.CourtSystem;
import com.socialrating.QuestManager;
import com.socialrating.SocialRatingManager;
import com.socialrating.SocialRatingMod;
import com.socialrating.block.MemeBlocks;
import com.socialrating.entity.MemeEntities;
import com.socialrating.entity.PresidentBikeEntity;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.player.PlayerEntity;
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
            e.damage(world.getDamageSources().playerAttack(user), 9.0f);
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 1));
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 16, 2));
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

    public static final Item MEME_PHONE = register("meme_phone", new MemeItemBase(ANIM_PHONE_SWIPE, 40, (world, user, stack) -> {
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.8f);
        if (user instanceof ServerPlayerEntity sp) {
            int roll = RNG.nextInt(4);
            switch (roll) {
                case 0 -> {
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 300, 2));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 300, 1));
                    sp.sendMessage(Text.literal("§b§l[ТІКТОК] §fПопався Сігма-Едіт! Ти заряджений мотивацією!"), false);
                    SocialRatingManager.addRating(sp, 40, "Сігма-мотивація +40!", ANIM_PHONE_SWIPE);
                }
                case 1 -> {
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 140, 1));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 120, 1));
                    sp.sendMessage(Text.literal("§d§l[ТІКТОК] §fТи залип у брейнрот на 3 години… мізки плавляться!"), false);
                    SocialRatingManager.addRating(sp, -35, "Брейнрот у ТікТоці!", ANIM_PHONE_SWIPE);
                }
                case 2 -> {
                    sp.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 1));
                    sp.sendMessage(Text.literal("§a§l[ТІКТОК] §fЗалетів відос на мільйон переглядів! Монетизація: +1 Алмаз!"), false);
                    SocialRatingManager.addRating(sp, 60, "Вірусний рілс +60!", ANIM_PHONE_SWIPE);
                }
                default -> {
                    sp.getInventory().offerOrDrop(new ItemStack(Items.POISONOUS_POTATO, 1));
                    sp.sendMessage(Text.literal("§e§l[ТІКТОК] §fСкам-реклама: ти купив гнилу картоплю за 999 грн…"), false);
                    SocialRatingManager.addRating(sp, -20, "Повівся на скам!", ANIM_PHONE_SWIPE);
                }
            }
        }
    }));

    public static final Item TURBO_VAPE = register("turbo_vape", new MemeItemBase(ANIM_VAPE_PUFF, 35, (world, user, stack) -> {
        Vec3d look = user.getRotationVector();
        // Rocket upward boost + huge dense smoke cloud!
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
            sp.sendMessage(Text.literal("§7§l[ТУРБО-ВЕЙП 9000] §fДимова завіса зі смаком «Гаражний Кавун»!"), true);
            SocialRatingManager.addRating(sp, -20, "Диміти в громадському місці!", ANIM_VAPE_PUFF);
        }
    }));

    public static final Item BRIBE_STACK = register("bribe_stack", new MemeItemBase(ANIM_BRIBE_RAIN, 40, (world, user, stack) -> {
        if (!user.isCreative()) {
            stack.decrement(1);
        }
        // Pacify nearby angry collectors!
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
            String extra = bribed > 0 ? " (" + bribed + " колекторів заспокоєно)" : "";
            sp.sendMessage(Text.literal("§a§l[ХАБАР] §fПитання вирішено по-тихому" + extra + "!"), false);
            SocialRatingManager.addRating(sp, 250, "Щедрий «благодійний внесок»!", ANIM_BRIBE_RAIN);
        }
    }));

    public static final Item MICRO_LOAN = register("micro_loan", new MemeItemBase(ANIM_LOAN_SIGN, 60, (world, user, stack) -> {
        if (!user.isCreative()) {
            stack.decrement(1);
        }
        user.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, 16));
        user.getInventory().offerOrDrop(new ItemStack(Items.DIAMOND, 3));
        user.getInventory().offerOrDrop(new ItemStack(Items.GOLDEN_APPLE, 1));
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 1.0f, 0.75f);

        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§c§l[ШВИДКОГРОШІ 1000%] §fГроші видано! Колектори прибудуть через 20 секунд…"), false);
            SocialRatingManager.addRating(sp, -350, "Взяв мікрозайм під 1000%!", ANIM_LOAN_SIGN);
            SocialRatingManager.scheduleCollectors(sp, 400); // 20 seconds!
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
            bestTarget.damage(world.getDamageSources().playerAttack(user), 14.0f);
            bestTarget.setVelocity(dir.x * 1.4, 0.95, dir.z * 1.4);
            bestTarget.velocityModified = true;
            bestTarget.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 160, 0));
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
            SocialRatingManager.grantImmunity(sp, 1200); // 60 sec tax immunity
            int cur = SocialRatingManager.getRating(sp);
            if (cur < 1000) {
                SocialRatingManager.addRating(sp, 1000 - cur, "Таблетка подіяла! Імунітет 60 с!", ANIM_PILL_GULP);
            } else {
                SocialRatingManager.addRating(sp, 50, "Абсолютний спокій +50!", ANIM_PILL_GULP);
            }
            sp.sendMessage(Text.literal("§b§l[ТАБЛЕТКА] §fПодатки та колектори відступили на 60 секунд!"), false);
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
            sp.sendMessage(Text.literal("§2§l[КАВА З ПРИВАТУ] §fЗаряд енергії олігарха! Швидкість II + Поспіх II!"), true);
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
            if (RNG.nextInt(4) == 0) {
                sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 110, 0));
                sp.sendMessage(Text.literal("§6§l[ШАУРМА З ВОКЗАЛУ] §cОй… соус був вчорашній! §fАле Сила II і Швидкість II все одно працюють!"), false);
            } else {
                sp.sendMessage(Text.literal("§6§l[ШАУРМА З ВОКЗАЛУ] §aНеймовірний смак! §fСитість + Сила II + Швидкість II!"), true);
            }
            SocialRatingManager.addRating(sp, 20, "Вокзальна шаурма! +20", ANIM_SHAWARMA);
            QuestManager.completeIfStage(sp, QuestManager.Q_USE_UA_ITEM);
        }
    }));

    public static final Item ATB_BAG = register("atb_bag", new MemeItemBase(ANIM_ATB_BAG, 45, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 300, 1));
        ItemStack[] groceries = {
                new ItemStack(Items.BREAD, 2),
                new ItemStack(Items.COOKED_BEEF, 2),
                new ItemStack(Items.APPLE, 3),
                new ItemStack(Items.EMERALD, 1),
                new ItemStack(PRIVAT_COFFEE, 1)
        };
        ItemStack drop = groceries[RNG.nextInt(groceries.length)];
        user.getInventory().offerOrDrop(drop);
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 1.0f, 1.2f);
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§9§l[ПАКЕТ АТБ] §fБезрозмірний пакет витримає все! Стійкість II + бонус із полиці АТБ!"), true);
            SocialRatingManager.addRating(sp, 20, "Пакет АТБ — сила! +20", ANIM_ATB_BAG);
            QuestManager.completeIfStage(sp, QuestManager.Q_USE_UA_ITEM);
        }
    }));

    public static final Item POWERBANK = register("powerbank", new MemeItemBase(ANIM_POWERBANK, 60, (world, user, stack) -> {
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 2400, 0));
        if (!world.isClient && world.getBlockState(user.getBlockPos()).isAir()
                && world.getBlockState(user.getBlockPos().down()).isSolidBlock(world, user.getBlockPos().down())) {
            world.setBlockState(user.getBlockPos(), Blocks.TORCH.getDefaultState(), 3);
        }
        Box area = user.getBoundingBox().expand(7.0);
        for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area, ent -> ent != user && ent.isAlive())) {
            Vec3d push = e.getPos().subtract(user.getPos()).normalize().multiply(1.1).add(0, 0.4, 0);
            e.setVelocity(push);
            e.velocityModified = true;
        }
        world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.6f);
        if (world instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, user.getX(), user.getY() + 1.2, user.getZ(), 28, 1.2, 0.8, 1.2, 0.12);
        }
        if (user instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("§e§l[🔋 ПАВЕРБАНК] §fСвітло є! Нічний зір на 2 хв + освітлення!"), true);
            SocialRatingManager.addRating(sp, 25, "Незламний Павербанк! +25", ANIM_POWERBANK);
            QuestManager.completeIfStage(sp, QuestManager.Q_USE_UA_ITEM);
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
        }
    }));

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
                        entries.add(SLAP_GLOVE);
                        entries.add(MEME_PHONE);
                        entries.add(TURBO_VAPE);
                        entries.add(BRIBE_STACK);
                        entries.add(MICRO_LOAN);
                        entries.add(GRANNY_SLIPPER);
                        entries.add(SANITY_PILL);
                        entries.add(PRIVAT_COFFEE);
                        entries.add(MEGAPHONE);
                        entries.add(DRAFT_EXEMPTION);
                        entries.add(STATION_SHAWARMA);
                        entries.add(ATB_BAG);
                        entries.add(POWERBANK);
                        entries.add(PRESIDENT_BIKE);
                        entries.add(KOLOMOYSKY_SPAWN_EGG);
                        entries.add(POLICE_SPAWN_EGG);
                        entries.add(DOCTOR_SPAWN_EGG);
                        entries.add(TCK_SPAWN_EGG);
                        entries.add(MemeBlocks.PRIVAT_ATM);
                        entries.add(MemeBlocks.SLOT_MACHINE);
                        entries.add(MemeBlocks.RADAR_CAMERA);
                    })
                    .build()
    );

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(SocialRatingMod.MOD_ID, name), item);
    }

    public static void init() {
        // Static fields perform registration when class loads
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
