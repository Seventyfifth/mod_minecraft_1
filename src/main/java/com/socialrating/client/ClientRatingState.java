package com.socialrating.client;

public final class ClientRatingState {
    private static int rating = 1000;
    private static int lastDelta = 0;
    private static String lastReason = "";
    private static String activeLaw = "СВОБОДА (Без штрафів)";
    private static String activeQuest = "Гл.1/15: Поговори в Центрі «Дія»";
    private static long popupStartMs = 0L;

    // Global RP v6.0.0 Client State
    private static int uah = 200;
    private static int bankUah = 0;
    private static int wantedStars = 0;
    private static int energy = 100;
    private static int professionId = 0;
    private static int bossesMask = 0;

    // Active First-Person Meme Animation State
    private static int activeAnimId = 0;
    private static long animStartMs = 0L;
    private static long animDurationMs = 750L;

    private ClientRatingState() {}

    public static void update(int newRating, int delta, String reason, int animId, String law, String quest) {
        rating = newRating;
        if (law != null && !law.isEmpty()) {
            activeLaw = law;
        }
        if (quest != null && !quest.isEmpty()) {
            activeQuest = quest;
        }
        if (delta != 0 || (reason != null && !reason.isEmpty())) {
            lastDelta = delta;
            lastReason = reason == null ? "" : reason;
            popupStartMs = System.currentTimeMillis();
        }
        if (animId > 0) {
            triggerAnimation(animId);
        }
    }

    public static void updateRp(int newUah, int newBank, int newWanted, int newEnergy, int newProf, int newBossesMask) {
        uah = newUah;
        bankUah = newBank;
        wantedStars = newWanted;
        energy = newEnergy;
        professionId = newProf;
        bossesMask = newBossesMask;
    }

    public static int getUah() { return uah; }
    public static int getBankUah() { return bankUah; }
    public static int getWantedStars() { return wantedStars; }
    public static int getEnergy() { return energy; }
    public static int getProfessionId() { return professionId; }
    public static int getBossesMask() { return bossesMask; }
    public static int getDefeatedBossesCount() { return Integer.bitCount(bossesMask & 0xF); }

    public static String getActiveLaw() { return activeLaw; }
    public static String getActiveQuest() { return activeQuest; }

    public static void triggerAnimation(int animId) {
        activeAnimId = animId;
        animStartMs = System.currentTimeMillis();
        animDurationMs = switch (animId) {
            case 1 -> 620L;
            case 2 -> 900L;
            case 3 -> 1150L;
            case 4 -> 950L;
            case 5 -> 900L;
            case 6 -> 750L;
            case 7 -> 850L;
            case 8 -> 1050L;
            case 9 -> 950L;
            case 10 -> 850L;
            case 11 -> 800L;
            case 12 -> 850L;
            case 13 -> 900L;
            case 14 -> 900L;
            case 15 -> 750L;
            case 16 -> 1000L;
            case 17 -> 900L;
            case 18 -> 950L;
            case 19 -> 850L; // Flipper Zero scan
            case 20 -> 700L; // Handcuffs snap
            case 21 -> 900L; // Energy Drink chug
            case 22 -> 850L; // Tax Hammer slam
            case 23 -> 900L; // Gold Chain flex
            case 24 -> 900L; // Cyber Battery surge
            default -> 600L;
        };
    }

    public static int getRating() { return rating; }
    public static int getLastDelta() { return lastDelta; }
    public static String getLastReason() { return lastReason; }

    public static float getPopupProgress() {
        long elapsed = System.currentTimeMillis() - popupStartMs;
        if (elapsed < 0 || elapsed > 3400L) return -1.0f;
        return elapsed / 3400.0f;
    }

    public static int getActiveAnimId() {
        long elapsed = System.currentTimeMillis() - animStartMs;
        if (elapsed < 0 || elapsed > animDurationMs) return 0;
        return activeAnimId;
    }

    public static float getAnimProgress() {
        long elapsed = System.currentTimeMillis() - animStartMs;
        if (elapsed < 0 || elapsed > animDurationMs) return 0.0f;
        return Math.min(1.0f, Math.max(0.0f, (float) elapsed / (float) animDurationMs));
    }
}
