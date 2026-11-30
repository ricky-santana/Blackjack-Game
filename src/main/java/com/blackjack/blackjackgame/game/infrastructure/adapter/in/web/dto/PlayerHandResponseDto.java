package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto;

import java.util.List;

public record PlayerHandResponseDto(
        List<CardResponseDto> cards,
        int score) {}
