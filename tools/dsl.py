"""Tiny DSL that writes quests / dialogues / shops JSON for the mod.

Run:  python3 tools/build_content.py
Output goes to src/main/resources/data/socialrating/{quests,dialogues,shops}/.
"""
import json, os
from collections import defaultdict

QUESTS = {}
DIALOGUES = defaultdict(lambda: {"hub": "hub", "entry": [], "nodes": {}})
SHOPS = {}

def ch(text, goto=None, do=None, cond=None, els=None):
    c = {"text": text}
    if goto: c["goto"] = goto
    if do: c["do"] = do if isinstance(do, list) else [do]
    if cond: c["if"] = cond if isinstance(cond, list) else [cond]
    if els: c["else"] = els
    return c

def node(npc, key, text, choices=None, do=None, speaker=None):
    n = {"text": text}
    if choices: n["choices"] = choices
    if do: n["do"] = do if isinstance(do, list) else [do]
    if speaker is not None: n["speaker"] = speaker
    DIALOGUES[npc]["nodes"][key] = n
    return key

def entry(npc, cond, key):
    DIALOGUES[npc]["entry"].append({"if": cond if isinstance(cond, list) else [cond], "node": key})

def shop(id, title, buy, sell=None):
    SHOPS[id] = {"title": title, "buy": [{"item": i if ":" in i else "socialrating:" + i, "price": p, **({"count": c} if c != 1 else {})} for (i, p, c) in [(b + (1,))[:3] if len(b) == 2 else b for b in buy]],
                 "sell": [{"item": i if ":" in i else "socialrating:" + i, "price": p} for (i, p) in (sell or [])]}

class Quest:
    def __init__(self, id, title, act=0, giver="", desc="", main=True, requires=None, min_rating=0, nxt="", complete="", repeatable=False):
        self.d = {"title": title, "act": act, "type": "main" if main else "side", "giver": giver, "description": desc, "steps": []}
        if requires: self.d["requires"] = requires
        if min_rating: self.d["min_rating"] = min_rating
        if nxt: self.d["next"] = nxt
        if complete: self.d["complete_text"] = complete
        if repeatable: self.d["repeatable"] = True
        self.id = id
        QUESTS[id] = self.d

    def _add(self, s):
        self.d["steps"].append(s)
        return len(self.d["steps"]) - 1

    def talk(self, npc, text, line, choices=None, sub=None, do=None):
        """Talk step + its dialogue node. sub = {suffix: (text, choices)} extra nodes reachable via goto 'q:<id>:<i>:<suffix>'."""
        i = self._add({"type": "talk", "npc": npc, "text": text})
        key = f"q:{self.id}:{i}"
        node(npc, key, line, choices, do)
        for suf, (t, cs, *rest) in (sub or {}).items():
            node(npc, f"{key}:{suf}", t, cs, rest[0] if rest else None)
        return key

    def visit(self, anchor, text, radius=8):
        self._add({"type": "visit", "anchor": anchor, "text": text, "radius": radius})

    def kill(self, target, count, text, anchor=""):
        s = {"type": "kill", "target": target, "count": count, "text": text}
        if anchor: s["anchor"] = anchor
        self._add(s)

    def boss(self, boss, text, anchor=""):
        s = {"type": "boss", "target": boss, "text": text}
        if anchor: s["anchor"] = anchor
        self._add(s)

    def event(self, ev, text, count=1, anchor=""):
        s = {"type": "event", "event": ev, "count": count, "text": text}
        if anchor: s["anchor"] = anchor
        self._add(s)

    def item(self, item, text, count=1, anchor=""):
        s = {"type": "item", "item": item if ":" in item else "socialrating:" + item, "count": count, "text": text}
        if anchor: s["anchor"] = anchor
        self._add(s)

    def money(self, amount, text):
        self._add({"type": "money", "amount": amount, "text": text})

    def rating(self, amount, text):
        self._add({"type": "rating", "amount": amount, "text": text})

    def flag(self, flag, text, anchor=""):
        s = {"type": "flag", "event": flag, "text": text}
        if anchor: s["anchor"] = anchor
        self._add(s)

    def wear(self, prefix, count, text):
        self._add({"type": "wear", "target": "socialrating:" + prefix + "_", "count": count, "text": text})

    def profession(self, text, prof=""):
        self._add({"type": "profession", "target": prof, "text": text})

    def reward(self, money=0, rating=0, items=None, flags=None, start=None):
        r = {}
        if money: r["money"] = money
        if rating: r["rating"] = rating
        if items: r["items"] = [i if ":" in i else "socialrating:" + i for i in items]
        if flags: r["flags"] = flags
        if start: r["start"] = start
        self.d["rewards"] = r
        return self

def offer(npc, qid, line, accept="Домовились!", decline="Не зараз.", extra_do=None):
    do = [f"start:{qid}"] + (extra_do or [])
    node(npc, f"offer:{qid}", line, [ch(accept, do=do), ch(decline)])

def write(root):
    base = os.path.join(root, "src/main/resources/data/socialrating")
    for folder, data in (("quests", QUESTS), ("dialogues", DIALOGUES), ("shops", SHOPS)):
        path = os.path.join(base, folder)
        os.makedirs(path, exist_ok=True)
        for f in os.listdir(path):
            if f.endswith(".json"): os.remove(os.path.join(path, f))
        for k, v in data.items():
            with open(os.path.join(path, k + ".json"), "w", encoding="utf-8") as fh:
                json.dump(v, fh, ensure_ascii=False, indent=1)
    print(f"quests={len(QUESTS)} dialogues={len(DIALOGUES)} shops={len(SHOPS)}")
