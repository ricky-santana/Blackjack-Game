package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto;

public record GameResponseDto(
        String id,
        String playerNickName,
        String status,
        String finalResult,
        PlayerHandResponseDto playerHand,
        DealerHandResponseDto dealerHand) {}
