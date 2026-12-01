package com.oopstoaha.gamification.internal;

import com.oopstoaha.gamification.Rewards.Kind;
import java.util.List;
import java.util.Map;

/**
 * Every number in the reward economy, in one place. The "How rewards work" page is rendered from
 * {@link #published()}, so what learners read is what the engine does (SRS GAM-2, GAM-5, GAM-10).
 */
final class Rules {

    private Rules() {
    }

    static final int XP_LESSON = 10;
    static final int XP_CHECK = 4;
    static final int XP_LAB_MIN = 25;
    static final int XP_LAB_MAX = 40;
    static final int XP_PUZZLE = 15;
    static final int XP_BOSS = 120;
    static final int XP_PER_CARD_MIN = 1;
    static final int XP_PER_CARD_MAX = 3;
    static final int FLASHCARD_XP_DAILY_CAP = 60;

    /** Minutes counted toward the daily goal from a single activity, however long the client says it took. */
    static final int MAX_MINUTES_PER_ACTIVITY = 45;
    static final int MAX_CARDS_PER_ACTIVITY = 200;
    /** XP beyond this in one local day is recorded but held for review. */
    static final int DAILY_XP_BEFORE_HOLD = 1500;

    static final int ENERGY_CAP = 5;
    static final int ENERGY_CAP_BOOSTED = 6;
    static final int ENERGY_BOOST_LEVEL = 8;
    static final int ENERGY_REFILL_MINUTES = 60;
    static final int CARDS_PER_ENERGY = 10;

    static final int PRICE_STREAK_FREEZE = 80;
    static final int PRICE_ENERGY_REFILL = 60;
    static final int PRICE_STREAK_REPAIR = 100;
    static final int MAX_FREEZES = 2;

    static final int CHEST_DAILY_MIN_TOKENS = 20;
    static final int CHEST_DAILY_MAX_TOKENS = 60;
    static final int CHEST_DAILY_FREEZE_PERCENT = 10;
    /** Paid instead of a freeze when the learner already holds the maximum. */
    static final int CHEST_FREEZE_SUBSTITUTE_TOKENS = 40;

    static final int CHEST_RARE_MIN_TOKENS = 150;
    static final int CHEST_RARE_MAX_TOKENS = 300;
    static final int CHEST_RARE_TITLE_PERCENT = 10;
    static final int CHEST_EPIC_MIN_TOKENS = 400;
    static final int CHEST_EPIC_MAX_TOKENS = 700;
    static final int CHEST_EPIC_TITLE_PERCENT = 25;

    static final int MISSION_DAILY_BONUS_TOKENS = 30;
    static final int MISSION_COMEBACK_TOKENS = 40;
    static final int MISSION_COMEBACK_AFTER_DAYS = 7;
    static final int MISSION_COMEBACK_OPEN_DAYS = 3;
    static final int MARKS_PER_RARE_CHEST = 6;

    static final int LEAGUE_GROUP_SIZE = 30;
    static final int LEAGUE_PROMOTE_TOP = 7;
    static final int LEAGUE_DEMOTE_BELOW_RANK = 25;
    /** Fewer active learners than this in a group and the week pays no podium rewards (promotion still applies). */
    static final int LEAGUE_MIN_ACTIVE_FOR_REWARDS = 5;
    static final int LEAGUE_TOKENS_FIRST = 400;
    static final int LEAGUE_TOKENS_PODIUM = 200;
    static final int LEAGUE_TOKENS_PROMOTED = 100;

    static final int PRICE_TITLE_NIGHT_OWL = 150;

    /** Streak length → tokens granted once when it is first reached. */
    static final Map<Integer, Integer> STREAK_MILESTONES = Map.of(7, 50, 30, 200, 100, 500, 365, 1500);

    static final int AT_RISK_FROM_HOUR = 18;

    /** XP for one activity before the first-completion and daily-cap rules are applied. */
    static int baseXp(Kind kind, int units, int quality) {
        int q = Math.max(0, Math.min(100, quality));
        return switch (kind) {
            case LESSON -> XP_LESSON;
            case CHECK -> XP_CHECK;
            case LAB -> XP_LAB_MIN + Math.round((XP_LAB_MAX - XP_LAB_MIN) * q / 100f);
            case PUZZLE -> XP_PUZZLE;
            case BOSS -> XP_BOSS;
            case READING -> 0;
            case FLASHCARDS -> units * XP_PER_CARD_MIN + Math.round(units * (XP_PER_CARD_MAX - XP_PER_CARD_MIN) * q / 100f);
        };
    }

    static int energyCap(int level) {
        return level >= ENERGY_BOOST_LEVEL ? ENERGY_CAP_BOOSTED : ENERGY_CAP;
    }

    record Published(Map<String, Object> xp, Map<String, Object> levels, Map<String, Object> dailyGoal,
            Map<String, Object> streak, Map<String, Object> tokens, Map<String, Object> energy,
            Map<String, Object> dailyChest, Map<String, Object> fairPlay, Map<String, Object> chests,
            Map<String, Object> missions, Map<String, Object> league) {
    }

    static Published published() {
        return new Published(
                Map.of("lesson", XP_LESSON, "check", XP_CHECK, "labMin", XP_LAB_MIN, "labMax", XP_LAB_MAX,
                        "puzzle", XP_PUZZLE, "boss", XP_BOSS, "perCardMin", XP_PER_CARD_MIN, "perCardMax", XP_PER_CARD_MAX,
                        "flashcardDailyCap", FLASHCARD_XP_DAILY_CAP),
                Map.of("firstLevels", List.of(Levels.xpToReach(2), Levels.xpToReach(3), Levels.xpToReach(4),
                        Levels.xpToReach(5), Levels.xpToReach(10)), "stepGrowsBy", Levels.STEP),
                Map.of("choices", List.of(5, 10, 20), "maxMinutesPerActivity", MAX_MINUTES_PER_ACTIVITY),
                Map.of("milestones", new java.util.TreeMap<>(STREAK_MILESTONES), "maxFreezes", MAX_FREEZES,
                        "repairTokens", PRICE_STREAK_REPAIR, "atRiskFromHour", AT_RISK_FROM_HOUR),
                Map.of("streakFreeze", PRICE_STREAK_FREEZE, "energyRefill", PRICE_ENERGY_REFILL, "streakRepair", PRICE_STREAK_REPAIR),
                Map.of("cap", ENERGY_CAP, "boostedCap", ENERGY_CAP_BOOSTED, "boostLevel", ENERGY_BOOST_LEVEL,
                        "refillMinutes", ENERGY_REFILL_MINUTES, "cardsPerEnergy", CARDS_PER_ENERGY),
                Map.of("minTokens", CHEST_DAILY_MIN_TOKENS, "maxTokens", CHEST_DAILY_MAX_TOKENS,
                        "freezePercent", CHEST_DAILY_FREEZE_PERCENT, "freezeSubstituteTokens", CHEST_FREEZE_SUBSTITUTE_TOKENS),
                Map.of("dailyXpBeforeHold", DAILY_XP_BEFORE_HOLD),
                Map.of("rareMinTokens", CHEST_RARE_MIN_TOKENS, "rareMaxTokens", CHEST_RARE_MAX_TOKENS, "rareTitlePercent", CHEST_RARE_TITLE_PERCENT,
                        "epicMinTokens", CHEST_EPIC_MIN_TOKENS, "epicMaxTokens", CHEST_EPIC_MAX_TOKENS, "epicTitlePercent", CHEST_EPIC_TITLE_PERCENT),
                Map.of("dailyBonusTokens", MISSION_DAILY_BONUS_TOKENS, "comebackTokens", MISSION_COMEBACK_TOKENS,
                        "comebackAfterDays", MISSION_COMEBACK_AFTER_DAYS, "marksPerRareChest", MARKS_PER_RARE_CHEST),
                Map.of("groupSize", LEAGUE_GROUP_SIZE, "promoteTop", LEAGUE_PROMOTE_TOP, "demoteBelowRank", LEAGUE_DEMOTE_BELOW_RANK,
                        "minActiveForRewards", LEAGUE_MIN_ACTIVE_FOR_REWARDS, "tokensFirst", LEAGUE_TOKENS_FIRST,
                        "tokensPodium", LEAGUE_TOKENS_PODIUM, "tokensPromoted", LEAGUE_TOKENS_PROMOTED));
    }
}
