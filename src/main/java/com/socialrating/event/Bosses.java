package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.mob.BossEntity;
import com.socialrating.mob.ModEntities;
import com.socialrating.mob.ShahedEntity;
import com.socialrating.mob.ThugEntity;
import com.socialrating.quest.QuestDef;
import com.socialrating.quest.Quests;
import com.socialrating.world.Landmarks;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Boss roster, fight lifecycle and special attacks. */
public final class Bosses {
    private Bosses() {}

    public record BossDef(String id, String name, double hp, double damage, double speed, float scale, String weapon, String arena,
                          BossBar.Color color, String minion, String[] specials, int money, int rating, String trophy, String intro) {}

    public static final Map<String, BossDef> DEFS = new LinkedHashMap<>();

    private static void b(String id, String name, double hp, double dmg, double spd, float scale, String weapon, String arena, BossBar.Color c,
                          String minion, String[] specials, int money, int rating, String trophy, String intro) {
        DEFS.put(id, new BossDef(id, name, hp, dmg, spd, scale, weapon, arena, c, minion, specials, money, rating, trophy, intro));
    }

    static {
        b("vasya", "Гопник Вася", 140, 5, 0.30, 1.15f, "minecraft:stick", "rynok.vasya", BossBar.Color.WHITE, "gopnik",
                new String[]{"dash", "summon"}, 500, 40, "socialrating:baseball_bat", "Ти з якого району?!");
        b("tax_chief", "Голова Податкової «Кешбек»", 220, 6, 0.27, 1.35f, "socialrating:tax_hammer", "podatkova.arena", BossBar.Color.YELLOW, "bureaucrat",
                new String[]{"shockwave", "fine", "summon"}, 1200, 120, "socialrating:tax_hammer", "Ви не подали декларацію за 2007 рік!");
        b("collector", "Колектор Ігор", 240, 6, 0.31, 1.3f, "socialrating:baseball_bat", "collectors.arena", BossBar.Color.RED, "collector",
                new String[]{"dash", "blind", "summon"}, 1000, 100, "socialrating:gold_chain*2", "Добрий день, ви нам винні. Багато.");
        b("baron", "Барон 90-х «Лютий»", 300, 7, 0.29, 1.4f, "minecraft:golden_sword", "casino.arena", BossBar.Color.PURPLE, "bandit",
                new String[]{"smoke", "gold_rain", "summon"}, 2000, 150, "socialrating:golden_knuckles", "Хто тебе сюди пустив, малий?");
        b("marshrutka_king", "Король маршруток «288»", 320, 7, 0.30, 1.45f, "socialrating:rudder_288", "rynok.arena", BossBar.Color.YELLOW, "driver",
                new String[]{"charge", "horn", "summon"}, 1800, 150, "socialrating:rudder_288", "За проїзд передаємо! Зупинок не буде!");
        b("blackout", "Фантом Блекауту", 340, 7, 0.28, 1.5f, "socialrating:cyber_battery", "tec5.arena", BossBar.Color.BLUE, "marauder",
                new String[]{"darkness", "lightning", "vanish"}, 2200, 180, "socialrating:cyber_battery", "Світла не буде. Ніколи.");
        b("developer", "Бетонний Барон", 360, 8, 0.26, 1.55f, "minecraft:iron_shovel", "construction.arena", BossBar.Color.WHITE, "worker",
                new String[]{"concrete", "shockwave", "summon"}, 2500, 200, "socialrating:jackhammer", "Ваш парк — мій паркінг!");
        b("bureaucrat", "Кібер-Бюрократ 9000", 400, 8, 0.27, 1.5f, "socialrating:seal_stamp", "court.arena", BossBar.Color.GREEN, "bureaucrat",
                new String[]{"queue", "papers", "summon"}, 3000, 250, "socialrating:seal_stamp", "ДОВІДКА НЕ ДІЙСНА. ЗАЯВУ ВІДХИЛЕНО.");
    }

    public static BossDef def(String id) { return DEFS.get(id); }

    private static final Map<String, Entity> ACTIVE = new HashMap<>();
    private static final Map<UUID, List<Vec3d>> MARKS = new HashMap<>();
    private static final Map<UUID, List<UUID>> MINIONS = new HashMap<>();

    public static Entity active(String id) { return ACTIVE.get(id); }

    public static boolean fighting(String id) {
        Entity e = ACTIVE.get(id);
        return e != null && e.isAlive() && !e.isRemoved();
    }

    // ------------------------------------------------------------------ start / end

    public static void startFight(ServerPlayerEntity starter, String id) {
        ServerWorld w = starter.getServer().getOverworld();
        if (fighting(id)) {
            Econ.actionBar(starter, "§cБій уже йде!");
            return;
        }
        if (id.equals("shahed_mother")) {
            BlockPos c = Landmarks.anchor("motherland.plaza");
            int n = playersNear(w, c, 64);
            ShahedEntity m = ModEntities.SHAHED.create(w);
            if (m == null) return;
            m.asMother(c, n);
            m.refreshPositionAndAngles(c.getX(), c.getY() + 40, c.getZ() - 30, 0, 0);
            w.spawnEntity(m);
            ACTIVE.put(id, m);
            for (ServerPlayerEntity p : w.getPlayers()) if (p.getBlockPos().isWithinDistance(c, 120)) {
                Ui.banner(p, "§4§lМАТКА ШАХЕДІВ", "§fЗбий її з турелей ППО на площі!");
                p.playSoundToPlayer(SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 0.8f, 0.7f);
            }
            AirRaids.start(starter.getServer(), true);
            return;
        }
        BossDef d = DEFS.get(id);
        if (d == null) return;
        BlockPos arena = Landmarks.anchor(d.arena());
        if (arena == null) return;
        int n = playersNear(w, arena, 32);
        BossEntity boss = ModEntities.BOSS.create(w);
        if (boss == null) return;
        boss.setup(id, arena, Math.max(1, n));
        boss.refreshPositionAndAngles(arena.getX() + 0.5, arena.getY(), arena.getZ() + 0.5, Landmarks.anchorYaw(d.arena()), 0);
        w.spawnEntity(boss);
        ACTIVE.put(id, boss);
        w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, boss.getX(), boss.getY() + 1, boss.getZ(), 1, 0, 0, 0, 0);
        for (ServerPlayerEntity p : w.getPlayers()) if (p.getBlockPos().isWithinDistance(arena, 40)) {
            Ui.banner(p, "§4§l" + d.name(), "§f«" + d.intro() + "»");
            p.playSoundToPlayer(SoundEvents.ENTITY_WARDEN_EMERGE, SoundCategory.HOSTILE, 0.8f, 1.2f);
        }
    }

    private static int playersNear(ServerWorld w, BlockPos c, int r) {
        int n = 0;
        for (ServerPlayerEntity p : w.getPlayers()) if (p.getBlockPos().isWithinDistance(c, r) && !p.isSpectator()) n++;
        return Math.max(1, n);
    }

    public static void reset(BossEntity boss) {
        killMinions(boss);
        ACTIVE.remove(boss.bossId());
    }

    public static void onDefeated(BossEntity boss, ServerWorld w) {
        BossDef d = boss.def();
        killMinions(boss);
        ACTIVE.remove(d.id());
        w.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, boss.getX(), boss.getY() + 1.5, boss.getZ(), 120, 1.5, 1.5, 1.5, 0.4);
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (!p.getBlockPos().isWithinDistance(boss.getBlockPos(), 48)) continue;
            reward(p, d.id(), d.name(), d.money(), d.rating(), d.trophy());
        }
    }

    public static void onMotherDefeated(ShahedEntity m, ServerWorld w) {
        ACTIVE.remove("shahed_mother");
        AirRaids.stop(w.getServer());
        for (ServerPlayerEntity p : w.getPlayers()) {
            if (!p.getBlockPos().isWithinDistance(m.getBlockPos(), 140)) continue;
            reward(p, "shahed_mother", "Матка Шахедів", 4000, 400, "socialrating:shahed_core");
        }
        for (Entity e : w.getEntitiesByClass(ShahedEntity.class, m.getBoundingBox().expand(150), s -> !s.isMother())) e.discard();
    }

    private static void reward(ServerPlayerEntity p, String id, String name, int money, int rating, String trophy) {
        PlayerData pd = CityState.of(p);
        boolean first = pd.flags.add("boss:" + id);
        Ui.banner(p, "§6§l✔ ПЕРЕМОГА!", "§f" + name + " повалено");
        p.playSoundToPlayer(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1f, 1f);
        Econ.addMoney(p, first ? money : money / 4, name);
        if (first) {
            Econ.addRating(p, rating, name);
            ItemStack t = Quests.parseStack(trophy);
            if (!t.isEmpty()) Econ.give(p, t);
        }
        Quests.progress(p, "boss", id, 1);
    }

    private static void killMinions(BossEntity boss) {
        List<UUID> l = MINIONS.remove(boss.getUuid());
        if (l == null || !(boss.getWorld() instanceof ServerWorld w)) return;
        for (UUID u : l) {
            Entity e = w.getEntity(u);
            if (e != null) e.discard();
        }
    }

    // ------------------------------------------------------------------ automatic start when a quest needs it

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) return;
        ServerWorld w = server.getOverworld();
        for (ServerPlayerEntity p : w.getPlayers()) {
            for (String qid : Quests.activeIds(p)) {
                QuestDef.Step s = Quests.currentStep(p, qid);
                if (s == null || !s.type.equals("boss") || fighting(s.target)) continue;
                String anchor = s.target.equals("shahed_mother") ? "motherland.plaza" : (DEFS.containsKey(s.target) ? DEFS.get(s.target).arena() : "");
                BlockPos a = Landmarks.anchor(anchor);
                if (a != null && p.getBlockPos().isWithinDistance(a, 14)) startFight(p, s.target);
            }
        }
        // shields drop when minions are gone
        for (Entity e : new ArrayList<>(ACTIVE.values())) {
            if (e instanceof BossEntity boss && boss.shielded()) {
                List<UUID> l = MINIONS.get(boss.getUuid());
                boolean any = false;
                if (l != null) for (UUID u : l) { Entity m = w.getEntity(u); if (m != null && m.isAlive()) any = true; }
                if (!any) {
                    boss.setShielded(false);
                    for (ServerPlayerEntity p : boss.bar.getPlayers()) Ui.toast(p, boss.def().name(), "Щит впав — бий!", 0x55FF55);
                }
            }
        }
    }

    // ------------------------------------------------------------------ phases & specials

    public static void onPhase(BossEntity boss, ServerWorld w, int phase) {
        BossDef d = boss.def();
        for (ServerPlayerEntity p : boss.bar.getPlayers())
            Ui.banner(p, "§c" + d.name(), phase == 2 ? "§fРозлютився! Фаза 2" : "§4ОСТАННЯ ФАЗА!");
        summon(boss, w, phase == 2 ? 2 : 3);
        if (phase == 3) {
            // medkits drop into the arena so a fight is never hopeless
            for (int i = 0; i < 2; i++) {
                ItemEntity it = new ItemEntity(w, boss.arena.getX() + w.random.nextInt(9) - 4, boss.arena.getY() + 1, boss.arena.getZ() + w.random.nextInt(9) - 4,
                        new ItemStack(com.socialrating.item.ModItems.FIRST_AID));
                w.spawnEntity(it);
            }
            boss.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 600, 0));
            if (d.id().equals("bureaucrat") || d.id().equals("baron")) boss.setShielded(true);
        }
    }

    public static String pickSpecial(BossEntity boss) {
        String[] s = boss.def().specials();
        String pick = s[boss.getRandom().nextInt(s.length)];
        if (pick.equals("lightning") || pick.equals("concrete") || pick.equals("gold_rain")) {
            List<Vec3d> marks = new ArrayList<>();
            if (boss.getWorld() instanceof ServerWorld w)
                for (ServerPlayerEntity p : boss.bar.getPlayers()) marks.add(p.getPos());
            MARKS.put(boss.getUuid(), marks);
        }
        return pick;
    }

    public static String specialName(String s) {
        return switch (s) {
            case "shockwave" -> "Податкова хвиля!";
            case "fine" -> "Штраф!";
            case "summon" -> "Кличе підмогу!";
            case "dash" -> "Ривок!";
            case "blind" -> "Дзвінок о 6 ранку!";
            case "smoke" -> "Димова завіса!";
            case "gold_rain" -> "Золотий дощ — тікай з кола!";
            case "charge" -> "Таран маршруткою!";
            case "horn" -> "Клаксон!";
            case "darkness" -> "Вимикає світло!";
            case "lightning" -> "Розряд — тікай з кола!";
            case "vanish" -> "Зникає в темряві!";
            case "concrete" -> "Бетон падає — тікай з кола!";
            case "queue" -> "Черга в ЦНАП!";
            case "papers" -> "Летять довідки!";
            default -> s;
        };
    }

    /** Draw warning circles where area attacks will land. Called every telegraph tick. */
    public static void telegraphTick(BossEntity boss, ServerWorld w) {
        List<Vec3d> m = MARKS.get(boss.getUuid());
        if (m == null) return;
        for (Vec3d v : m)
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                w.spawnParticles(ParticleTypes.FLAME, v.x + Math.cos(a) * 2.5, v.y + 0.1, v.z + Math.sin(a) * 2.5, 1, 0, 0, 0, 0);
            }
    }

    public static void special(BossEntity boss, ServerWorld w, String s) {
        LivingEntity t = boss.target();
        List<ServerPlayerEntity> ps = new ArrayList<>(boss.bar.getPlayers());
        switch (s) {
            case "shockwave" -> {
                w.spawnParticles(ParticleTypes.EXPLOSION, boss.getX(), boss.getY() + 0.5, boss.getZ(), 12, 3, 0.3, 3, 0);
                w.playSound(null, boss.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.HOSTILE, 1.5f, 0.7f);
                for (ServerPlayerEntity p : ps) if (p.squaredDistanceTo(boss) < 7 * 7) {
                    Vec3d push = p.getPos().subtract(boss.getPos()).normalize().multiply(1.6).add(0, 0.6, 0);
                    p.setVelocity(push);
                    p.velocityModified = true;
                    p.damage(w.getDamageSources().mobAttack(boss), (float) boss.def().damage() * 0.8f);
                }
            }
            case "fine" -> {
                for (ServerPlayerEntity p : ps) if (p.squaredDistanceTo(boss) < 16 * 16) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 0));
                    int fine = Math.min(150, CityState.of(p).uah * 3 / 100);
                    if (fine > 0) Econ.addMoney(p, -fine, "штраф");
                }
            }
            case "summon" -> summon(boss, w, 2);
            case "dash", "charge" -> {
                if (t != null) {
                    Vec3d dir = t.getPos().subtract(boss.getPos()).normalize();
                    boss.setVelocity(dir.multiply(s.equals("charge") ? 2.4 : 1.6).add(0, 0.25, 0));
                    boss.velocityModified = true;
                    w.playSound(null, boss.getBlockPos(), s.equals("charge") ? SoundEvents.ENTITY_RAVAGER_ROAR : SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.HOSTILE, 1.5f, 1f);
                    for (ServerPlayerEntity p : ps) if (p.squaredDistanceTo(t) < 3 * 3 || p.squaredDistanceTo(boss) < 3.5 * 3.5) {
                        p.damage(w.getDamageSources().mobAttack(boss), (float) boss.def().damage());
                        if (s.equals("charge")) {
                            p.setVelocity(dir.multiply(2.0).add(0, 0.8, 0));
                            p.velocityModified = true;
                        }
                    }
                }
            }
            case "blind" -> {
                for (ServerPlayerEntity p : ps) p.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 70, 0));
                w.playSound(null, boss.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.HOSTILE, 2f, 2f);
            }
            case "smoke" -> {
                w.spawnParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, boss.getX(), boss.getY() + 1, boss.getZ(), 60, 3, 1, 3, 0.02);
                if (t != null) {
                    Vec3d behind = t.getPos().subtract(t.getRotationVector().multiply(2));
                    boss.refreshPositionAndAngles(behind.x, t.getY(), behind.z, t.getYaw(), 0);
                    t.damage(w.getDamageSources().mobAttack(boss), (float) boss.def().damage() * 1.2f);
                }
            }
            case "gold_rain", "concrete", "lightning" -> {
                List<Vec3d> m = MARKS.remove(boss.getUuid());
                if (m == null) break;
                for (Vec3d v : m) {
                    if (s.equals("lightning")) {
                        LightningEntity bolt = net.minecraft.entity.EntityType.LIGHTNING_BOLT.create(w);
                        if (bolt != null) {
                            bolt.refreshPositionAfterTeleport(v);
                            bolt.setCosmetic(true);
                            w.spawnEntity(bolt);
                        }
                    } else {
                        var block = s.equals("gold_rain") ? Blocks.GOLD_BLOCK.getDefaultState() : Blocks.GRAY_CONCRETE.getDefaultState();
                        w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, block), v.x, v.y + 3, v.z, 80, 1.5, 2, 1.5, 0.2);
                        w.playSound(null, v.x, v.y, v.z, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 1f, 0.6f);
                    }
                    for (ServerPlayerEntity p : ps) if (p.getPos().squaredDistanceTo(v) < 2.6 * 2.6)
                        p.damage(w.getDamageSources().mobAttack(boss), (float) boss.def().damage() * 1.3f);
                }
            }
            case "horn" -> {
                w.playSound(null, boss.getBlockPos(), SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE, 3f, 1.6f);
                for (ServerPlayerEntity p : ps) if (p.squaredDistanceTo(boss) < 12 * 12) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 120, 0));
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
                }
            }
            case "darkness" -> {
                for (ServerPlayerEntity p : ps) p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 140, 0));
                w.playSound(null, boss.getBlockPos(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.HOSTILE, 2f, 0.5f);
            }
            case "vanish" -> {
                boss.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 80, 0));
                boss.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 80, 1));
                w.spawnParticles(ParticleTypes.ELECTRIC_SPARK, boss.getX(), boss.getY() + 1, boss.getZ(), 40, 1, 1, 1, 0.3);
            }
            case "queue" -> {
                for (ServerPlayerEntity p : ps) if (p.squaredDistanceTo(boss) < 14 * 14)
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2));
                w.spawnParticles(ParticleTypes.ENCHANT, boss.getX(), boss.getY() + 1, boss.getZ(), 80, 6, 1, 6, 0.5);
            }
            case "papers" -> {
                for (ServerPlayerEntity p : ps) {
                    ShulkerBulletEntity b = new ShulkerBulletEntity(w, boss, p, Direction.Axis.Y);
                    b.refreshPositionAndAngles(boss.getX(), boss.getY() + 2.2, boss.getZ(), 0, 0);
                    w.spawnEntity(b);
                }
            }
            default -> {}
        }
    }

    private static void summon(BossEntity boss, ServerWorld w, int n) {
        BossDef d = boss.def();
        List<UUID> list = MINIONS.computeIfAbsent(boss.getUuid(), k -> new ArrayList<>());
        for (int i = 0; i < n; i++) {
            ThugEntity m = ModEntities.THUG.create(w);
            if (m == null) continue;
            m.setVariant(d.minion());
            double a = w.random.nextDouble() * Math.PI * 2;
            m.refreshPositionAndAngles(boss.arena.getX() + Math.cos(a) * 5, boss.arena.getY(), boss.arena.getZ() + Math.sin(a) * 5, 0, 0);
            w.spawnEntity(m);
            w.spawnParticles(ParticleTypes.POOF, m.getX(), m.getY() + 1, m.getZ(), 10, 0.3, 0.5, 0.3, 0.05);
            list.add(m.getUuid());
        }
    }
}
