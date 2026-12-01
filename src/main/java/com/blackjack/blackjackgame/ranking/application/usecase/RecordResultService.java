package com.blackjack.blackjackgame.ranking.application.usecase;

import com.blackjack.blackjackgame.ranking.application.port.in.RecordResultUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.domain.model.RankingOutcome;
import com.blackjack.blackjackgame.ranking.domain.repository.PlayerRankingRepository;

import java.util.Objects;

public class RecordResultService implements RecordResultUseCase {
    private final PlayerRankingRepository playerRankingRepository;

    public RecordResultService(PlayerRankingRepository playerRankingRepository) {
        Objects.requireNonNull(playerRankingRepository, "Ranking repository cannot be null");
        this.playerRankingRepository = playerRankingRepository;
    }

    @Override
    public void record(String playerName, RankingOutcome outcome) {
        Objects.requireNonNull(playerName, "Player name cannot be null");
        Objects.requireNonNull(outcome, "Ranking outcome cannot be null");

        String normalizedName = playerName.strip();
        PlayerRanking playerRanking = playerRankingRepository.findByPlayerName(normalizedName)
                .orElseGet(() -> PlayerRanking.createNew(normalizedName));

        playerRanking.recordResult(outcome);
        playerRankingRepository.save(playerRanking);
    }
}
