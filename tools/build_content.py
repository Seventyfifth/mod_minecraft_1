"""Builds all story content JSON. Usage: python3 tools/build_content.py"""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
import dsl
import story_act1_2, story_act3_6, world_npcs  # noqa: F401  (they register content on import)

# --- validation -------------------------------------------------------------------
problems = 0
for qid, q in dsl.QUESTS.items():
    for i, s in enumerate(q["steps"]):
        if s["type"] == "talk" and f"q:{qid}:{i}" not in dsl.DIALOGUES[s["npc"]]["nodes"]:
            print("missing talk node", qid, i, s["npc"]); problems += 1
    if q.get("next") and q["next"] not in dsl.QUESTS:
        print("bad next", qid, q["next"]); problems += 1
for npc, d in dsl.DIALOGUES.items():
    for k, n in d["nodes"].items():
        for c in n.get("choices", []):
            for key in ("goto", "else"):
                t = c.get(key)
                if t and t not in d["nodes"]:
                    print("bad", key, npc, k, "->", t); problems += 1
print("problems:", problems)
dsl.write(os.path.join(os.path.dirname(__file__), ".."))
