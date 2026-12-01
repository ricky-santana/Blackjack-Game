package com.blackjack.blackjackgame.ranking.domain.exception;

import com.blackjack.blackjackgame.shared.exception.DomainException;


public class InvalidRankingStateException extends DomainException {
    public InvalidRankingStateException(String message) {
        super(message);
    }
}
