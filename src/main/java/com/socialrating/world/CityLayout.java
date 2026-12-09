package com.socialrating.world;

import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The map of the city: a 16 x 16 grid of 64-block cells (1024 x 1024 blocks) centred on (0, 0).
 * Every cell has a 10-wide street on its west and north edge, the remaining 54 x 54 is the lot.
 * <pre>
 *   x: west → east,  z: north → south.   cx = floorDiv(x, 64), cz = floorDiv(z, 64)
 *   cx = -8          Голосіївський ліс
 *   cx = -7          railway (Вокзал at cz -1..0)
 *   cx =  3          Dnipro river, bridges on cz -6, -1, 2, 5
 *   cx = 4..7        left bank (Троєщина / Лівобережна / Дарниця)
 * </pre>
 */
public final class CityLayout {
    public static final int CELL = 64;
    public static final int ROAD = 10;
    public static final int MIN = -8, MAX = 7;
    public static final int RIVER_CX = 3;
    public static final int RAIL_CX = -7;
    public static final int FOREST_CX = -8;
    /** World x of the two railway tracks. */
    public static final int TRACK_A = -410, TRACK_B = -400;
    public static final int BORDER = 512; // wall at x/z = -513 and 512

    public enum District {
        CENTER("Центр"), PODIL("Поділ"), PECHERSK("Печерськ"), OBOLON("Оболонь"), MIXED("Шулявка"),
        PRIVATE("Борщагівка"), TROYESHCHYNA("Троєщина"), LEFTBANK("Лівобережна"), DARNYTSIA("Дарниця"),
        INDUSTRIAL("Промзона"), FOREST("Голосіївський ліс"), RAILWAY("Залізниця"), RIVER("Дніпро"), OUTSIDE("За містом");

        public final String title;
        District(String t) { this.title = t; }
    }

    public static boolean inCity(int cx, int cz) {
        return cx >= MIN && cx <= MAX && cz >= MIN && cz <= MAX;
    }

    public static boolean isBridgeRow(int cz) {
        return cz == -6 || cz == -1 || cz == 2 || cz == 5;
    }

    public static District district(int cx, int cz) {
        if (!inCity(cx, cz)) return District.OUTSIDE;
        if (cx == RIVER_CX) return District.RIVER;
        if (cx == FOREST_CX) return District.FOREST;
        if (cx == RAIL_CX) return District.RAILWAY;
        if (cx >= 4) {
            if (cz <= -3) return District.TROYESHCHYNA;
            if (cz <= 1) return District.LEFTBANK;
            return District.DARNYTSIA;
        }
        if (cz >= 5) return District.INDUSTRIAL;
        if (cz <= -5) return District.OBOLON;
        if (cx >= 1 && cz <= -2) return District.PODIL;
        if (cx >= 1 && cz >= 1) return District.PECHERSK;
        if (cx <= -4 && cz >= 1) return District.PRIVATE;
        if (cx >= -3 && cz >= -3 && cz <= 1) return District.CENTER;
        return District.MIXED;
    }

    public static District districtAt(BlockPos pos) {
        return district(Math.floorDiv(pos.getX(), CELL), Math.floorDiv(pos.getZ(), CELL));
    }

    // ------------------------------------------------------------------ landmarks

    /** A hand-made story location occupying w x h cells. */
    public record Landmark(String id, String title, int cx, int cz, int w, int h, int rot) {
        public int originX() { return cx * CELL + ROAD; }
        public int originZ() { return cz * CELL + ROAD; }
        public int sizeX() { return w * CELL - ROAD; }
        public int sizeZ() { return h * CELL - ROAD; }
        public boolean covers(int x, int z) { return x >= cx && x < cx + w && z >= cz && z < cz + h; }

        /** Local building coords → world position (same maths as {@link Canvas}). */
        public BlockPos toWorld(int x, int y, int z) {
            int size = Math.max(sizeX(), sizeZ());
            int wx = switch (rot) { case 1 -> size - 1 - z; case 2 -> size - 1 - x; case 3 -> z; default -> x; };
            int wz = switch (rot) { case 1 -> x; case 2 -> size - 1 - z; case 3 -> size - 1 - x; default -> z; };
            return new BlockPos(originX() + wx, Canvas.GROUND + y, originZ() + wz);
        }

        /** Rotate a local yaw (0 = facing the front / north in local space) to world yaw. */
        public float worldYaw(float localYaw) { return localYaw + rot * 90f; }
    }

    public static final Map<String, Landmark> LANDMARKS = new LinkedHashMap<>();
    private static final Map<Long, Landmark> BY_CELL = new HashMap<>();

    private static void lm(String id, String title, int cx, int cz, int w, int h, int rot) {
        Landmark l = new Landmark(id, title, cx, cz, w, h, rot);
        LANDMARKS.put(id, l);
        for (int x = cx; x < cx + w; x++)
            for (int z = cz; z < cz + h; z++)
                BY_CELL.put(key(x, z), l);
    }

    static {
        // --- arrival & centre
        lm("station", "Центральний вокзал", -7, -1, 2, 2, 0);
        lm("metro_vokzalna", "Метро «Вокзальна»", -5, 0, 1, 1, 1);
        lm("ashot", "Шаурма 24/7 «У Ашота»", -4, -1, 1, 1, 1);
        lm("police", "Поліцейська дільниця", -3, -1, 1, 1, 1);
        lm("maidan", "Майдан Незалежності", -1, -1, 2, 2, 0);
        lm("privat", "ПриватБанк", -2, -1, 1, 1, 1);
        lm("atb", "АТБ-Маркет", -2, 0, 1, 1, 1);
        lm("diia", "Центр «Дія»", -2, 1, 1, 1, 0);
        lm("podatkova", "Податкова", -1, 1, 1, 1, 0);
        lm("nova_poshta", "Нова Пошта №1", -1, -2, 1, 1, 2);
        lm("metro_khreshchatyk", "Метро «Хрещатик»", 1, 0, 1, 1, 3);
        lm("casino", "Казино «Лас-Дніпро 777»", 1, -1, 1, 1, 3);
        lm("hospital", "Лікарня та ВЛК", -3, 1, 1, 1, 0);
        lm("pyzata_hata", "Кафе «Пузата Хата»", 0, -2, 1, 1, 2);
        // --- Pechersk
        lm("president", "Офіс Президента (Банкова)", 1, 1, 1, 1, 3);
        lm("court", "Печерський суд", 2, 1, 1, 1, 3);
        lm("metro_pecherska", "Метро «Печерська»", 1, 3, 1, 1, 0);
        lm("lavra", "Києво-Печерська Лавра", 2, 3, 1, 1, 3);
        lm("motherland", "Батьківщина-Мати", 2, 4, 1, 1, 3);
        lm("stadium", "НСК «Олімпійський»", -2, 2, 2, 2, 0);
        // --- Podil
        lm("metro_kontraktova", "Метро «Контрактова»", 1, -4, 1, 1, 0);
        lm("black_market", "Чорний ринок «Тінь»", 2, -3, 1, 1, 3);
        lm("radio", "Радіо «Мемне FM»", 1, -3, 1, 1, 0);
        // --- Obolon
        lm("metro_obolon", "Метро «Оболонь»", 0, -6, 1, 1, 0);
        lm("beach", "Оболонська набережна", 2, -7, 1, 1, 3);
        lm("collectors", "МФО «Швидкі Гроші»", -3, -5, 1, 1, 0);
        lm("school", "Школа №228", -1, -7, 1, 1, 0);
        // --- Left bank
        lm("metro_livoberezhna", "Метро «Лівобережна»", 4, -1, 1, 1, 1);
        lm("tec5", "ТЕЦ-5", 5, -1, 2, 2, 0);
        lm("rynok", "Троєщинський ринок", 5, -7, 2, 2, 0);
        lm("mall", "ТРЦ «Гідропарк Плаза»", 5, 3, 1, 1, 0);
        // --- private sector & south
        lm("home", "Твоя хата", -5, 3, 1, 1, 0);
        lm("granny", "Хата бабусі Галі", -6, 2, 1, 1, 0);
        lm("garages", "Гаражний кооператив «Мрія»", -4, 3, 1, 1, 0);
        lm("tck", "ТЦК та СП", -4, 5, 1, 1, 0);
        lm("poligon", "Полігон «Десна-3000»", -6, 6, 2, 2, 0);
        lm("construction", "ЖК «Бетонний Рай» (будова)", 0, 5, 1, 1, 0);
        lm("dacha", "Дача Барона", 6, 6, 1, 1, 0);
    }

    public static Landmark landmarkAt(int cx, int cz) {
        return BY_CELL.get(key(cx, cz));
    }

    public static Landmark landmark(String id) {
        return LANDMARKS.get(id);
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    public static long cellSeed(long worldSeed, int cx, int cz) {
        long h = worldSeed * 6364136223846793005L + cx * 341873128712L + cz * 132897987541L;
        h ^= (h >>> 29);
        return h * 0x9E3779B97F4A7C15L;
    }

    /** Short human description of a location, used for quest HUD and the phone map. */
    public static String describe(BlockPos pos) {
        int cx = Math.floorDiv(pos.getX(), CELL), cz = Math.floorDiv(pos.getZ(), CELL);
        Landmark l = landmarkAt(cx, cz);
        if (l != null) return l.title();
        return district(cx, cz).title;
    }
}
