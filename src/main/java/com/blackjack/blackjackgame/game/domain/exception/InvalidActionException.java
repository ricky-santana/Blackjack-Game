package com.blackjack.blackjackgame.game.domain.exception;

import com.blackjack.blackjackgame.shared.domain.exception.DomainException;

public class InvalidActionException extends DomainException {
    public InvalidActionException(String string) {
        super("Cannot perform this action. " + string);
    }
}
