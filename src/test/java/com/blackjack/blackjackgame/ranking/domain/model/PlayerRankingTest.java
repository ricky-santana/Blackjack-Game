package com.blackjack.blackjackgame.ranking.domain.model;

import com.blackjack.blackjackgame.ranking.domain.exception.InvalidRankingStateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("PlayerRanking unit tests")
class PlayerRankingTest {

    @Test
    @DisplayName("Should create new player ranking with trimmed name and zero counters")
    void shouldCreateNewPlayerRankingWithZeroCounters() {
        PlayerRanking ranking = PlayerRanking.createNew("  Messi  ");

        assertEquals("Messi", ranking.playerName());
        assertEquals(0, ranking.gamesPlayed());
        assertEquals(0, ranking.wins());
        assertEquals(0, ranking.losses());
        assertEquals(0, ranking.draws());
        assertEquals(0.0, ranking.winRate());
    }

    @Test
    @DisplayName("Should restore player ranking from valid counters")
    void shouldRestorePlayerRankingFromValidCounters() {
        PlayerRanking ranking = PlayerRanking.from("Messi", 5, 3, 1, 1);

        assertEquals("Messi", ranking.playerName());
        assertEquals(5, ranking.gamesPlayed());
        assertEquals(3, ranking.wins());
        assertEquals(1, ranking.losses());
        assertEquals(1, ranking.draws());
        assertEquals(60.0, ranking.winRate());
    }

    @Test
    @DisplayName("Should update counters and win rate when recording wins, losses and draws")
    void shouldUpdateCountersAndWinRateWhenRecordingResults() {
        PlayerRanking ranking = PlayerRanking.createNew("Messi");

        ranking.recordResult(RankingOutcome.WIN);
        ranking.recordResult(RankingOutcome.WIN);
        ranking.recordResult(RankingOutcome.LOSS);

        assertEquals(3, ranking.gamesPlayed());
        assertEquals(2, ranking.wins());
        assertEquals(1, ranking.losses());
        assertEquals(0, ranking.draws());
        assertEquals(66.67, ranking.winRate());

        ranking.recordResult(RankingOutcome.DRAW);

        assertEquals(4, ranking.gamesPlayed());
        assertEquals(1, ranking.draws());
        assertEquals(50.0, ranking.winRate());
    }

    @Test
    @DisplayName("Should throw NullPointerException when player name is null")
    void shouldThrowNullPointerExceptionWhenPlayerNameIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> PlayerRanking.createNew(null));

        assertEquals("Player name cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw InvalidRankingStateException when player name is blank")
    void shouldThrowInvalidRankingStateExceptionWhenPlayerNameIsBlank() {
        InvalidRankingStateException exception = assertThrows(
                InvalidRankingStateException.class,
                () -> PlayerRanking.createNew("   "));

        assertEquals("Player name cannot be blank", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw InvalidRankingStateException when any counter is negative")
    void shouldThrowInvalidRankingStateExceptionWhenAnyCounterIsNegative() {
        InvalidRankingStateException exception = assertThrows(
                InvalidRankingStateException.class,
                () -> PlayerRanking.from("Messi", 1, 2, -1, 0));

        assertEquals("Ranking counters cannot be negative", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw InvalidRankingStateException when gamesPlayed does not equal sum of outcomes")
    void shouldThrowInvalidRankingStateExceptionWhenGamesPlayedDoesNotMatchSum() {
        InvalidRankingStateException exception = assertThrows(
                InvalidRankingStateException.class,
                () -> PlayerRanking.from("Messi", 10, 2, 1, 1));

        assertEquals("Games played must equal the sum of wins, losses, and draws", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw NullPointerException when recording a null outcome")
    void shouldThrowNullPointerExceptionWhenOutcomeIsNull() {
        PlayerRanking ranking = PlayerRanking.createNew("Messi");

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> ranking.recordResult(null));

        assertEquals("Ranking outcome cannot be null", exception.getMessage());
    }
}
