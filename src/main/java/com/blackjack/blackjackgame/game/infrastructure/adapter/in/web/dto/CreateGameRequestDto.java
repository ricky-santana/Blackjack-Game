package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateGameRequestDto(
        @NotBlank(message = "Player nickname cannot be blank")
        @Size(max = 50, message = "Player nickname cannot exceed 50 characters")
        String playerNickName) {}
