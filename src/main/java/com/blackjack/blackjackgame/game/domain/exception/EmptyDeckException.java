package com.blackjack.blackjackgame.game.domain.exception;

import com.blackjack.blackjackgame.shared.domain.exception.DomainException;

public class EmptyDeckException extends DomainException {
    public EmptyDeckException() {
        super("Empty Deck.");
    }
}
