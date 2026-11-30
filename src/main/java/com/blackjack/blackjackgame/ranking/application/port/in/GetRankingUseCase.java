package com.blackjack.blackjackgame.ranking.application.port.in;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;

import java.util.List;

public interface GetRankingUseCase {
    List<PlayerRanking> getRanking();
}
