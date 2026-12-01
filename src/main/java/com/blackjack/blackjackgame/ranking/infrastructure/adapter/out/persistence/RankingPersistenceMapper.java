package com.blackjack.blackjackgame.ranking.infrastructure.adapter.out.persistence;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class RankingPersistenceMapper {

    public PlayerRankingEntity toNewEntity(PlayerRanking playerRanking) {
        Objects.requireNonNull(playerRanking, "Player ranking cannot be null");

        return new PlayerRankingEntity(
                null,
                playerRanking.playerName(),
                playerRanking.gamesPlayed(),
                playerRanking.wins(),
                playerRanking.losses(),
                playerRanking.draws(),
                null);
    }

    public PlayerRanking toDomain(PlayerRankingEntity entity) {
        Objects.requireNonNull(entity, "Player ranking entity cannot be null");

        return PlayerRanking.from(
                entity.getPlayerName(),
                entity.getGamesPlayed(),
                entity.getWins(),
                entity.getLosses(),
                entity.getDraws());
    }
}
