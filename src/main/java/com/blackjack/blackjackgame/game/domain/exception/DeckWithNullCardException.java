package com.blackjack.blackjackgame.game.domain.exception;

import com.blackjack.blackjackgame.shared.exception.DomainException;

public class DeckWithNullCardException extends DomainException {
    public DeckWithNullCardException() {
        super("This deck contains null card/s");
    }
}
