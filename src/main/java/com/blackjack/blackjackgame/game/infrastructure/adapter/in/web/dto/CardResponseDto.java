package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CardResponseDto(
        String rank,
        String suit) {}
