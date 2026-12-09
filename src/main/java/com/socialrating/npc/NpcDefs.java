package com.socialrating.npc;

import com.socialrating.world.Landmarks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

import java.util.LinkedHashMap;
import java.util.Map;

/** The cast of the city. Story NPCs live at landmark anchors and are respawned around players. */
public final class NpcDefs {
    private NpcDefs() {}

    public record Def(String id, String name, String role, String skin, boolean slim, String anchor, int wander, String held, String[] idle) {}

    public static final Map<String, Def> ALL = new LinkedHashMap<>();

    private static void npc(String id, String name, String role, String skin, boolean slim, String anchor, int wander, String held, String... idle) {
        ALL.put(id, new Def(id, name, role, skin, slim, anchor, wander, held, idle));
    }

    static {
        // --- Вокзал
        npc("conductor", "Провідниця Оксана", "Укрзалізниця", "conductor", true, "station.conductor", 0, "", "Чай будете? З лимончиком!", "Поїзд Київ — Перемишль, не плутайте платформи.");
        npc("cashier", "Касирка Людмила Петрівна", "Каса вокзалу", "cashier", true, "station.cashier", 0, "", "Обід! ...а, ні, ще не обід.", "Квитків немає. І не буде.");
        npc("tolik", "Толік-філософ", "Мешканець вокзалу", "tolik", false, "station.tolik", 3, "", "Життя — як маршрутка: всі штовхаються, а їдуть в одне місце.", "Є дві гривні? Ну хоч одну?");
        npc("taxist", "Таксист Валера", "Таксі «Шансон»", "taxist", false, "station.taxi", 2, "", "Куди їдемо? Не кажи, я сам знаю короткий шлях.", "Музику не перемикати!");
        // --- Центр
        npc("ashot", "Ашот", "Шаурма 24/7", "ashot", false, "ashot.ashot", 0, "socialrating:shawarma", "Брат, шаурма — це не їжа, це філософія!", "Соус часниковий чи дуже часниковий?");
        npc("kolomoysky", "Ігор Коломойський", "ПриватБанк", "kolomoysky", false, "privat.kolomoysky", 0, "", "Кофе будешь пить?");
        npc("teller", "Олена", "Операціоністка Привату", "teller", true, "privat.teller", 0, "", "Відкрийте Приват24, будь ласка.", "Наступний!");
        npc("privat_guard", "Охоронець Борис", "Охорона банку", "guard", false, "privat.guard", 0, "", "Проходимо, не затримуємось.");
        npc("police_officer", "Лейтенант Ковальчук", "Національна поліція", "police", false, "police.officer", 0, "", "Документики. Жартую. Чи ні?", "Порушуємо?");
        npc("police_captain", "Капітан Сидоренко", "Начальник дільниці", "police_captain", false, "police.captain", 1, "", "У цьому місті щось нечисто. І це не про сміття.");
        npc("atb_cashier", "Касирка Зіна", "АТБ", "atb_cashier", true, "atb.cashier", 0, "", "Пакет треба? Картка АТБ є?", "Друга каса! ДРУГА КАСА!");
        npc("atb_guard", "Охоронник Вітьок", "АТБ", "atb_guard", false, "atb.guard", 2, "", "Я за тобою слідкую.");
        npc("diia_consultant", "Марічка", "Консультантка «Дії»", "diia", true, "diia.consultant", 0, "", "У нас все в смартфоні! А якщо не працює — теж у смартфоні.", "Ваш номер у черзі: 228.");
        npc("tax_inspector", "Інспектор Гнатюк", "Податкова", "tax_inspector", false, "podatkova.inspector", 0, "", "Декларацію подали?", "Ми бачимо все. Навіть твій кешбек.");
        npc("np_operator", "Денис", "Нова Пошта", "np_operator", false, "nova_poshta.operator", 0, "", "Номер ТТН продиктуйте.", "Посилка в дорозі. Вже третій тиждень.");
        npc("croupier", "Анжела", "Круп'є казино", "croupier", true, "casino.croupier", 0, "", "Ставки зроблено, ставок більше немає!");
        npc("casino_bouncer", "Гена", "Фейсконтроль казино", "bouncer", false, "casino.bouncer", 0, "", "У спортивках не можна. Хоча... можна.");
        npc("doctor", "Лікар Ігор Ігоревич", "Терапевт", "doctor", false, "hospital.doctor", 0, "", "На що скаржимось? Пийте воду.", "Подорожник прикладали?");
        npc("vlk_doctor", "Лікарка Тамара", "Голова ВЛК", "vlk", true, "hospital.vlk", 0, "", "Придатний. Наступний.", "Плоскостопість — це не діагноз, це стиль життя.");
        npc("cook", "Пані Галина", "Пузата Хата", "cook", true, "pyzata_hata.cook", 0, "", "Борщ свіжий, сметана своя!");
        // --- Майдан
        npc("veteran", "Дід Петро", "Ветеран Майдану", "veteran", false, "maidan.veteran", 3, "", "Я тут стояв, коли ти ще в садочок ходив.");
        npc("musician", "Бандурист Тарас", "Вуличний музикант", "musician", false, "maidan.musician", 0, "", "Заспівати вам думу? Двадцять гривень.");
        npc("activist", "Соломія", "Активістка", "activist", true, "maidan.activist", 2, "", "Місто — це ми!", "Підпиши петицію!");
        npc("pigeon_lady", "Бабця Ніна", "Годує голубів", "pigeon_lady", true, "maidan.pigeon_lady", 2, "", "Гулі-гулі-гулі...", "Голуби — найкращі люди.");
        // --- Печерськ
        npc("zelensky", "Володимир Зеленський", "Офіс Президента", "zelensky", false, "president.zelensky", 0, "");
        npc("president_guard", "Охоронець ДУС", "Держохорона", "dus", false, "president.guard", 0, "", "Прохід заборонено без запрошення.");
        npc("aide", "Радник Арсеній", "Офіс Президента", "aide", false, "president.aide", 1, "", "У нас тут кожен день — як фінал сезону.");
        npc("judge", "Суддя Сухорук", "Печерський суд", "judge", false, "court.judge", 0, "", "Тиша в залі суду!");
        npc("lawyer", "Адвокат Зільберман", "Адвокатське бюро", "lawyer", false, "court.lawyer", 1, "", "Виправдаю будь-кого. Майже будь-кого.");
        npc("bailiff", "Пристав Михайло", "Судовий пристав", "bailiff", false, "court.bailiff", 0, "", "Не шуміти.");
        npc("monk", "Отець Варфоломій", "Лавра", "monk", false, "lavra.monk", 2, "", "Мир тобі, чадо.", "Свічки по 20, благодать безкоштовно.");
        npc("guide", "Екскурсоводка Ірина", "Музей історії", "guide", true, "motherland.guide", 2, "", "Висота монумента — 102 метри разом з мечем!");
        npc("coach", "Тренер Петрович", "НСК «Олімпійський»", "coach", false, "stadium.coach", 3, "", "Біжимо! Ще коло!");
        // --- Приватний сектор / південь
        npc("granny", "Баба Галя", "Найкраща бабуся Києва", "granny", true, "granny.galya", 2, "", "Ой, худенький який! Їсти будеш?", "Онучок, а шапку чого не вдягнув?");
        npc("mechanic", "Михалич", "СТО «У Михалича»", "mechanic", false, "garages.mechanic", 1, "minecraft:iron_axe", "Тут треба не ремонт, тут треба молитва.");
        npc("tck_officer", "Майор Сірченко", "ТЦК та СП", "tck", false, "tck.officer", 0, "", "Повістку отримували? А дані оновили?");
        npc("sergeant", "Сержант Залізняк", "Полігон «Десна-3000»", "sergeant", false, "poligon.sergeant", 2, "", "Рівняйсь! Струнко! Можна вільно.");
        npc("foreman", "Прораб Бетонович", "ЖК «Бетонний Рай»", "foreman", false, "construction.foreman", 2, "", "Парк? Який парк? Тут буде паркінг.");
        npc("dacha_guard", "Охоронець дачі", "Дача Барона", "guard", false, "dacha.guard", 2, "", "Приватна територія!");
        // --- Поділ / Оболонь / лівий берег
        npc("shadow", "Тінь", "Чорний ринок", "shadow", false, "black_market.shadow", 0, "", "Тсс. Тобі чого?", "Гарантія — до виходу з провулку.");
        npc("hacker", "Сєня «Фліппер»", "Хакер", "hacker", false, "black_market.hacker", 0, "", "Твій пароль — qwerty123. Не питай звідки я знаю.");
        npc("dj", "Діджей Мемчик", "Радіо «Мемне FM»", "dj", false, "radio.dj", 0, "", "Ви на хвилі «Мемне FM»!");
        npc("fisher", "Семенович", "Рибалка", "fisher", false, "beach.fisher", 0, "minecraft:fishing_rod", "Клює... ні, здалося.");
        npc("lifeguard", "Рятувальник Андрій", "Пляж Оболонь", "lifeguard", false, "beach.lifeguard", 1, "", "За буйки не запливати!");
        npc("loan_clerk", "Кристина", "МФО «Швидкі Гроші»", "loan_clerk", true, "collectors.clerk", 0, "", "Перший кредит під 0%!* *дрібним шрифтом — 1000% річних.");
        npc("teacher", "Світлана Іванівна", "Вчителька історії", "teacher", true, "school.teacher", 1, "", "Хто не вивчив урок — до дошки!");
        npc("engineer", "Інженер Валентин", "ТЕЦ-5", "engineer", false, "tec5.engineer", 1, "", "Знову навантаження на мережу...");
        npc("lyuda", "Торговка Люда", "Троєщинський ринок", "lyuda", true, "rynok.lyuda", 0, "", "Дівчино! Хлопче! Підходь, не соромся!");
        npc("vasya", "Гопник Вася", "Король Троєщини", "gopnik", false, "rynok.vasya", 2, "", "Є шо по мелочі?", "Ти з якого району?");
        npc("dispatcher", "Диспетчер Рустам", "Депо маршруток", "dispatcher", false, "rynok.dispatcher", 1, "", "Двісті вісімдесят восьма! Де двісті вісімдесят восьма?!");
        npc("mall_guard", "Охоронник ТРЦ", "Гідропарк Плаза", "guard", false, "mall.guard", 2, "", "Сумки в камеру схову.");
        // --- metro duty officers
        for (String st : new String[]{"vokzalna", "khreshchatyk", "pecherska", "kontraktova", "obolon", "livoberezhna"}) {
            npc("metro_" + st, "Чергова станції", "Київський метрополітен", "metro_duty", true, "metro_" + st + ".duty", 0, "", "Обережно, двері зачиняються!");
        }
    }

    public static Def get(String id) { return ALL.get(id); }

    /** Dialogue-only speakers that have no entity of their own. */
    private static final Map<String, String[]> VOICES = Map.of(
            "court", new String[]{"Суддя Сухорук", "Печерський суд", "judge"},
            "tck_patrol", new String[]{"Патруль ТЦК", "ТЦК та СП", "thug_tck"},
            "narrator", new String[]{"", "", "citizen_0"},
            "mailbox", new String[]{"Поштова скринька", "Твоя хата", "citizen_0"});

    public static String name(String id) {
        if (VOICES.containsKey(id)) return VOICES.get(id)[0];
        if (id.startsWith("citizen")) return "Перехожий";
        Def d = ALL.get(id);
        return d == null ? id : d.name();
    }

    public static String role(String id) {
        if (VOICES.containsKey(id)) return VOICES.get(id)[1];
        if (id.startsWith("citizen")) return "Киянин";
        Def d = ALL.get(id);
        return d == null ? "" : d.role();
    }

    public static String skin(String id) {
        if (VOICES.containsKey(id)) return VOICES.get(id)[2];
        if (id.startsWith("citizen")) return "citizen_" + id.substring(id.indexOf('_') + 1);
        Def d = ALL.get(id);
        return d == null ? "citizen_0" : d.skin();
    }

    public static boolean slim(String id) {
        if (id.startsWith("citizen")) {
            try { return Integer.parseInt(id.substring(id.indexOf('_') + 1)) % 2 == 1; } catch (Exception e) { return false; }
        }
        Def d = ALL.get(id);
        return d != null && d.slim();
    }

    public static BlockPos home(String id) {
        Def d = ALL.get(id);
        return d == null ? null : Landmarks.anchor(d.anchor());
    }

    private static final String[] CITIZEN_LINES = {
            "Ви не знаєте, коли світло дадуть?", "Слава Україні!", "Героям слава!", "Маршрутка 288 не проїжджала?",
            "Ціни в АТБ знову підняли...", "Кава на Подолі — найкраща.", "У нас тут Київ, а не село!",
            "Бачили, що в Податковій коїться? Жах.", "Кажуть, під судом є таємний бункер...", "Голуби на Майдані вже як люди.",
            "Мені б ваші проблеми.", "Тільки не кажіть, що ви з Москви.", "Скоро буде тривога, я відчуваю.",
            "Біля ТЦК краще не ходити...", "Шаурма в Ашота — лучше будь-якого ресторану.", "Знову перекрили Хрещатик."};

    public static String idleLine(String id, Random r) {
        Def d = ALL.get(id);
        if (d != null) return d.idle().length > 0 ? d.idle()[r.nextInt(d.idle().length)] : "...";
        return CITIZEN_LINES[r.nextInt(CITIZEN_LINES.length)];
    }

    public static final int CITIZEN_SKINS = 12;
}
