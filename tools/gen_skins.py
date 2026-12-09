"""Procedural 64x64 player-format skins for every NPC, thug and boss.

Each character is a dict of clothing / face parameters. The painter shades every cube face
(top light, front base, sides a bit darker, back darker, bottom darkest) and adds subtle noise,
so skins read well in game instead of looking like flat colour blocks.
"""
import os, random, zlib
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/socialrating/textures/entity/npc")

def hexc(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))

def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)

def mix(a, b, t):
    return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3))

# ---------------------------------------------------------------- UV layout
# face boxes: name -> (x, y, w, h)
def cube(ox, oy, w, h, d):
    """Standard box net for a cuboid of size w x h x d at texture origin (ox, oy)."""
    return {
        "top": (ox + d, oy, w, d), "bottom": (ox + d + w, oy, w, d),
        "right": (ox, oy + d, d, h), "front": (ox + d, oy + d, w, h),
        "left": (ox + d + w, oy + d, d, h), "back": (ox + 2 * d + w, oy + d, w, h),
    }

def parts(slim):
    aw = 3 if slim else 4
    return {
        "head": cube(0, 0, 8, 8, 8), "hat": cube(32, 0, 8, 8, 8),
        "body": cube(16, 16, 8, 12, 4), "jacket": cube(16, 32, 8, 12, 4),
        "rarm": cube(40, 16, aw, 12, 4), "rsleeve": cube(40, 32, aw, 12, 4),
        "larm": cube(32, 48, aw, 12, 4), "lsleeve": cube(48, 48, aw, 12, 4),
        "rleg": cube(0, 16, 4, 12, 4), "rpants": cube(0, 32, 4, 12, 4),
        "lleg": cube(16, 48, 4, 12, 4), "lpants": cube(0, 48, 4, 12, 4),
    }

FACE_SHADE = {"top": 1.12, "front": 1.0, "right": 0.9, "left": 0.9, "back": 0.8, "bottom": 0.7}

class Skin:
    def __init__(self, slim=False, seed=0):
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.px = self.img.load()
        self.P = parts(slim)
        self.slim = slim
        self.rng = random.Random(seed)

    def put(self, x, y, c, a=255):
        if 0 <= x < 64 and 0 <= y < 64:
            self.px[x, y] = (c[0], c[1], c[2], a)

    def get(self, x, y):
        return self.px[x, y][:3]

    def fill(self, part, color, faces=None, noise=0.05, rows=None):
        """Paint faces of a part. rows=(from,to) limits the vertical band (0 = top row of side faces)."""
        for f, (x, y, w, h) in self.P[part].items():
            if faces and f not in faces:
                continue
            base = shade(color, FACE_SHADE[f])
            for j in range(h):
                if rows and f not in ("top", "bottom") and not (rows[0] <= j <= rows[1]):
                    continue
                if rows and f == "top" and rows[0] > 0:
                    continue
                if rows and f == "bottom" and rows[1] < h - 1:
                    continue
                for i in range(w):
                    n = 1 + (self.rng.random() - 0.5) * 2 * noise
                    self.put(x + i, y + j, shade(base, n))

    def face_rect(self, part, face):
        return self.P[part][face]

    def px_face(self, part, face, i, j, color, a=255):
        x, y, w, h = self.P[part][face]
        if 0 <= i < w and 0 <= j < h:
            self.put(x + i, y + j, color, a)

    def row(self, part, j, color, faces=("front", "right", "left", "back")):
        for f in faces:
            x, y, w, h = self.P[part][f]
            for i in range(w):
                self.put(x + i, y + j, shade(color, FACE_SHADE[f]))

    def col(self, part, face, i, j0, j1, color):
        x, y, w, h = self.P[part][face]
        for j in range(j0, j1 + 1):
            self.put(x + i, y + j, shade(color, FACE_SHADE[face]))


# ---------------------------------------------------------------- character painter

SKIN_TONES = {"light": "#E8B896", "fair": "#F1C9A5", "tan": "#C98E66", "olive": "#B98A60", "pale": "#F3D6C0"}

def paint(spec, seed):
    s = Skin(spec.get("slim", False), seed)
    skin = hexc(SKIN_TONES.get(spec.get("skin", "light"), spec.get("skin", "#E8B896")))
    hair = hexc(spec.get("hair_color", "#3B2A1E"))
    shirt = hexc(spec.get("shirt", "#DDDDDD"))
    jacket = hexc(spec["jacket"]) if spec.get("jacket") else None
    pants = hexc(spec.get("pants", "#2E3440"))
    shoes = hexc(spec.get("shoes", "#1E1E1E"))
    sleeve = hexc(spec.get("sleeve")) if spec.get("sleeve") else (jacket or shirt)

    # ---- base
    s.fill("head", skin)
    s.fill("body", shirt)
    for arm in ("rarm", "larm"):
        s.fill(arm, sleeve)
        hands = 3 if not spec.get("short_sleeves") else 7
        for j in range(12 - hands, 12):
            s.row(arm, j, skin)
        x, y, w, h = s.P[arm]["bottom"]
        for i in range(w):
            for j in range(h):
                s.put(x + i, y + j, shade(skin, 0.75))
    for leg in ("rleg", "lleg"):
        s.fill(leg, pants)
        for j in range(9, 12):
            s.row(leg, j, shoes)
        x, y, w, h = s.P[leg]["bottom"]
        for i in range(w):
            for j in range(h):
                s.put(x + i, y + j, shade(shoes, 0.6))
        if spec.get("stripes"):  # tracksuit stripes on the outer side
            stc = hexc(spec["stripes"])
            side = "right" if leg == "rleg" else "left"
            s.col(leg, side, 1, 0, 8, stc)
            s.col(leg, side, 2, 0, 8, stc)

    # ---- torso details
    style = spec.get("top", "shirt")
    fx, fy, fw, fh = s.P["body"]["front"]
    if jacket and style in ("suit", "jacket", "coat", "open"):
        for f in ("right", "left", "back", "top"):
            s.fill("body", jacket, faces=[f])
        for j in range(fh):
            for i in (0, 1, 2, 5, 6, 7):
                if style == "suit" and i in (2, 5) and j < 6:
                    continue
                s.put(fx + i, fy + j, shade(jacket, 1.0 if i in (0, 7) else 1.05))
        if style == "coat":
            for i in range(fw):
                s.put(fx + i, fy + fh - 1, shade(jacket, 0.9))
    if spec.get("tie"):
        tc = hexc(spec["tie"])
        for j in range(1, 9):
            s.put(fx + 3, fy + j, shade(tc, 1.0))
            s.put(fx + 4, fy + j, shade(tc, 0.9))
        s.put(fx + 3, fy, shade(tc, 0.8)); s.put(fx + 4, fy, shade(tc, 0.8))
    if spec.get("collar", True) and style in ("suit", "shirt"):
        s.put(fx + 2, fy, shade(shirt, 1.15)); s.put(fx + 5, fy, shade(shirt, 1.15))
    if style == "vyshyvanka":
        red, blk = hexc("#C0392B"), hexc("#1A1A1A")
        for j in range(0, 10):
            c = red if j % 2 == 0 else blk
            s.put(fx + 3, fy + j, c); s.put(fx + 4, fy + j, c if j % 3 else red)
        for i in range(fw):
            s.put(fx + i, fy, red if i % 2 else blk)
        for arm in ("rarm", "larm"):
            s.row(arm, 7, red)
            s.row(arm, 8, blk)
    if style == "camo":
        greens = [hexc(c) for c in ("#4B5D2A", "#6B7B3A", "#3A4A22", "#8A8F5A")]
        for part in ("body", "rarm", "larm", "rleg", "lleg"):
            for f, (x, y, w, h) in s.P[part].items():
                for i in range(w):
                    for j in range(h):
                        if part in ("rarm", "larm") and j >= 9: continue
                        if part in ("rleg", "lleg") and j >= 9: continue
                        if f == "bottom": continue
                        c = greens[(i * 7 + j * 3 + s.rng.randint(0, 3)) % 4]
                        s.put(x + i, y + j, shade(c, FACE_SHADE[f]))
    if style == "hivis":
        org, ref = hexc("#FF7A1A"), hexc("#E8F0E8")
        for f in ("front", "back", "right", "left"):
            x, y, w, h = s.P["body"][f]
            for i in range(w):
                for j in range(h):
                    s.put(x + i, y + j, shade(ref if j in (5, 9) else org, FACE_SHADE[f]))
    if style == "uniform":
        patch = hexc(spec.get("patch", "#FFD34E"))
        for i in range(1, 3): s.put(fx + i, fy + 2, patch)
        s.put(fx + 5, fy + 2, hexc("#C0C0C0"))
        belt = hexc("#202020")
        for f in ("front", "right", "left", "back"):
            x, y, w, h = s.P["body"][f]
            for i in range(w):
                s.put(x + i, y + 10, shade(belt, FACE_SHADE[f]))
    if spec.get("chain"):
        g = hexc("#FFD34E")
        for i, j in ((1, 0), (2, 1), (3, 2), (4, 2), (5, 1), (6, 0)):
            s.put(fx + i, fy + j, g)
    if spec.get("print"):
        pc = hexc(spec["print"])
        for i, j in ((2, 4), (3, 4), (4, 4), (5, 4), (3, 5), (4, 5), (3, 6), (4, 6)):
            s.put(fx + i, fy + j, pc)
    if spec.get("apron"):
        ac = hexc(spec["apron"])
        for j in range(3, 12):
            for i in range(1, 7):
                s.put(fx + i, fy + j, shade(ac, 1.0))
        for i in range(1, 7):
            s.put(fx + i, fy + 2, shade(ac, 0.9))
    if spec.get("belly"):
        for j in range(6, 11):
            s.put(fx, fy + j, shade(s.get(fx, fy + j), 0.92))
            s.put(fx + 7, fy + j, shade(s.get(fx + 7, fy + j), 0.92))

    # ---- face
    hx, hy, hw, hh = s.P["head"]["front"]
    eye = hexc(spec.get("eyes", "#3A5A80"))
    white = (245, 245, 245)
    ey = 4
    if spec.get("eyes_closed"):
        for i in (1, 2, 5, 6): s.put(hx + i, hy + ey, shade(skin, 0.6))
    else:
        s.put(hx + 1, hy + ey, white); s.put(hx + 2, hy + ey, eye)
        s.put(hx + 5, hy + ey, eye); s.put(hx + 6, hy + ey, white)
    brow = shade(hair, 0.85) if not spec.get("brow") else hexc(spec["brow"])
    s.put(hx + 1, hy + ey - 1, brow); s.put(hx + 2, hy + ey - 1, brow)
    s.put(hx + 5, hy + ey - 1, brow); s.put(hx + 6, hy + ey - 1, brow)
    s.put(hx + 3, hy + 5, shade(skin, 0.85)); s.put(hx + 4, hy + 5, shade(skin, 0.85))
    mouth = hexc(spec.get("mouth", "#9A5A4A"))
    if spec.get("smile"):
        s.put(hx + 2, hy + 6, mouth); s.put(hx + 5, hy + 6, mouth)
        s.put(hx + 3, hy + 7, mouth); s.put(hx + 4, hy + 7, mouth)
    else:
        s.put(hx + 3, hy + 6, mouth); s.put(hx + 4, hy + 6, mouth)
    s.put(hx + 0, hy + 5, shade(skin, 0.95)); s.put(hx + 7, hy + 5, shade(skin, 0.95))
    if spec.get("blush"):
        b = hexc("#E89A9A"); s.put(hx + 1, hy + 5, b); s.put(hx + 6, hy + 5, b)
    if spec.get("lipstick"):
        lc = hexc("#C0304A"); s.put(hx + 3, hy + 6, lc); s.put(hx + 4, hy + 6, lc)

    # ---- hair
    hs = spec.get("hair", "short")
    if hs != "bald":
        s.fill("head", hair, faces=["top"], noise=0.08)
        x, y, w, h = s.P["head"]["back"]
        back_rows = {"short": 4, "long": 8, "bun": 5, "buzz": 2, "receding": 4, "mullet": 7, "bob": 6}.get(hs, 4)
        for j in range(back_rows):
            for i in range(w): s.put(x + i, y + j, shade(hair, 0.8 * (1 + (s.rng.random() - .5) * .12)))
        for side in ("right", "left"):
            x, y, w, h = s.P["head"][side]
            side_rows = {"short": 3, "long": 8, "bun": 3, "buzz": 1, "receding": 3, "mullet": 6, "bob": 6}.get(hs, 3)
            for j in range(side_rows):
                for i in range(w):
                    if hs in ("short", "receding", "buzz", "bun") and j == side_rows - 1 and ((side == "right" and i < 3) or (side == "left" and i > 4)):
                        continue
                    s.put(x + i, y + j, shade(hair, 0.9 * (1 + (s.rng.random() - .5) * .12)))
        fringe = {"short": 1, "long": 2, "bun": 1, "buzz": 0, "receding": 0, "mullet": 1, "bob": 2}.get(hs, 1)
        for j in range(fringe):
            for i in range(hw):
                if hs == "short" and j == 0 and i in (5, 6) and spec.get("parting"): continue
                s.put(hx + i, hy + j, shade(hair, 0.95))
        if hs in ("long", "bob"):
            for j in range(fringe, 6 if hs == "long" else 5):
                s.put(hx, hy + j, shade(hair, 0.9)); s.put(hx + 7, hy + j, shade(hair, 0.9))
        if hs == "receding":
            x, y, w, h = s.P["head"]["top"]
            for i in range(2, 6):
                for j in range(4, 8): s.put(x + i, y + j, shade(skin, 1.05))
        if hs == "bun":
            x, y, w, h = s.P["hat"]["top"]
            for i in range(3, 5):
                for j in range(5, 7): s.put(x + i, y + j, hair)
            x, y, w, h = s.P["hat"]["back"]
            for i in range(2, 6):
                for j in range(0, 3): s.put(x + i, y + j, shade(hair, 0.85))
    else:
        x, y, w, h = s.P["head"]["top"]
        for i in range(w):
            for j in range(h): s.put(x + i, y + j, shade(skin, 1.1 + (s.rng.random() - .5) * .05))
        if spec.get("fringe_sides"):
            for side in ("right", "left", "back"):
                x, y, w, h = s.P["head"][side]
                for j in range(2, 5):
                    for i in range(w): s.put(x + i, y + j, shade(hair, 0.9))

    # ---- beard / stubble / moustache
    beard = spec.get("beard")
    if beard:
        bc = hexc(spec.get("beard_color", spec.get("hair_color", "#3B2A1E")))
        if beard == "stubble":
            for i, j in ((1, 6), (2, 7), (5, 7), (6, 6), (0, 6), (7, 6), (3, 7), (4, 7), (1, 7), (6, 7)):
                s.put(hx + i, hy + j, mix(skin, bc, 0.55))
        elif beard in ("full", "short"):
            rows = range(5 if beard == "full" else 6, 8)
            for j in rows:
                for i in range(hw):
                    if j == 6 and i in (3, 4): continue
                    s.put(hx + i, hy + j, shade(bc, 0.95 + (s.rng.random() - .5) * .1))
            for side in ("right", "left"):
                x, y, w, h = s.P["head"][side]
                for j in range(5, 8):
                    for i in range(w):
                        if (side == "right" and i < 4) or (side == "left" and i > 3):
                            s.put(x + i, y + j, shade(bc, 0.85))
        if beard in ("moustache", "full"):
            s.put(hx + 2, hy + 6, bc) if beard == "moustache" else None
            for i in (2, 3, 4, 5): s.put(hx + i, hy + 5 if beard == "moustache" else hy + 5, shade(bc, 0.9))

    # ---- accessories on the overlay layer
    hat = spec.get("hat")
    if hat:
        hc = hexc(spec.get("hat_color", "#2A2A2A"))
        if hat in ("cap", "police", "pilotka", "beret", "hardhat", "ushanka", "headscarf", "crown", "military"):
            s.fill("hat", hc, faces=["top"], noise=0.06)
            band = {"cap": 3, "police": 3, "pilotka": 2, "beret": 2, "hardhat": 3, "ushanka": 4, "headscarf": 4, "crown": 2, "military": 3}[hat]
            for f in ("front", "right", "left", "back"):
                x, y, w, h = s.P["hat"][f]
                rows_ = band + (3 if hat == "headscarf" and f != "front" else 0)
                for j in range(rows_):
                    for i in range(w):
                        s.put(x + i, y + j, shade(hc, FACE_SHADE[f] * (1 + (s.rng.random() - .5) * .08)))
            x, y, w, h = s.P["hat"]["front"]
            if hat in ("cap", "police", "military"):
                for i in range(w): s.put(x + i, y + band - 1, shade(hc, 0.7))  # visor shadow
            if hat == "police":
                s.put(x + 3, y + 1, hexc("#FFD34E")); s.put(x + 4, y + 1, hexc("#FFD34E"))
            if hat == "hardhat":
                for i in range(w): s.put(x + i, y + band - 1, shade(hc, 1.15))
            if hat == "crown":
                g = hexc("#FFD34E")
                for i in range(0, w, 2): s.put(x + i, y, g)
            if hat == "headscarf":
                pat = hexc(spec.get("hat_pattern", "#FFFFFF"))
                for i in range(0, w, 3): s.put(x + i, y + 1, pat)
    gl = spec.get("glasses")
    if gl:
        x, y, w, h = s.P["hat"]["front"]
        gc = hexc("#111111") if gl == "dark" else hexc("#6A6A6A")
        lens = hexc("#111111") if gl == "dark" else hexc("#B8D8F0")
        for i in (1, 2, 5, 6): s.put(x + i, y + 4, lens, 230)
        s.put(x + 3, y + 4, gc); s.put(x + 4, y + 4, gc)
        s.put(x + 0, y + 4, gc); s.put(x + 7, y + 4, gc)
    if spec.get("headphones"):
        x, y, w, h = s.P["hat"]["top"]
        for i in range(w): s.put(x + i, y + 3, hexc("#222222"))
        for side in ("right", "left"):
            x, y, w, h = s.P["hat"][side]
            for i in (3, 4):
                for j in (3, 4, 5): s.put(x + i, y + j, hexc("#E03030"))
    if spec.get("mask"):
        x, y, w, h = s.P["hat"]["front"]
        mc = hexc(spec["mask"])
        for i in range(w):
            for j in range(5, 8): s.put(x + i, y + j, mc, 250)
    if spec.get("vest"):
        vc = hexc(spec["vest"])
        for f in ("front", "back", "right", "left"):
            x, y, w, h = s.P["jacket"][f]
            for i in range(w):
                for j in range(1, 9):
                    if f == "front" and i in (3, 4) and spec.get("vest_open"): continue
                    s.put(x + i, y + j, shade(vc, FACE_SHADE[f]), 255)
        if spec.get("vest_text"):
            x, y, w, h = s.P["jacket"]["back"]
            tc = hexc(spec["vest_text"])
            for i in range(1, 7): s.put(x + i, y + 4, tc)
            x, y, w, h = s.P["jacket"]["front"]
            for i in range(1, 3): s.put(x + i, y + 3, tc)
    if spec.get("backpack"):
        bc = hexc(spec["backpack"])
        x, y, w, h = s.P["jacket"]["back"]
        for i in range(1, 7):
            for j in range(1, 9): s.put(x + i, y + j, shade(bc, 0.95))
        for i in range(1, 7): s.put(x + i, y + 1, shade(bc, 1.15))
    if spec.get("scarf"):
        sc = hexc(spec["scarf"])
        for f in ("front", "right", "left", "back"):
            x, y, w, h = s.P["jacket"][f]
            for i in range(w): s.put(x + i, y, shade(sc, FACE_SHADE[f]))
    if spec.get("flag_patch"):
        x, y, w, h = s.P["rsleeve"]["right"] if "right" in s.P["rsleeve"] else s.P["rsleeve"]["front"]
        x, y, w, h = s.P["rarm"]["right"]
        s.put(x + 1, y + 2, hexc("#1E5AA8")); s.put(x + 2, y + 2, hexc("#1E5AA8"))
        s.put(x + 1, y + 3, hexc("#FFD400")); s.put(x + 2, y + 3, hexc("#FFD400"))
    if spec.get("glow"):  # bosses: glowing eyes
        gc = hexc(spec["glow"])
        x, y, w, h = s.P["hat"]["front"]
        s.put(x + 2, y + 4, gc); s.put(x + 5, y + 4, gc)
        s.put(x + 1, y + 4, mix(gc, (255, 255, 255), .5)); s.put(x + 6, y + 4, mix(gc, (255, 255, 255), .5))
    return s.img


# ---------------------------------------------------------------- the cast

CAST = {
    # station
    "conductor": dict(slim=True, skin="fair", hair="bun", hair_color="#7A4A2A", shirt="#F4F4F4", jacket="#1E3F8A", top="suit", tie="#FFD400", pants="#1E3F8A", shoes="#151515", hat="pilotka", hat_color="#1E3F8A", lipstick=True, smile=True),
    "cashier": dict(slim=True, skin="fair", hair="bob", hair_color="#A0522D", shirt="#6A8FB0", top="shirt", pants="#3A3A50", glasses="normal", lipstick=True),
    "tolik": dict(skin="tan", hair="long", hair_color="#5A5A5A", beard="full", beard_color="#6A6A6A", shirt="#6B5A3A", jacket="#4A3B2A", top="coat", pants="#3A3A3A", shoes="#3A2A1A", hat="ushanka", hat_color="#5A4A3A"),
    "taxist": dict(skin="tan", hair="short", hair_color="#2A2A2A", beard="moustache", shirt="#E8E8E8", jacket="#2A2A2A", top="jacket", pants="#2A3040", print="#FFD400", belly=True, hat="cap", hat_color="#FFD400"),
    # centre
    "ashot": dict(skin="olive", hair="short", hair_color="#1A1A1A", beard="full", beard_color="#1A1A1A", brow="#101010", shirt="#F4F4F4", top="shirt", apron="#C0392B", pants="#2A2A2A", hat="cap", hat_color="#F4F4F4", smile=True, belly=True),
    "kolomoysky": dict(skin="light", hair="bald", fringe_sides=True, hair_color="#A8A8A8", beard="full", beard_color="#B0B0B0", shirt="#F4F4F4", jacket="#1E2430", top="suit", tie="#2E8B57", pants="#1E2430", shoes="#101010", eyes="#4A4A4A"),
    "teller": dict(slim=True, skin="fair", hair="long", hair_color="#D8B070", shirt="#F4F4F4", jacket="#2E8B57", top="suit", pants="#2A2A2A", lipstick=True, smile=True),
    "guard": dict(skin="light", hair="buzz", hair_color="#3A3A3A", shirt="#1A1A1A", top="uniform", patch="#C0C0C0", pants="#1A1A1A", glasses="dark"),
    "police": dict(skin="light", hair="short", hair_color="#4A3A2A", shirt="#1C2E5A", top="uniform", patch="#FFD34E", sleeve="#1C2E5A", pants="#1C2E5A", hat="police", hat_color="#1C2E5A", flag_patch=True),
    "police_captain": dict(skin="light", hair="receding", hair_color="#6A6A6A", beard="moustache", beard_color="#6A6A6A", shirt="#1C2E5A", top="uniform", patch="#FFD34E", pants="#1C2E5A", hat="police", hat_color="#1C2E5A", flag_patch=True, belly=True),
    "atb_cashier": dict(slim=True, skin="fair", hair="bob", hair_color="#C04020", shirt="#1E5AA8", top="shirt", print="#FFD400", pants="#2A2A3A", lipstick=True),
    "atb_guard": dict(skin="light", hair="buzz", hair_color="#5A4A3A", shirt="#2A2A2A", top="uniform", patch="#FFD400", pants="#2A2A2A", belly=True),
    "diia": dict(slim=True, skin="fair", hair="long", hair_color="#2A1A10", shirt="#111111", top="shirt", print="#FFFFFF", pants="#111111", smile=True),
    "tax_inspector": dict(skin="pale", hair="short", hair_color="#3A3A3A", parting=True, shirt="#E0E0E0", jacket="#4A4A4A", top="suit", tie="#6A2A2A", pants="#4A4A4A", glasses="normal"),
    "np_operator": dict(skin="light", hair="short", hair_color="#6A4A2A", shirt="#D01818", top="shirt", print="#FFFFFF", pants="#2A2A2A", hat="cap", hat_color="#D01818", smile=True),
    "croupier": dict(slim=True, skin="fair", hair="bun", hair_color="#101010", shirt="#F4F4F4", jacket="#101010", top="suit", tie="#C0392B", pants="#101010", lipstick=True),
    "bouncer": dict(skin="tan", hair="bald", shirt="#101010", top="shirt", pants="#101010", glasses="dark", chain=True, belly=True),
    "doctor": dict(skin="light", hair="receding", hair_color="#8A8A8A", shirt="#A8D8E8", jacket="#F8F8F8", top="coat", pants="#5A6A80", glasses="normal"),
    "vlk": dict(slim=True, skin="fair", hair="bun", hair_color="#5A3A2A", shirt="#A8E8C8", jacket="#F8F8F8", top="coat", pants="#3A5A50", glasses="normal"),
    "cook": dict(slim=True, skin="fair", hair="bob", hair_color="#8A4A2A", shirt="#F4F4F4", top="vyshyvanka", apron="#F4F4F4", pants="#6A2A2A", hat="headscarf", hat_color="#C0392B", hat_pattern="#FFFFFF", smile=True, blush=True),
    # maidan
    "veteran": dict(skin="light", hair="short", hair_color="#C8C8C8", beard="full", beard_color="#D0D0D0", shirt="#5A6A3A", top="camo", pants="#4B5D2A", shoes="#2A2A1A", hat="beret", hat_color="#2A4A2A", flag_patch=True),
    "musician": dict(skin="light", hair="long", hair_color="#3A2A1A", beard="moustache", shirt="#F4F4F4", top="vyshyvanka", pants="#1E3F8A", shoes="#6A2A1A", smile=True),
    "activist": dict(slim=True, skin="fair", hair="long", hair_color="#E8C070", shirt="#1E5AA8", top="shirt", print="#FFD400", pants="#3A3A50", backpack="#FFD400", scarf="#FFD400"),
    "pigeon_lady": dict(slim=True, skin="pale", hair="bun", hair_color="#D0D0D0", shirt="#8A5A8A", jacket="#5A3A5A", top="coat", pants="#3A2A3A", hat="headscarf", hat_color="#6A2A6A", hat_pattern="#F0D040", glasses="normal"),
    # pechersk
    "zelensky": dict(skin="light", hair="short", hair_color="#2A2018", beard="stubble", beard_color="#2A2018", shirt="#4A5230", sleeve="#4A5230", top="shirt", print="#3A4224", pants="#3A3F28", shoes="#2A2218", eyes="#5A4A3A", flag_patch=True),
    "dus": dict(skin="light", hair="buzz", hair_color="#2A2A2A", shirt="#F4F4F4", jacket="#101010", top="suit", tie="#101010", pants="#101010", glasses="dark"),
    "aide": dict(skin="light", hair="short", hair_color="#4A3A2A", parting=True, shirt="#F4F4F4", jacket="#2A3550", top="suit", tie="#1E5AA8", pants="#2A3550", glasses="normal"),
    "judge": dict(skin="pale", hair="receding", hair_color="#9A9A9A", shirt="#F4F4F4", jacket="#101010", top="coat", tie="#C0392B", pants="#101010", glasses="normal", belly=True),
    "lawyer": dict(skin="light", hair="short", hair_color="#1A1A1A", parting=True, shirt="#F4F4F4", jacket="#3A2A4A", top="suit", tie="#FFD34E", pants="#3A2A4A", smile=True, chain=False),
    "bailiff": dict(skin="light", hair="buzz", hair_color="#3A3A3A", shirt="#2A3A4A", top="uniform", patch="#C0C0C0", pants="#2A3A4A"),
    "monk": dict(skin="light", hair="long", hair_color="#4A3A2A", beard="full", beard_color="#4A3A2A", shirt="#101010", jacket="#101010", top="coat", pants="#101010", hat="cap", hat_color="#101010", chain=True),
    "guide": dict(slim=True, skin="fair", hair="bob", hair_color="#6A3A1A", shirt="#F4F4F4", jacket="#6A2A3A", top="jacket", pants="#2A2A3A", glasses="normal", smile=True),
    "coach": dict(skin="tan", hair="buzz", hair_color="#2A2A2A", shirt="#1E5AA8", sleeve="#1E5AA8", top="shirt", stripes="#FFD400", pants="#1E5AA8", shoes="#F4F4F4", hat="cap", hat_color="#FFD400"),
    # south
    "granny": dict(slim=True, skin="pale", hair="bun", hair_color="#E0E0E0", shirt="#F4F4F4", top="vyshyvanka", apron="#3A6AC0", pants="#5A2A3A", shoes="#3A2A1A", hat="headscarf", hat_color="#C0392B", hat_pattern="#FFD400", smile=True, blush=True),
    "mechanic": dict(skin="tan", hair="short", hair_color="#4A4A4A", beard="moustache", beard_color="#4A4A4A", shirt="#3A5AA0", sleeve="#3A5AA0", top="shirt", apron="#2A3A60", pants="#2A3A60", print="#C0C0C0", belly=True),
    "tck": dict(skin="light", hair="buzz", hair_color="#3A2A1A", top="camo", pants="#4B5D2A", shoes="#2A2A1A", hat="military", hat_color="#4B5D2A", flag_patch=True, vest="#3A4A22"),
    "sergeant": dict(skin="tan", hair="buzz", hair_color="#2A2A2A", beard="stubble", top="camo", pants="#4B5D2A", shoes="#1A1A1A", hat="military", hat_color="#3A4A22", flag_patch=True, vest="#3A4A22", glasses="dark"),
    "foreman": dict(skin="tan", hair="short", hair_color="#3A2A1A", beard="moustache", shirt="#5A7AA0", top="hivis", pants="#3A3A4A", shoes="#5A3A1A", hat="hardhat", hat_color="#FFD400", belly=True),
    # north / left bank
    "shadow": dict(skin="pale", hair="short", hair_color="#101010", shirt="#101010", jacket="#202020", top="jacket", pants="#101010", mask="#101010", hat="cap", hat_color="#101010"),
    "hacker": dict(skin="pale", hair="mullet", hair_color="#4A2A6A", shirt="#202020", top="shirt", print="#55FF55", pants="#2A2A3A", glasses="normal", headphones=True),
    "dj": dict(skin="tan", hair="short", hair_color="#C8A040", shirt="#E67E22", top="shirt", print="#FFFFFF", pants="#2A2A3A", headphones=True, glasses="dark", smile=True),
    "fisher": dict(skin="tan", hair="short", hair_color="#8A8A8A", beard="stubble", beard_color="#8A8A8A", shirt="#5A6A3A", jacket="#4A5A3A", top="jacket", pants="#3A3A2A", shoes="#1A3A1A", hat="cap", hat_color="#4A5A3A"),
    "lifeguard": dict(skin="tan", hair="short", hair_color="#E8C070", shirt="#E03030", top="shirt", short_sleeves=True, print="#FFFFFF", pants="#E03030", shoes="#E8B896", glasses="dark"),
    "loan_clerk": dict(slim=True, skin="fair", hair="long", hair_color="#F0D080", shirt="#FFD400", jacket="#101010", top="suit", pants="#101010", lipstick=True, smile=True),
    "teacher": dict(slim=True, skin="fair", hair="bun", hair_color="#6A4A3A", shirt="#F4F4F4", jacket="#5A4A6A", top="jacket", pants="#3A3A4A", glasses="normal"),
    "engineer": dict(skin="light", hair="short", hair_color="#5A4A3A", shirt="#3A5A8A", top="hivis", pants="#3A4A6A", hat="hardhat", hat_color="#F4F4F4", glasses="normal"),
    "lyuda": dict(slim=True, skin="fair", hair="bob", hair_color="#B03020", shirt="#C04080", jacket="#6A3A2A", top="open", pants="#3A3A3A", lipstick=True, chain=True, belly=True),
    "gopnik": dict(skin="pale", hair="buzz", hair_color="#5A4A3A", shirt="#151515", sleeve="#151515", top="shirt", stripes="#F4F4F4", pants="#151515", shoes="#F4F4F4", hat="cap", hat_color="#151515"),
    "dispatcher": dict(skin="olive", hair="short", hair_color="#1A1A1A", beard="moustache", beard_color="#1A1A1A", shirt="#F4F4F4", jacket="#3A3A3A", top="jacket", pants="#2A2A2A", belly=True),
    "metro_duty": dict(slim=True, skin="fair", hair="bun", hair_color="#5A3A2A", shirt="#F4F4F4", jacket="#C0392B", top="suit", pants="#1A1A2A", hat="pilotka", hat_color="#C0392B"),
    # thugs
    "thug_gopnik": dict(skin="pale", hair="buzz", hair_color="#6A5A4A", shirt="#151515", sleeve="#151515", top="shirt", stripes="#F4F4F4", pants="#151515", shoes="#F4F4F4", hat="cap", hat_color="#2A2A2A"),
    "thug_collector": dict(skin="light", hair="bald", shirt="#101010", jacket="#2A2A2A", top="jacket", pants="#101010", glasses="dark", chain=True),
    "thug_bandit": dict(skin="light", hair="short", hair_color="#1A1A1A", shirt="#6A1A1A", jacket="#2A1A10", top="jacket", pants="#1A1A30", chain=True, glasses="dark"),
    "thug_bureaucrat": dict(skin="pale", hair="short", hair_color="#6A6A6A", parting=True, shirt="#E0E0E0", jacket="#5A5A5A", top="suit", tie="#3A3A3A", pants="#5A5A5A", glasses="normal", eyes_closed=True),
    "thug_worker": dict(skin="tan", hair="short", hair_color="#3A2A1A", shirt="#5A7AA0", top="hivis", pants="#3A3A4A", hat="hardhat", hat_color="#FF7A1A"),
    "thug_marauder": dict(skin="pale", hair="short", hair_color="#2A2A2A", shirt="#3A3A3A", jacket="#2A2A2A", top="jacket", pants="#2A2A2A", mask="#3A3A3A", hat="cap", hat_color="#1A1A1A"),
    "thug_saboteur": dict(skin="light", hair="buzz", hair_color="#3A2A1A", top="camo", pants="#4B5D2A", mask="#2A2A2A", vest="#2A2A2A"),
    "thug_driver": dict(skin="olive", hair="short", hair_color="#1A1A1A", beard="stubble", shirt="#E8E0C0", top="shirt", sleeve="#E8E0C0", pants="#2A2A2A", hat="cap", hat_color="#2A4A8A", belly=True),
    "thug_police": dict(skin="light", hair="short", hair_color="#3A2A1A", shirt="#1C2E5A", top="uniform", patch="#FFD34E", pants="#1C2E5A", hat="police", hat_color="#1C2E5A", vest="#1C2E5A", vest_text="#FFD34E", flag_patch=True),
    "thug_tck": dict(skin="light", hair="buzz", hair_color="#3A2A1A", top="camo", pants="#4B5D2A", hat="military", hat_color="#4B5D2A", flag_patch=True, vest="#3A4A22"),
    # bosses (bigger, scarier, glowing eyes)
    "boss_vasya": dict(skin="pale", hair="buzz", hair_color="#6A5A4A", shirt="#151515", sleeve="#151515", top="shirt", stripes="#F4F4F4", pants="#151515", shoes="#F4F4F4", hat="cap", hat_color="#D01818", chain=True),
    "boss_tax_chief": dict(skin="pale", hair="receding", hair_color="#4A4A4A", shirt="#F4F4F4", jacket="#3A3A3A", top="suit", tie="#FFD400", pants="#3A3A3A", glasses="normal", belly=True, hat="crown", hat_color="#FFD400", glow="#FFD400"),
    "boss_collector": dict(skin="light", hair="bald", shirt="#101010", jacket="#101010", top="suit", tie="#C0392B", pants="#101010", glasses="dark", chain=True, glow="#FF3030"),
    "boss_baron": dict(skin="light", hair="short", hair_color="#1A1A1A", shirt="#8A1A1A", jacket="#5A2A10", top="jacket", pants="#1A1A1A", chain=True, glasses="dark", beard="stubble", glow="#FFD34E"),
    "boss_marshrutka_king": dict(skin="olive", hair="short", hair_color="#1A1A1A", beard="full", beard_color="#1A1A1A", shirt="#FFD400", top="shirt", sleeve="#FFD400", pants="#2A2A2A", hat="crown", hat_color="#FFD400", belly=True, chain=True, glow="#FFD400"),
    "boss_blackout": dict(skin="#2A3A5A", hair="bald", shirt="#101828", jacket="#0A0F18", top="coat", pants="#0A0F18", shoes="#000000", glow="#55D6FF", mask="#0A0F18"),
    "boss_developer": dict(skin="tan", hair="short", hair_color="#2A2A2A", shirt="#F4F4F4", jacket="#6A6A6A", top="suit", tie="#FF7A1A", pants="#6A6A6A", hat="hardhat", hat_color="#FFD400", belly=True, glow="#FF7A1A"),
    "boss_bureaucrat": dict(skin="#B8C8D0", hair="bald", shirt="#D0D8E0", jacket="#2A3A40", top="suit", tie="#30FF90", pants="#2A3A40", glasses="normal", glow="#30FF90", headphones=True),
}

CITIZEN_PALETTE = [
    dict(slim=False, skin="light", hair="short", hair_color="#4A3A2A", shirt="#3A6A9A", top="shirt", pants="#2A3550", print="#FFFFFF"),
    dict(slim=True, skin="fair", hair="long", hair_color="#C89A50", shirt="#E07A9A", jacket="#F4F4F4", top="open", pants="#3A4A70"),
    dict(slim=False, skin="tan", hair="short", hair_color="#1A1A1A", beard="stubble", shirt="#F4F4F4", jacket="#5A3A2A", top="jacket", pants="#3A3A3A"),
    dict(slim=True, skin="pale", hair="bob", hair_color="#2A1A10", shirt="#5AA07A", top="shirt", pants="#2A2A2A", glasses="normal"),
    dict(slim=False, skin="light", hair="receding", hair_color="#8A8A8A", shirt="#9A9A6A", jacket="#4A4A3A", top="coat", pants="#3A3A3A", hat="cap", hat_color="#3A3A3A"),
    dict(slim=True, skin="fair", hair="bun", hair_color="#7A2A1A", shirt="#FFD400", top="shirt", pants="#1E3F8A", backpack="#1E3F8A"),
    dict(slim=False, skin="olive", hair="short", hair_color="#2A1A10", shirt="#C0392B", top="shirt", print="#FFFFFF", pants="#2A2A3A", headphones=True),
    dict(slim=True, skin="pale", hair="bun", hair_color="#D0D0D0", shirt="#6A5A8A", jacket="#3A2A4A", top="coat", pants="#3A2A3A", hat="headscarf", hat_color="#3A6A3A", hat_pattern="#E0D050"),
    dict(slim=False, skin="light", hair="mullet", hair_color="#A06030", shirt="#2A2A2A", top="shirt", print="#E67E22", pants="#5A5A7A"),
    dict(slim=True, skin="fair", hair="long", hair_color="#1A1A1A", shirt="#F4F4F4", top="vyshyvanka", pants="#3A3A50"),
    dict(slim=False, skin="tan", hair="buzz", hair_color="#3A2A1A", shirt="#4B5D2A", top="shirt", pants="#4B5D2A", flag_patch=True, backpack="#3A4A22"),
    dict(slim=True, skin="light", hair="bob", hair_color="#E8C070", shirt="#55D6FF", jacket="#2A2A3A", top="open", pants="#2A2A2A", glasses="dark"),
]

def main():
    os.makedirs(OUT, exist_ok=True)
    for i, (name, spec) in enumerate(CAST.items()):
        paint(spec, seed=zlib.crc32(name.encode())).save(os.path.join(OUT, name + ".png"))
    for i, spec in enumerate(CITIZEN_PALETTE):
        paint(spec, seed=1000 + i).save(os.path.join(OUT, f"citizen_{i}.png"))
    print("skins:", len(CAST) + len(CITIZEN_PALETTE))

if __name__ == "__main__":
    main()
