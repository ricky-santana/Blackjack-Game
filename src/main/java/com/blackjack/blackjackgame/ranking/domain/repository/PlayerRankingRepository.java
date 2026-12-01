package com.blackjack.blackjackgame.ranking.domain.repository;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;

import java.util.List;
import java.util.Optional;

public interface PlayerRankingRepository {
    Optional<PlayerRanking> findByPlayerName(String playerName);

    void save(PlayerRanking playerRanking);

    List<PlayerRanking> findAllOrderedByWins();
}
