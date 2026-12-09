package com.socialrating.event;

import com.socialrating.core.CityState;
import com.socialrating.core.Econ;
import com.socialrating.core.Hud;
import com.socialrating.core.PlayerData;
import com.socialrating.core.Ui;
import com.socialrating.item.ModItems;
import com.socialrating.quest.Quests;
import com.socialrating.world.CityLayout;
import com.socialrating.world.Landmarks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import com.socialrating.mob.ModEntities;
import com.socialrating.mob.TaxiEntity;
import com.socialrating.npc.CityNpcEntity;
import com.socialrating.npc.NpcDefs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Professions with real orders, salaries, the bank and micro-loans.
 * <ul>
 *   <li>courier – deliver a parcel to a landmark before the deadline</li>
 *   <li>taxi – drive a passenger (fast travel on foot / bike) to a landmark</li>
 *   <li>police – neutralise a reported troublemaker</li>
 *   <li>medic – visit a patient somewhere in the city</li>
 *   <li>hacker – "test" ATMs with a Flipper (risky, pays well)</li>
 * </ul>
 */
public final class Jobs {
    private Jobs() {}

    public static final Map<String, String> TITLES = new LinkedHashMap<>();

    static {
        TITLES.put("none", "Безробітний");
        TITLES.put("courier", "Кур'єр Нової Пошти");
        TITLES.put("taxi", "Таксист");
        TITLES.put("police", "Патрульний");
        TITLES.put("medic", "Медик");
        TITLES.put("hacker", "IT-фахівець");
    }

    public static String title(String id) { return TITLES.getOrDefault(id, id); }

    public static int level(PlayerData d) { return 1 + Math.min(9, d.jobXp / 5); }

    public static void setProfession(ServerPlayerEntity p, String id) {
        if (!TITLES.containsKey(id)) return;
        PlayerData d = CityState.of(p);
        if (!d.profession.equals(id)) d.jobXp = 0;
        d.profession = id;
        d.orderType = "";
        d.orderStage = 0;
        ensureTools(p, id);
        Ui.toast(p, "Нова робота", title(id) + " — замовлення бери в смартфоні (P → Робота)", 0x55D6FF);
        Quests.checkPassive(p);
        Hud.sync(p);
    }

    private static final String[] DESTINATIONS = {
            "station.exit", "ashot.table", "maidan.center", "atb.guard", "diia.queue", "hospital.doctor", "nova_poshta.operator",
            "pyzata_hata.cook", "lavra.monk", "motherland.guide", "granny.galya", "garages.mechanic", "beach.lifeguard", "school.teacher",
            "radio.dj", "rynok.lyuda", "mall.guard", "stadium.coach", "tec5.engineer", "police.officer"};

    /** Gives the work kit of a profession (vehicle keys, weapon, gear) if the player doesn't have it. */
    public static void ensureTools(ServerPlayerEntity p, String prof) {
        List<String> got = new ArrayList<>();
        switch (prof) {
            case "courier" -> kit(p, got, ModItems.POST_KEYS, 1);
            case "taxi" -> kit(p, got, ModItems.TAXI_KEYS, 1);
            case "police" -> {
                kit(p, got, ModItems.POLICE_KEYS, 1);
                kit(p, got, ModItems.POLICE_BATON, 1);
                kit(p, got, ModItems.FIRST_AID, 2);
            }
            case "medic" -> {
                kit(p, got, ModItems.AMBULANCE_KEYS, 1);
                kit(p, got, ModItems.FIRST_AID, 4);
            }
            case "hacker" -> {
                kit(p, got, ModItems.BLACK_KEYS, 1);
                kit(p, got, ModItems.FLIPPER_ZERO, 1);
            }
            default -> { }
        }
        if (!got.isEmpty()) Ui.toast(p, "Видано на роботі", String.join(", ", got), 0xFFD34E);
    }

    private static void kit(ServerPlayerEntity p, List<String> got, net.minecraft.item.Item item, int count) {
        if (p.getInventory().count(item) >= Math.min(count, 1)) return;
        Econ.give(p, new ItemStack(item, count));
        got.add(new ItemStack(item).getName().getString() + (count > 1 ? " ×" + count : ""));
    }

    private static String randomAnchor(ServerWorld w, BlockPos from, int minDist, int maxDist) {
        List<String> opts = new ArrayList<>(), far = new ArrayList<>();
        for (String a : DESTINATIONS) {
            BlockPos t = Landmarks.anchor(a);
            if (t == null) continue;
            double dd = Math.sqrt(t.getSquaredDistance(from));
            if (dd >= minDist && dd <= maxDist) opts.add(a);
            else if (dd >= minDist) far.add(a);
        }
        if (opts.isEmpty()) opts = far;
        if (opts.isEmpty()) return DESTINATIONS[w.random.nextInt(DESTINATIONS.length)];
        return opts.get(w.random.nextInt(opts.size()));
    }

    /** Take a new order for the current profession. */
    public static void takeOrder(ServerPlayerEntity p, String ignored) {
        PlayerData d = CityState.of(p);
        if (d.profession.equals("none")) {
            Ui.toast(p, "Робота", "Спочатку влаштуйся на роботу в «Дії»", 0xFF5555);
            return;
        }
        if (!d.orderType.isEmpty()) {
            Ui.toast(p, "Робота", "Вже є замовлення: " + step(d), 0xFFD34E);
            return;
        }
        ServerWorld w = p.getServerWorld();
        ensureTools(p, d.profession);
        int lvl = level(d);
        d.orderType = d.profession;
        d.orderStage = 0;
        d.orderDest = "";
        d.flags.remove("order_spawned");
        if (d.profession.equals("taxi")) {
            String pick = randomAnchor(w, p.getBlockPos(), 30, 220);
            String dest = randomAnchor(w, Landmarks.anchor(pick), 120, 420);
            double d1 = Math.sqrt(Landmarks.anchor(pick).getSquaredDistance(p.getBlockPos()));
            double d2 = Math.sqrt(Landmarks.anchor(dest).getSquaredDistance(Landmarks.anchor(pick)));
            d.orderTarget = pick;
            d.orderDest = dest;
            d.orderDeadline = w.getTime() + (long) (20 * (60 + d1 / 4));
            d.orderPay = (int) ((70 + d2 / 3) * (1 + lvl * 0.1));
        } else if (d.profession.equals("hacker")) {
            d.orderTarget = "privat.teller";
            d.orderDeadline = w.getTime() + 20L * 60 * 5;
            d.orderPay = 350 + lvl * 40;
        } else {
            String target = randomAnchor(w, p.getBlockPos(), 60, 380);
            BlockPos tp = Landmarks.anchor(target);
            double dist = Math.sqrt(tp.getSquaredDistance(p.getBlockPos()));
            d.orderTarget = target;
            d.orderDeadline = w.getTime() + (long) (20 * (60 + dist / 3.5));
            d.orderPay = (int) ((60 + dist / 4) * (1 + lvl * 0.1));
            if (d.profession.equals("courier")) Econ.give(p, new ItemStack(ModItems.PARCEL_FOR_DELIVERY));
            if (d.profession.equals("police")) d.orderPay += 60;
        }
        Ui.toast(p, "Нове замовлення · " + d.orderPay + " ₴", step(d), 0x55D6FF);
        Hud.sync(p);
    }

    /** Short "what to do now" line for the HUD tracker. */
    public static String step(PlayerData d) {
        if (d.orderType.isEmpty()) return "";
        BlockPos t = Landmarks.anchor(d.orderTarget);
        String where = t == null ? "?" : CityLayout.describe(t);
        return switch (d.orderType) {
            case "courier" -> "Віднеси посилку: " + where;
            case "taxi" -> d.orderStage == 0
                    ? "Забери пасажира: " + where + ". Їдь на таксі — ПКМ ключами по дорозі"
                    : "Відвези пасажира: " + where;
            case "police" -> d.has("order_spawned") ? "Знешкодь хулігана поруч!" : "Прибудь на виклик: " + where;
            case "medic" -> "Приїдь до пацієнта: " + where;
            case "hacker" -> "ПриватБанк: ПКМ Фліппером по банкомату";
            default -> where;
        };
    }

    public static String describe(PlayerData d) {
        if (d.orderType.isEmpty()) return "немає";
        return step(d) + " (" + d.orderPay + " ₴)";
    }

    public static BlockPos orderTarget(PlayerData d) {
        return d.orderType.isEmpty() ? null : Landmarks.anchor(d.orderTarget);
    }

    public static void cancelOrder(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        if (d.orderType.isEmpty()) return;
        dropPassengers(p);
        if (d.orderType.equals("courier")) Econ.take(p, ModItems.PARCEL_FOR_DELIVERY, 1);
        d.orderType = "";
        d.orderStage = 0;
        Econ.addRating(p, -3, "скасоване замовлення");
        Hud.sync(p);
    }

    private static void dropPassengers(ServerPlayerEntity p) {
        if (p.getVehicle() instanceof TaxiEntity car)
            for (Entity e : new ArrayList<>(car.getPassengerList()))
                if (e instanceof CityNpcEntity n) { n.stopRiding(); n.discard(); }
    }

    public static void completeOrder(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        if (d.orderType.isEmpty()) return;
        long late = p.getServerWorld().getTime() - d.orderDeadline;
        int pay = late > 0 ? d.orderPay / 2 : d.orderPay;
        if (d.orderType.equals("courier")) Econ.take(p, ModItems.PARCEL_FOR_DELIVERY, 1);
        if (d.orderType.equals("taxi")) {
            dropPassengers(p);
            if (late <= -20 * 20) { pay += pay / 5; Ui.toast(p, "Пасажир", "«Швидко доїхали! Ось на чай.» +20%", 0x7CFC7C); }
        }
        Econ.addMoney(p, pay, late > 0 ? "запізнення, половина оплати" : "замовлення виконано");
        Econ.addRating(p, 6, title(d.orderType));
        d.jobXp++;
        Quests.progressNearby(p, "event", "job_done", 1);
        Quests.progress(p, "event", "job_done:" + d.orderType, 1);
        d.orderType = "";
        d.orderStage = 0;
        Hud.sync(p);
    }

    /** Salary every 10 minutes of play for the employed. */
    public static void salary(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        if (d.profession.equals("none")) {
            Ui.toast(p, "Зарплата", "Безробітним зарплата не належить", 0xFF5555);
            return;
        }
        long now = p.getServerWorld().getTime();
        long wait = 20L * 60 * 10;
        if (now - d.lastSalary < wait) {
            Ui.toast(p, "Зарплата", "Наступна через " + (wait - (now - d.lastSalary)) / 20 / 60 + " хв", 0xFFD34E);
            return;
        }
        d.lastSalary = now;
        int base = 120 + level(d) * 25;
        if (CityEvents.law(p.getServer()) == 4) base = base * 9 / 10;
        Econ.addMoney(p, base, "зарплата");
        Quests.progress(p, "event", "salary", 1);
    }

    // ------------------------------------------------------------------ bank & loans

    public static void deposit(ServerPlayerEntity p, int amount) {
        PlayerData d = CityState.of(p);
        amount = Math.min(amount, d.uah);
        if (amount <= 0) return;
        d.uah -= amount;
        d.bank += amount;
        Econ.actionBar(p, "§aНа рахунок: " + amount + " ₴");
        Quests.progress(p, "event", "deposit", 1);
        Hud.sync(p);
    }

    public static void withdraw(ServerPlayerEntity p, int amount) {
        PlayerData d = CityState.of(p);
        amount = Math.min(amount, d.bank);
        if (amount <= 0) return;
        d.bank -= amount;
        d.uah += amount;
        Econ.actionBar(p, "§aЗнято: " + amount + " ₴");
        Hud.sync(p);
    }

    public static void takeLoan(ServerPlayerEntity p, int amount) {
        PlayerData d = CityState.of(p);
        if (d.debt > 0) {
            Ui.toast(p, "МФО", "Спочатку поверніть попередній кредит", 0xFF5555);
            return;
        }
        d.debt = amount * 3 / 2;
        d.uah += amount;
        d.collectorsAt = p.getServerWorld().getTime() + 20L * 60 * 12;
        Econ.addRating(p, -30, "мікрозайм");
        Ui.toast(p, "МФО «Швидкі Гроші»", "+" + amount + " ₴. Повернути " + d.debt + " ₴ за 12 хв", 0xFFD34E);
        Hud.sync(p);
    }

    public static void repayLoan(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        if (d.debt <= 0) return;
        int pay = Math.min(d.uah + d.bank, d.debt);
        int fromWallet = Math.min(pay, d.uah);
        d.uah -= fromWallet;
        d.bank -= pay - fromWallet;
        d.debt -= pay;
        if (d.debt == 0) {
            Ui.toast(p, "МФО", "Кредит закрито. Колектори відстали.", 0x7CFC7C);
            Econ.addRating(p, 20, "закрив борг");
            Quests.progress(p, "event", "loan_repaid", 1);
        } else Ui.toast(p, "МФО", "Залишок боргу: " + d.debt + " ₴", 0xFFD34E);
        Hud.sync(p);
    }

    // ------------------------------------------------------------------ periodic

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 0) return;
        ServerWorld w = server.getOverworld();
        long now = w.getTime();
        for (ServerPlayerEntity p : w.getPlayers()) {
            PlayerData d = CityState.of(p);
            // bank interest: 2% every 20 minutes, capped
            if (d.bank > 0 && now - d.lastInterest > 20L * 60 * 20) {
                d.lastInterest = now;
                int interest = Math.min(300, d.bank / 50);
                if (interest > 0) { d.bank += interest; Ui.toast(p, "Банк", "Відсотки по депозиту: +" + interest + " ₴", 0x7CFC7C); }
            }
            // overdue loans → collectors
            if (d.debt > 0 && d.collectorsAt > 0 && now >= d.collectorsAt && p.getY() > 60) {
                d.collectorsAt = now + 20L * 60 * 3;
                d.debt += d.debt / 10;
                Ui.banner(p, "§c§lКОЛЕКТОРИ", "§fБорг " + d.debt + " ₴. Вони вже тут.");
                CityEvents.spawnNear(w, p, "collector", 2);
            }
            checkOrder(p);
        }
    }

    /** Arrival checks for the active order (pickup, drop-off, police call). Also used by the CI playthrough. */
    public static void checkOrder(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        BlockPos t = orderTarget(d);
        if (t == null) return;
        ServerWorld w = p.getServerWorld();
        switch (d.orderType) {
            case "police" -> {
                if (p.getBlockPos().isWithinDistance(t, 30) && !d.has("order_spawned")) {
                    d.flags.add("order_spawned");
                    CityEvents.spawnNear(w, p, "gopnik", 1);
                    Ui.toast(p, "Виклик", "Хуліган десь поруч — знешкодь його!", 0xFF8A1A);
                    Hud.sync(p);
                }
            }
            case "hacker" -> { }
            case "taxi" -> {
                if (!p.getBlockPos().isWithinDistance(t, 18)) return;
                if (!(p.getVehicle() instanceof TaxiEntity car)) {
                    if (w.getTime() % 60 < 20) Econ.actionBar(p, d.orderStage == 0
                            ? "§eПасажир чекає на машину! Сядь у таксі (ПКМ ключами по дорозі)."
                            : "§eДовези пасажира машиною — сядь назад у таксі.");
                    return;
                }
                taxiArrived(p, car);
            }
            default -> {
                if (p.getBlockPos().isWithinDistance(t, 8)) completeOrder(p);
            }
        }
    }

    /** The driver reached the current taxi point in their car: pick the passenger up, or drop them off. */
    public static void taxiArrived(ServerPlayerEntity p, TaxiEntity car) {
        PlayerData d = CityState.of(p);
        ServerWorld w = p.getServerWorld();
        if (d.orderStage == 0) {
            CityNpcEntity n = ModEntities.CITY_NPC.create(w);
            if (n != null) {
                n.setup("citizen_" + w.random.nextInt(NpcDefs.CITIZEN_SKINS), car.getBlockPos(), car.getYaw());
                n.setCustomName(net.minecraft.text.Text.literal("Пасажир"));
                n.setCustomNameVisible(true);
                w.spawnEntity(n);
                n.startRiding(car, true);
            }
            d.orderStage = 1;
            d.orderTarget = d.orderDest;
            BlockPos dest = Landmarks.anchor(d.orderDest);
            double dist = dest == null ? 200 : Math.sqrt(dest.getSquaredDistance(car.getBlockPos()));
            d.orderDeadline = w.getTime() + (long) (20 * (40 + dist / 5));
            w.playSound(null, car.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_IRON_DOOR_CLOSE, net.minecraft.sound.SoundCategory.NEUTRAL, 0.8f, 1.1f);
            Ui.toast(p, "Пасажир сів", "«Мені на " + (dest == null ? "?" : CityLayout.describe(dest)) + ", тільки швидко!»", 0xFFD34E);
            Hud.sync(p);
        } else {
            for (Entity e : new ArrayList<>(car.getPassengerList()))
                if (e instanceof CityNpcEntity n) { n.stopRiding(); n.discard(); }
            completeOrder(p);
        }
    }

    /** Called when a thug dies – completes police calls. */
    public static void onThugKilled(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        if (d.orderType.equals("police") && d.has("order_spawned")) {
            d.flags.remove("order_spawned");
            completeOrder(p);
        }
    }
}
