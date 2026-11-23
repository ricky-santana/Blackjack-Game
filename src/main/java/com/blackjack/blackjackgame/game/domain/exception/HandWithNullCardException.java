package com.blackjack.blackjackgame.game.domain.exception;

import com.blackjack.blackjackgame.shared.domain.exception.DomainException;

public class HandWithNullCardException extends DomainException {
    public HandWithNullCardException() {
        super("Hand contains null card/s");
    }
}
