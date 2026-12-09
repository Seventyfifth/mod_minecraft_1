package com.socialrating.core;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.socialrating.SocialRatingMod;
import com.socialrating.dialogue.Dialogue;
import com.socialrating.dialogue.DialogueEngine;
import com.socialrating.event.Shops;
import com.socialrating.quest.Quests;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

import java.io.Reader;
import java.util.Map;
import java.util.TreeMap;

/** Loads quests, dialogues and shops from data packs (so they can be edited without touching Java). */
public final class ContentLoader implements SimpleSynchronousResourceReloadListener {
    public static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new ContentLoader());
    }

    @Override
    public Identifier getFabricId() {
        return SocialRatingMod.id("content");
    }

    @Override
    public void reload(ResourceManager manager) {
        Quests.ALL.clear();
        DialogueEngine.DIALOGUES.clear();
        Shops.ALL.clear();
        // TreeMap → stable order (main_01, main_02 ...)
        Map<String, JsonObject> quests = new TreeMap<>();
        load(manager, "quests", quests);
        quests.forEach((id, o) -> {
            try {
                Quests.ALL.put(id, com.socialrating.quest.QuestDef.parse(id, o));
            } catch (Exception e) {
                SocialRatingMod.LOGGER.error("Bad quest {}", id, e);
            }
        });
        Map<String, JsonObject> dialogues = new TreeMap<>();
        load(manager, "dialogues", dialogues);
        dialogues.forEach((id, o) -> {
            try {
                DialogueEngine.DIALOGUES.put(id, Dialogue.parse(o));
            } catch (Exception e) {
                SocialRatingMod.LOGGER.error("Bad dialogue {}", id, e);
            }
        });
        Map<String, JsonObject> shops = new TreeMap<>();
        load(manager, "shops", shops);
        shops.forEach((id, o) -> {
            try {
                Shops.ALL.put(id, Shops.parse(o));
            } catch (Exception e) {
                SocialRatingMod.LOGGER.error("Bad shop {}", id, e);
            }
        });
        SocialRatingMod.LOGGER.info("Loaded {} quests, {} dialogues, {} shops", Quests.ALL.size(), DialogueEngine.DIALOGUES.size(), Shops.ALL.size());
    }

    private static void load(ResourceManager manager, String folder, Map<String, JsonObject> into) {
        for (Map.Entry<Identifier, Resource> e : manager.findResources(folder, id -> id.getPath().endsWith(".json")).entrySet()) {
            if (!e.getKey().getNamespace().equals(SocialRatingMod.MOD_ID)) continue;
            String path = e.getKey().getPath();
            String id = path.substring(folder.length() + 1, path.length() - 5);
            try (Reader r = e.getValue().getReader()) {
                into.put(id, JsonParser.parseReader(r).getAsJsonObject());
            } catch (Exception ex) {
                SocialRatingMod.LOGGER.error("Failed to read {}", e.getKey(), ex);
            }
        }
    }
}
