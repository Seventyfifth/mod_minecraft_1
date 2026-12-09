"""16x16 item icons drawn as ASCII pixel art (+ templated armour icons)."""
import os
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/socialrating/textures/item")

BASE = {".": None, "k": "#1B1B1F", "w": "#F4F4F4", "g": "#9AA0A6", "G": "#5A6068", "y": "#FFD34E", "Y": "#C89A20",
        "r": "#D83A3A", "R": "#8E1E1E", "b": "#3A78D8", "B": "#1E3F8A", "s": "#E8B896", "S": "#B88060", "o": "#FF8A1A",
        "n": "#8A5A30", "N": "#5A3A1A", "l": "#7CC850", "L": "#3E7A2A", "p": "#C060C0", "c": "#55D6FF", "C": "#2A8AB0"}

def sprite(name, rows, pal=None):
    p = dict(BASE)
    p.update(pal or {})
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        row = row.ljust(16, ".")
        for x, ch in enumerate(row[:16]):
            c = p.get(ch)
            if c:
                h = c.lstrip("#")
                img.putpixel((x, y), (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255))
    img.save(os.path.join(OUT, name + ".png"))

S = {}

S["smartphone"] = ([
    "....kkkkkkkk....",
    "...kGGGGGGGGk...",
    "...kGkkkkkkGk...",
    "...kGkwwwwkGk...",
    "...kGkwkkwkGk...",
    "...kGkwwwwkGk...",
    "...kGkwkkwkGk...",
    "...kGkkkkkkGk...",
    "...kGkbbybkGk...",
    "...kGkbyybkGk...",
    "...kGkbbbbkGk...",
    "...kGkkkkkkGk...",
    "...kGGGGGGGGk...",
    "...kGGGkkGGGk...",
    "....kkkkkkkk....",
    "................"], {"G": "#2A2E34"})
S["metro_token"] = ([
    "................", "................", ".....kkkkkk.....", "....kbbbbbbk....", "...kbccccccbk...", "...kbckkkkcbk...",
    "...kbcwkkwcbk...", "...kbcwwwwcbk...", "...kbcwkkwcbk...", "...kbckkkkcbk...", "...kbccccccbk...", "....kbbbbbbk....",
    ".....kkkkkk.....", "................", "................", "................"])
S["train_ticket"] = ([
    "................", "................", "................", "..kkkkkkkkkkkk..", "..kwwwwwwwwwwk..", "..kwBBBwwyyywk..",
    "..kwwwwwwwwwwk..", "..kwgggggggwwk..", "..kwgggggwwwwk..", "..kwwwwwwwwwwk..", "..kwgkgkgkgkwk..", "..kkkkkkkkkkkk..",
    "................", "................", "................", "................"])
S["passport"] = ([
    "................", "...kkkkkkkkkk...", "...kBBBBBBBBk...", "...kBBByyBBBk...", "...kBByBByBBk...", "...kBByyyyBBk...",
    "...kBBByyBBBk...", "...kBBBBBBBBk...", "...kByyyyyyBk...", "...kBBBBBBBBk...", "...kByyyyyBBk...", "...kBBBBBBBBk...",
    "...kBBBBBBBBk...", "...kkkkkkkkkk...", "................", "................"], {"B": "#1E3A6A"})
S["draft_exemption"] = ([
    "................", "...kkkkkkkkk....", "...kwwwwwwwkk...", "...kwgggggwwk...", "...kwwwwwwwwk...", "...kwgggggggk...",
    "...kwwwwwwwwk...", "...kwgggggggk...", "...kwwwwwwwwk...", "...kwggggwwwk...", "...kwwwwwrrwk...", "...kwwwwrRRrk...",
    "...kwwwwwrrwk...", "...kkkkkkkkkk...", "................", "................"])
S["fake_passport"] = ([
    "................", "...kkkkkkkkkk...", "...kppppppppk...", "...kppyyyyppk...", "...kpypppyppk...", "...kppyyyyppk...",
    "...kpppppppPk...", "...kpyyyyyyPk...", "...kppppppPPk...", "...kpyyyyyPPk...", "...kpppppPPPk...", "...kkkkkkkkkk...",
    "................", "................", "................", "................"], {"p": "#7A2A3A", "P": "#4A1A2A"})
S["bribe"] = ([
    "................", "................", "................", "..kkkkkkkkkkkk..", "..kllllllllllk..", "..kLkkkkkkkkLk..",
    "..kLkllyyllkLk..", "..kLkllyyllkLk..", "..kLkkkkkkkkLk..", "..kllllllllllk..", "..kLLLLLLLLLLk..", "..kllllllllllk..",
    "..kkkkkkkkkkkk..", "................", "................", "................"], {"l": "#88C87A", "L": "#4A8A4A"})
S["flipper_zero"] = ([
    "................", "................", "..kkkkkkkkkkkk..", ".kooooooooooook.", ".kowwwwwwwkoook.", ".kowkkwkkwkokok.",
    ".kowwwwwwwkoook.", ".kowwkkwwwkokok.", ".kowwwwwwwkoook.", ".kooooooooooook.", "..kkkkkkkkkkkk..", "................",
    "................", "................", "................", "................"])
S["powerbank"] = ([
    "................", "....kkkkkkkk....", "....kGGGGGGk....", "....kGkkkkGk....", "....kGlllkGk....", "....kGlllkGk....",
    "....kGllkkGk....", "....kGlkkkGk....", "....kGkkkkGk....", "....kGGGGGGk....", "....kGGccGGk....", "....kGGGGGGk....",
    "....kkkkkkkk....", ".....k..k.......", "................", "................"], {"G": "#3A3F48"})
S["megaphone"] = ([
    "................", "..........kk....", ".........kwwk...", "........kwwwk...", "....kkkkwwwwk...", "...kwwwwrwwwk...",
    "...kwwwwrwwwk...", "....kkkkwwwwk...", "......kk.kwwk...", "......kk..kk....", "......kk........", ".....kkkk.......",
    "................", "................", "................", "................"])
S["parcel"] = ([
    "................", "................", "....kkkkkkkk....", "...knnnnnnnnk...", "..knnnnrrnnnnk..", "..kkkkkkkkkkkk..",
    "..kNnnnrrnnnNk..", "..kNnnnrrnnnNk..", "..kNnwwwwnnnNk..", "..kNnwkkwnnnNk..", "..kNnwwwwnnnNk..", "..kNnnnrrnnnNk..",
    "..kkkkkkkkkkkk..", "................", "................", "................"], {"n": "#C8945A", "N": "#9A6A3A"})
S["delivery_parcel"] = ([
    "................", "................", "....kkkkkkkk....", "...knnnnnnnnk...", "..knnnnnnnnnnk..", "..kkkkkkkkkkkk..",
    "..kNnrrrrrrnNk..", "..kNnrwwwwrnNk..", "..kNnrrrrrrnNk..", "..kNnnnnnnnnNk..", "..kNnnnnnnnnNk..", "..kNNNNNNNNNNk..",
    "..kkkkkkkkkkkk..", "................", "................", "................"], {"n": "#C8945A", "N": "#9A6A3A"})
S["keycard_metro2"] = ([
    "................", "................", "................", "..kkkkkkkkkkkk..", "..kRRRRRRRRRRk..", "..kRwwRRRRRRRk..",
    "..kRwwRyyyyyRk..", "..kRRRRRRRRRRk..", "..kkkkkkkkkkkk..", "..kGGGGGGGGGGk..", "..kGRRGGGGGGGk..", "..kkkkkkkkkkkk..",
    "................", "................", "................", "................"], {"G": "#2A2A2A"})
S["casino_vip"] = ([
    "................", "................", "................", "..kkkkkkkkkkkk..", "..kpppppppppPk..", "..kpyyypypypPk..",
    "..kpypyppypyPk..", "..kpyyyppypyPk..", "..kpppppppppPk..", "..kpyyyyyyypPk..", "..kPPPPPPPPPPk..", "..kkkkkkkkkkkk..",
    "................", "................", "................", "................"], {"p": "#1A1A1A", "P": "#000000"})
S["tec_pass"] = ([
    "................", "................", "................", "..kkkkkkkkkkkk..", "..kwwwwwwwwwwk..", "..kwccwwyyywwk..",
    "..kwccwwwwwwwk..", "..kwccwwgggwwk..", "..kwwwwwwwwwwk..", "..koooooooooook.", "..kkkkkkkkkkkk..", "................",
    "................", "................", "................", "................"])
S["evidence"] = ([
    "................", "..kkkkk.........", "..kyyyykkkkkkk..", "..kyyyyyyyyyyk..", "..kYYYYYYYYYYk..", "..kYwwwwwwwwYk..",
    "..kYwggggggwYk..", "..kYwwwwwwwwYk..", "..kYwggggggwYk..", "..kYwwwwwrrwYk..", "..kYwwwwwrrwYk..", "..kYYYYYYYYYYk..",
    "..kkkkkkkkkkkk..", "................", "................", "................"], {"y": "#E8C060", "Y": "#C8A040"})
S["suspicious_usb"] = ([
    "................", "................", "................", "................", "..kkkkkkkk......", ".kRRRRRRRRkkkk..",
    ".kRwRwRRRRkggk..", ".kRRRRRRRRkgkk..", ".kRRRRRRRRkggk..", ".kRRRRRRRRkkkk..", "..kkkkkkkk......", "................",
    "................", "................", "................", "................"])
S["bandura"] = ([
    "................", "........kk......", ".......knnk.....", ".......knnk.....", "......knwwnk....", ".....knwwwwnk...",
    "....knwwkwwwnk..", "...knwwkkkwwwnk.", "...knwwwkwwwwnk.", "...knwwwwwwwwnk.", "...knnwwwwwwnnk.", "....knnnwwnnnk..",
    ".....knnnnnnk...", "......kkkkkk....", "................", "................"], {"n": "#9A5A2A", "w": "#E8C890"})
S["lucky_hrivnia"] = ([
    "................", "................", ".....kkkkkk.....", "....kyyyyyyk....", "...kyYYYYYYyk...", "...kyYyykyYyk...",
    "...kyYykkkYyk...", "...kyYyykyYyk...", "...kyYyykyYyk...", "...kyYYYYYYyk...", "....kyyyyyyk....", ".....kkkkkk.....",
    "................", "................", "................", "................"])
S["president_bike"] = ([
    "................", "................", "................", "........kk......", ".......kwk......", "...kkk..k...kk..",
    "......kbbbbbk...", ".....kb.k.bk....", "..kkkkbkkkkkkk..", ".kk.kkbk.kkk.kk.", ".k...k.k.k...k..", ".k..kk..kk...k..",
    ".k...k...k...k..", ".kk.kk...kk.kk..", "..kkk.....kkk...", "................"])
S["taxi_keys"] = ([
    "................", "................", "....kkkk........", "...kyyyyk.......", "..kyYkkYyk......", "..kyk..kyk......",
    "..kyYkkYyk......", "...kyyyyk.......", "....kggk........", ".....kgk........", ".....kgkk.......", ".....kgggk......",
    ".....kgkk.......", ".....kggk.......", "......kk........", "................"])
for _k, _c in (("police_keys", "#3A78D8"), ("ambulance_keys", "#E8E8E8"), ("post_keys", "#D83A3A"), ("black_keys", "#5A5E66"), ("zhiguli_keys", "#9A3040")):
    S[_k] = (S["taxi_keys"][0] if isinstance(S["taxi_keys"], tuple) else S["taxi_keys"], {"y": _c, "Y": "#1B1B1F"})
S["police_baton"] = ([
    "................", "................", "............kk..", "...........kGGk.", "..........kGgGk.", ".........kGgGk..",
    "........kGgGk...", ".......kGgGk....", "......kGgGk.....", ".....kGgGk......", "....kkGgGk......", "...kGkkGk.......",
    "..kGk..kk.......", "..kkk...........", "................", "................"], {"g": "#3A3A40", "G": "#1A1A1E"})
S["shawarma"] = ([
    "................", "................", "...........kk...", "..........kwwk..", ".........kwlrk..", "........kwlrwk..",
    ".......kwrnlwk..", "......kwnlrwk...", ".....kwlnrwk....", "....kwrlnwk.....", "...kwnrlwk......", "..kwwwwwk.......",
    "..kwwwwk........", "...kkkk.........", "................", "................"], {"w": "#F0E0B0", "n": "#B07040"})
S["borscht"] = ([
    "................", "................", "................", ".......ww.......", "..kkkkkwwkkkkk..", ".kRrrrrrrrrrrRk.",
    ".kRrrlrrrrrlrRk.", ".kkRRRRRRRRRRkk.", "..kwwwbwwbwwwk..", "..kwbwwwwwwbwk..", "...kwwwbbwwwk...", "....kkkkkkkk....",
    "................", "................", "................", "................"], {"r": "#B81A2A", "R": "#7A0F1A"})
S["varenyky"] = ([
    "................", "................", "................", "................", "...kkk....kkk...", "..kwwwk..kwwwk..",
    ".kwwwwwkkwwwwwk.", ".kwwwwwwwwwwwwk.", "..kgkkwkgkkwgk..", "...kkkkkkkkkk...", ".kbbbbbbbbbbbbk.", "..kkkkkkkkkkkk..",
    "................", "................", "................", "................"], {"w": "#F4EEDC", "g": "#C8C0A8"})
S["kyiv_cake"] = ([
    "................", "................", "................", "....kkkkkkkk....", "...klrlrlrlrk...", "..kwwwwwwwwwwk..",
    "..knnnnnnnnnnk..", "..kwwwwwwwwwwk..", "..knnnnnnnnnnk..", "..kNNNNNNNNNNk..", "...kkkkkkkkkk...", "................",
    "................", "................", "................", "................"], {"w": "#F4E8C8", "n": "#B07040", "N": "#7A4A28"})
S["salo"] = ([
    "................", "................", "................", "................", "....kkkkkkkk....", "...kwwwwwwwwk...",
    "..kwwwwwwwwwwk..", "..kssssssssssk..", "..kwwwwwwwwwwk..", "..kNNNNNNNNNNk..", "...kkkkkkkkkk...", "................",
    "................", "................", "................", "................"], {"w": "#F4ECE0", "s": "#E0A0A0", "N": "#8A5A30"})
S["pampushky"] = ([
    "................", "................", "................", "................", "...kkk..kkk.....", "..knnnk.knnnk...",
    "..knNnkknnNnk...", "...kkkknnnnkkk..", "....knnnk.knnnk.", "....knNnk.knNnk.", ".....kkk...kkk..", "................",
    "................", "................", "................", "................"], {"n": "#C88040", "N": "#9A5A28"})
S["sunflower_seeds"] = ([
    "................", "....kkkkkkk.....", "...kyyyyyyyk....", "...kyNNNNNyk....", "...kyNkNkNyk....", "...kyNNNNNyk....",
    "...kykkkkkyk....", "...kyyyyyyyk....", "...kyBBBBByk....", "...kyyyyyyyk....", "...kkkkkkkkk....", "................",
    "................", "................", "................", "................"], {"N": "#5A3A1A"})
S["uz_tea"] = ([
    "................", "................", "......wwww......", "....kkkkkkkk....", "....kcnnnnck....", "....kcnnnnck....",
    "...kGkcnnckGk...", "...kGkcnnckGk...", "....kGkcckGk....", "....kGkcckGk....", "....kGGGGGGk....", "....kkkkkkkk....",
    "................", "................", "................", "................"], {"n": "#A0602A", "G": "#C8B060", "c": "#D8F0F8"})
S["coffee"] = ([
    "................", ".......w..w.....", "......w..w......", ".....kkkkkkkk...", "....kwwwwwwwwk..", "....kwnnnnnnwkk.",
    "....kwwwwwwwwkwk", "....kwwwwwwwwkwk", "....kwwwwwwwwkk.", ".....kwwwwwwk...", "......kkkkkk....", "................",
    "................", "................", "................", "................"], {"n": "#5A3418"})
S["energy_drink"] = ([
    "................", ".....kkkkk......", ".....kgggk......", "....kllllllk....", "....kllllllk....", "....klkkkklk....",
    "....klkyyklk....", "....klkykklk....", "....klkyyklk....", "....klkkkklk....", "....kllllllk....", "....kLLLLLLk....",
    "....kgggggggk...", ".....kkkkkk.....", "................", "................"])
S["compote"] = ([
    "................", "................", ".....kkkkkk.....", ".....kgggggk....", "....kwwwwwwk....", "....kRrRrRrk....",
    "....krRrRrRk....", "....kRrRrRrk....", "....krRrRrRk....", "....kRrRrRrk....", "....krRrRrRk....", ".....kkkkkk.....",
    "................", "................", "................", "................"], {"r": "#C02848", "R": "#8A1838"})
S["kvas"] = ([
    "................", "......kkk.......", "......kNk.......", ".....knnnk......", "....knnnnnk.....", "....knnnnnk.....",
    "....kNyyyNk.....", "....kNyrrNk.....", "....kNyyyNk.....", "....knnnnnk.....", "....knnnnnk.....", "....kNNNNNk.....",
    ".....kkkkk......", "................", "................", "................"], {"n": "#7A4A1A", "N": "#4A2A0A"})
S["baseball_bat"] = ([
    "...........kkk..", "..........knnnk.", ".........knnnNk.", "........knnnNk..", ".......knnnNk...", "......knnnNk....",
    ".....knnnNk.....", "....knnNNk......", "...knnNk........", "..kkNNk.........", ".kGkkk..........", ".kGGk...........",
    "..kk............", "................", "................", "................"], {"n": "#D8B070", "N": "#A07A40", "G": "#2A2A2A"})
S["sapper_shovel"] = ([
    "................", "..........kkk...", ".........kgggk..", "........kgggggk.", ".......kgggggk..", ".......kkgggk...",
    "......kn.kkk....", ".....knk........", "....knk.........", "...knk..........", "..knk...........", ".kNNk...........",
    "..kk............", "................", "................", "................"])
S["tax_hammer"] = ([
    "................", "....kkkkkkk.....", "...kyyyyyyyk....", "...kyYYYYYyk....", "...kyyyyyyyk....", "....kkknkkk.....",
    "......knk.......", "......knk.......", "......knk.......", "......knk.......", "......knk.......", "......kNk.......",
    "......kkk.......", "................", "................", "................"])
S["golden_knuckles"] = ([
    "................", "................", "................", "..kkkkkkkkkk....", ".kyykyykyykyk...", ".kykkykkykkyk...",
    ".kyykyykyykyk...", "..kyyyyyyyyk....", "...kYYYYYYk.....", "....kkkkkk......", "................", "................",
    "................", "................", "................", "................"])
S["rudder_288"] = ([
    "................", "....kkkkkkk.....", "...kGGGGGGGk....", "..kGk..k..kGk...", ".kGk...k...kGk..", ".kGk..kkk..kGk..",
    ".kGkkkkykkkkGk..", ".kGk..kkk..kGk..", ".kGk...k...kGk..", "..kGk..k..kGk...", "...kGGGGGGGk....", "....kkkkkkk.....",
    "................", "................", "................", "................"], {"G": "#2A2A2A"})
S["cyber_battery"] = ([
    "................", ".......kk.......", ".....kkkkkk.....", ".....kcccck.....", ".....kcyyck.....", ".....kcyycK.....",
    ".....kyycck.....", ".....kyccck.....", ".....kcycck.....", ".....kccyck.....", ".....kcccck.....", ".....kCCCCk.....",
    ".....kkkkkk.....", "................", "................", "................"], {"K": "#1B1B1F"})
S["jackhammer"] = ([
    "................", "...kkkkkkk......", "...kGGGGGk......", "....kkGkk.......", ".....kGk........", "....kyyyk.......",
    "....kyYyk.......", "....kyYyk.......", "....kyyyk.......", ".....kgk........", ".....kgk........", ".....kgk........",
    "......k.........", "................", "................", "................"], {"G": "#2A2A2A"})
S["seal_stamp"] = ([
    "................", "......kkk.......", ".....knnnk......", ".....knnnk......", "......knk.......", "......knk.......",
    "....kkkkkkk.....", "...kGGGGGGGk....", "...kkkkkkkkk....", "...kRRRRRRRk....", "...kRwRwRwRk....", "....kkkkkkk.....",
    "................", "................", "................", "................"], {"G": "#3A3A3A"})
S["president_mace"] = ([
    "...........kk...", "..........kyyk..", ".........kyYyk..", "........kyYYyk..", ".........kyyk...", "........kYkk....",
    ".......kYk......", "......kYk.......", ".....kYk........", "....kYk.........", "...kYk..........", "..kRk...........",
    "..kk............", "................", "................", "................"])
S["cossack_saber"] = ([
    "..............k.", ".............kwk", "............kwgk", "...........kwgk.", "..........kwgk..", ".........kwgk...",
    "........kwgk....", ".......kwgk.....", "......kwgk......", ".....kwgk.......", "...kkkgk........", "..kyykk.........",
    ".kRk.k..........", "kRk.............", "kk..............", "................"])
S["granny_slipper"] = ([
    "................", "................", "................", "....kkkkk.......", "...kpppppk......", "..kpwwpwppkk....",
    "..kppppppppkk...", "..kpppppppppkk..", "...kppppppppppk.", "....kPPPPPPPPPk.", ".....kkkkkkkkkk.", "................",
    "................", "................", "................", "................"], {"p": "#E07AB0", "P": "#A04878"})
S["slap_glove"] = ([
    "................", ".....k.k.k......", "....krkrkrk.....", "....krkrkrk.k...", "....krkrkrkrk...", "....krrrrrkrk...",
    "....krrrrrrrk...", "....krrrrrrk....", "....krrrrrrk....", ".....kyyyyk.....", ".....kyyyyk.....", ".....kkkkkk.....",
    "................", "................", "................", "................"])
S["borscht_grenade"] = ([
    "................", ".......l..l.....", "......lLllL.....", ".......LlL......", ".....kkkkkk.....", "....kRrrrrRk....",
    "...kRrrrrrrRk...", "...kRrwrrrrRk...", "...kRrrrrrrRk...", "...kRrrrrrrRk...", "....kRrrrrRk.....", ".....kkkkkk.....",
    "................", "................", "................", "................"], {"r": "#A01838", "R": "#6A0F25"})
S["first_aid"] = ([
    "................", "................", ".....kkkkkk.....", "...kkwwwwwwkk...", "..kwwwwwwwwwwk..", "..kwwwwrrwwwwk..",
    "..kwwwwrrwwwwk..", "..kwwrrrrrrwwk..", "..kwwrrrrrrwwk..", "..kwwwwrrwwwwk..", "..kwwwwrrwwwwk..", "..kgggggggggk...",
    "...kkkkkkkkkk...", "................", "................", "................"])
S["gold_chain"] = ([
    "................", "...kk......kk...", "..kyyk....kyyk..", "..kyk......kyk..", "..kyyk....kyyk..", "...kyk....kyk...",
    "...kyyk..kyyk...", "....kyk..kyk....", "....kyykkyyk....", ".....kyyyyk.....", "......kYYk......", "......kyyk......",
    ".......kk.......", "................", "................", "................"])
S["nokia_3310"] = ([
    "................", ".....kkkkkk.....", "....kBBBBBBk....", "....kBkkkkBk....", "....kBkllkBk....", "....kBkllkBk....",
    "....kBkkkkBk....", "....kBBggBBk....", "....kBgBBgBk....", "....kBBBBBBk....", "....kBgBgBgk....", "....kBgBgBgk....",
    "....kBBBBBBk....", ".....kkkkkk.....", "................", "................"], {"B": "#2A3A6A", "l": "#A8C890"})
S["jbl_speaker"] = ([
    "................", "................", "................", "...kkkkkkkkkk...", "..koooooooooook.", "..kokkkookkkook.",
    "..kokGkookGkook.", "..kokkkookkkook.", "..koooowwoooook.", "..koooooooooook.", "...kkkkkkkkkk...", "................",
    "................", "................", "................", "................"], {"G": "#3A3A3A"})
S["shahed_core"] = ([
    "................", ".......kk.......", "......kRRk......", ".....kRrrRk.....", "....kRryyrRk....", "...kRryyyyrRk...",
    "..kRryyccyyrRk..", "...kRryyyyrRk...", "....kRryyrRk....", ".....kRrrRk.....", "......kRRk......", ".......kk.......",
    "................", "................", "................", "................"])

# ---------------------------------------------------------------- armour icons from templates
ARMOR_T = {
    "helmet": ["................", "................", "....kkkkkkkk....", "...kaaaaaaaak...", "..kaAAAAAAAAak..", "..kaAddddddAak..",
               "..kaAd....dAak..", "..kaAd....dAak..", "..kak......kak..", "..kk........kk..", "................", "................",
               "................", "................", "................", "................"],
    "chestplate": ["................", "..kkkk....kkkk..", ".kaaaakkkkaaaak.", ".kaAAAAAAAAAAak.", ".kaAAAAAAAAAAak.", ".kkkaAAAAAAakkk.",
                   "...kaAAddAAak...", "...kaAAAAAAak...", "...kaAAddAAak...", "...kaAAAAAAak...", "...kaAAAAAAak...", "...kaaaaaaaak...",
                   "...kkkkkkkkkk...", "................", "................", "................"],
    "leggings": ["................", "...kkkkkkkkkk...", "...kaaaaaaaak...", "...kaAAAAAAak...", "...kaAAkkAAak...", "...kaAAk.kAAak..",
                 "...kaAk..kAak...", "...kaAk..kAak...", "...kaAk..kAak...", "...kaAk..kAak...", "...kaAk..kAak...", "...kdddk.kdddk..",
                 "...kkkk..kkkk...", "................", "................", "................"],
    "boots": ["................", "................", "................", "................", "................", "...kkk....kkk...",
              "...kak....kak...", "...kAk....kAk...", "...kAk....kAk...", "..kaAk...kaAk...", ".kaAAk..kaAAk...", ".kdddk..kdddk...",
              ".kkkkk..kkkkk...", "................", "................", "................"],
}
ARMOR_C = {  # a = light, A = main, d = accent
    "atb": ("#4A8AE8", "#1E5AA8", "#FFD400"), "builder": ("#FFAA4A", "#FF7A1A", "#E8F0E8"),
    "vyshyvanka": ("#FFFFFF", "#E8E4D8", "#C0392B"), "pixel": ("#8A8F5A", "#5A6B32", "#3A4424"),
    "oligarch": ("#3A3A3A", "#151515", "#FFD34E"), "cossack": ("#7A8590", "#4A5560", "#30E0FF"),
}

def main():
    os.makedirs(OUT, exist_ok=True)
    for f in os.listdir(OUT):
        os.remove(os.path.join(OUT, f))
    for name, v in S.items():
        if isinstance(v, tuple):
            sprite(name, v[0], v[1] if len(v) > 1 else None)
        else:
            sprite(name, v)
    for set_id, (a, A, d) in ARMOR_C.items():
        for piece, rows in ARMOR_T.items():
            sprite(f"{set_id}_{piece}", rows, {"a": a, "A": A, "d": d})
    print("item icons:", len(S) + len(ARMOR_C) * 4)

if __name__ == "__main__":
    main()
