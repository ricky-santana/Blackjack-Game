package com.blackjack.blackjackgame.game.application.port.in;

import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;

public interface GetGameUseCase {
    Game getGameById(GameId gameId);
}
