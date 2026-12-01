package com.oopstoaha.gamification.internal;

/**
 * The published level curve: level 2 needs 100 XP, and each level after that needs 100 XP more than
 * the one before (100, 200, 300, …). Total XP to reach level L is 50 · (L − 1) · L.
 */
final class Levels {

    static final int STEP = 100;

    private Levels() {
    }

    static int xpToReach(int level) {
        return STEP / 2 * (level - 1) * level;
    }

    static int levelFor(long xp) {
        // Solve 50·(L−1)·L ≤ xp for the largest whole L, then correct for floating-point rounding.
        int level = (int) ((1 + Math.sqrt(1 + 8.0 * xp / STEP)) / 2);
        while (xpToReach(level + 1) <= xp) {
            level++;
        }
        while (level > 1 && xpToReach(level) > xp) {
            level--;
        }
        return Math.max(1, level);
    }

    record Standing(int level, int xpIntoLevel, int xpForLevel) {

        int xpToNextLevel() {
            return xpForLevel - xpIntoLevel;
        }
    }

    static Standing standing(long xp) {
        int level = levelFor(xp);
        int floor = xpToReach(level);
        return new Standing(level, (int) (xp - floor), xpToReach(level + 1) - floor);
    }
}
