package com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web.dto;

public record PlayerRankingResponseDto(
        String playerName,
        int gamesPlayed,
        int wins,
        int losses,
        int draws,
        double winRate) {}
