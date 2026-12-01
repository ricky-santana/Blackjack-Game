package com.blackjack.blackjackgame.ranking.application.usecase;

import com.blackjack.blackjackgame.ranking.application.port.in.GetRankingUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.domain.repository.PlayerRankingRepository;

import java.util.List;
import java.util.Objects;

public class GetRankingService implements GetRankingUseCase {
    private final PlayerRankingRepository playerRankingRepository;

    public GetRankingService(PlayerRankingRepository playerRankingRepository) {
        Objects.requireNonNull(playerRankingRepository, "Ranking repository cannot be null");
        this.playerRankingRepository = playerRankingRepository;
    }

    @Override
    public List<PlayerRanking> getRanking() {
        return playerRankingRepository.findAllOrderedByWins();
    }
}
