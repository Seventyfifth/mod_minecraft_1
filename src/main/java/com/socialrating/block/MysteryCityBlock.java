package com.socialrating.block;

import com.socialrating.RpSystem;
import com.socialrating.SocialRatingManager;
import com.socialrating.item.MemeItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * 6 Secret Interactive Mystery Blocks for v6.5.0!
 * Each block type has its own completely unique, hilarious, and useful behavior!
 */
public class MysteryCityBlock extends Block {
    public static final int TYPE_COFFEE_MACHINE = 0;
    public static final int TYPE_MYSTERY_VENDING = 1;
    public static final int TYPE_CURSED_BENCH = 2;
    public static final int TYPE_DISCO_FLOOR = 3;
    public static final int TYPE_WISH_BOX = 4;
    public static final int TYPE_TRAP_MANHOLE = 5;

    private static final Random RNG = new Random();
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    private static final String[] GRANNY_GOSSIP = {
            "Бабуся на лавці шепоче: «Кажуть, %s вчора без квитка в метро стрибав!»",
            "Бабуся на лавці: «А ти чув? Під фонтаном у центрі хтось закопав скарб!»",
            "Бабуся на лавці: «Ой, %s такий худенький, терміново нагодуй його борщем і салом!»",
            "Бабуся на лавці: «Вночі з-під Казино та Печерського Суду дивні звуки доносяться…»",
            "Бабуся на лавці: «Не змішуй Каву з Привату та Non-Stop, бо сусіди викличуть швидку!»",
            "Бабуся на лавці: «Оцей %s точно стане Президентом… або поїде в бусику!»"
    };

    private final int blockType;

    public MysteryCityBlock(int blockType, Settings settings) {
        super(settings);
        this.blockType = blockType;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient || !(world instanceof ServerWorld sw) || !(player instanceof ServerPlayerEntity sp)) {
            return ActionResult.SUCCESS;
        }

        long now = System.currentTimeMillis();
        UUID id = sp.getUuid();

        switch (blockType) {
            case TYPE_COFFEE_MACHINE -> {
                if (now < COOLDOWNS.getOrDefault(id, 0L) && !sp.isCreative()) {
                    sp.sendMessage(Text.literal("§6§l[☕ КАВОМАШИНА] §fЗерна ще мелються… зачекай кілька секунд!"), true);
                    return ActionResult.SUCCESS;
                }
                COOLDOWNS.put(id, now + 25_000L);
                if (RNG.nextInt(100) < 18) {
                    Vec3d back = sp.getRotationVector().multiply(-1.35).add(0, 0.55, 0);
                    sp.setVelocity(back);
                    sp.velocityModified = true;
                    sw.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1.2f, 0.8f);
                    sw.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 28, 0.5, 0.5, 0.5, 0.05);
                    sp.sendMessage(Text.literal("§c§l[☕ ПШШШ!! ПЕРЕГРІВ ПАРУ!] §fКавомашина чхнула прямо в обличчя!"), false);
                } else {
                    sp.getInventory().offerOrDrop(new ItemStack(MemeItems.PRIVAT_COFFEE, 1));
                    sw.playSound(null, pos, SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.BLOCKS, 0.9f, 1.3f);
                    sw.spawnParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 10, 0.2, 0.2, 0.2, 0.02);
                    sp.sendMessage(Text.literal("§6§l[☕ ЕСПРЕСО 3000] §fСвіжозварена Кава готова!"), true);
                }
            }
            case TYPE_MYSTERY_VENDING -> {
                if (RpSystem.spendUah(sp, 100) || sp.isCreative()) {
                    Item[] pool = {
                            MemeItems.SALO_CHOCOLATE,
                            MemeItems.GRANDMA_COMPOTE,
                            MemeItems.NOKIA_3310,
                            MemeItems.JBL_SPEAKER,
                            MemeItems.GOLDEN_SEEDS,
                            MemeItems.CURSED_COUPON,
                            MemeItems.VYSHYVANKA_AMULET,
                            MemeItems.KYIV_CAKE,
                            MemeItems.PIGEON_WHISTLE,
                            MemeItems.SUSPICIOUS_USB,
                            MemeItems.INVISIBLE_ATB_CLOAK,
                            MemeItems.UNO_REVERSE,
                            MemeItems.SOVIET_CARPET,
                            MemeItems.BORSCHT_GRENADE,
                            MemeItems.LUCKY_HRIVNIA,
                            MemeItems.TRAFFIC_CONE,
                            MemeItems.QUANTUM_DUMPLING
                    };
                    Item prize = pool[RNG.nextInt(pool.length)];
                    sp.getInventory().offerOrDrop(new ItemStack(prize, 1));
                    sw.playSound(null, pos, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.BLOCKS, 0.9f, 1.45f);
                    sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 16, 0.4, 0.4, 0.4, 0.1);
                    sp.sendMessage(Text.literal("§d§l[🎁 АВТОМАТ «СЮРПРИЗ»] §fЗ брязкотом випало щось загадкове! (-100 ₴)"), true);
                } else {
                    sw.playSound(null, pos, SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.BLOCKS, 1.0f, 0.7f);
                    sp.sendMessage(Text.literal("§d§l[🎁 АВТОМАТ] §cПотрібно 100 ₴! (Зароби у Смартфоні → Робота)"), true);
                }
            }
            case TYPE_CURSED_BENCH -> {
                // Smoothly seat player right on top of the 3D Park Bench & open Interactive Bench RPG Dialogue!
                sp.teleport(sw, pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5, sp.getYaw(), 0f);
                List<ServerPlayerEntity> all = sw.getServer().getPlayerManager().getPlayerList();
                String someone = all.isEmpty() ? sp.getName().getString() : all.get(RNG.nextInt(all.size())).getName().getString();
                String line = String.format(GRANNY_GOSSIP[RNG.nextInt(GRANNY_GOSSIP.length)], someone);
                com.socialrating.DialogueManager.open(sp, "bench_dialogue", "§e§l🪑 ЛАВКА БІЛЯ ПІД'ЇЗДУ", 0xFFF59E0B,
                        "Ти присів на дерев'яну лавку перепочити. " + line,
                        "😴 Перепочити на лавці (+45% Енергії та лікування)",
                        "🌻 Погодувати голубів (+25 Рейтингу та шанс знайти ₴)",
                        "📰 Дізнатися актуальну ціль сюжету",
                        "Встати");
            }
            case TYPE_DISCO_FLOOR -> {
                triggerDiscoTile(sw, pos, sp);
            }
            case TYPE_WISH_BOX -> {
                if (RpSystem.spendUah(sp, 100)) {
                    SocialRatingManager.addRating(sp, 75, "Щедрий донат у Скриньку! +75");
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 1));
                    sp.addStatusEffect(new StatusEffectInstance(StatusEffects.HERO_OF_THE_VILLAGE, 1200, 0));
                    sw.playSound(null, pos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 0.9f, 1.35f);
                    sw.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 30, 0.7, 0.7, 0.7, 0.15);
                    for (ServerPlayerEntity other : sw.getServer().getPlayerManager().getPlayerList()) {
                        other.sendMessage(Text.literal("§a§l[💛💙 СКРИНЬКА ДОНАТІВ] §e" + sp.getName().getString() + " §fзадонатив 100 ₴ на добру справу! Респект +75!"), false);
                    }
                } else {
                    sp.sendMessage(Text.literal("§e§l[💛💙 СКРИНЬКА] §fПотрібно 100 ₴ для донату!"), true);
                }
            }
            case TYPE_TRAP_MANHOLE -> {
                triggerManholeLaunch(sw, pos, sp);
            }
            default -> {}
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
        super.onSteppedOn(world, pos, state, entity);
        if (!world.isClient && world instanceof ServerWorld sw && entity instanceof ServerPlayerEntity sp) {
            if (blockType == TYPE_TRAP_MANHOLE && sp.age % 20 == 0) {
                triggerManholeLaunch(sw, pos, sp);
            } else if (blockType == TYPE_DISCO_FLOOR && sp.age % 14 == 0) {
                triggerDiscoTile(sw, pos, sp);
            }
        }
    }

    private void triggerDiscoTile(ServerWorld sw, BlockPos pos, ServerPlayerEntity sp) {
        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 120, 1, true, false));
        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 120, 1, true, false));
        sw.spawnParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 10, 0.7, 0.4, 0.7, 1.0);
        sw.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 0.8f, 0.8f + RNG.nextFloat() * 0.9f);
    }

    private void triggerManholeLaunch(ServerWorld sw, BlockPos pos, ServerPlayerEntity sp) {
        sp.setVelocity(sp.getVelocity().x, 1.45, sp.getVelocity().z);
        sp.velocityModified = true;
        sp.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 120, 0));
        sw.playSound(null, pos, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 0.8f, 1.7f);
        sw.spawnParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 30, 0.5, 0.6, 0.5, 0.2);
        if (RNG.nextInt(100) < 18) {
            RpSystem.addUah(sp, 150, "Знайшов монети в люку!");
            sp.sendMessage(Text.literal("§b§l[🕳 ЛЮК КИЇВВОДОКАНАЛ] §fУПС! Тебе підкинуло гейзером, але в кишеню влетіло §6+150 ₴§f!"), false);
        } else {
            sp.sendMessage(Text.literal("§c§l[🕳 ОБЕРЕЖНО, ЛЮК!] §fПоліт нормальний — м'яка посадка активована!"), true);
        }
    }
}
