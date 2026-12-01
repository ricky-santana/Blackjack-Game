package com.blackjack.blackjackgame.ranking.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataRankingRepository extends JpaRepository<PlayerRankingEntity, Long> {
    Optional<PlayerRankingEntity> findByPlayerName(String playerName);

    List<PlayerRankingEntity> findAllByOrderByWinsDescGamesPlayedAsc();
}
