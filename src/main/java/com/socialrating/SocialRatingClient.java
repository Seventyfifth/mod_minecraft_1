package com.socialrating;

import com.socialrating.client.ClientShots;
import com.socialrating.client.ClientState;
import com.socialrating.client.HudOverlay;
import com.socialrating.client.Waypoints;
import com.socialrating.client.render.HumanoidRenderer;
import com.socialrating.client.render.Models;
import com.socialrating.client.render.SimpleRenderers;
import com.socialrating.client.screen.DialogueScreen;
import com.socialrating.client.screen.MetroScreen;
import com.socialrating.client.screen.PhoneScreen;
import com.socialrating.client.screen.ShopScreen;
import com.socialrating.client.screen.SlotScreen;
import com.socialrating.client.screen.SrScreen;
import com.socialrating.client.screen.TaxiScreen;
import com.socialrating.mob.BikeEntity;
import com.socialrating.mob.ModEntities;
import com.socialrating.net.SrNet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class SocialRatingClient implements ClientModInitializer {
    private static KeyBinding phoneKey, journalKey, mapKey;
    private static final Set<Integer> PLAYING_BIKES = new HashSet<>();

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(Models.SHAHED, Models.ShahedModel::data);
        EntityModelLayerRegistry.registerModelLayer(Models.MISSILE, Models.MissileModel::data);
        EntityModelLayerRegistry.registerModelLayer(Models.BIKE, Models.BikeModel::data);
        EntityModelLayerRegistry.registerModelLayer(Models.TAXI, Models.TaxiModel::data);
        EntityRendererRegistry.register(ModEntities.CITY_NPC, HumanoidRenderer::new);
        EntityRendererRegistry.register(ModEntities.THUG, HumanoidRenderer::new);
        EntityRendererRegistry.register(ModEntities.BOSS, HumanoidRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHAHED, SimpleRenderers.Shahed::new);
        EntityRendererRegistry.register(ModEntities.MISSILE, SimpleRenderers.Missile::new);
        EntityRendererRegistry.register(ModEntities.BIKE, SimpleRenderers.Bike::new);
        EntityRendererRegistry.register(ModEntities.TAXI, SimpleRenderers.Taxi::new);

        ClientPlayNetworking.registerGlobalReceiver(SrNet.S2C.ID, (payload, ctx) -> ctx.client().execute(() -> handle(payload.type(), payload.data())));

        HudRenderCallback.EVENT.register(HudOverlay::render);

        phoneKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.socialrating.phone", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "category.socialrating"));
        journalKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.socialrating.journal", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.socialrating"));
        mapKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.socialrating.map", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.socialrating"));
        Waypoints.init();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (phoneKey.wasPressed()) SrScreen.send("open_phone", "tab", "profile");
            while (journalKey.wasPressed()) SrScreen.send("open_phone", "tab", "quests");
            while (mapKey.wasPressed()) SrScreen.send("open_phone", "tab", "map");
            bikeMusic(mc);
        });

        if (System.getenv("SR_SHOTS") != null) ClientShots.install();
    }

    private static void handle(String type, NbtCompound n) {
        MinecraftClient mc = MinecraftClient.getInstance();
        switch (type) {
            case "hud" -> ClientState.onHud(n);
            case "toast" -> ClientState.toast(n);
            case "anim" -> ClientState.anim(n.getInt("id"));
            case "fx" -> ClientState.fx(n);
            case "dialogue" -> mc.setScreen(new DialogueScreen(n));
            case "dialogue_close" -> { if (mc.currentScreen instanceof DialogueScreen) mc.setScreen(null); }
            case "phone" -> mc.setScreen(new PhoneScreen(n));
            case "shop" -> mc.setScreen(new ShopScreen(n));
            case "metro" -> mc.setScreen(new MetroScreen(n));
            case "taxi" -> mc.setScreen(new TaxiScreen(n));
            case "slots" -> mc.setScreen(new SlotScreen(n));
            case "slot_result" -> { if (mc.currentScreen instanceof SlotScreen s) s.result(n); }
            default -> {}
        }
    }

    /** The "Слуга Народу" theme follows any ridden bicycle. */
    private static void bikeMusic(MinecraftClient mc) {
        if (mc.world == null || SocialRatingMod.SLUGA_THEME == null) return;
        for (BikeEntity b : mc.world.getEntitiesByClass(BikeEntity.class, mc.player.getBoundingBox().expand(48), e -> e.hasPassengers())) {
            if (PLAYING_BIKES.add(b.getId())) {
                mc.getSoundManager().play(new MovingSoundInstance(SocialRatingMod.SLUGA_THEME, SoundCategory.RECORDS, SoundInstance.createRandom()) {
                    {
                        this.repeat = true;
                        this.volume = 0.8f;
                        this.x = b.getX();
                        this.y = b.getY();
                        this.z = b.getZ();
                    }

                    @Override
                    public void tick() {
                        if (b.isRemoved() || !b.hasPassengers()) {
                            PLAYING_BIKES.remove(b.getId());
                            setDone();
                            return;
                        }
                        this.x = b.getX();
                        this.y = b.getY();
                        this.z = b.getZ();
                    }
                });
            }
        }
    }
}
