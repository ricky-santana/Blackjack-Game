package com.blackjack.blackjackgame.game.domain.exception;

import com.blackjack.blackjackgame.shared.domain.exception.DomainException;

public class InvalidGameStateException extends DomainException {
    public InvalidGameStateException() {
        super("Invalid game state. A game cannot be in progress and have a final result set.\n" +
                "And a game cannot be finished without a final result set.");
    }
}
