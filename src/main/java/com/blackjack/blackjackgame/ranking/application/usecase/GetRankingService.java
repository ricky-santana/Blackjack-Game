package com.blackjack.blackjackgame.ranking.application.usecase;

import com.blackjack.blackjackgame.ranking.application.port.in.GetRankingUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.domain.repository.RankingRepository;

import java.util.List;
import java.util.Objects;

public class GetRankingService implements GetRankingUseCase {
    private final RankingRepository rankingRepository;

    public GetRankingService(RankingRepository rankingRepository) {
        Objects.requireNonNull(rankingRepository, "Ranking repository cannot be null");
        this.rankingRepository = rankingRepository;
    }

    @Override
    public List<PlayerRanking> getRanking() {
        return rankingRepository.findAllOrderedByWins();
    }
}
