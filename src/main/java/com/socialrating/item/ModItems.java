package com.socialrating.item;

import com.socialrating.SocialRatingMod;
import com.socialrating.block.ModBlocks;
import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Ui;
import com.socialrating.event.Phone;
import com.socialrating.mob.BikeEntity;
import com.socialrating.mob.TaxiEntity;
import com.socialrating.mob.ModEntities;
import com.socialrating.quest.Quests;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Rarity;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
    private ModItems() {}

    public static final List<Item> ORDER = new ArrayList<>();

    // first-person animation ids (see HeldItemRendererMixin)
    public static final int A_NONE = 0, A_SLAP = 1, A_PHONE = 2, A_EAT = 3, A_DRINK = 4, A_THROW = 5, A_RAISE = 6, A_SWING = 7, A_MONEY = 8, A_PLAY = 9, A_HACK = 10, A_SHOUT = 11, A_HEAL = 12;

    // ------------------------------------------------------------------ helper item types

    @FunctionalInterface
    public interface UseHandler { boolean use(World world, ServerPlayerEntity player, ItemStack stack); }

    /** Generic right-click item with cooldown, first-person animation and lore line. */
    public static class UseItem extends Item {
        private final UseHandler handler;
        private final int cooldown;
        private final int anim;
        private final String lore;
        private final boolean consume;

        public UseItem(Settings s, int cooldown, int anim, boolean consume, String lore, UseHandler handler) {
            super(s);
            this.handler = handler;
            this.cooldown = cooldown;
            this.anim = anim;
            this.lore = lore;
            this.consume = consume;
        }

        public int anim() { return anim; }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                if (handler.use(world, sp, stack)) {
                    if (cooldown > 0) user.getItemCooldownManager().set(this, cooldown);
                    if (anim != A_NONE) Ui.anim(sp, anim);
                    if (consume && !sp.isCreative()) stack.decrement(1);
                }
            }
            return TypedActionResult.success(stack, world.isClient);
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            if (!lore.isEmpty()) for (String l : lore.split("\n")) tooltip.add(Text.literal(l).formatted(Formatting.GRAY));
        }
    }

    /** Food / drink with extra effects and a quest hook ("eat" event with the item id). */
    public static class Food extends Item {
        private final boolean drink;
        private final String lore;
        private final StatusEffectInstance[] effects;
        private final int rating;

        public Food(Settings s, boolean drink, int rating, String lore, StatusEffectInstance... effects) {
            super(s);
            this.drink = drink;
            this.lore = lore;
            this.effects = effects;
            this.rating = rating;
        }

        @Override
        public UseAction getUseAction(ItemStack stack) { return drink ? UseAction.DRINK : UseAction.EAT; }

        @Override
        public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
            if (!world.isClient && user instanceof ServerPlayerEntity sp) {
                for (StatusEffectInstance e : effects) sp.addStatusEffect(new StatusEffectInstance(e));
                if (rating != 0) Econ.addRating(sp, rating, getName().getString());
                Quests.progressNearby(sp, "event", "eat:" + Registries.ITEM.getId(this).getPath(), 1);
                Quests.progress(sp, "event", "eat:any", 1);
            }
            return super.finishUsing(stack, world, user);
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            if (!lore.isEmpty()) tooltip.add(Text.literal(lore).formatted(Formatting.GRAY));
        }
    }

    /** Melee weapon with an optional on-hit effect and a lore line. */
    public static class Weapon extends SwordItem {
        private final String lore;
        private final OnHit onHit;

        @FunctionalInterface
        public interface OnHit { void hit(LivingEntity target, LivingEntity attacker); }

        public Weapon(net.minecraft.item.ToolMaterial mat, int dmg, float speed, Settings s, String lore, OnHit onHit) {
            super(mat, s.attributeModifiers(SwordItem.createAttributeModifiers(mat, dmg, speed)));
            this.lore = lore;
            this.onHit = onHit;
        }

        @Override
        public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (onHit != null && !attacker.getWorld().isClient) onHit.hit(target, attacker);
            return super.postHit(stack, target, attacker);
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            if (!lore.isEmpty()) for (String l : lore.split("\n")) tooltip.add(Text.literal(l).formatted(Formatting.GRAY));
        }
    }

    private static <T extends Item> T reg(String name, T item) {
        Registry.register(Registries.ITEM, SocialRatingMod.id(name), item);
        ORDER.add(item);
        return item;
    }

    private static Item.Settings s() { return new Item.Settings(); }

    private static FoodComponent food(int n, float sat) {
        return new FoodComponent.Builder().nutrition(n).saturationModifier(sat).alwaysEdible().build();
    }

    private static StatusEffectInstance fx(net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> e, int sec, int amp) {
        return new StatusEffectInstance(e, sec * 20, amp);
    }

    // ================================================================== tools & documents

    public static final Item SMARTPHONE = reg("smartphone", new UseItem(s().maxCount(1), 10, A_PHONE, false,
            "Смартфон з «Дією»: квести, робота, банк, таксі.\nПКМ — відкрити", (w, p, st) -> { Phone.open(p, "profile"); return true; }));
    public static final Item METRO_TOKEN = reg("metro_token", new UseItem(s().maxCount(64), 0, A_NONE, false, "Пластиковий жетон метро. Прикласти до турнікета.", (w, p, st) -> false));
    public static final Item TRAIN_TICKET = reg("train_ticket", new UseItem(s().maxCount(1), 0, A_NONE, false, "Квиток Інтерсіті: Перемишль → Київ", (w, p, st) -> false));
    public static final Item PASSPORT = reg("passport", new UseItem(s().maxCount(1), 0, A_NONE, false, "Твій ID-паспорт. Без нього в цьому місті нікуди.", (w, p, st) -> false));
    public static final Item DRAFT_EXEMPTION = reg("draft_exemption", new UseItem(s().maxCount(1).rarity(Rarity.UNCOMMON), 0, A_NONE, false, "Бронь від мобілізації. Тримай в інвентарі —\nпатруль ТЦК тебе відпустить.", (w, p, st) -> false));
    public static final Item FAKE_PASSPORT = reg("fake_passport", new UseItem(s().maxCount(16), 40, A_MONEY, true, "ПКМ — новий паспорт, розшук знято.\nАле рейтинг -40.", (w, p, st) -> {
        if (CityState.of(p).wanted == 0) { Econ.actionBar(p, "§7Тебе ніхто не шукає."); return false; }
        Econ.clearWanted(p, "новий паспорт");
        Econ.addRating(p, -40, "підробка документів");
        return true;
    }));
    public static final Item BRIBE = reg("bribe", new UseItem(s().maxCount(16), 40, A_MONEY, true, "Пачка «подяк». ПКМ — зняти розшук\nабо задобрити охорону.", (w, p, st) -> {
        if (CityState.of(p).wanted > 0) {
            Econ.clearWanted(p, "«подяка» поліції");
            Econ.addRating(p, -25, "хабар");
            ((ServerWorld) w).spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 15, 0.5, 0.5, 0.5, 0.1);
            return true;
        }
        Econ.actionBar(p, "§7Хабар зараз нікому давати.");
        return false;
    }));
    public static final Item FLIPPER_ZERO = reg("flipper_zero", new UseItem(s().maxCount(1).rarity(Rarity.RARE), 20, A_HACK, false, "Хакерський гаджет. ПКМ по сейфу, банкомату\nабо турнікету.", (w, p, st) -> false));
    public static final Item POWERBANK = reg("powerbank", new UseItem(s().maxCount(1).maxDamage(12), 200, A_RAISE, false, "Під час блекауту: ПКМ — світло (нічне бачення 60с).", (w, p, st) -> {
        p.addStatusEffect(fx(StatusEffects.NIGHT_VISION, 60, 0));
        st.damage(1, p, net.minecraft.entity.EquipmentSlot.MAINHAND);
        Quests.progressNearby(p, "event", "powerbank", 1);
        return true;
    }));
    public static final Item MEGAPHONE = reg("megaphone", new UseItem(s().maxCount(1), 100, A_SHOUT, false, "ПКМ — промова! +рейтинг, якщо поряд є люди.", (w, p, st) -> {
        ServerWorld sw = (ServerWorld) w;
        int listeners = sw.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(16), e -> e != p && e instanceof com.socialrating.npc.CityNpcEntity).size();
        sw.playSound(null, p.getBlockPos(), SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.PLAYERS, 1.5f, 1.4f);
        sw.spawnParticles(ParticleTypes.NOTE, p.getX(), p.getY() + 2, p.getZ(), 20, 2, 1, 2, 1);
        if (listeners > 0) Econ.addRating(p, Math.min(30, listeners * 5), "промова");
        Quests.progressNearby(p, "event", "megaphone", 1);
        return true;
    }));
    public static final Item PARCEL = reg("parcel", new UseItem(s().maxCount(16), 10, A_RAISE, true, "Посилка Нової Пошти. ПКМ — розпакувати.\nЩо там? Ніхто не знає.", (w, p, st) -> {
        Item[] pool = {ModItems.SHAWARMA, ModItems.BORSCHT, ModItems.ENERGY_DRINK, ModItems.NOKIA_3310, ModItems.JBL_SPEAKER, ModItems.LUCKY_HRIVNIA, ModItems.FIRST_AID, ModItems.BRIBE, ModItems.KYIV_CAKE};
        Item got = pool[p.getRandom().nextInt(pool.length)];
        Econ.give(p, new ItemStack(got));
        if (p.getRandom().nextInt(4) == 0) Econ.addMoney(p, 100 + p.getRandom().nextInt(300), "посилка");
        w.playSound(null, p.getBlockPos(), SoundEvents.ITEM_BUNDLE_DROP_CONTENTS, SoundCategory.PLAYERS, 1f, 1f);
        Quests.progressNearby(p, "event", "open_parcel", 1);
        return true;
    }));
    public static final Item PARCEL_FOR_DELIVERY = reg("delivery_parcel", new UseItem(s().maxCount(1), 0, A_NONE, false, "Посилка клієнта. Доставити за адресою\n(дивись смартфон → Робота).", (w, p, st) -> false));
    public static final Item KEYCARD_METRO2 = reg("keycard_metro2", new UseItem(s().maxCount(1).rarity(Rarity.EPIC), 0, A_NONE, false, "Ключ-карта «МЕТРО-2». Відкриває службові двері.", (w, p, st) -> false));
    public static final Item CASINO_VIP = reg("casino_vip", new UseItem(s().maxCount(1).rarity(Rarity.RARE), 0, A_NONE, false, "VIP-картка казино «Лас-Дніпро 777».", (w, p, st) -> false));
    public static final Item TEC_PASS = reg("tec_pass", new UseItem(s().maxCount(1).rarity(Rarity.RARE), 0, A_NONE, false, "Перепустка на ТЕЦ-5.", (w, p, st) -> false));
    public static final Item EVIDENCE = reg("evidence", new UseItem(s().maxCount(16).rarity(Rarity.UNCOMMON), 0, A_NONE, false, "Компромат. Важливий для сюжету.", (w, p, st) -> false));
    public static final Item SUSPICIOUS_USB = reg("suspicious_usb", new UseItem(s().maxCount(16), 0, A_NONE, false, "Флешка з написом «НЕ ВІДКРИВАТИ».", (w, p, st) -> false));
    public static final Item BANDURA = reg("bandura", new UseItem(s().maxCount(1), 160, A_PLAY, false, "ПКМ — зіграти думу. Лікує й підбадьорює\nвсіх гравців поруч.", (w, p, st) -> {
        ServerWorld sw = (ServerWorld) w;
        sw.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(), SoundCategory.PLAYERS, 1.5f, 1.0f);
        sw.spawnParticles(ParticleTypes.NOTE, p.getX(), p.getY() + 2, p.getZ(), 25, 2, 1, 2, 1);
        for (ServerPlayerEntity o : sw.getPlayers()) if (o.squaredDistanceTo(p) < 12 * 12) {
            o.addStatusEffect(fx(StatusEffects.REGENERATION, 8, 1));
            o.addStatusEffect(fx(StatusEffects.SPEED, 20, 0));
        }
        Quests.progressNearby(p, "event", "play_bandura", 1);
        return true;
    }));
    public static final Item LUCKY_HRIVNIA = reg("lucky_hrivnia", new UseItem(s().maxCount(1).rarity(Rarity.UNCOMMON), 0, A_NONE, false, "Щаслива гривня. У казино щастить трохи більше.", (w, p, st) -> false));
    public static final Item PRESIDENT_BIKE = reg("president_bike", new Item(s().maxCount(1).rarity(Rarity.EPIC)) {
        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            if (ctx.getWorld() instanceof ServerWorld sw) {
                BikeEntity b = ModEntities.BIKE.create(sw);
                if (b != null) {
                    Vec3d p = ctx.getHitPos();
                    b.refreshPositionAndAngles(p.x, p.y, p.z, ctx.getPlayerYaw(), 0);
                    sw.spawnEntity(b);
                    ctx.getStack().decrement(1);
                }
            }
            return ActionResult.success(ctx.getWorld().isClient);
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            tooltip.add(Text.literal("Велосипед «Слуга Народу». ПКМ по землі — поставити.").formatted(Formatting.GRAY));
            tooltip.add(Text.literal("Shift+ПКМ по велосипеду — забрати.").formatted(Formatting.GRAY));
        }
    });

    /** Keys that call a car of one variant. Right-click the road to call it; while driving, right-click toggles the siren. */
    public static class CarKeys extends Item {
        private final String variant;

        public CarKeys(Settings s, String variant) {
            super(s);
            this.variant = variant;
        }

        @Override
        public TypedActionResult<ItemStack> use(net.minecraft.world.World world, PlayerEntity user, Hand hand) {
            if (user.getVehicle() instanceof TaxiEntity car && car.hasSiren()) {
                if (!world.isClient) {
                    car.toggleSiren();
                    user.sendMessage(Text.literal(car.sirenOn() ? "§c§lСИРЕНА УВІМКНЕНА §r§7(+швидкість)" : "§7Сирену вимкнено"), true);
                }
                return TypedActionResult.success(user.getStackInHand(hand), world.isClient);
            }
            return super.use(world, user, hand);
        }

        @Override
        public ActionResult useOnBlock(ItemUsageContext ctx) {
            if (ctx.getWorld() instanceof ServerWorld sw && ctx.getPlayer() != null) {
                PlayerEntity pl = ctx.getPlayer();
                if (pl.hasVehicle()) return ActionResult.PASS;
                for (TaxiEntity old : sw.getEntitiesByType(ModEntities.TAXI, t -> t.ownedBy(pl) && !t.hasPassengers())) old.discard();
                TaxiEntity t = ModEntities.TAXI.create(sw);
                if (t != null) {
                    Vec3d p = ctx.getHitPos();
                    t.refreshPositionAndAngles(p.x, p.y + 0.1, p.z, ctx.getPlayerYaw(), 0);
                    t.setOwner(pl.getUuid());
                    t.setVariant(variant);
                    sw.spawnEntity(t);
                    sw.playSound(null, t.getBlockPos(), SoundEvents.BLOCK_IRON_DOOR_OPEN, SoundCategory.NEUTRAL, 0.8f, 1.2f);
                    pl.sendMessage(Text.literal("§e" + TaxiEntity.title(variant) + " подано! ПКМ по машині — сісти. Кермуй поглядом, W — газ, S — назад, Shift — вийти."), true);
                }
            }
            return ActionResult.success(ctx.getWorld().isClient);
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            tooltip.add(Text.literal(TaxiEntity.title(variant)).formatted(Formatting.YELLOW));
            tooltip.add(Text.literal("ПКМ по землі — подати машину (стара зникне).").formatted(Formatting.GRAY));
            tooltip.add(Text.literal("Shift+удар по порожній машині — прибрати.").formatted(Formatting.GRAY));
            if (variant.equals("police") || variant.equals("ambulance"))
                tooltip.add(Text.literal("За кермом: ПКМ ключами — сирена.").formatted(Formatting.GRAY));
        }
    }

    public static final Item TAXI_KEYS = reg("taxi_keys", new CarKeys(s().maxCount(1).rarity(Rarity.UNCOMMON), "taxi"));
    public static final Item POLICE_KEYS = reg("police_keys", new CarKeys(s().maxCount(1).rarity(Rarity.UNCOMMON), "police"));
    public static final Item AMBULANCE_KEYS = reg("ambulance_keys", new CarKeys(s().maxCount(1).rarity(Rarity.UNCOMMON), "ambulance"));
    public static final Item POST_KEYS = reg("post_keys", new CarKeys(s().maxCount(1).rarity(Rarity.UNCOMMON), "post"));
    public static final Item BLACK_KEYS = reg("black_keys", new CarKeys(s().maxCount(1).rarity(Rarity.RARE), "black"));
    public static final Item ZHIGULI_KEYS = reg("zhiguli_keys", new CarKeys(s().maxCount(1).rarity(Rarity.COMMON), "zhiguli"));

    // ================================================================== food & drinks

    public static final Item SHAWARMA = reg("shawarma", new Food(s().food(food(9, 0.8f)), false, 0, "Шаурма від Ашота. Філософія в лаваші.", fx(StatusEffects.STRENGTH, 30, 0)));
    public static final Item BORSCHT = reg("borscht", new Food(s().food(food(10, 1.0f)).maxCount(16), false, 3, "Борщ з пампушками та сметаною.", fx(StatusEffects.REGENERATION, 8, 0), fx(StatusEffects.RESISTANCE, 30, 0)));
    public static final Item VARENYKY = reg("varenyky", new Food(s().food(food(7, 0.8f)), false, 1, "Вареники з картоплею. Або з вишнями — як пощастить."));
    public static final Item KYIV_CAKE = reg("kyiv_cake", new Food(s().food(food(8, 0.6f)).maxCount(8).rarity(Rarity.UNCOMMON), false, 10, "Київський торт. Святкове!", fx(StatusEffects.ABSORPTION, 60, 1)));
    public static final Item SALO = reg("salo", new Food(s().food(food(6, 1.2f)), false, 0, "Сало з часником. Національна валюта.", fx(StatusEffects.FIRE_RESISTANCE, 60, 0)));
    public static final Item PAMPUSHKY = reg("pampushky", new Food(s().food(food(4, 0.5f)), false, 0, "Пампушки з часником."));
    public static final Item SUNFLOWER_SEEDS = reg("sunflower_seeds", new Food(s().food(food(2, 0.2f)), false, 0, "Насіння. Лузгати біля під'їзду."));
    public static final Item UZ_TEA = reg("uz_tea", new Food(s().food(food(2, 0.4f)), true, 2, "Чай у підстаканнику від провідниці.", fx(StatusEffects.HASTE, 60, 0)));
    public static final Item COFFEE = reg("coffee", new Food(s().food(food(2, 0.3f)), true, 1, "Кава. Київ працює на каві.", fx(StatusEffects.SPEED, 60, 1), fx(StatusEffects.HASTE, 60, 1)));
    public static final Item ENERGY_DRINK = reg("energy_drink", new Food(s().food(food(1, 0.1f)), true, 0, "Енергетик «Нон-Стоп». Серце: «за що?»", fx(StatusEffects.SPEED, 45, 2), fx(StatusEffects.JUMP_BOOST, 45, 1), fx(StatusEffects.NAUSEA, 6, 0)));
    public static final Item COMPOTE = reg("compote", new Food(s().food(food(4, 0.6f)), true, 2, "Бабусин компот з вишень.", fx(StatusEffects.REGENERATION, 12, 1)));
    public static final Item KVAS = reg("kvas", new Food(s().food(food(3, 0.4f)), true, 0, "Квас з бочки.", fx(StatusEffects.SATURATION, 1, 0)));

    // ================================================================== weapons & combat items

    public static final Item POLICE_BATON = reg("police_baton", new Weapon(ToolMaterials.IRON, 3, -2.2f, s(), "Гумова кийка патрульного. Приголомшує хуліганів.",
            (t, a) -> t.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 2))));
    public static final Item BASEBALL_BAT = reg("baseball_bat", new Weapon(ToolMaterials.WOOD, 4, -2.6f, s(), "Бита. Для «спорту».", (t, a) -> t.takeKnockback(0.8, a.getX() - t.getX(), a.getZ() - t.getZ())));
    public static final Item SAPPER_SHOVEL = reg("sapper_shovel", new Weapon(ToolMaterials.IRON, 4, -2.5f, s(), "Саперна лопатка. Копати окопи й не тільки.", null));
    public static final Item TAX_HAMMER = reg("tax_hammer", new Weapon(ToolMaterials.DIAMOND, 6, -3.0f, s().rarity(Rarity.RARE), "Трофей: Голова Податкової.\nУдар знімає ворогу «податок» — сповільнення.", (t, a) -> t.addStatusEffect(fx(StatusEffects.SLOWNESS, 3, 2))));
    public static final Item GOLDEN_KNUCKLES = reg("golden_knuckles", new Weapon(ToolMaterials.GOLD, 5, -1.6f, s().rarity(Rarity.RARE), "Трофей: Барон 90-х. Швидкі удари, стиль 90-х.", (t, a) -> t.addStatusEffect(fx(StatusEffects.WEAKNESS, 3, 0))));
    public static final Item RUDDER_288 = reg("rudder_288", new Weapon(ToolMaterials.IRON, 6, -2.8f, s().rarity(Rarity.RARE), "Трофей: Король маршруток. «Передаємо за проїзд!»\nВідкидає ворогів далеко.", (t, a) -> t.takeKnockback(1.8, a.getX() - t.getX(), a.getZ() - t.getZ())));
    public static final Item CYBER_BATTERY = reg("cyber_battery", new Weapon(ToolMaterials.DIAMOND, 5, -2.4f, s().rarity(Rarity.EPIC), "Трофей: Фантом Блекауту. Б'є струмом.", (t, a) -> {
        if (a.getWorld() instanceof ServerWorld sw && a.getRandom().nextInt(4) == 0) {
            var bolt = net.minecraft.entity.EntityType.LIGHTNING_BOLT.create(sw);
            if (bolt != null) { bolt.refreshPositionAfterTeleport(t.getPos()); bolt.setCosmetic(true); sw.spawnEntity(bolt); }
            t.damage(sw.getDamageSources().lightningBolt(), 4f);
        }
    }));
    public static final Item JACKHAMMER = reg("jackhammer", new Weapon(ToolMaterials.NETHERITE, 8, -3.2f, s().rarity(Rarity.EPIC), "Трофей: Бетонний Барон. Важкий, але нищівний.", null));
    public static final Item SEAL_STAMP = reg("seal_stamp", new Weapon(ToolMaterials.DIAMOND, 5, -2.2f, s().rarity(Rarity.EPIC), "Трофей: Кібер-Бюрократ. «ВІДМОВЛЕНО!»\nОглушує ворогів.", (t, a) -> { t.addStatusEffect(fx(StatusEffects.SLOWNESS, 2, 5)); t.addStatusEffect(fx(StatusEffects.WEAKNESS, 4, 1)); }));
    public static final Item PRESIDENT_MACE = reg("president_mace", new Weapon(ToolMaterials.NETHERITE, 9, -2.8f, s().rarity(Rarity.EPIC).fireproof(), "Гетьманська булава. Символ влади.\nПідсвічує ворогів.", (t, a) -> t.addStatusEffect(fx(StatusEffects.GLOWING, 6, 0))));
    public static final Item COSSACK_SABER = reg("cossack_saber", new Weapon(ToolMaterials.NETHERITE, 7, -2.0f, s().rarity(Rarity.EPIC), "Козацька шабля. Швидка і смертельна.", null));
    public static final Item GRANNY_SLIPPER = reg("granny_slipper", new UseItem(s().maxCount(1), 25, A_THROW, false, "ПКМ — кинути тапок. Влучає завжди.\nПрацює як бумеранг.", (w, p, st) -> {
        ServerWorld sw = (ServerWorld) w;
        LivingEntity t = sw.getClosestEntity(LivingEntity.class, net.minecraft.entity.ai.TargetPredicate.DEFAULT, p, p.getX(), p.getY(), p.getZ(),
                new Box(p.getBlockPos()).expand(18).offset(p.getRotationVector().multiply(10)));
        if (t == null || t instanceof com.socialrating.npc.CityNpcEntity || t instanceof ServerPlayerEntity) { Econ.actionBar(p, "§7Нема в кого кидати."); return false; }
        t.damage(sw.getDamageSources().thrown(p, p), 8f);
        t.takeKnockback(1.2, p.getX() - t.getX(), p.getZ() - t.getZ());
        sw.spawnParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1, t.getZ(), 20, 0.4, 0.4, 0.4, 0.3);
        sw.playSound(null, t.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1f, 0.7f);
        return true;
    }));
    public static final Item SLAP_GLOVE = reg("slap_glove", new UseItem(s().maxCount(1), 40, A_SLAP, false, "ПКМ — космічний ляпас. Відкидає всіх перед тобою.", (w, p, st) -> {
        ServerWorld sw = (ServerWorld) w;
        Vec3d look = p.getRotationVector();
        int hits = 0;
        for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, p.getBoundingBox().expand(3.5).offset(look.multiply(2)), e -> e != p && !(e instanceof com.socialrating.npc.CityNpcEntity))) {
            e.setVelocity(look.multiply(2.2).add(0, 0.9, 0));
            e.velocityModified = true;
            if (!(e instanceof ServerPlayerEntity)) e.damage(sw.getDamageSources().playerAttack(p), 7f);
            hits++;
        }
        sw.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.7f, 1.6f);
        Vec3d f = p.getEyePos().add(look.multiply(2));
        sw.spawnParticles(ParticleTypes.SWEEP_ATTACK, f.x, f.y, f.z, 3, 0.4, 0.3, 0.4, 0);
        return true;
    }));
    public static final Item BORSCHT_GRENADE = reg("borscht_grenade", new UseItem(s().maxCount(16), 30, A_THROW, true, "ПКМ — кинути. Бурякова вибухівка,\nблоки не ламає.", (w, p, st) -> {
        ServerWorld sw = (ServerWorld) w;
        Vec3d at = p.getEyePos().add(p.getRotationVector().multiply(8));
        sw.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        sw.spawnParticles(new net.minecraft.particle.DustParticleEffect(new org.joml.Vector3f(0.7f, 0.05f, 0.15f), 2f), at.x, at.y, at.z, 60, 2, 1, 2, 0.1);
        sw.playSound(null, at.x, at.y, at.z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 1.5f, 1.2f);
        for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, new Box(at, at).expand(4), e -> e != p && !(e instanceof com.socialrating.npc.CityNpcEntity) && !(e instanceof ServerPlayerEntity)))
            e.damage(sw.getDamageSources().explosion(p, p), 12f);
        return true;
    }));
    public static final Item FIRST_AID = reg("first_aid", new UseItem(s().maxCount(16), 60, A_HEAL, true, "Аптечка. ПКМ — +8 ❤ і регенерація.", (w, p, st) -> {
        p.heal(16f);
        p.addStatusEffect(fx(StatusEffects.REGENERATION, 6, 1));
        w.playSound(null, p.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 1f, 1.4f);
        return true;
    }));

    // ================================================================== loot to sell

    public static final Item GOLD_CHAIN = reg("gold_chain", new UseItem(s().maxCount(16), 0, A_NONE, false, "Золотий ланцюг. Ломбард дасть 250 ₴.", (w, p, st) -> false));
    public static final Item NOKIA_3310 = reg("nokia_3310", new UseItem(s().maxCount(16), 0, A_NONE, false, "Nokia 3310. Невбиваємий. Ломбард: 120 ₴.", (w, p, st) -> false));
    public static final Item JBL_SPEAKER = reg("jbl_speaker", new UseItem(s().maxCount(1), 200, A_PLAY, false, "ПКМ — увімкнути музон на весь двір.\nЛомбард: 180 ₴.", (w, p, st) -> {
        w.playSound(null, p.getBlockPos(), SoundEvents.MUSIC_DISC_PIGSTEP.value(), SoundCategory.RECORDS, 2f, 1f);
        Econ.addRating(p, -5, "шум у дворі");
        return true;
    }));
    public static final Item SHAHED_CORE = reg("shahed_core", new UseItem(s().maxCount(1).rarity(Rarity.EPIC).fireproof(), 0, A_NONE, false, "Трофей: серцевина Матки Шахедів.\nДоказ перемоги над небом.", (w, p, st) -> false));

    // ================================================================== armour (6 sets)

    public static final Item ATB_HELMET = ModArmor.piece("atb", "helmet");
    public static final Item ATB_CHESTPLATE = ModArmor.piece("atb", "chestplate");
    public static final Item ATB_LEGGINGS = ModArmor.piece("atb", "leggings");
    public static final Item ATB_BOOTS = ModArmor.piece("atb", "boots");
    public static final Item BUILDER_HELMET = ModArmor.piece("builder", "helmet");
    public static final Item BUILDER_CHESTPLATE = ModArmor.piece("builder", "chestplate");
    public static final Item BUILDER_LEGGINGS = ModArmor.piece("builder", "leggings");
    public static final Item BUILDER_BOOTS = ModArmor.piece("builder", "boots");
    public static final Item VYSHYVANKA_HELMET = ModArmor.piece("vyshyvanka", "helmet");
    public static final Item VYSHYVANKA_CHESTPLATE = ModArmor.piece("vyshyvanka", "chestplate");
    public static final Item VYSHYVANKA_LEGGINGS = ModArmor.piece("vyshyvanka", "leggings");
    public static final Item VYSHYVANKA_BOOTS = ModArmor.piece("vyshyvanka", "boots");
    public static final Item PIXEL_HELMET = ModArmor.piece("pixel", "helmet");
    public static final Item PIXEL_CHESTPLATE = ModArmor.piece("pixel", "chestplate");
    public static final Item PIXEL_LEGGINGS = ModArmor.piece("pixel", "leggings");
    public static final Item PIXEL_BOOTS = ModArmor.piece("pixel", "boots");
    public static final Item OLIGARCH_HELMET = ModArmor.piece("oligarch", "helmet");
    public static final Item OLIGARCH_CHESTPLATE = ModArmor.piece("oligarch", "chestplate");
    public static final Item OLIGARCH_LEGGINGS = ModArmor.piece("oligarch", "leggings");
    public static final Item OLIGARCH_BOOTS = ModArmor.piece("oligarch", "boots");
    public static final Item COSSACK_HELMET = ModArmor.piece("cossack", "helmet");
    public static final Item COSSACK_CHESTPLATE = ModArmor.piece("cossack", "chestplate");
    public static final Item COSSACK_LEGGINGS = ModArmor.piece("cossack", "leggings");
    public static final Item COSSACK_BOOTS = ModArmor.piece("cossack", "boots");

    static <T extends Item> T regArmor(String name, T item) { return reg(name, item); }

    public static ItemGroup GROUP;

    public static void init() {
        ModArmor.init();
        GROUP = Registry.register(Registries.ITEM_GROUP, SocialRatingMod.id("main"), FabricItemGroup.builder()
                .displayName(Text.literal("Social Rating 3000: Місто"))
                .icon(() -> new ItemStack(SMARTPHONE))
                .entries((ctx, entries) -> {
                    for (Item i : ORDER) entries.add(i);
                    for (var b : ModBlocks.ALL.values()) entries.add(b);
                })
                .build());
    }
}
