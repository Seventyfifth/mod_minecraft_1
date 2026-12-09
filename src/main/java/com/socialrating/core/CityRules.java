package com.socialrating.core;

import com.socialrating.SocialRatingMod;
import com.socialrating.event.AirRaids;
import com.socialrating.event.CityEvents;
import com.socialrating.event.Poligon;
import com.socialrating.event.Travel;
import com.socialrating.item.ModArmor;
import com.socialrating.item.ModItems;
import com.socialrating.mob.ThugEntity;
import com.socialrating.quest.QuestDef;
import com.socialrating.quest.Quests;
import com.socialrating.world.CityLayout;
import com.socialrating.world.Landmarks;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameRules;

/**
 * Rules of the city world: first join, spawn, gamerules, building protection, landmark discovery,
 * police / patrol / gang spawning, periodic HUD sync and armour bonuses.
 */
public final class CityRules {
    private CityRules() {}

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(CityRules::onStart);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> onJoin(handler.player)));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) -> Hud.sync(newP));

        // police beat suspects down to low health – they arrest instead of killing
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity p && source.getAttacker() instanceof ThugEntity t && t.variant().equals("police")) {
                p.setHealth(6f);
                com.socialrating.event.Court.arrest(p);
                return false;
            }
            return true;
        });

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
            if (world.isClient || player.isCreative() || !SocialRatingMod.isCityWorld(world.getServer())) return true;
            if (world.getRegistryKey() != net.minecraft.world.World.OVERWORLD) return true;
            if (buildable(pos)) return true;
            if (player instanceof ServerPlayerEntity sp) Econ.actionBar(sp, "§7Це міське майно. Будувати можна на своїй ділянці.");
            return false;
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient || player.isCreative()) return ActionResult.PASS;
            if (!(player.getStackInHand(hand).getItem() instanceof BlockItem)) return ActionResult.PASS;
            if (world.getServer() == null || !SocialRatingMod.isCityWorld(world.getServer())) return ActionResult.PASS;
            if (world.getRegistryKey() != net.minecraft.world.World.OVERWORLD) return ActionResult.PASS;
            if (player.isSneaking() || world.getBlockState(hit.getBlockPos()).hasBlockEntity()) {
                if (buildable(hit.getBlockPos().offset(hit.getSide()))) return ActionResult.PASS;
            }
            if (buildable(hit.getBlockPos().offset(hit.getSide()))) return ActionResult.PASS;
            return world.getBlockState(hit.getBlockPos()).hasBlockEntity() ? ActionResult.PASS : ActionResult.FAIL;
        });
    }

    /** Players may build on their home plot and outside the city wall. */
    public static boolean buildable(BlockPos pos) {
        int cx = Math.floorDiv(pos.getX(), CityLayout.CELL), cz = Math.floorDiv(pos.getZ(), CityLayout.CELL);
        if (!CityLayout.inCity(cx, cz)) return Math.abs(pos.getX()) > CityLayout.BORDER + 2 || Math.abs(pos.getZ()) > CityLayout.BORDER + 2;
        CityLayout.Landmark lm = CityLayout.landmarkAt(cx, cz);
        return lm != null && lm.id().equals("home");
    }

    private static void onStart(MinecraftServer server) {
        if (!SocialRatingMod.isCityWorld(server)) return;
        ServerWorld w = server.getOverworld();
        GameRules r = w.getGameRules();
        r.get(GameRules.DO_INSOMNIA).set(false, server);
        r.get(GameRules.DO_PATROL_SPAWNING).set(false, server);
        r.get(GameRules.DO_TRADER_SPAWNING).set(false, server);
        r.get(GameRules.KEEP_INVENTORY).set(true, server);
        r.get(GameRules.DO_FIRE_TICK).set(false, server);
        r.get(GameRules.DO_MOB_GRIEFING).set(false, server);
        CityState cs = CityState.get(server);
        if (!cs.spawnInitialised) {
            BlockPos spawn = Landmarks.anchor("station.spawn");
            if (spawn != null) w.setSpawnPos(spawn, 270f);
            cs.spawnInitialised = true;
            cs.markDirty();
        }
    }

    private static void onJoin(ServerPlayerEntity p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        if (!SocialRatingMod.isCityWorld(server)) {
            Econ.chat(p, "§e[Social Rating 3000] §fЦей світ звичайний. Щоб грати в сюжет, створи новий світ з типом §6«Місто»§f (Більше налаштувань світу → Тип світу).");
            return;
        }
        boolean fresh = !CityState.known(p);
        PlayerData d = CityState.of(p);
        if (fresh) {
            BlockPos spawn = Landmarks.anchor("station.spawn");
            if (spawn != null) p.teleport(server.getOverworld(), spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, 270f, 0f);
            Econ.give(p, new ItemStack(ModItems.SMARTPHONE));
            Econ.give(p, new ItemStack(ModItems.TRAIN_TICKET));
            Econ.give(p, new ItemStack(ModItems.SHAWARMA, 2));
            Ui.banner(p, "§e§lКИЇВ", "§fЛаскаво просимо до міста");
            Quests.start(p, Quests.FIRST);
        } else if (d.questStep.isEmpty() && !d.questsDone.contains(Quests.FIRST)) {
            Quests.start(p, Quests.FIRST);
        }
        Hud.sync(p);
    }

    // ------------------------------------------------------------------ periodic

    public static void tick(MinecraftServer server) {
        if (!SocialRatingMod.isCityWorld(server)) return;
        int t = server.getTicks();
        ServerWorld w = server.getOverworld();
        long time = w.getTime();
        if (t % 20 == 0) {
            for (ServerPlayerEntity p : w.getPlayers()) {
                PlayerData d = CityState.of(p);
                // discovery
                int cx = Math.floorDiv(p.getBlockX(), CityLayout.CELL), cz = Math.floorDiv(p.getBlockZ(), CityLayout.CELL);
                CityLayout.Landmark lm = CityLayout.landmarkAt(cx, cz);
                if (lm != null) Travel.discover(p, lm);
                Quests.checkPassive(p);
                // wanted decay
                if (d.wanted > 0 && time > d.wantedDecayAt) {
                    d.wanted--;
                    d.wantedDecayAt = time + 20 * 90;
                    Econ.actionBar(p, d.wanted == 0 ? "§aТебе більше не шукають" : "§eРозшук слабшає: " + "★".repeat(d.wanted));
                }
                // quest-driven enemy presence: keep a few targets around "kill" steps with an anchor
                for (String q : Quests.activeIds(p)) {
                    QuestDef.Step s = Quests.currentStep(p, q);
                    if (s == null || !s.type.equals("kill") || s.anchor.isEmpty() || !s.target.startsWith("thug:")) continue;
                    BlockPos a = Quests.target(s);
                    if (a == null || !p.getBlockPos().isWithinDistance(a, 40)) continue;
                    String variant = s.target.substring(5);
                    if (variant.equals("any") || variant.equals("*")) variant = "gopnik";
                    int have = w.getEntitiesByClass(ThugEntity.class, new Box(a).expand(40), e -> e.isAlive()).size();
                    if (have < 4 && t % 100 == 0) com.socialrating.event.CityEvents.spawnNear(w, p, variant, 1);
                }
            }
        }
        if (t % 40 == 0) {
            for (ServerPlayerEntity p : w.getPlayers()) {
                ModArmor.tickBonuses(p, time);
                Hud.sync(p);
            }
        }
        if (t % 600 == 0) {
            long tod = w.getTimeOfDay() % 24000;
            boolean night = tod > 13000 && tod < 23000;
            for (ServerPlayerEntity p : w.getPlayers()) {
                if (p.isSpectator() || p.getY() < 58) continue;
                PlayerData d = CityState.of(p);
                int around = w.getEntitiesByClass(ThugEntity.class, p.getBoundingBox().expand(40), e -> true).size();
                // police patrols for wanted players
                if (d.wanted > 0 && around < d.wanted + 1) CityEvents.spawnNear(w, p, "police", Math.min(3, d.wanted));
                // TCK patrols in the south and occasionally elsewhere
                CityLayout.District dist = CityLayout.districtAt(p.getBlockPos());
                if (Poligon.tckWants(p) && (dist == CityLayout.District.INDUSTRIAL || dist == CityLayout.District.PRIVATE || w.random.nextInt(8) == 0) && around < 3)
                    CityEvents.spawnNear(w, p, "tck", 1);
                // gangs at night
                if (night && around < 3 && Quests.done(p, "main_03") && !AirRaids.active()) {
                    switch (dist) {
                        case TROYESHCHYNA, DARNYTSIA, INDUSTRIAL -> CityEvents.spawnNear(w, p, w.random.nextBoolean() ? "gopnik" : "marauder", 2);
                        case MIXED, OBOLON, LEFTBANK -> { if (w.random.nextInt(3) == 0) CityEvents.spawnNear(w, p, "gopnik", 1); }
                        default -> {}
                    }
                }
            }
        }
    }
}
