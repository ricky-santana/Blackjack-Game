package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto;

import java.util.List;

public record DealerHandResponseDto(
        List<CardResponseDto> visibleCards,
        int hiddenCardsCount,
        int visibleScore) {}
