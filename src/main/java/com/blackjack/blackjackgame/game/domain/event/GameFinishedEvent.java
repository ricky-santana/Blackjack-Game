package com.blackjack.blackjackgame.game.domain.event;

import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;

import java.time.Instant;
import java.util.Objects;

public record GameFinishedEvent(
        GameId gameId,
        PlayerNickName playerNickName,
        GameFinalResult finalResult,
        int playerScore,
        int dealerScore,
        Instant occurredAt) {

    public GameFinishedEvent {
        Objects.requireNonNull(gameId, "Id cannot be null");
        Objects.requireNonNull(playerNickName, "Player nick name cannot be null");
        Objects.requireNonNull(finalResult, "Final result cannot be null");
        Objects.requireNonNull(occurredAt, "Time of the finished round cannot be null");
    }
}
