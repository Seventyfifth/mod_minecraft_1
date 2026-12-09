"""Block textures/models, entity textures, item models, lang, loot tables, sounds.json, icon."""
import json, os, random, zlib
from PIL import Image, ImageDraw
from gen_items import sprite as _sprite, BASE
import gen_items

ROOT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources")
A = os.path.join(ROOT, "assets/socialrating")
D = os.path.join(ROOT, "data/socialrating")

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)

def hexc(h):
    h = h.lstrip("#"); return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

# ============================================================ block textures
BT = os.path.join(A, "textures/block")

def block_sprite(name, rows, pal=None):
    gen_items.OUT = BT
    _sprite(name, rows, pal)

def noise_tex(name, base, var=0.08, seed=1, border=None):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    b = hexc(base)
    for x in range(16):
        for y in range(16):
            f = 1 + (rng.random() - .5) * 2 * var
            c = tuple(max(0, min(255, int(v * f))) for v in b)
            if border and (x in (0, 15) or y in (0, 15)): c = hexc(border)
            img.putpixel((x, y), (*c, 255))
    img.save(os.path.join(BT, name + ".png"))

BLOCKS = {
    "slot_machine": dict(front=[
        "kkkkkkkkkkkkkkkk", "kyyyyyyyyyyyyyyk", "kypppppppppppppk", "kypwwwkwwwkwwwpk", "kypwrwkwrwkwrwpk", "kypwrwkwrwkwrwpk",
        "kypwwwkwwwkwwwpk", "kypppppppppppppk", "kyppllppppprrppk", "kypppppppppppppk", "kypkkkkkkkkkkkpk", "kypkGGGGGGGGGkpk",
        "kypkkkkkkkkkkkpk", "kypppppppppppppk", "kyyyyyyyyyyyyyyk", "kkkkkkkkkkkkkkkk"], pal={"p": "#5A1A7A", "G": "#2A2A2A"},
        side="#4A1A6A", top="#3A0F5A"),
    "metro_turnstile": dict(front=[
        "kkkkkkkkkkkkkkkk", "kggggggggggggggk", "kgGGGGGGGGGGGGgk", "kgGkkkkkkkkkkGgk", "kgGkllllllllkGgk", "kgGklllllllkkGgk",
        "kgGkllkkkkkkkGgk", "kgGklllllllkkGgk", "kgGkllllllllkGgk", "kgGkkkkkkkkkkGgk", "kgGGGGGGGGGGGGgk", "kggggggggggggggk",
        "kgggggrrrrgggggk", "kggggggggggggggk", "kggggggggggggggk", "kkkkkkkkkkkkkkkk"], side="#8A9098", top="#6A7078"),
    "air_defense": dict(front=[
        "................", "......kkkk......", ".....kGGGGk.....", ".....kGkkGk.....", "..kkkkGGGGkkkk..", ".kLLLLLLLLLLLLk.",
        ".kLlLLlLLlLLlLk.", ".kLLLLLLLLLLLLk.", ".kLlLLkkkkLlLLk.", ".kLLLkcccckLLLk.", ".kLLLkcccckLLLk.", ".kLlLkkkkkkLlLk.",
        ".kLLLLLLLLLLLLk.", ".kkkkkkkkkkkkkk.", "kLLLLLLLLLLLLLLk", "kkkkkkkkkkkkkkkk"], pal={"L": "#4B5D2A", "l": "#6B7B3A", "G": "#2A2A2A"},
        side="#4B5D2A", top="#3A4A22"),
    "atm": dict(front=[
        "kkkkkkkkkkkkkkkk", "kllllllllllllllk", "klwwwwwwwwwwwwlk", "klLLLLLLLLLLLLlk", "klLkkkkkkkkkkLlk", "klLkccccccccckLk",
        "klLkcwwcccwwckLk", "klLkccccccccckLk", "klLkkkkkkkkkkLlk", "klLLLLLLLLLLLLlk", "klLgkgkgkgkgLLlk", "klLgkgkgkgkgLLlk",
        "klLLLLkkkkLLLLlk", "klLLLLLLLLLLLLlk", "kllllllllllllllk", "kkkkkkkkkkkkkkkk"], pal={"l": "#2E8B57", "L": "#1E6A40"},
        side="#2E8B57", top="#1E6A40"),
    "generator": dict(front=[
        "kkkkkkkkkkkkkkkk", "kyyyyyyyyyyyyyyk", "kyGGGGGGGGGGGGyk", "kyGkkkkkkkkkkGyk", "kyGkgkgkgkgkkGyk", "kyGkkkkkkkkkkGyk",
        "kyGkgkgkgkgkkGyk", "kyGkkkkkkkkkkGyk", "kyGGGGGGGGGGGGyk", "kyGrGGGGlGGGGGyk", "kyGGGGGGGGGGGGyk", "kyyyyyyyyyyyyyyk",
        "kkkkkkkkkkkkkkkk", "kGk..........kGk", "kkk..........kkk", "................"], pal={"G": "#3A3F48"}, side="#E8B020", top="#3A3F48"),
    "vault_door": dict(front=[
        "kkkkkkkkkkkkkkkk", "kgggggggggggggGk", "kgGGGGGGGGGGGgGk", "kgGgggggggggGgGk", "kgGgggkkkgggGgGk", "kgGggkgggkggGgGk",
        "kgGgkgggggkgGgGk", "kgGgkggyggkgGgGk", "kgGgkgggggkgGgGk", "kgGggkgggkggGgGk", "kgGgggkkkgggGgGk", "kgGgggggggggGgGk",
        "kgGGGGGGGGGGGgGk", "kgggggggggggggGk", "kGGGGGGGGGGGGGGk", "kkkkkkkkkkkkkkkk"], side="#7A8088", top="#5A6068"),
    "boss_gate": dict(front=[
        "kkkkkkkkkkkkkkkk", "kRRRRRRRRRRRRRRk", "kRrrrrrrrrrrrrRk", "kRrrrkkkkkkrrrRk", "kRrrkwwwwwwkrrRk", "kRrrkwkwwkwkrrRk",
        "kRrrkwwwwwwkrrRk", "kRrrrkwkkwkrrrRk", "kRrrrrkkkkrrrrRk", "kRrrrrrrrrrrrrRk", "kRryryryryryrrRk", "kRrrrrrrrrrrrrRk",
        "kRRRRRRRRRRRRRRk", "kRRRRRRRRRRRRRRk", "kRRRRRRRRRRRRRRk", "kkkkkkkkkkkkkkkk"], side="#5A1010", top="#3A0A0A"),
    "mailbox": dict(front=[
        "................", "...kkkkkkkkkk...", "..kbbbbbbbbbbk..", "..kbkkkkkkkkbk..", "..kbkwwwwwwkbk..", "..kbkkkkkkkkbk..",
        "..kbbbbbbbbbbk..", "..kbbbyybbbbbk..", "..kbbyBByybbbk..", "..kbbbyybbbbbk..", "..kbbbbbbbbbbk..", "..kkkkkkkkkkkk..",
        "......kGGk......", "......kGGk......", "......kGGk......", "................"], pal={"G": "#3A3A3A"}, side="#3A78D8", top="#1E3F8A"),
}

def blocks():
    os.makedirs(BT, exist_ok=True)
    keep = set()
    for name, spec in BLOCKS.items():
        block_sprite(name + "_front", spec["front"], spec.get("pal"))
        noise_tex(name + "_side", spec["side"], seed=zlib.crc32(name.encode()) & 255, border="#1B1B1F")
        noise_tex(name + "_top", spec["top"], seed=(zlib.crc32(name.encode()) >> 3) & 255, border="#1B1B1F")
        keep |= {name + "_front.png", name + "_side.png", name + "_top.png"}
        wjson(os.path.join(A, f"models/block/{name}.json"), {
            "parent": "minecraft:block/orientable",
            "textures": {"top": f"socialrating:block/{name}_top", "front": f"socialrating:block/{name}_front", "side": f"socialrating:block/{name}_side"}})
        wjson(os.path.join(A, f"blockstates/{name}.json"), {"variants": {
            "facing=north": {"model": f"socialrating:block/{name}"},
            "facing=east": {"model": f"socialrating:block/{name}", "y": 90},
            "facing=south": {"model": f"socialrating:block/{name}", "y": 180},
            "facing=west": {"model": f"socialrating:block/{name}", "y": 270}}})
        wjson(os.path.join(A, f"models/item/{name}.json"), {"parent": f"socialrating:block/{name}"})
    for f in os.listdir(BT):
        if f not in keep: os.remove(os.path.join(BT, f))

# ============================================================ entity textures
ET = os.path.join(A, "textures/entity")

def box_net(img, u, v, w, h, d, top, side, bottom=None, front=None):
    """Paint the UV net of a cuboid (w,h,d) with simple shading."""
    dr = ImageDraw.Draw(img)
    def rect(x, y, ww, hh, c):
        if ww > 0 and hh > 0: dr.rectangle([x, y, x + ww - 1, y + hh - 1], fill=(*hexc(c), 255))
    rect(u + d, v, w, d, top)
    rect(u + d + w, v, w, d, bottom or side)
    rect(u, v + d, d, h, side)
    rect(u + d, v + d, w, h, front or side)
    rect(u + d + w, v + d, d, h, side)
    rect(u + 2 * d + w, v + d, w, h, side)

def entities():
    os.makedirs(ET, exist_ok=True)
    for f in os.listdir(ET):
        p = os.path.join(ET, f)
        if os.path.isfile(p): os.remove(p)
    for name, body, wing, accent in (("shahed", "#9AA0A0", "#7E8484", "#2A2A2A"), ("shahed_mother", "#3A3A3E", "#2A2A2E", "#C01818")):
        img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        box_net(img, 0, 0, 4, 4, 20, body, body, front=body)
        box_net(img, 48, 0, 3, 3, 3, accent, accent)
        box_net(img, 52, 6, 3, 3, 2, "#3A3A3A", "#3A3A3A")
        box_net(img, 0, 24, 12, 1, 8, wing, wing)
        box_net(img, 0, 34, 6, 1, 6, wing, wing)
        box_net(img, 40, 24, 1, 6, 5, accent, accent)
        box_net(img, 24, 34, 10, 1, 1, "#111111", "#111111")
        box_net(img, 48, 6, 1, 10, 1, "#111111", "#111111")
        # panel lines / markings on wings
        dr = ImageDraw.Draw(img)
        for x in range(8, 20, 4): dr.line([x, 24, x, 31], fill=(*hexc("#5A6060"), 255))
        if name == "shahed_mother":
            for x in range(2, 40, 6): dr.point([x, 30], fill=(255, 60, 60, 255))
        img.save(os.path.join(ET, name + ".png"))
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    box_net(img, 0, 0, 4, 24, 4, "#5A5E58", "#6A6E66")
    box_net(img, 16, 0, 3, 4, 3, "#2A2A2A", "#3A3A3A")
    box_net(img, 16, 8, 8, 4, 1, "#3A3E38", "#3A3E38")
    box_net(img, 16, 14, 1, 4, 8, "#3A3E38", "#3A3E38")
    dr = ImageDraw.Draw(img)
    for y in (8, 9, 18, 19): dr.line([0, y, 15, y], fill=(*hexc("#C01818"), 255))
    img.save(os.path.join(ET, "missile.png"))
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    box_net(img, 0, 0, 2, 10, 10, "#1A1A1A", "#1A1A1A", front="#2A2A2A")
    dr = ImageDraw.Draw(img)
    dr.rectangle([0, 10, 23, 19], fill=(26, 26, 26, 255))
    for (u, v) in ((2, 12), (14, 12)): dr.rectangle([u + 2, v + 2, u + 5, v + 5], fill=(170, 170, 170, 255))
    box_net(img, 0, 20, 2, 2, 14, "#1E5AA8", "#1E5AA8")
    box_net(img, 0, 36, 2, 2, 12, "#FFD400", "#FFD400")
    box_net(img, 32, 0, 2, 9, 2, "#1E5AA8", "#1E5AA8")
    box_net(img, 40, 0, 2, 13, 2, "#C0C0C0", "#A0A0A0")
    box_net(img, 48, 0, 2, 5, 2, "#1E5AA8", "#1E5AA8")
    box_net(img, 32, 20, 5, 2, 6, "#4A2A1A", "#3A1A0A")
    box_net(img, 32, 30, 12, 2, 2, "#2A2A2A", "#2A2A2A")
    box_net(img, 28, 36, 6, 4, 4, "#C8945A", "#A87440")
    img.save(os.path.join(ET, "president_bike.png"))
    taxi_texture()

def taxi_texture():
    for args in (("taxi", "#F2C200", "#C89A00", "checker", ("#FFE680", "#1A1A1A")),
                 ("police", "#F0F2F4", "#B8C0C8", "#1E5AA8", ("#2060FF", "#FF2020")),
                 ("police_b", "#F0F2F4", "#B8C0C8", "#1E5AA8", ("#FF2020", "#2060FF")),
                 ("ambulance", "#F4F4F0", "#C0C0B8", "#D02020", ("#FF2020", "#2060FF")),
                 ("ambulance_b", "#F4F4F0", "#C0C0B8", "#D02020", ("#2060FF", "#FF2020")),
                 ("post", "#D8202A", "#9A1018", "#F4F4F4", None),
                 ("black", "#1C1C22", "#0C0C10", "#9AA0A8", None),
                 ("zhiguli", "#7A1E2A", "#561018", "#C0C4C8", None)):
        car_texture(*args)

def car_texture(name, body, dark, stripe, sign):
    """256x128 UV for Models.TaxiModel."""
    img = Image.new("RGBA", (256, 128), (0, 0, 0, 0))
    dr = ImageDraw.Draw(img)
    K, W, G, GL = "#1A1A1A", "#F4F4F4", "#2C4A6A", "#6A8AAA"
    def rect(x, y, w, h, c):
        if w > 0 and h > 0: dr.rectangle([x, y, x + w - 1, y + h - 1], fill=(*hexc(c), 255))
    # body 22x8x44 at (0,0)
    w, h, d = 22, 8, 44
    box_net(img, 0, 0, w, h, d, body, body, bottom=K)
    for side_u in (0, d + w):
        if stripe == "checker":
            for i in range(0, d, 2):
                a, b = (K, W) if (i // 2) % 2 == 0 else (W, K)
                rect(side_u + i, d + 1, 1, 1, a); rect(side_u + i + 1, d + 1, 1, 1, b)
                rect(side_u + i, d + 2, 1, 1, b); rect(side_u + i + 1, d + 2, 1, 1, a)
        else:
            rect(side_u, d + 2, d, 2, stripe)
        if name == "ambulance" or name == "ambulance_b":
            rect(side_u + 19, d + 1, 6, 2, "#D02020"); rect(side_u + 21, d, 2, 6, "#D02020")
        rect(side_u, d + h - 1, d, 1, dark)
        for x in (12, 26):
            rect(side_u + x, d + 4, 1, 3, dark)
            rect(side_u + x + 3, d + 5, 2, 1, K)
    rect(d, d, w, h, body)
    rect(d + 6, d + 3, 10, 3, K)
    rect(d + 1, d + 2, 4, 2, W); rect(d + w - 5, d + 2, 4, 2, W)
    rect(d + 1, d + 6, w - 2, 1, dark)
    bu = 2 * d + w
    rect(bu + 1, d + 2, 4, 2, "#D02020"); rect(bu + w - 5, d + 2, 4, 2, "#D02020")
    rect(bu + 8, d + 4, 6, 2, W)
    rect(d + 9, 0, 4, 14, dark)
    # cabin 20x11x24 at (0,56)
    u, v, w, h, d = 0, 56, 20, 11, 24
    box_net(img, u, v, w, h, d, body, body, bottom=K)
    for su in (u, u + d + w):
        rect(su + 2, v + d + 2, 9, 6, G); rect(su + 13, v + d + 2, 9, 6, G)
        rect(su + 3, v + d + 3, 2, 1, GL); rect(su + 14, v + d + 3, 2, 1, GL)
    rect(u + d + 1, v + d + 1, w - 2, 8, G)
    rect(u + d + 3, v + d + 2, 3, 1, GL)
    rect(u + 2 * d + w + 2, v + d + 2, w - 4, 6, G)
    if name.startswith("post"):
        rect(u + d + 4, v + 6, 12, 10, W)     # roof logo square
    # roof sign / light bar 8x2x4 at (96,56)
    if sign:
        a, b = sign
        if stripe == "checker":
            box_net(img, 96, 56, 8, 2, 4, a, a)
            for i in range(0, 8, 2):
                for off in (4, 2 * 4 + 8):
                    rect(96 + off + i, 60, 1, 1, b); rect(96 + off + i + 1, 61, 1, 1, b)
        else:
            dr.rectangle([96, 56, 96 + 2 * (8 + 4) - 1, 56 + 4 + 2 - 1], fill=(*hexc(a), 255))
            # second half of every face in the other colour
            for (fx, fy, fw, fh) in ((100, 56, 8, 4), (108, 56, 8, 4), (96, 60, 4, 2), (100, 60, 8, 2), (108, 60, 4, 2), (112, 60, 8, 2)):
                rect(fx + fw // 2, fy, fw - fw // 2, fh, b)
    # bumpers + wheels
    box_net(img, 136, 0, 23, 3, 1, "#3A3A3A", "#3A3A3A")
    box_net(img, 136, 8, 23, 3, 1, "#3A3A3A", "#3A3A3A")
    box_net(img, 136, 16, 3, 7, 7, "#151515", "#151515")
    for su in (136, 136 + 7 + 3):
        rect(su + 2, 16 + 7 + 2, 3, 3, "#A0A0A0"); rect(su + 3, 16 + 7 + 3, 1, 1, "#606060")
    img.save(os.path.join(ET, "car_" + name + ".png"))

# ============================================================ item models
HANDHELD = {"baseball_bat", "sapper_shovel", "tax_hammer", "golden_knuckles", "rudder_288", "cyber_battery", "jackhammer",
            "seal_stamp", "president_mace", "cossack_saber", "granny_slipper", "slap_glove", "megaphone", "police_baton"}

def item_models():
    md = os.path.join(A, "models/item")
    os.makedirs(md, exist_ok=True)
    for f in os.listdir(md):
        if f[:-5] not in BLOCKS: os.remove(os.path.join(md, f))
    for f in os.listdir(os.path.join(A, "textures/item")):
        n = f[:-4]
        wjson(os.path.join(md, n + ".json"), {"parent": "minecraft:item/handheld" if n in HANDHELD else "minecraft:item/generated",
                                              "textures": {"layer0": f"socialrating:item/{n}"}})

# ============================================================ lang
NAMES = {
    "smartphone": "Смартфон «Дія»", "metro_token": "Жетон метро", "train_ticket": "Квиток «Перемишль — Київ»", "passport": "ID-паспорт",
    "draft_exemption": "Бронь від мобілізації", "fake_passport": "Підробний паспорт", "bribe": "Пачка «подяк»", "flipper_zero": "Фліппер-Зеро",
    "powerbank": "Павербанк", "megaphone": "Мегафон", "parcel": "Посилка Нової Пошти", "delivery_parcel": "Посилка клієнта",
    "keycard_metro2": "Ключ-карта «Метро-2»", "casino_vip": "VIP-картка казино", "tec_pass": "Перепустка ТЕЦ-5", "evidence": "Компромат",
    "suspicious_usb": "Підозріла флешка", "bandura": "Бандура", "lucky_hrivnia": "Щаслива гривня", "president_bike": "Велосипед «Слуга Народу»",
    "shawarma": "Шаурма від Ашота", "borscht": "Борщ з пампушками", "varenyky": "Вареники", "kyiv_cake": "Київський торт", "salo": "Сало з часником",
    "pampushky": "Пампушки", "sunflower_seeds": "Насіння", "uz_tea": "Чай Укрзалізниці", "coffee": "Кава", "energy_drink": "Енергетик «Нон-Стоп»",
    "compote": "Бабусин компот", "kvas": "Квас", "baseball_bat": "Бита", "sapper_shovel": "Саперна лопатка", "tax_hammer": "Податковий молот",
    "golden_knuckles": "Золотий кастет", "rudder_288": "Кермо 288-ї", "cyber_battery": "Кібер-батарея", "jackhammer": "Відбійний молоток",
    "seal_stamp": "Печатка «ВІДМОВЛЕНО»", "president_mace": "Гетьманська булава", "cossack_saber": "Козацька шабля", "granny_slipper": "Бабусин тапок",
    "slap_glove": "Лапа ляпаса", "borscht_grenade": "Борщ-граната", "first_aid": "Аптечка", "gold_chain": "Золотий ланцюг", "nokia_3310": "Nokia 3310",
    "jbl_speaker": "Колонка JBL", "shahed_core": "Серцевина Матки Шахедів", "taxi_keys": "Ключі від таксі «Ланос»", "police_keys": "Ключі від поліцейського «Пріуса»", "ambulance_keys": "Ключі від швидкої", "post_keys": "Ключі від бусу «Нової Пошти»", "black_keys": "Ключі від чорного «Бумера»", "zhiguli_keys": "Ключі від «Жигулів»", "police_baton": "Гумова кийка",
}
SETS = {"atb": "АТБ-Тактікал", "builder": "Будівельника", "vyshyvanka": "Вишиванка", "pixel": "«Піксель» ММ-14", "oligarch": "Олігарха", "cossack": "Кібер-Козака"}
PIECES = {"helmet": "Шолом", "chestplate": "Куртка", "leggings": "Штани", "boots": "Черевики"}
PIECES_ALT = {"vyshyvanka": {"helmet": "Віночок", "chestplate": "Вишиванка", "leggings": "Шаровари", "boots": "Чоботи"},
              "oligarch": {"helmet": "Корона", "chestplate": "Піджак", "leggings": "Штани", "boots": "Туфлі"}}
BLOCK_NAMES = {"slot_machine": "Ігровий автомат «777»", "metro_turnstile": "Турнікет метро", "air_defense": "Турель ППО", "atm": "Банкомат ПриватБанку",
               "generator": "Генератор", "vault_door": "Сейф", "boss_gate": "Двері боса", "mailbox": "Поштова скринька"}
ENT = {"city_npc": "Киянин", "thug": "Хуліган", "boss": "Бос", "shahed": "Шахед-136", "missile": "Ракета", "president_bike": "Велосипед «Слуга Народу»", "taxi": "Автомобіль"}

def lang():
    L = {"generator.socialrating.city": "Місто (Social Rating 3000)", "biome.socialrating.city": "Київ",
         "key.socialrating.phone": "Смартфон «Дія»", "key.socialrating.journal": "Журнал квестів", "key.socialrating.map": "Карта міста", "category.socialrating": "Social Rating 3000"}
    for k, v in NAMES.items(): L[f"item.socialrating.{k}"] = v
    for s, t in SETS.items():
        for p, pn in PIECES.items():
            nm = PIECES_ALT.get(s, {}).get(p, pn)
            L[f"item.socialrating.{s}_{p}"] = f"{nm} ({t})" if s not in PIECES_ALT else nm + (" олігарха" if s == "oligarch" else "")
    for k, v in BLOCK_NAMES.items(): L[f"block.socialrating.{k}"] = v
    for k, v in ENT.items(): L[f"entity.socialrating.{k}"] = v
    for code in ("uk_ua", "ru_ru", "en_us"):
        wjson(os.path.join(A, f"lang/{code}.json"), L)

# ============================================================ loot tables, sounds, icon
def loot():
    def table(entries, rolls=(3, 6)):
        return {"type": "minecraft:chest", "pools": [{"rolls": {"type": "minecraft:uniform", "min": rolls[0], "max": rolls[1]},
                "entries": [{"type": "minecraft:item", "name": n, "weight": w,
                             **({"functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": c[0], "max": c[1]}}]} if c else {})}
                            for (n, w, c) in entries]}]}
    T = {
        "factory": [("minecraft:iron_ingot", 10, (1, 4)), ("minecraft:coal", 10, (2, 8)), ("socialrating:first_aid", 3, None), ("socialrating:energy_drink", 5, (1, 2)),
                    ("socialrating:sapper_shovel", 1, None), ("minecraft:redstone", 4, (2, 6))],
        "garage": [("socialrating:nokia_3310", 4, None), ("minecraft:iron_ingot", 6, (1, 3)), ("socialrating:kvas", 6, (1, 3)), ("socialrating:salo", 5, (1, 2)),
                   ("socialrating:baseball_bat", 2, None), ("minecraft:string", 5, (1, 3))],
        "bank_vault": [("minecraft:gold_ingot", 10, (2, 6)), ("minecraft:emerald", 8, (2, 5)), ("socialrating:gold_chain", 6, (1, 2)), ("minecraft:diamond", 3, (1, 2)),
                       ("socialrating:bribe", 5, (1, 2))],
        "black_market": [("socialrating:fake_passport", 3, None), ("socialrating:suspicious_usb", 4, None), ("socialrating:bribe", 4, None),
                         ("socialrating:borscht_grenade", 5, (1, 3)), ("socialrating:jbl_speaker", 2, None)],
        "military": [("minecraft:arrow", 10, (8, 24)), ("socialrating:first_aid", 6, (1, 3)), ("socialrating:energy_drink", 5, (1, 2)),
                     ("socialrating:sapper_shovel", 2, None), ("minecraft:bow", 2, None)],
        "home_start": [("socialrating:borscht", 5, (1, 2)), ("socialrating:compote", 5, (1, 2)), ("socialrating:first_aid", 4, (1, 2)),
                       ("minecraft:oak_planks", 6, (8, 24)), ("minecraft:torch", 5, (4, 12))],
    }
    for k, v in T.items():
        wjson(os.path.join(D, f"loot_table/chests/{k}.json"), table(v))

def sounds():
    wjson(os.path.join(A, "sounds.json"), {
        "kolomoysky_coffee": {"subtitle": "Кофе будешь пить?", "sounds": ["socialrating:kolomoysky/coffee"]},
        "kolomoysky_deal": {"subtitle": "Коломойський", "sounds": ["socialrating:kolomoysky/deal"]},
        "kolomoysky_angry": {"subtitle": "Коломойський", "sounds": ["socialrating:kolomoysky/angry"]},
        "kolomoysky_idle": {"subtitle": "Коломойський", "sounds": ["socialrating:kolomoysky/idle"]},
        "sluga_naroda_theme": {"subtitle": "♪ Слуга Народу ♪", "sounds": [{"name": "socialrating:music/sluga_naroda", "stream": True}]},
    })

def icon():
    img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    dr = ImageDraw.Draw(img)
    dr.rounded_rectangle([4, 4, 123, 123], 22, fill=(20, 26, 32, 255))
    dr.rectangle([16, 16, 111, 63], fill=(30, 90, 168, 255))
    dr.rectangle([16, 64, 111, 111], fill=(255, 212, 0, 255))
    phone = Image.open(os.path.join(A, "textures/item/smartphone.png")).resize((80, 80), Image.NEAREST)
    img.alpha_composite(phone, (24, 24))
    img.save(os.path.join(A, "icon.png"))

if __name__ == "__main__":
    blocks(); entities(); item_models(); lang(); loot(); sounds(); icon()
    print("assets ok")
