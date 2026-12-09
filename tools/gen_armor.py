"""Armour layer textures (64x32, vanilla biped layout) for the six sets."""
import os, random
from PIL import Image
from gen_skins import cube, hexc, shade, FACE_SHADE

OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/socialrating/textures/models/armor")

HEAD, HAT = cube(0, 0, 8, 8, 8), cube(32, 0, 8, 8, 8)
BODY, ARM, LEG = cube(16, 16, 8, 12, 4), cube(40, 16, 4, 12, 4), cube(0, 16, 4, 12, 4)

class Layer:
    def __init__(self, seed):
        self.img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
        self.px = self.img.load()
        self.rng = random.Random(seed)

    def put(self, x, y, c, a=255):
        if 0 <= x < 64 and 0 <= y < 32:
            self.px[x, y] = (*c, a)

    def fill(self, box, color, faces=None, rows=None, noise=0.06, pattern=None):
        for f, (x, y, w, h) in box.items():
            if faces and f not in faces: continue
            for j in range(h):
                if rows and f not in ("top", "bottom") and not (rows[0] <= j <= rows[1]): continue
                for i in range(w):
                    c = pattern(i, j, f) if pattern else color
                    if c is None: continue
                    n = 1 + (self.rng.random() - .5) * 2 * noise
                    self.put(x + i, y + j, shade(c, FACE_SHADE[f] * n))

    def outline(self, box, color, faces=("front", "back", "right", "left"), rows=None):
        for f, (x, y, w, h) in box.items():
            if f not in faces: continue
            j0, j1 = rows or (0, h - 1)
            for i in range(w):
                self.put(x + i, y + j0, shade(color, FACE_SHADE[f]))
                self.put(x + i, y + j1, shade(color, FACE_SHADE[f]))

def camo(i, j, f):
    pal = [hexc(c) for c in ("#4B5D2A", "#6B7B3A", "#3A4A22", "#8A8F5A")]
    return pal[(i * 5 + j * 3 + (i * j) % 3) % 4]

def make(set_id, spec):
    l1, l2 = Layer(1), Layer(2)
    b, d, a = hexc(spec["base"]), hexc(spec["dark"]), hexc(spec["accent"])
    # ---- helmet (layer 1, head box)
    h = spec["helmet"]
    if h == "cap":
        l1.fill(HEAD, b, faces=["top"]); l1.fill(HEAD, b, faces=["front", "back", "right", "left"], rows=(0, 2))
        l1.fill(HEAD, a, faces=["front", "back", "right", "left"], rows=(2, 2))
    elif h == "hardhat":
        l1.fill(HEAD, b, faces=["top"]); l1.fill(HEAD, b, faces=["front", "back", "right", "left"], rows=(0, 3))
        l1.fill(HEAD, shade(b, 1.2), faces=["front", "back", "right", "left"], rows=(3, 3))
        x, y, w, hh = HEAD["top"]
        for i in range(w): l1.put(x + i, y + 3, shade(b, 1.25))
    elif h == "wreath":
        flowers = [hexc(c) for c in ("#E03030", "#FFD400", "#3A6AE0", "#F4F4F4")]
        l1.fill(HEAD, None, faces=["front", "back", "right", "left"], rows=(0, 1), pattern=lambda i, j, f: flowers[(i + j * 2 + len(f)) % 4] if j == 0 else hexc("#3A8A3A"))
        x, y, w, hh = HEAD["top"]
        for i in range(w):
            l1.put(x + i, y, flowers[i % 4]); l1.put(x + i, y + hh - 1, flowers[(i + 1) % 4])
            l1.put(x, y + i, flowers[(i + 2) % 4]); l1.put(x + w - 1, y + i, flowers[(i + 3) % 4])
    elif h == "military":
        l1.fill(HEAD, None, faces=["top"], pattern=camo)
        l1.fill(HEAD, None, faces=["front", "back", "right", "left"], rows=(0, 3), pattern=camo)
        x, y, w, hh = HEAD["front"]
        for i in range(1, 7): l1.put(x + i, y + 3, hexc("#202020"))
    elif h == "crown":
        x, y, w, hh = HEAD["front"]
        l1.fill(HEAD, b, faces=["front", "back", "right", "left"], rows=(0, 1))
        for f in ("front", "back", "right", "left"):
            fx, fy, fw, fh = HEAD[f]
            for i in range(0, fw, 2): l1.put(fx + i, fy, shade(b, 1.3))
        l1.put(x + 3, y + 1, hexc("#E03030")); l1.put(x + 4, y + 1, hexc("#3A6AE0"))
        for i in (1, 2, 5, 6): l1.put(x + i, y + 4, hexc("#151515"))
        l1.put(x + 3, y + 4, b); l1.put(x + 4, y + 4, b)
    elif h == "cyber":
        l1.fill(HEAD, b, faces=["top", "back", "right", "left"]); l1.fill(HEAD, b, faces=["front"], rows=(0, 2))
        x, y, w, hh = HEAD["front"]
        for i in range(w): l1.put(x + i, y + 3, a); l1.put(x + i, y + 4, shade(a, 0.8))
        for i in (0, 7):
            for j in range(5, 8): l1.put(x + i, y + j, b)
        tx, ty, tw, th = HEAD["top"]
        for j in range(th): l1.put(tx + 3, ty + j, hexc("#202020")); l1.put(tx + 4, ty + j, hexc("#303030"))
    # ---- chest (layer 1 body + arms)
    c = spec["chest"]
    if c == "camo_carrier":
        l1.fill(BODY, None, pattern=camo); l1.fill(ARM, None, rows=(0, 9), pattern=camo)
        for f in ("front", "back"):
            x, y, w, hh = BODY[f]
            for i in range(w):
                for j in range(1, 9): l1.put(x + i, y + j, shade(d, FACE_SHADE[f] * (1.1 if j in (3, 6) else 1)))
        x, y, w, hh = BODY["front"]
        for i in (1, 3, 5): l1.put(x + i, y + 4, shade(d, 1.3)); l1.put(x + i + 1, y + 4, shade(d, 1.3))
        x, y, w, hh = ARM["right"]
        l1.put(x + 1, y + 2, hexc("#1E5AA8")); l1.put(x + 2, y + 2, hexc("#1E5AA8")); l1.put(x + 1, y + 3, hexc("#FFD400")); l1.put(x + 2, y + 3, hexc("#FFD400"))
    else:
        l1.fill(BODY, b); l1.fill(ARM, b if c != "vest" else None, rows=(0, 9))
        if c == "vest":
            l1.fill(ARM, None)
        x, y, w, hh = BODY["front"]
        if c == "hivis":
            for f in ("front", "back", "right", "left"):
                fx, fy, fw, fh = BODY[f]
                for i in range(fw):
                    for j in (4, 8): l1.put(fx + i, fy + j, shade(a, FACE_SHADE[f]))
            for j in range(12): l1.put(x + 3, y + j, shade(b, 0.85))
        if c == "vyshyvanka":
            red, blk = hexc("#C0392B"), hexc("#1A1A1A")
            for j in range(10): l1.put(x + 3, y + j, red if j % 2 == 0 else blk); l1.put(x + 4, y + j, blk if j % 2 == 0 else red)
            for i in range(w): l1.put(x + i, y, red if i % 2 else blk)
            for f in ("front", "back", "right", "left"):
                fx, fy, fw, fh = ARM[f]
                for i in range(fw): l1.put(fx + i, fy + 6, red); l1.put(fx + i, fy + 7, blk if i % 2 else red)
            for f in ("front", "back", "right", "left"):
                fx, fy, fw, fh = BODY[f]
                for i in range(fw): l1.put(fx + i, fy + 10, red); l1.put(fx + i, fy + 11, red)
        if c == "atb":
            for f in ("front", "back"):
                fx, fy, fw, fh = BODY[f]
                for i in range(fw): l1.put(fx + i, fy + 3, a); l1.put(fx + i, fy + 4, hexc("#E03030"))
        if c == "suit":
            for j in range(0, 7): l1.put(x + 3, y + j, hexc("#F4F4F4")); l1.put(x + 4, y + j, hexc("#F4F4F4"))
            for j in range(1, 7): l1.put(x + 3, y + j, a) if j > 1 else None
            for i, j in ((1, 0), (2, 1), (5, 1), (6, 0), (3, 2), (4, 2)): l1.put(x + i, y + j, hexc("#FFD34E"))
            for f in ("front", "back", "right", "left"):
                fx, fy, fw, fh = ARM[f]
                for i in range(fw): l1.put(fx + i, fy + 9, hexc("#FFD34E"))
        if c == "cyber":
            for j in range(12): l1.put(x + 1, y + j, a); l1.put(x + 6, y + j, a)
            for i in range(w): l1.put(x + i, y + 9, hexc("#C0392B")); l1.put(x + i, y + 10, hexc("#C0392B"))
            for f in ("front", "back", "right", "left"):
                fx, fy, fw, fh = ARM[f]
                for j in range(0, 10, 3): l1.put(fx + 1, fy + j, a)
    # ---- boots (layer 1 legs, lower rows)
    bt = hexc(spec["boots"])
    l1.fill(LEG, bt, faces=["front", "back", "right", "left", "bottom"], rows=(8, 11))
    l1.fill(LEG, shade(bt, 1.15), faces=["front", "back", "right", "left"], rows=(8, 8))
    # ---- leggings (layer 2)
    lg = spec["legs"]
    if lg == "camo":
        l2.fill(BODY, None, rows=(8, 11), pattern=camo, faces=["front", "back", "right", "left"])
        l2.fill(LEG, None, rows=(0, 9), pattern=camo)
    else:
        lc = hexc(lg)
        l2.fill(BODY, lc, rows=(8, 11), faces=["front", "back", "right", "left"])
        l2.fill(LEG, lc, rows=(0, 9))
        if spec.get("leg_stripe"):
            sc = hexc(spec["leg_stripe"])
            for f in ("right", "left"):
                fx, fy, fw, fh = LEG[f]
                for j in range(10): l2.put(fx + 1, fy + j, sc)
        if spec.get("knee"):
            kc = hexc(spec["knee"])
            fx, fy, fw, fh = LEG["front"]
            for i in range(4): l2.put(fx + i, fy + 4, kc); l2.put(fx + i, fy + 5, kc)
    x, y, w, hh = BODY["front"]
    belt = hexc(spec.get("belt", "#202020"))
    for f in ("front", "back", "right", "left"):
        fx, fy, fw, fh = BODY[f]
        for i in range(fw): l2.put(fx + i, fy + 8, shade(belt, FACE_SHADE[f]))
    os.makedirs(OUT, exist_ok=True)
    l1.img.save(os.path.join(OUT, f"{set_id}_layer_1.png"))
    l2.img.save(os.path.join(OUT, f"{set_id}_layer_2.png"))

SETS = {
    "atb": dict(base="#1E5AA8", dark="#143E74", accent="#FFD400", helmet="cap", chest="atb", boots="#F4F4F4", legs="#1E3A6A", leg_stripe="#FFD400"),
    "builder": dict(base="#FF7A1A", dark="#B04A10", accent="#E8F0E8", helmet="hardhat", chest="hivis", boots="#6A4020", legs="#3A3A44", knee="#202020"),
    "vyshyvanka": dict(base="#F4F2EA", dark="#C8C4B8", accent="#C0392B", helmet="wreath", chest="vyshyvanka", boots="#A01818", legs="#B02020", belt="#FFD400"),
    "pixel": dict(base="#5A6B32", dark="#3A4424", accent="#8A8F5A", helmet="military", chest="camo_carrier", boots="#1A1A1A", legs="camo"),
    "oligarch": dict(base="#151515", dark="#0A0A0A", accent="#C0392B", helmet="crown", chest="suit", boots="#151515", legs="#151515", belt="#FFD34E"),
    "cossack": dict(base="#4A5560", dark="#2A3038", accent="#30E0FF", helmet="cyber", chest="cyber", boots="#3A444E", legs="#A01818", leg_stripe="#30E0FF", belt="#30E0FF"),
}

if __name__ == "__main__":
    for k, v in SETS.items():
        make(k, v)
    print("armor sets:", len(SETS))
