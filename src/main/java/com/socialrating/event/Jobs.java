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
import net.minecraft.item.ItemStack;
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
        Ui.toast(p, "Нова робота", title(id), 0x55D6FF);
        Quests.checkPassive(p);
        Hud.sync(p);
    }

    private static final String[] DESTINATIONS = {
            "station.exit", "ashot.table", "maidan.center", "atb.guard", "diia.queue", "hospital.doctor", "nova_poshta.operator",
            "pyzata_hata.cook", "lavra.monk", "motherland.guide", "granny.galya", "garages.mechanic", "beach.lifeguard", "school.teacher",
            "radio.dj", "rynok.lyuda", "mall.guard", "stadium.coach", "tec5.engineer", "police.officer"};

    /** Take a new order for the current profession. */
    public static void takeOrder(ServerPlayerEntity p, String ignored) {
        PlayerData d = CityState.of(p);
        if (d.profession.equals("none")) {
            Ui.toast(p, "Робота", "Спочатку влаштуйся на роботу в «Дії»", 0xFF5555);
            return;
        }
        if (!d.orderType.isEmpty()) {
            Ui.toast(p, "Робота", "Вже є замовлення: " + describe(d), 0xFFD34E);
            return;
        }
        ServerWorld w = p.getServerWorld();
        List<String> opts = new ArrayList<>();
        for (String a : DESTINATIONS) {
            BlockPos t = Landmarks.anchor(a);
            if (t != null && !t.isWithinDistance(p.getBlockPos(), 60)) opts.add(a);
        }
        String target = opts.get(w.random.nextInt(opts.size()));
        BlockPos tp = Landmarks.anchor(target);
        double dist = Math.sqrt(tp.getSquaredDistance(p.getBlockPos()));
        int lvl = level(d);
        d.orderType = d.profession;
        d.orderTarget = target;
        d.orderDeadline = w.getTime() + (long) (20 * (60 + dist / 3.5));
        d.orderPay = (int) ((60 + dist / 4) * (1 + lvl * 0.1));
        if (d.profession.equals("courier")) Econ.give(p, new ItemStack(ModItems.PARCEL_FOR_DELIVERY));
        if (d.profession.equals("police")) d.orderPay += 60;
        if (d.profession.equals("hacker")) {
            d.orderTarget = "privat.teller";
            d.orderPay = 350 + lvl * 40;
        }
        Ui.toast(p, "Нове замовлення", describe(d), 0x55D6FF);
        Hud.sync(p);
    }

    public static String describe(PlayerData d) {
        if (d.orderType.isEmpty()) return "немає";
        BlockPos t = Landmarks.anchor(d.orderTarget);
        String where = t == null ? "?" : CityLayout.describe(t);
        return switch (d.orderType) {
            case "courier" -> "Доставити посилку: " + where + " (" + d.orderPay + " ₴)";
            case "taxi" -> "Підвезти пасажира: " + where + " (" + d.orderPay + " ₴)";
            case "police" -> "Виклик: хуліган біля «" + where + "» (" + d.orderPay + " ₴)";
            case "medic" -> "Виклик лікаря: " + where + " (" + d.orderPay + " ₴)";
            case "hacker" -> "«Протестуй» банкомати Привату Фліппером (" + d.orderPay + " ₴)";
            default -> where;
        };
    }

    public static BlockPos orderTarget(PlayerData d) {
        return d.orderType.isEmpty() ? null : Landmarks.anchor(d.orderTarget);
    }

    public static void completeOrder(ServerPlayerEntity p) {
        PlayerData d = CityState.of(p);
        if (d.orderType.isEmpty()) return;
        long late = p.getServerWorld().getTime() - d.orderDeadline;
        int pay = late > 0 ? d.orderPay / 2 : d.orderPay;
        if (d.orderType.equals("courier")) Econ.take(p, ModItems.PARCEL_FOR_DELIVERY, 1);
        Econ.addMoney(p, pay, late > 0 ? "запізнення, половина оплати" : "замовлення виконано");
        Econ.addRating(p, 6, title(d.orderType));
        d.jobXp++;
        Quests.progressNearby(p, "event", "job_done", 1);
        Quests.progress(p, "event", "job_done:" + d.orderType, 1);
        d.orderType = "";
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
            // order arrival / police call
            BlockPos t = orderTarget(d);
            if (t != null) {
                if (d.orderType.equals("police")) {
                    if (p.getBlockPos().isWithinDistance(t, 30) && !d.has("order_spawned")) {
                        d.flags.add("order_spawned");
                        CityEvents.spawnNear(w, p, "gopnik", 1);
                    }
                } else if (!d.orderType.equals("hacker") && p.getBlockPos().isWithinDistance(t, 6)) {
                    completeOrder(p);
                }
            }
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
