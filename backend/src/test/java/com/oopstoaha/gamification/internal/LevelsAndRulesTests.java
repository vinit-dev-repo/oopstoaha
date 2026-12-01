package com.oopstoaha.gamification.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.oopstoaha.gamification.Rewards.Kind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LevelsAndRulesTests {

    @ParameterizedTest
    @CsvSource({"1,0", "2,100", "3,300", "4,600", "5,1000", "8,2800", "10,4500"})
    void theCurveMatchesThePublishedTotals(int level, int xp) {
        assertThat(Levels.xpToReach(level)).isEqualTo(xp);
    }

    @Test
    void everyXpTotalMapsToExactlyOneLevelAndLevelsNeverGoDown() {
        int previous = 1;
        for (int xp = 0; xp <= 60_000; xp++) {
            int level = Levels.levelFor(xp);
            assertThat(level).isGreaterThanOrEqualTo(previous);
            assertThat(Levels.xpToReach(level)).isLessThanOrEqualTo(xp);
            assertThat(Levels.xpToReach(level + 1)).isGreaterThan(xp);
            previous = level;
        }
    }

    @Test
    void aLevelStartsExactlyAtItsThresholdAndNotOneXpEarlier() {
        for (int level = 2; level <= 200; level++) {
            assertThat(Levels.levelFor(Levels.xpToReach(level))).isEqualTo(level);
            assertThat(Levels.levelFor(Levels.xpToReach(level) - 1)).isEqualTo(level - 1);
        }
    }

    @Test
    void standingReportsProgressInsideTheLevel() {
        Levels.Standing standing = Levels.standing(2340);
        assertThat(standing.level()).isEqualTo(7);
        assertThat(standing.xpIntoLevel()).isEqualTo(240);
        assertThat(standing.xpForLevel()).isEqualTo(700);
        assertThat(standing.xpToNextLevel()).isEqualTo(460);
    }

    @Test
    void veryLargeTotalsDoNotOverflow() {
        assertThat(Levels.levelFor(2_000_000_000L)).isGreaterThan(6000);
    }

    @Test
    void fixedActivitiesPayTheirPublishedXp() {
        assertThat(Rules.baseXp(Kind.LESSON, 1, 0)).isEqualTo(10);
        assertThat(Rules.baseXp(Kind.CHECK, 1, 0)).isEqualTo(4);
        assertThat(Rules.baseXp(Kind.PUZZLE, 1, 0)).isEqualTo(15);
        assertThat(Rules.baseXp(Kind.BOSS, 1, 0)).isEqualTo(120);
    }

    @ParameterizedTest
    @CsvSource({"0,25", "50,33", "100,40", "-20,25", "900,40"})
    void labXpScalesWithTheScoreAndStaysInsideItsRange(int score, int xp) {
        assertThat(Rules.baseXp(Kind.LAB, 1, score)).isEqualTo(xp);
    }

    @ParameterizedTest
    @CsvSource({"10,0,10", "10,100,30", "10,50,20", "1,100,3"})
    void flashcardsPayOneToThreeXpACard(int cards, int recall, int xp) {
        assertThat(Rules.baseXp(Kind.FLASHCARDS, cards, recall)).isEqualTo(xp);
    }

    @Test
    void energyCapRisesAtLevelEight() {
        assertThat(Rules.energyCap(7)).isEqualTo(5);
        assertThat(Rules.energyCap(8)).isEqualTo(6);
    }
}
