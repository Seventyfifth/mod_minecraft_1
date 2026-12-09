package com.socialrating.dialogue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One NPC's conversation tree, loaded from data/socialrating/dialogues/&lt;npc&gt;.json.
 * <p>
 * Node naming convention understood by the engine:
 * <ul>
 *   <li>{@code q:<quest>:<step>} – shown when the player's quest is on a "talk to this NPC" step (the step completes)</li>
 *   <li>{@code offer:<quest>} – shown when this NPC can give that quest</li>
 *   <li>{@code hub} – default node</li>
 * </ul>
 * Entries in {@code "entry"} (list of {if, node}) are checked before the hub.
 */
public final class Dialogue {
    public final Map<String, Node> nodes = new LinkedHashMap<>();
    public final List<Entry> entries = new ArrayList<>();
    public String hub = "hub";

    public record Entry(List<String> conditions, String node) {}

    public static final class Node {
        public final List<String> texts = new ArrayList<>();
        public String speaker = "";
        public final List<String> actions = new ArrayList<>();
        public final List<Choice> choices = new ArrayList<>();
    }

    public static final class Choice {
        public String text = "";
        public final List<String> conditions = new ArrayList<>();
        public final List<String> actions = new ArrayList<>();
        public String gotoNode = "";
        public String elseNode = "";
    }

    public static Dialogue parse(JsonObject o) {
        Dialogue d = new Dialogue();
        if (o.has("hub")) d.hub = o.get("hub").getAsString();
        if (o.has("entry")) {
            for (JsonElement e : o.getAsJsonArray("entry")) {
                JsonObject eo = e.getAsJsonObject();
                d.entries.add(new Entry(strings(eo, "if"), eo.get("node").getAsString()));
            }
        }
        JsonObject ns = o.getAsJsonObject("nodes");
        if (ns != null) {
            for (Map.Entry<String, JsonElement> e : ns.entrySet()) {
                JsonObject no = e.getValue().getAsJsonObject();
                Node n = new Node();
                if (no.has("text")) {
                    JsonElement t = no.get("text");
                    if (t.isJsonArray()) for (JsonElement x : t.getAsJsonArray()) n.texts.add(x.getAsString());
                    else n.texts.add(t.getAsString());
                }
                if (no.has("speaker")) n.speaker = no.get("speaker").getAsString();
                n.actions.addAll(strings(no, "do"));
                if (no.has("choices")) {
                    for (JsonElement ce : no.getAsJsonArray("choices")) {
                        JsonObject co = ce.getAsJsonObject();
                        Choice c = new Choice();
                        c.text = co.has("text") ? co.get("text").getAsString() : "...";
                        c.conditions.addAll(strings(co, "if"));
                        c.actions.addAll(strings(co, "do"));
                        c.gotoNode = co.has("goto") ? co.get("goto").getAsString() : "";
                        c.elseNode = co.has("else") ? co.get("else").getAsString() : "";
                        n.choices.add(c);
                    }
                }
                d.nodes.put(e.getKey(), n);
            }
        }
        return d;
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> l = new ArrayList<>();
        if (!o.has(key)) return l;
        JsonElement e = o.get(key);
        if (e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            for (JsonElement x : a) l.add(x.getAsString());
        } else l.add(e.getAsString());
        return l;
    }
}
