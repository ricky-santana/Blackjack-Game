package com.blackjack.blackjackgame.ranking.application.usecase;

import com.blackjack.blackjackgame.ranking.application.port.in.RecordResultUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.domain.model.RankingOutcome;
import com.blackjack.blackjackgame.ranking.domain.repository.RankingRepository;

import java.util.Objects;

public class RecordResultService implements RecordResultUseCase {
    private final RankingRepository rankingRepository;

    public RecordResultService(RankingRepository rankingRepository) {
        Objects.requireNonNull(rankingRepository, "Ranking repository cannot be null");
        this.rankingRepository = rankingRepository;
    }

    @Override
    public void record(String playerName, RankingOutcome outcome) {
        Objects.requireNonNull(playerName, "Player name cannot be null");
        Objects.requireNonNull(outcome, "Ranking outcome cannot be null");

        String normalizedName = playerName.strip();
        PlayerRanking playerRanking = rankingRepository.findByPlayerName(normalizedName)
                .orElseGet(() -> PlayerRanking.createNew(normalizedName));

        playerRanking.recordResult(outcome);
        rankingRepository.save(playerRanking);
    }
}
