package com.blackjack.blackjackgame.game.domain.repository;

import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;

import java.util.Optional;

public interface GameRepository {
    void save(Game game);
    Optional<Game> findById(GameId gameId);
}
