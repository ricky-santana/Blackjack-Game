package com.blackjack.blackjackgame.game.application.port.in;

import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;

public interface CreateGameUseCase {
    Game init(PlayerNickName playerNickName);
}
