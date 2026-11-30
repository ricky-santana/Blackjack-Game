package com.blackjack.blackjackgame.ranking.application.port.in;

import com.blackjack.blackjackgame.ranking.domain.model.RankingOutcome;

public interface RecordResultUseCase {
    void record(String playerName, RankingOutcome outcome);
}
