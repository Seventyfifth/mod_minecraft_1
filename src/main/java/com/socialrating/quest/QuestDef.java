package com.socialrating.quest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * A quest loaded from data/socialrating/quests/*.json.
 * <pre>
 * {
 *   "title": "...", "act": 1, "type": "main" | "side", "giver": "ashot",
 *   "description": "...", "requires": ["main_02"], "min_rating": 0,
 *   "steps": [ {"type":"talk","npc":"ashot","text":"..."}, {"type":"kill","target":"thug:gopnik","count":5,"text":"..."} ],
 *   "rewards": {"money": 300, "rating": 50, "items": ["socialrating:borscht*2"], "flags": ["x"], "start": ["side_x"]},
 *   "next": "main_03", "repeatable": false
 * }
 * </pre>
 */
public final class QuestDef {
    public String id;
    public String title = "";
    public String description = "";
    public int act = 0;
    public boolean main = false;
    public String giver = "";
    public final List<String> requires = new ArrayList<>();
    public int minRating = 0;
    public final List<Step> steps = new ArrayList<>();
    public int rewardMoney, rewardRating;
    public final List<String> rewardItems = new ArrayList<>();
    public final List<String> rewardFlags = new ArrayList<>();
    public final List<String> rewardStart = new ArrayList<>();
    public String next = "";
    public boolean repeatable = false;
    public String completeText = "";

    public static final class Step {
        public String type = "talk";
        public String text = "";
        public String npc = "";
        public String anchor = "";
        public String target = "";
        public String item = "";
        public String event = "";
        public int radius = 10;
        public int count = 1;
        public int amount = 0;
    }

    public static QuestDef parse(String id, JsonObject o) {
        QuestDef q = new QuestDef();
        q.id = id;
        q.title = str(o, "title", id);
        q.description = str(o, "description", "");
        q.act = o.has("act") ? o.get("act").getAsInt() : 0;
        q.main = "main".equals(str(o, "type", "side"));
        q.giver = str(o, "giver", "");
        q.minRating = o.has("min_rating") ? o.get("min_rating").getAsInt() : 0;
        q.next = str(o, "next", "");
        q.repeatable = o.has("repeatable") && o.get("repeatable").getAsBoolean();
        q.completeText = str(o, "complete_text", "");
        if (o.has("requires")) for (JsonElement e : o.getAsJsonArray("requires")) q.requires.add(e.getAsString());
        if (o.has("steps")) {
            for (JsonElement e : o.getAsJsonArray("steps")) {
                JsonObject so = e.getAsJsonObject();
                Step s = new Step();
                s.type = str(so, "type", "talk");
                s.text = str(so, "text", "");
                s.npc = str(so, "npc", "");
                s.anchor = str(so, "anchor", "");
                s.target = str(so, "target", "");
                s.item = str(so, "item", "");
                s.event = str(so, "event", "");
                s.radius = so.has("radius") ? so.get("radius").getAsInt() : 10;
                s.count = so.has("count") ? so.get("count").getAsInt() : 1;
                s.amount = so.has("amount") ? so.get("amount").getAsInt() : 0;
                q.steps.add(s);
            }
        }
        if (o.has("rewards")) {
            JsonObject r = o.getAsJsonObject("rewards");
            q.rewardMoney = r.has("money") ? r.get("money").getAsInt() : 0;
            q.rewardRating = r.has("rating") ? r.get("rating").getAsInt() : 0;
            addAll(r, "items", q.rewardItems);
            addAll(r, "flags", q.rewardFlags);
            addAll(r, "start", q.rewardStart);
        }
        return q;
    }

    private static void addAll(JsonObject o, String key, List<String> into) {
        if (!o.has(key)) return;
        JsonArray a = o.getAsJsonArray(key);
        for (JsonElement e : a) into.add(e.getAsString());
    }

    static String str(JsonObject o, String k, String def) {
        return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : def;
    }
}
