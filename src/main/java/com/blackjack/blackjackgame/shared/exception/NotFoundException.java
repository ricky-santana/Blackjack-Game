package com.blackjack.blackjackgame.shared.exception;

public abstract class NotFoundException extends ApplicationException {
    protected NotFoundException(String message) {
        super(message);
    }
}
