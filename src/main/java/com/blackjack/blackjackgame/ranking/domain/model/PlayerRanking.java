package com.blackjack.blackjackgame.ranking.domain.model;

import com.blackjack.blackjackgame.ranking.domain.exception.InvalidRankingStateException;

import java.util.Objects;

public class PlayerRanking {
    private static final double PERCENTAGE_PRECISION_FACTOR = 10000.0;
    private static final double PERCENTAGE_DIVISOR = 100.0;

    private final String playerName;
    private int gamesPlayed;
    private int wins;
    private int losses;
    private int draws;

    private PlayerRanking(String playerName, int gamesPlayed, int wins, int losses, int draws) {
        Objects.requireNonNull(playerName, "Player name cannot be null");

        String normalizedName = playerName.strip();
        if (normalizedName.isBlank()) {
            throw new InvalidRankingStateException("Player name cannot be blank");
        }

        validateCounters(gamesPlayed, wins, losses, draws);

        this.playerName = normalizedName;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    public static PlayerRanking createNew(String playerName) {
        return new PlayerRanking(playerName, 0, 0, 0, 0);
    }

    public static PlayerRanking from(String playerName, int gamesPlayed, int wins, int losses, int draws) {
        return new PlayerRanking(playerName, gamesPlayed, wins, losses, draws);
    }

    public void recordResult(RankingOutcome outcome) {
        Objects.requireNonNull(outcome, "Ranking outcome cannot be null");

        gamesPlayed++;
        switch (outcome) {
            case WIN -> wins++;
            case LOSS -> losses++;
            case DRAW -> draws++;
        }
    }

    public double winRate() {
        if (gamesPlayed == 0) {
            return 0.0;
        }
        return Math.round(((double) wins / gamesPlayed) * PERCENTAGE_PRECISION_FACTOR) / PERCENTAGE_DIVISOR;
    }

    public String playerName() {
        return playerName;
    }

    public int gamesPlayed() {
        return gamesPlayed;
    }

    public int wins() {
        return wins;
    }

    public int losses() {
        return losses;
    }

    public int draws() {
        return draws;
    }

    private void validateCounters(int gamesPlayed, int wins, int losses, int draws) {
        if (gamesPlayed < 0 || wins < 0 || losses < 0 || draws < 0) {
            throw new InvalidRankingStateException("Ranking counters cannot be negative");
        }
        if (gamesPlayed != wins + losses + draws) {
            throw new InvalidRankingStateException("Games played must equal the sum of wins, losses, and draws");
        }
    }
}
