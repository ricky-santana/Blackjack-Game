package com.blackjack.blackjackgame.game.domain.exception;

import com.blackjack.blackjackgame.shared.exception.DomainException;

public class BlankNickNameException extends DomainException {
    public BlankNickNameException() {
        super("Nickname cannot be blank.");
    }
}
