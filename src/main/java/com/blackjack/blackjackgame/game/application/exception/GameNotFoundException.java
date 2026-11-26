package com.blackjack.blackjackgame.game.application.exception;

import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.shared.exception.ApplicationException;

public class GameNotFoundException extends ApplicationException {
    public GameNotFoundException(GameId id) {
        super("Game not found with this Id: " + id.id());
    }
}
