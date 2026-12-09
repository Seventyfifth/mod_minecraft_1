from dsl import Quest, ch, node, offer, entry, shop

# =====================================================================================
# SHOPS
# =====================================================================================

shop("ashot", "Шаурма 24/7 «У Ашота»", [("shawarma", 120), ("borscht", 140), ("coffee", 40), ("kvas", 30), ("pampushky", 35)])
shop("pyzata", "Пузата Хата", [("borscht", 110), ("varenyky", 90), ("pampushky", 30), ("compote", 45), ("salo", 70), ("kyiv_cake", 260)])
shop("atb", "АТБ-Маркет", [("energy_drink", 60), ("coffee", 35), ("kvas", 25), ("sunflower_seeds", 15), ("salo", 60), ("first_aid", 120),
                          ("powerbank", 300), ("metro_token", 20), ("atb_helmet", 250), ("atb_chestplate", 420), ("atb_leggings", 360), ("atb_boots", 200)])
shop("station", "Буфет вокзалу", [("uz_tea", 25), ("varenyky", 95), ("pampushky", 35), ("metro_token", 20)])
shop("nova_poshta", "Нова Пошта", [("parcel", 220), ("first_aid", 130)])
shop("black_market", "Чорний ринок «Тінь»",
     [("flipper_zero", 900), ("fake_passport", 600), ("bribe", 400), ("borscht_grenade", 150), ("baseball_bat", 250), ("granny_slipper", 700)],
     [("gold_chain", 250), ("nokia_3310", 120), ("jbl_speaker", 180), ("suspicious_usb", 300), ("minecraft:paper", 2)])
shop("garage", "СТО «У Михалича»", [("zhiguli_keys", 900), ("first_aid", 110)])
shop("rynok", "Троєщинський ринок", [("sunflower_seeds", 10), ("kvas", 20), ("salo", 55), ("sapper_shovel", 300), ("minecraft:string", 15),
                                     ("builder_helmet", 300), ("builder_chestplate", 520), ("builder_leggings", 450), ("builder_boots", 260)],
     [("gold_chain", 220), ("nokia_3310", 110), ("jbl_speaker", 160), ("minecraft:cod", 25)])
shop("poligon", "Каптерка сержанта", [("minecraft:bow", 300), ("minecraft:arrow", 60, 16), ("first_aid", 100), ("sapper_shovel", 250),
                                       ("pixel_helmet", 800), ("pixel_chestplate", 1300), ("pixel_leggings", 1100), ("pixel_boots", 700)])
shop("mall", "ТРЦ «Гідропарк Плаза»", [("jbl_speaker", 400), ("kyiv_cake", 300), ("energy_drink", 70), ("coffee", 50),
                                        ("vyshyvanka_helmet", 600), ("vyshyvanka_chestplate", 1000), ("vyshyvanka_leggings", 900), ("vyshyvanka_boots", 500)])
shop("privat_vip", "ПриватБанк · VIP", [("oligarch_helmet", 2000), ("oligarch_chestplate", 3500), ("oligarch_leggings", 3000), ("oligarch_boots", 1800), ("bribe", 450)])
shop("museum", "Козацька зброярня музею", [("cossack_helmet", 3000), ("cossack_chestplate", 5000), ("cossack_leggings", 4500), ("cossack_boots", 2800), ("cossack_saber", 4000)])
shop("hospital", "Аптека лікарні", [("first_aid", 100), ("compote", 50)])
shop("metro", "Каса метро", [("metro_token", 15), ("metro_token", 65, 5)])
shop("lavra", "Церковна лавка", [("minecraft:candle", 20), ("kyiv_cake", 280), ("compote", 40)])

# =====================================================================================
# SERVICE NPCs (hubs)
# =====================================================================================

def hub(npc, text, choices):
    node(npc, "hub", text, choices + [ch("Бувай.")])

hub("conductor", "Ще раз привіт! Чай? Свіжий, тільки заварила.", [ch("Буфет вокзалу", do="shop:station")])
hub("cashier", "Квитків немає. На Львів немає, на Одесу немає. На метро — у метро.\nЩо ще?",
    [ch("А розклад?", goto="sched")])
node("cashier", "sched", "Розклад на табло. Яке не працює. Тому розклад — у моїй голові. А голова на обіді.", [ch("Зрозуміло...")])
hub("tolik", "{name}! Мій рятівник. Хочеш мудрість? Безкоштовно.",
    [ch("Давай мудрість.", goto="wisdom"), ch("Тримай 20 ₴ на пиріжок", do=["pay:20", "rating:5"], els="broke")])
node("tolik", "wisdom", ["Гроші — це папір. Але без паперу навіть у туалеті сумно.",
                          "Не той багатий, у кого багато, а той, у кого не забрали.",
                          "Київ — це не місто. Це стан душі. Переважно — втомленої.",
                          "Маршрутка завжди приходить, коли ти вже купив квиток на таксі."], [ch("Глибоко...")])
node("tolik", "broke", "У тебе самого нема? Брате, сідай поруч. Разом бідніше не буде.", [ch("Ага.")])
hub("taxist", "Куди їдемо? Плати й сідай. Тільки туди, де вже бував — я по незнайомих не їжджу.", [ch("Відкрити таксі", do="taxi")])
hub("ashot", "Брат! Голодний? Ашот нагодує.", [ch("Меню", do="shop:ashot"), ch("Як справи, Ашоте?", goto="talk")])
node("ashot", "talk", ["Справи як шаурма: все загорнуто, але гаряче.",
                        "Податкова приходила. Я їм шаурму — вони мені знижку на перевірку.",
                        "Мій брат у Єревані теж шаурму продає. Але моя краща. Не кажи йому."], [ch("Ха!")])
hub("kolomoysky", "Кофе будешь пить?", [ch("Буду.", do=["give:socialrating:coffee", "sound:kolomoysky_coffee"]),
                                       ch("VIP-обслуговування", cond="rating:1700", do="shop:privat_vip")])
hub("teller", "ПриватБанк слухає! Рахунок, перекази, VIP?",
    [ch("Мій рахунок", do="phone:bank"), ch("VIP-послуги (рейтинг 1700+)", cond="rating:1700", do="shop:privat_vip"),
     ch("VIP-послуги", cond="!rating:1700", goto="novip")])
node("teller", "novip", "Вибачте, VIP — від рейтингу 1700. Поки що ви звичайний клієнт. Але ми вас дуже цінуємо!", [ch("Зрозумів.")])
hub("privat_guard", "Проходимо, не затримуємось. Каси — прямо, банкомати — праворуч.", [])
hub("police_officer", "Лейтенант Ковальчук слухає. Скарги, пропозиції, зізнання?",
    [ch("Зняти розшук за штраф (300 ₴)", cond="wanted:1", do=["pay:300", "wanted:clear"], els="nomoney"),
     ch("Працювати в патрулі", cond="flag:diia_registered", do="profession:police")])
node("police_officer", "nomoney", "Без грошей — тільки через суд. Або чекай, поки забудуть.", [ch("Добре.")])
hub("police_captain", "Сидоренко. Слухаю.", [ch("Як справи в місті?", goto="news")])
node("police_captain", "news", ["Тихо. Підозріло тихо.", "Синдикат лютує, але ти їм заважаєш. Тримайся.",
                                 "Вчора знову обікрали АТБ. Вітьок плакав."], [ch("Ясно.")])
hub("atb_cashier", "Пакет треба? Картка АТБ є? Ні? Добре.", [ch("Купити щось", do="shop:atb")])
hub("atb_guard", "Я слідкую. За всіма. Навіть за тобою. Особливо за тобою.", [])
hub("diia_consultant", "«Дія» слухає! Чим допомогти?",
    [ch("Змінити професію", cond="flag:diia_registered", goto="jobs"), ch("Відкрити смартфон", do="phone")])
node("diia_consultant", "jobs", "Обирайте:", [ch("Кур'єр", do="profession:courier"), ch("Таксист", do="profession:taxi"),
                                               ch("Патрульний", do="profession:police"), ch("Медик", do="profession:medic"),
                                               ch("IT-фахівець (рейтинг 1200+)", cond="rating:1200", do="profession:hacker")])
hub("tax_inspector", "Декларацію подали? Ні? Тоді не відволікайте.", [])
hub("np_operator", "Нова Пошта! Відправити, отримати, загубити?",
    [ch("Магазин", do="shop:nova_poshta"), ch("Працювати кур'єром", cond="flag:diia_registered", do="profession:courier")])
hub("croupier", "Ставки зроблено... А, ви поговорити? Слоти — в залі, удачі не обіцяю.", [])
hub("casino_bouncer", "VIP-зала — тільки для VIP. Решта — до автоматів.", [])
hub("doctor", "На що скаржимось?",
    [ch("Вилікуй мене (80 ₴)", do=["pay:80", "heal"], els="poor"), ch("Аптека", do="shop:hospital")])
node("doctor", "poor", "Без грошей — подорожник і віра в краще. Наступний!", [ch("...")])
hub("vlk_doctor", "ВЛК слухає. Бронь, медогляд?",
    [ch("Оформити бронь (1500 ₴)", cond="!item:socialrating:draft_exemption", do=["pay:1500", "give:socialrating:draft_exemption"], els="poor"),
     ch("Оформити бронь (рейтинг 1700+, безкоштовно)", cond=["rating:1700", "!item:socialrating:draft_exemption"], do="give:socialrating:draft_exemption")])
node("vlk_doctor", "poor", "Ні грошей, ні рейтингу? Тоді на полігон, там усім раді.", [ch("Зрозумів.")])
hub("cook", "Сідай, дитино, поїж. Борщ свіжий!", [ch("Меню", do="shop:pyzata")])
hub("veteran", "Я тут, синку. Як завжди.", [ch("Розкажи про Синдикат", goto="lore")])
node("veteran", "lore", ["Голова Податкової — найжадібніший. Колектор — найнахабніший. Барон — найстаріший.",
                          "Король маршруток тримає Троєщину. Фантом — ТЕЦ. Забудовник — пів міста.",
                          "А над усіма — Кібер-Бюрократ. Кажуть, він навіть не людина. Програма."], [ch("Дякую, діду.")])
hub("musician", "Заспівати думу? Двадцять гривень — і серце розквітне.",
    [ch("Заспівай! (20 ₴)", do=["pay:20", "effect:regeneration:10:1", "rating:3"], els="poor")])
node("musician", "poor", "Без грошей — тільки куплет. «Ой у лузі червона калина...» Все, далі платно.", [ch("Ха.")])
hub("activist", "Місто — це ми! Підпиши петицію!", [ch("Підписати", do="rating:2")])
hub("pigeon_lady", "Гулі-гулі... Голуби — найкращі люди. Вони не беруть кредитів.", [])
hub("president_guard", "Без запрошення — не можна.", [])
hub("aide", "Офіс Президента. Ви з якого питання?", [])
hub("zelensky", "[Президент зайнятий. Біля дверей черга з радників.]", [])
hub("judge", "Тиша в залі суду!", [])
hub("lawyer", "Зільберман. Виправдаю будь-кого. Майже.",
    [ch("Зняти розшук (500 ₴)", cond="wanted:1", do=["pay:500", "wanted:clear"], els="poor")])
node("lawyer", "poor", "Безкоштовно — тільки пораду: не попадайтеся.", [ch("...")])
hub("bailiff", "Не шуміти в коридорі.", [])
hub("monk", "Мир тобі, чадо. Свічку поставиш?", [ch("Церковна лавка", do="shop:lavra"),
                                               ch("Благослови (50 ₴)", do=["pay:50", "effect:luck:600:0", "rating:5"], els="poor")])
node("monk", "poor", "Благодать безкоштовна. Іди з миром.", [ch("Дякую, отче.", do="effect:luck:120:0")])
hub("guide", "Музей історії України! Екскурсія, зброярня?",
    [ch("Козацька зброярня", cond="done:main_19", do="shop:museum"), ch("Козацька зброярня", cond="!done:main_19", goto="closed")])
node("guide", "closed", "Зброярня відкриється, коли місто стане вільним від Синдикату. Такий наказ.", [ch("Чекатиму.")])
hub("coach", "Біжимо! Ще коло!", [ch("Потренуватися", do=["effect:speed:120:1", "effect:jump_boost:120:0"])])
hub("granny", "Онучок! Їсти будеш? Будеш. Не сперечайся.", [ch("Буду!", do=["give:socialrating:varenyky", "rating:1"])])
hub("mechanic", "Михалич слухає. Що зламалось? Все? Так і думав.", [ch("Продай машину", do="shop:garage"), ch("Як справи?", goto="talk")])
node("mechanic", "talk", "Гаражі — це не просто гаражі. Це клуб. Чоловічий. З пивом і карбюратором.", [ch("Зрозумів.")])
hub("tck_officer", "Документи в порядку?", [ch("Показати бронь", cond="item:socialrating:draft_exemption", goto="ok")])
node("tck_officer", "ok", "...Все чисто. Вільний.", [ch("Дякую.")])
hub("sergeant", "Рівняйсь! Чого треба, цивільний?", [ch("Каптерка", do="shop:poligon"), ch("Пройти навчання ще раз", do="poligon:start")])
hub("foreman", "Тут буде паркінг. Крапка.", [])
hub("dacha_guard", "Приватна територія! Господар не приймає.", [])
hub("shadow", "Тсс. Тобі чого?", [ch("Товар", do="shop:black_market")])
hub("hacker", "Твій пароль — qwerty123. Шучу. Чи ні.", [ch("Працювати IT-фахівцем", cond="rating:1200", do="profession:hacker")])
hub("dj", "Ви на хвилі «Мемне FM»!", [ch("Замовити пісню (50 ₴)", do=["pay:50", "sound:sluga_naroda_theme", "rating:2"], els="poor")])
node("dj", "poor", "Безкоштовно тільки реклама: «Шаурма у Ашота — смак, що об'єднує!»", [ch("Ха.")])
hub("fisher", "Клює... ні, здалося.", [])
hub("lifeguard", "За буйки не запливати! І шаурму в воду не кидати.", [])
hub("loan_clerk", "«Швидкі Гроші» — швидко даємо, довго повертаєте!",
    [ch("Кредит 500 ₴ (повернути 750)", cond="!debt", do="loan:500"), ch("Кредит 2000 ₴ (повернути 3000)", cond="!debt", do="loan:2000"),
     ch("Погасити борг", cond="debt", do="repay")])
hub("teacher", "Хто не вивчив урок — до дошки! А, це ви. Вам — додаткове завдання.", [])
hub("engineer", "Знову навантаження на мережу...", [])
hub("lyuda", "Підходь, не соромся! Все свіже, все справжнє, все «Adidos»!", [ch("Ринок", do="shop:rynok")])
hub("vasya", "Ну шо, ще раз?", [])
hub("dispatcher", "Двісті вісімдесят восьма! Де двісті вісімдесят восьма?!", [])
hub("mall_guard", "Гідропарк Плаза! Магазини — всередині.", [ch("Магазини", do="shop:mall")])
for st in ["vokzalna", "khreshchatyk", "pecherska", "kontraktova", "obolon", "livoberezhna"]:
    hub(f"metro_{st}", "Київський метрополітен. Куди їдемо?", [ch("Схема метро", do="metro"), ch("Каса (жетони)", do="shop:metro")])

# pseudo speakers
node("court", "hub", "Підсудний! Вас затримано за порушення громадського порядку.\nОберіть лінію захисту:",
     [ch("Найняти адвоката (400 ₴, 80% виправдання)", do=["pay:400", "court:lawyer"], els="poor"),
      ch("Дати «подяку» судді (пачка хабарів)", cond="item:socialrating:bribe", do=["take:socialrating:bribe", "court:bribe"]),
      ch("Захищатися самому (шанс залежить від рейтингу)", do="court:speech"),
      ch("Спробувати втекти (35%)", do="court:escape")])
node("court", "poor", "Грошей на адвоката немає. Захищайтеся самі.", [ch("Захищатися самому", do="court:speech")])
node("tck_patrol", "hub", "Патруль ТЦК! Документи. ...Брoні немає? Пройдемо на полігон — швидке навчання, і вільний.",
     [ch("Пройти навчання", do="poligon:train"),
      ch("«Домовитися» (500 ₴)", do=["pay:500", "poligon:bribe"], els="poor"),
      ch("Втекти!", do="poligon:run")])
node("tck_patrol", "poor", "Грошей немає? Тоді на полігон.", [ch("Добре...", do="poligon:train")])
node("mailbox", "hub", "У скриньці — рахунки за комуналку, реклама піци й лист від баби Галі: «Не забувай їсти!»",
     [ch("Встановити точку відродження тут", do=["spawnpoint:home.bed", "toast:Твоя хата|Тепер ти відроджуєшся вдома"])])

# =====================================================================================
# SIDE QUESTS (giver offers via "offer:<id>")
# =====================================================================================

def side(id, title, giver, offer_line, desc, requires=None, min_rating=0, repeatable=False):
    q = Quest(id, title, act=0, giver=giver, desc=desc, main=False, requires=requires or ["main_03"], min_rating=min_rating, repeatable=repeatable)
    offer(giver, id, offer_line)
    return q

q = side("side_tolik_coffee", "Кава для філософа", "tolik", "Знаєш, чого мені бракує? Кави. Справжньої. Принесеш — віддячу мудрістю. І ще дечим.",
         "Толік хоче кави.")
q.item("coffee", "Принеси Толіку каву (Ашот, АТБ, ПриватБанк)")
q.talk("tolik", "Віддай каву Толіку", "О-о-о... Аромат цивілізації. Тримай — знайшов учора в урні. Чесно.",
       [ch("Дякую?", do="take:socialrating:coffee")])
q.reward(money=150, rating=25, items=["nokia_3310"])

q = side("side_granny_borscht", "Справжній борщ", "granny", "Онучок, у мене буряк скінчився, а борщ сам себе не зварить. Принеси бурячків — штук шість.",
         "Бабуся варить борщ.", requires=["main_04"])
q.item("minecraft:beetroot", "Збери 6 буряків (город баби Галі або ринок)", count=6)
q.talk("granny", "Віддай буряки бабі Галі", "Ой, які гарні! Сідай, через годину буде борщ. А поки — тримай компот і пиріжки.",
       [ch("Дякую, бабусю!", do="take:minecraft:beetroot*6")])
q.reward(rating=40, items=["borscht*4", "compote*2", "granny_slipper"])

q = side("side_musician", "Струни для бандури", "musician", "У мене порвались струни. Без них дума — не дума. Знайди чотири мотузки — на ринку продають.",
         "Бандуристу Тарасу потрібні струни.")
q.item("minecraft:string", "Знайди 4 нитки (Троєщинський ринок)", count=4)
q.talk("musician", "Принеси нитки Тарасу", "Оце звук! Слухай: тримай мою стару бандуру. Грай людям — вони добрішають.",
       [ch("Дякую, Тарасе!", do="take:minecraft:string*4")])
q.reward(rating=50, items=["bandura"])

q = side("side_pigeons", "Голуби Майдану", "pigeon_lady", "Голуби голодні, а в мене пенсія скінчилась. Принеси насіння — пачок вісім.",
         "Бабця Ніна годує голубів.")
q.item("sunflower_seeds", "Купи 8 пачок насіння (АТБ, ринок)", count=8)
q.talk("pigeon_lady", "Віддай насіння бабці Ніні", "Гулі-гулі! Дивись, як радіють. Тримай — щаслива гривня, мені голуби принесли.",
       [ch("На здоров'я!", do="take:socialrating:sunflower_seeds*8")])
q.reward(rating=45, items=["lucky_hrivnia"])

q = side("side_fisher", "Улов на Оболоні", "fisher", "Третій день не клює. Може, в тебе рука легка? Тримай вудку, злови трьох рибин.",
         "Рибалка Семенович мріє про улов.", requires=["main_05"])
node("fisher", "offer:side_fisher", "Третій день не клює. Може, в тебе рука легка? Тримай вудку, злови трьох рибин.",
     [ch("Спробую!", do=["start:side_fisher", "give:minecraft:fishing_rod"]), ch("Не зараз.")])
q.item("minecraft:cod", "Злови 3 тріски з пірсу (вудка — ПКМ у воду)", count=3)
q.talk("fisher", "Покажи улов Семеновичу", "Ну ти даєш! Тримай гроші й сало — рибалка без сала не рибалка.",
       [ch("Дякую!", do="take:minecraft:cod*3")])
q.reward(money=300, rating=30, items=["salo*3"])

q = side("side_lifeguard", "Небезпечний пляж", "lifeguard", "На пляжі завелись гопники — відпочивальників лякають. Допоможи прогнати.",
         "Рятувальник Андрій просить допомогти.", requires=["main_06"])
q.kill("thug:gopnik", 4, "Прожени гопників з Оболонського пляжу", anchor="beach.lifeguard")
q.talk("lifeguard", "Повернись до рятувальника", "Тепер тут знову можна засмагати. Тримай — від міської ради.", [ch("Звертайся.")])
q.reward(money=400, rating=50)

q = side("side_teacher", "Урок історії", "teacher", "Діти не знають рідного міста! Відвідай Лавру, Батьківщину-Матір, Майдан і стадіон — розкажеш класу.",
         "Світлана Іванівна дає домашнє завдання.")
q.visit("lavra.monk", "Відвідай Києво-Печерську Лавру", radius=20)
q.visit("motherland.guide", "Відвідай Батьківщину-Матір", radius=20)
q.visit("maidan.center", "Відвідай Майдан Незалежності", radius=25)
q.visit("stadium.center", "Відвідай НСК «Олімпійський»", radius=30)
q.talk("teacher", "Розкажи вчительці про екскурсію", "Відмінно! П'ять з плюсом. Тримай — від усього класу.", [ch("Дякую!")])
q.reward(money=350, rating=80, items=["kyiv_cake"])

q = side("side_mechanic", "Велосипед Президента", "mechanic", "Знайшов у гаражі старий велосипед. Кажуть, той самий, з серіалу. Полагоджу — але потрібні запчастини: три старі «Нокії».",
         "Михалич ремонтує легендарний велосипед.", requires=["main_06"])
q.item("nokia_3310", "Знайди 3 телефони Nokia 3310 (лут з колекторів, посилки, ринок)", count=3)
q.talk("mechanic", "Принеси телефони Михаличу", "Оце деталі! Невбиваємі. Тримай велосипед — їздить, як новий. Музика вмикається сама.",
       [ch("Дякую, Михаличу!", do="take:socialrating:nokia_3310*3")])
q.reward(rating=60, items=["president_bike"])

q = side("side_np_courier", "Кур'єр місяця", "np_operator", "Нам бракує кур'єрів! Виконай три доставки — отримаєш премію.",
         "Нова Пошта шукає кур'єрів.")
q.event("job_done:courier", "Виконай 3 доставки професією «Кур'єр»", count=3)
q.talk("np_operator", "Отримай премію в Дениса", "Кур'єр місяця! Ваше фото повісимо на стіну. Тримайте премію.", [ch("Дякую!")])
q.reward(money=600, rating=40)

q = side("side_atb_thief", "Злодій в АТБ", "atb_guard", "Хтось щодня виносить згущенку. Я його бачив — гопник з району. Злови!",
         "Охоронник Вітьок у відчаї.")
q.kill("thug:gopnik", 2, "Знайди злодіїв біля АТБ", anchor="atb.guard")
q.talk("atb_guard", "Повернись до Вітька", "Згущенку повернули?! Ти мій герой. Тримай знижку — на все життя. Жартую. Ось гроші.", [ch("Звертайся.")])
q.reward(money=250, rating=35, items=["energy_drink*2"])

q = side("side_monk_candle", "Свічка за місто", "monk", "Постав свічку за мир у місті. Свічки — в лавці.",
         "Отець Варфоломій просить про свічку.")
q.item("minecraft:candle", "Купи свічку в церковній лавці", count=1)
q.talk("monk", "Віддай свічку отцю", "Нехай світить. Бог бачить добрі справи — і рейтинг теж.", [ch("Амінь.", do="take:minecraft:candle")])
q.reward(rating=50, items=["compote"])

q = side("side_dj_jbl", "Звук для ефіру", "dj", "Студійні колонки згоріли. Принеси JBL — хоч якусь. Віддячу ефіром.",
         "Діджею потрібна колонка.")
q.item("jbl_speaker", "Знайди колонку JBL (ТРЦ або ринок)")
q.talk("dj", "Віддай колонку діджею", "О, бас є! Передаю привіт в ефірі — тепер тебе знає все місто.",
       [ch("Дякую!", do="take:socialrating:jbl_speaker")])
q.reward(money=500, rating=70)

q = side("side_hacker_atm", "Пентест банкоматів", "hacker", "Банк платить за знайдені вразливості. Візьми професію IT-фахівця й «протестуй» банкомат Фліппером.",
         "Сєня пропонує легальний злам.", requires=["main_13"])
q.event("job_done:hacker", "Виконай замовлення IT-фахівця (Фліппер → банкомат Привату)")
q.talk("hacker", "Повернись до Сєні", "Легально, чесно, вигідно. Тримай флешку — на ній дещо цікаве.", [ch("Дякую.")])
q.reward(money=600, rating=30, items=["suspicious_usb"])

q = side("side_lyuda_debt", "Борг Васі", "lyuda", "Вася взяв у мене кросівки «Адідос» і не заплатив. Поговори з ним по-чоловічому.",
         "Торговка Люда хоче свої гроші.", requires=["main_16"])
q.talk("vasya", "Поговори з Васею про борг", "Та віддам я! Ось, тримай гроші. Тільки Люді не кажи, що я плакав.",
       [ch("Не скажу.", do="money:300")])
q.talk("lyuda", "Віддай гроші Люді", "Ой, золотий ти мій! Тримай — від мене. І приходь ще!", [ch("Звертайся.", do="money:-300")])
q.reward(money=200, rating=30, items=["builder_helmet"])

q = side("side_coach", "Марафон Києвом", "coach", "Пробіжися зі мною! Стадіон — Майдан — Лавра. Не на таксі!",
         "Тренер Петрович готує марафон.")
q.visit("maidan.center", "Добіжи до Майдану", radius=20)
q.visit("lavra.monk", "Добіжи до Лаври", radius=20)
q.talk("coach", "Повернись до тренера", "Молодець! Легені — як у кита. Тримай енергетики.", [ch("Уф...")])
q.reward(money=250, rating=40, items=["energy_drink*3"])

q = side("side_guide_night", "Ніч у музеї", "guide", "Вночі музей оживає... ну, так кажуть. Прийди вночі — покажу щось особливе.",
         "Екскурсоводка обіцяє нічну екскурсію.", requires=["main_09"])
q.talk("guide", "Прийди до екскурсоводки (краще вночі)", "Тсс... Бачиш, як світиться щит із тризубом? Кажуть, він оберігає місто. Тепер і ти — частина цієї історії.",
       [ch("Вражає...")])
q.reward(rating=60, items=["kyiv_cake"])

q = side("side_cashier", "Загублена валіза", "cashier", "Хтось залишив валізу. Якщо це не бомба — віднеси в Нову Пошту, хай шукають власника.",
         "Касирка знайшла валізу.")
q.talk("np_operator", "Віднеси валізу в Нову Пошту", "Валіза? Оформимо як «знахідку». Ой, тут адреса... і подяка. Тримайте.",
       [ch("Добре.")])
q.reward(money=200, rating=30)

q = side("side_police_patrol", "Нічний патруль", "police_officer", "Вночі на Троєщині неспокійно. Прожени п'ятьох хуліганів — місту буде спокійніше.",
         "Лейтенант Ковальчук просить допомогти.", requires=["main_09"])
q.kill("thug:any", 5, "Прожени 5 хуліганів (будь-де)")
q.talk("police_officer", "Доповідай лейтенанту", "Гарна робота. Тримай — від дільниці.", [ch("Служу народу.")])
q.reward(money=500, rating=60, items=["bribe"])

q = side("side_shadow_smuggle", "Контрабанда", "shadow", "Є посилочка на дачу Барона. Його охорона досі там. Віднесеш — заплачу. Без питань.",
         "Тінь пропонує сумнівну роботу.", requires=["main_12"])
q.talk("dacha_guard", "Віднеси посилку охоронцю на дачу Барона (Дарниця)", "Від Тіні? Давай сюди. Тільки ти мене не бачив, і я тебе.",
       [ch("Домовились.", do=["wanted:1", "rating:-20"])])
q.talk("shadow", "Повернись до Тіні", "Чисто. Тримай свою частку.", [ch("Ага.")])
q.reward(money=900)
