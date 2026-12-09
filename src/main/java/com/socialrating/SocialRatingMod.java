package com.socialrating;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.socialrating.block.ModBlocks;
import com.socialrating.core.CityRules;
import com.socialrating.core.CityState;
import com.socialrating.core.ContentLoader;
import com.socialrating.core.Econ;
import com.socialrating.core.Hud;
import com.socialrating.core.PlayerData;
import com.socialrating.dialogue.DialogueEngine;
import com.socialrating.event.AirRaids;
import com.socialrating.event.BlockHooks;
import com.socialrating.event.Bosses;
import com.socialrating.event.CityEvents;
import com.socialrating.event.Court;
import com.socialrating.event.Jobs;
import com.socialrating.event.Metro;
import com.socialrating.event.Phone;
import com.socialrating.event.Poligon;
import com.socialrating.event.Shops;
import com.socialrating.event.Travel;
import com.socialrating.item.ModItems;
import com.socialrating.mob.ModEntities;
import com.socialrating.net.SrNet;
import com.socialrating.npc.NpcManager;
import com.socialrating.quest.QuestDef;
import com.socialrating.quest.Quests;
import com.socialrating.world.CityChunkGenerator;
import com.socialrating.world.CityLayout;
import com.socialrating.world.Landmarks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SocialRatingMod implements ModInitializer {
    public static final String MOD_ID = "socialrating";
    public static final Logger LOGGER = LoggerFactory.getLogger("SocialRating3000");

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static SoundEvent KOLO_COFFEE, KOLO_DEAL, KOLO_ANGRY, KOLO_IDLE, SLUGA_THEME;

    private static SoundEvent sound(String name) {
        Identifier i = id(name);
        return Registry.register(Registries.SOUND_EVENT, i, SoundEvent.of(i));
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.CHUNK_GENERATOR, id("city"), CityChunkGenerator.CODEC);
        KOLO_COFFEE = sound("kolomoysky_coffee");
        KOLO_DEAL = sound("kolomoysky_deal");
        KOLO_ANGRY = sound("kolomoysky_angry");
        KOLO_IDLE = sound("kolomoysky_idle");
        SLUGA_THEME = sound("sluga_naroda_theme");

        ModBlocks.init();
        ModItems.init();
        ModEntities.init();
        SrNet.init();
        ContentLoader.init();
        DialogueEngine.init();
        Shops.init();
        Phone.init();
        Metro.init();
        Travel.init();
        BlockHooks.init();
        CityRules.init();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!isCityWorld(server)) return;
            try {
                CityRules.tick(server);
                NpcManager.tick(server);
                Bosses.tick(server);
                AirRaids.tick(server);
                CityEvents.tick(server);
                Court.tick(server);
                Poligon.tick(server);
                Jobs.tick(server);
                Metro.tick(server);
            } catch (Exception e) {
                LOGGER.error("City tick failed", e);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> NpcManager.clear());

        CommandRegistrationCallback.EVENT.register((dispatcher, reg, env) -> dispatcher.register(CommandManager.literal("sr")
                .executes(c -> help(c.getSource()))
                .then(CommandManager.literal("phone").executes(c -> { Phone.open(c.getSource().getPlayerOrThrow(), "profile"); return 1; }))
                .then(CommandManager.literal("quests").executes(c -> { Phone.open(c.getSource().getPlayerOrThrow(), "quests"); return 1; }))
                .then(CommandManager.literal("rebuild").executes(c -> rebuild(c.getSource(), false))
                        .then(CommandManager.literal("confirm").executes(c -> rebuild(c.getSource(), true))))
                .then(CommandManager.literal("skip").requires(s -> s.hasPermissionLevel(2)).executes(c -> {
                    ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                    PlayerData d = CityState.of(p);
                    if (!d.tracked.isEmpty()) Quests.advance(p, d.tracked);
                    return 1;
                }))
                .then(CommandManager.literal("start").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("quest", StringArgumentType.word()).executes(c -> {
                            ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
                            String q = StringArgumentType.getString(c, "quest");
                            CityState.of(p).questsDone.remove(q);
                            CityState.of(p).questStep.remove(q);
                            Quests.start(p, q);
                            return 1;
                        })))
                .then(CommandManager.literal("money").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer()).executes(c -> {
                            Econ.addMoney(c.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(c, "amount"), "адмін");
                            return 1;
                        })))
                .then(CommandManager.literal("rating").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer()).executes(c -> {
                            Econ.addRating(c.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(c, "amount"), "адмін");
                            return 1;
                        })))
                .then(CommandManager.literal("raid").requires(s -> s.hasPermissionLevel(2)).executes(c -> { AirRaids.start(c.getSource().getServer(), false); return 1; }))
                .then(CommandManager.literal("blackout").requires(s -> s.hasPermissionLevel(2)).executes(c -> { CityEvents.startBlackout(c.getSource().getServer(), 180); return 1; }))
                .then(CommandManager.literal("boss").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("id", StringArgumentType.word()).executes(c -> {
                            Bosses.startFight(c.getSource().getPlayerOrThrow(), StringArgumentType.getString(c, "id"));
                            return 1;
                        })))
                .then(CommandManager.literal("tp").requires(s -> s.hasPermissionLevel(2))
                        .then(CommandManager.argument("place", StringArgumentType.word()).executes(c -> {
                            String pl = StringArgumentType.getString(c, "place");
                            BlockPos t = pl.contains(".") ? Landmarks.anchor(pl) : (CityLayout.landmark(pl) == null ? null : Travel.entrance(CityLayout.landmark(pl)));
                            if (t != null) Travel.teleport(c.getSource().getPlayerOrThrow(), t, 0);
                            return 1;
                        })))));

        if (System.getenv("SR_SMOKE") != null) SmokeTest.install();
        LOGGER.info("Social Rating 3000 initialised");
    }

    private static long lastRebuild = 0;

    /** /sr rebuild: re-generates the landmark (or city block) the player stands in with the current mod version. */
    private static int rebuild(ServerCommandSource src, boolean confirm) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity p = src.getPlayerOrThrow();
        net.minecraft.server.world.ServerWorld w = p.getServerWorld();
        if (!isCityWorld(src.getServer()) || w != src.getServer().getOverworld()) {
            src.sendError(Text.literal("Працює лише у світі «Місто»."));
            return 0;
        }
        int cx = Math.floorDiv(p.getBlockX(), CityLayout.CELL), cz = Math.floorDiv(p.getBlockZ(), CityLayout.CELL);
        CityLayout.Landmark lm = CityLayout.landmarkAt(cx, cz);
        int x0 = lm != null ? lm.cx() : cx, z0 = lm != null ? lm.cz() : cz;
        int x1 = lm != null ? lm.cx() + lm.w() : cx + 1, z1 = lm != null ? lm.cz() + lm.h() : cz + 1;
        String what = lm != null ? "«" + lm.title() + "»" : "цей квартал (" + CityLayout.district(cx, cz).title + ")";
        if (!confirm) {
            src.sendFeedback(() -> Text.literal("§eПеребудувати " + what + " за новою версією моду?\n"
                    + "§7Будівлі, скрині й таблички тут буде створено заново; все, що ти будував тут сам, зникне.\n"
                    + "§7Прогрес, гроші й квести не зміняться.\n§fПідтвердь: §a/sr rebuild confirm"), false);
            return 1;
        }
        long now = w.getTime();
        if (now - lastRebuild < 20 * 15) {
            src.sendError(Text.literal("Зачекай кілька секунд перед наступною перебудовою."));
            return 0;
        }
        lastRebuild = now;
        int ch = CityLayout.CELL / 16, n = 0;
        for (int x = x0 * ch; x < x1 * ch; x++)
            for (int z = z0 * ch; z < z1 * ch; z++)
                if (com.socialrating.world.CityChunkGenerator.rebuild(w, x, z)) n++;
        // don't leave anyone stuck inside a wall
        for (ServerPlayerEntity pl : w.getPlayers()) {
            if (!w.isSpaceEmpty(pl)) {
                int y = w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pl.getBlockX(), pl.getBlockZ());
                pl.teleport(w, pl.getX(), y, pl.getZ(), pl.getYaw(), pl.getPitch());
            }
        }
        int done = n;
        src.sendFeedback(() -> Text.literal("§aГотово: " + what + " перебудовано (" + done + " чанків)."), true);
        return 1;
    }

    private static int help(ServerCommandSource src) {
        src.sendFeedback(() -> Text.literal("""
                §6§lSocial Rating 3000 — Місто
                §e/sr phone §f— смартфон «Дія»
                §e/sr quests §f— журнал квестів
                §e/sr rebuild §f— перебудувати місце, де стоїш, за новою версією моду
                §7Адмін: /sr skip, /sr start <квест>, /sr money <n>, /sr rating <n>,
                §7/sr raid, /sr blackout, /sr boss <id>, /sr tp <місце>"""), false);
        return 1;
    }

    public static boolean isCityWorld(MinecraftServer server) {
        return server != null && server.getOverworld() != null && server.getOverworld().getChunkManager().getChunkGenerator() instanceof CityChunkGenerator;
    }

    /** CI helper: generate every landmark, validate content, run a few ticks, then stop the server. */
    static final class SmokeTest {
        private static int ticks = 0;
        private static boolean done = false;

        static void install() {
            ServerLifecycleEvents.SERVER_STARTED.register(server -> {
                long t0 = System.currentTimeMillis();
                ServerWorld w = server.getOverworld();
                LOGGER.info("SR_SMOKE city world = {}", isCityWorld(server));
                int n = 0;
                for (CityLayout.Landmark lm : CityLayout.LANDMARKS.values()) {
                    for (int dx = 0; dx < lm.w() * 4; dx += 2)
                        for (int dz = 0; dz < lm.h() * 4; dz += 2) {
                            w.getChunk((lm.cx() * 64 >> 4) + dx, (lm.cz() * 64 >> 4) + dz, ChunkStatus.FULL, true);
                            n++;
                        }
                }
                for (int chx = -36; chx <= 36; chx += 3) w.getChunk(chx, 2, ChunkStatus.FULL, true);
                for (int chz = -36; chz <= 36; chz += 3) w.getChunk(13, chz, ChunkStatus.FULL, true);
                LOGGER.info("SR_SMOKE generated {} landmark chunks in {} ms", n, System.currentTimeMillis() - t0);
                validate();
                reachability(w);
                try {
                    CityLayout.Landmark md = CityLayout.landmark("maidan");
                    long r0 = System.currentTimeMillis();
                    int ok = 0;
                    for (int dx = 0; dx < 4; dx++)
                        if (com.socialrating.world.CityChunkGenerator.rebuild(w, (md.cx() * 64 >> 4) + 4 + dx, (md.cz() * 64 >> 4) + 4)) ok++;
                    LOGGER.info("SR_SMOKE rebuild test: {}/4 chunks in {} ms", ok, System.currentTimeMillis() - r0);
                } catch (Exception e) {
                    LOGGER.error("SR_PLAY_FAIL rebuild crashed", e);
                }
                try {
                    Playthrough.run(w);
                } catch (Exception e) {
                    LOGGER.error("SR_PLAY_FAIL crashed", e);
                }
            });
            ServerTickEvents.END_SERVER_TICK.register(server -> {
                if (done) return;
                if (++ticks == 200) {
                    done = true;
                    LOGGER.info("SR_SMOKE_OK");
                    server.stop(false);
                }
            });
        }

        private static boolean passable(ServerWorld w, BlockPos p) {
            var st = w.getBlockState(p);
            var b = st.getBlock();
            if (b instanceof net.minecraft.block.DoorBlock || b instanceof net.minecraft.block.FenceGateBlock || b instanceof net.minecraft.block.TrapdoorBlock) return true;
            String id = net.minecraft.registry.Registries.BLOCK.getId(b).getPath();
            if (id.equals("metro_turnstile") || id.equals("boss_gate") || id.equals("vault_door")) return true;
            return st.getCollisionShape(w, p).isEmpty();
        }

        /** Every story NPC must stand in free space and be reachable from the open sky (not sealed in glass/walls). */
        static void reachability(ServerWorld w) {
            int bad = 0;
            for (var d : com.socialrating.npc.NpcDefs.ALL.values()) {
                BlockPos a = Landmarks.anchor(d.anchor());
                if (a == null) continue;
                if (!passable(w, a) || !passable(w, a.up())) {
                    LOGGER.warn("SR_REACH npc {} stands inside a block at {} ({})", d.id(), a, w.getBlockState(a).getBlock());
                    bad++;
                    continue;
                }
                java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>();
                java.util.HashSet<Long> seen = new java.util.HashSet<>();
                q.add(a);
                seen.add(a.asLong());
                boolean sky = false;
                while (!q.isEmpty() && seen.size() < 80000) {
                    BlockPos c = q.poll();
                    if (c.getY() >= w.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, c.getX(), c.getZ())) { sky = true; break; }
                    for (net.minecraft.util.math.Direction dir : net.minecraft.util.math.Direction.values()) {
                        BlockPos nb = c.offset(dir);
                        if (Math.abs(nb.getX() - a.getX()) > 160 || Math.abs(nb.getZ() - a.getZ()) > 160 || nb.getY() < 0) continue;
                        if (seen.add(nb.asLong()) && passable(w, nb)) q.add(nb);
                    }
                }
                if (!sky) { LOGGER.warn("SR_REACH npc {} at {} is sealed in (explored {} cells)", d.id(), a, seen.size()); bad++; }
            }
            LOGGER.info("SR_REACH checked {} NPCs, problems: {}", com.socialrating.npc.NpcDefs.ALL.size(), bad);
        }

        /** Every quest talk step must have a dialogue node; every anchor must resolve. */
        static void validate() {
            int problems = 0;
            for (QuestDef q : Quests.ALL.values()) {
                for (int i = 0; i < q.steps.size(); i++) {
                    QuestDef.Step s = q.steps.get(i);
                    if (s.type.equals("talk")) {
                        var d = DialogueEngine.DIALOGUES.get(s.npc);
                        if (d == null || !d.nodes.containsKey("q:" + q.id + ":" + i)) {
                            LOGGER.warn("SR_CONTENT missing dialogue node q:{}:{} in {}", q.id, i, s.npc);
                            problems++;
                        }
                    }
                    if (!s.anchor.isEmpty() && Quests.target(s) == null) {
                        LOGGER.warn("SR_CONTENT bad anchor {} in {}", s.anchor, q.id);
                        problems++;
                    }
                    if (s.type.equals("boss") && !s.target.equals("shahed_mother") && Bosses.def(s.target) == null) {
                        LOGGER.warn("SR_CONTENT unknown boss {} in {}", s.target, q.id);
                        problems++;
                    }
                }
                if (!q.next.isEmpty() && Quests.get(q.next) == null) { LOGGER.warn("SR_CONTENT bad next {} in {}", q.next, q.id); problems++; }
                for (String it : q.rewardItems) if (Quests.parseStack(it).isEmpty()) { LOGGER.warn("SR_CONTENT bad reward item {} in {}", it, q.id); problems++; }
            }
            for (var e : DialogueEngine.DIALOGUES.entrySet())
                for (var node : e.getValue().nodes.values())
                    for (var ch : node.choices)
                        if (!ch.gotoNode.isEmpty() && !e.getValue().nodes.containsKey(ch.gotoNode)) {
                            LOGGER.warn("SR_CONTENT dialogue {} goto missing node {}", e.getKey(), ch.gotoNode);
                            problems++;
                        }
            for (var d : com.socialrating.npc.NpcDefs.ALL.values())
                if (Landmarks.anchor(d.anchor()) == null) { LOGGER.warn("SR_CONTENT npc {} bad anchor {}", d.id(), d.anchor()); problems++; }
            LOGGER.info("SR_CONTENT {} quests, {} dialogues, {} shops, problems: {}", Quests.ALL.size(), DialogueEngine.DIALOGUES.size(), Shops.ALL.size(), problems);
        }
    }

    @SuppressWarnings("unused")
    private static void touch() { Hud.class.getName(); }
}
