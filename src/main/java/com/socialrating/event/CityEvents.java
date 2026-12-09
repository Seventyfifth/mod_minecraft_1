package com.socialrating.event;

import com.socialrating.SocialRatingMod;
import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Hud;
import com.socialrating.core.Ui;
import com.socialrating.mob.ModEntities;
import com.socialrating.mob.ThugEntity;
import com.socialrating.quest.Quests;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

/** "Закон дня", blackouts and small random city events. */
public final class CityEvents {
    private CityEvents() {}

    public static final String[] LAWS = {
            "День велосипеда: рейтинг за поїздки ×3",
            "Тиждень кешбеку: у магазинах -10%",
            "День без хабарів: хабарі б'ють по рейтингу ×2",
            "День вареників: їжа дає більше рейтингу",
            "Податковий день: зарплата -10%",
            "День ввічливості: розмова з NPC +1 рейтингу",
            "Тиша після 22:00: музика -20 рейтингу"};

    private static boolean blackout = false;
    private static long blackoutEnds = 0;

    public static boolean blackout() { return blackout; }

    public static String lawName(MinecraftServer server) {
        if (server == null) return "";
        return LAWS[Math.floorMod(CityState.get(server).lawIndex, LAWS.length)];
    }

    public static int law(MinecraftServer server) { return Math.floorMod(CityState.get(server).lawIndex, LAWS.length); }

    public static void startBlackout(MinecraftServer server, int seconds) {
        blackout = true;
        blackoutEnds = server.getOverworld().getTime() + 20L * seconds;
        for (ServerPlayerEntity p : server.getOverworld().getPlayers()) {
            Ui.banner(p, "§8§lБЛЕКАУТ", "§7Світло вимкнули. Запусти генератор на Майдані!");
            p.playSoundToPlayer(SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.MASTER, 1f, 0.5f);
            Hud.sync(p);
        }
    }

    public static void endBlackout(MinecraftServer server, ServerPlayerEntity hero) {
        if (!blackout) return;
        blackout = false;
        for (ServerPlayerEntity p : server.getOverworld().getPlayers()) {
            Ui.banner(p, "§e§lСВІТЛО Є!", hero == null ? "" : "§fДякуємо, " + hero.getName().getString());
            Hud.sync(p);
        }
        if (hero != null) {
            Econ.addRating(hero, 40, "генератор");
            Quests.progressNearby(hero, "event", "generator", 1);
        }
    }

    public static void tick(MinecraftServer server) {
        if (!SocialRatingMod.isCityWorld(server)) return;
        ServerWorld w = server.getOverworld();
        long now = w.getTime();
        CityState cs = CityState.get(server);
        // law of the day rotates every in-game day
        long day = w.getTimeOfDay() / 24000L;
        if (cs.lawUntil != day) {
            cs.lawUntil = day;
            cs.lawIndex = w.random.nextInt(LAWS.length);
            cs.markDirty();
            for (ServerPlayerEntity p : w.getPlayers()) {
                Ui.toast(p, "Закон дня", lawName(server), 0xFFD34E);
                Hud.sync(p);
            }
        }
        // blackout effects
        if (blackout) {
            if (now >= blackoutEnds) endBlackout(server, null);
            else if (now % 40 == 0) {
                long t = w.getTimeOfDay() % 24000;
                boolean night = t > 12500 && t < 23500;
                for (ServerPlayerEntity p : w.getPlayers()) {
                    if (night && p.getY() >= 60 && !p.hasStatusEffect(StatusEffects.NIGHT_VISION))
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0, true, false));
                }
                if (now % 400 == 0) for (ServerPlayerEntity p : w.getPlayers()) spawnNear(w, p, "marauder", 2);
            }
        }
        // random events
        if (cs.nextEvent == 0) cs.nextEvent = now + 20L * 60 * 8;
        if (now >= cs.nextEvent && !w.getPlayers().isEmpty()) {
            cs.nextEvent = now + 20L * 60 * (8 + w.random.nextInt(6));
            ServerPlayerEntity p = w.getPlayers().get(w.random.nextInt(w.getPlayers().size()));
            randomEvent(w, p);
        }
    }

    private static void randomEvent(ServerWorld w, ServerPlayerEntity p) {
        switch (w.random.nextInt(8)) {
            case 0 -> {
                int found = 50 + w.random.nextInt(120);
                Ui.toast(p, "Пощастило!", "Знайшов гаманець на тротуарі", 0x7CFC7C);
                Econ.addMoney(p, found, "знахідка");
            }
            case 1 -> {
                Ui.toast(p, "СМС", "«Мамо, я в біді, скинь 5000 на картку». Не ведись.", 0xAAAAAA);
            }
            case 2 -> {
                Ui.toast(p, "Сусід", "Сусід почав свердлити. Неділя, 8:00.", 0xFF9A3C);
                w.playSound(null, p.getBlockPos(), SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.AMBIENT, 1.5f, 0.5f);
            }
            case 3 -> {
                Ui.toast(p, "Голуби", "Зграя голубів пролетіла над тобою. На щастя!", 0xFFFFFF);
                w.spawnParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 3, p.getZ(), 30, 2, 0.5, 2, 0.05);
                Econ.addRating(p, 5, "голуби");
            }
            case 4 -> {
                Ui.toast(p, "Курс валют", "Долар знову стрибнув. Ломбард платить більше!", 0x55D6FF);
            }
            case 5 -> {
                if (Quests.done(p, "main_04") && !AirRaids.active()) startBlackout(w.getServer(), 180);
            }
            case 6 -> {
                if (Econ.rating(p) < 1700) {
                    int fine = Math.min(200, CityState.of(p).uah / 20);
                    Ui.toast(p, "Податкова", "Раптова перевірка! Штраф " + fine + " ₴", 0xFF5555);
                    if (fine > 0) Econ.addMoney(p, -fine, "перевірка");
                } else Ui.toast(p, "Податкова", "Перевірка пройшла повз — у тебе високий рейтинг", 0x7CFC7C);
            }
            default -> {
                if (Quests.done(p, "main_03")) {
                    Ui.toast(p, "Обережно", "У районі помічено гопників", 0xFF9A3C);
                    spawnNear(w, p, "gopnik", 3);
                }
            }
        }
    }

    public static void spawnNear(ServerWorld w, ServerPlayerEntity p, String variant, int n) {
        for (int i = 0; i < n; i++) {
            ThugEntity t = ModEntities.THUG.create(w);
            if (t == null) return;
            t.setVariant(variant);
            double a = w.random.nextDouble() * Math.PI * 2;
            double d = 16 + w.random.nextInt(10);
            int x = (int) (p.getX() + Math.cos(a) * d), z = (int) (p.getZ() + Math.sin(a) * d);
            int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y > 75 || y < 60) y = 65;
            t.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 0, 0);
            w.spawnEntity(t);
        }
    }
}
