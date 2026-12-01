package com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web.mapper;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web.dto.PlayerRankingResponseDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class RankingWebMapper {

    public PlayerRankingResponseDto toResponse(PlayerRanking playerRanking) {
        Objects.requireNonNull(playerRanking, "Player ranking cannot be null");

        return new PlayerRankingResponseDto(
                playerRanking.playerName(),
                playerRanking.gamesPlayed(),
                playerRanking.wins(),
                playerRanking.losses(),
                playerRanking.draws(),
                playerRanking.winRate());
    }

    public List<PlayerRankingResponseDto> toResponseList(List<PlayerRanking> rankings) {
        Objects.requireNonNull(rankings, "Rankings list cannot be null");

        return rankings.stream()
                .map(this::toResponse)
                .toList();
    }
}
