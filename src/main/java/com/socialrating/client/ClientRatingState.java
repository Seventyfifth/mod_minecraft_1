package com.socialrating.client;

public final class ClientRatingState {
    private static int rating = 1000;
    private static int lastDelta = 0;
    private static String lastReason = "";
    private static long popupStartMs = 0L;

    // Active First-Person Meme Animation State
    private static int activeAnimId = 0;
    private static long animStartMs = 0L;
    private static long animDurationMs = 750L;

    private ClientRatingState() {}

    public static void update(int newRating, int delta, String reason, int animId) {
        rating = newRating;
        if (delta != 0 || (reason != null && !reason.isEmpty())) {
            lastDelta = delta;
            lastReason = reason == null ? "" : reason;
            popupStartMs = System.currentTimeMillis();
        }
        if (animId > 0) {
            triggerAnimation(animId);
        }
    }

    public static void triggerAnimation(int animId) {
        activeAnimId = animId;
        animStartMs = System.currentTimeMillis();
        animDurationMs = switch (animId) {
            case 1 -> 620L;  // Slap Glove whip
            case 2 -> 900L;  // Phone 3x TikTok swipes
            case 3 -> 1150L; // Turbo Vape inhale & drop
            case 4 -> 950L;  // Make-It-Rain bribe flicks
            case 5 -> 900L;  // Frantic Micro-Loan signature
            case 6 -> 750L;  // 720-deg Granny Slipper helicopter throw
            case 7 -> 850L;  // Sanity Pill toss & gulp
            case 8 -> 1050L; // Privat Coffee classy sip
            default -> 600L;
        };
    }

    public static int getRating() {
        return rating;
    }

    public static int getLastDelta() {
        return lastDelta;
    }

    public static String getLastReason() {
        return lastReason;
    }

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
