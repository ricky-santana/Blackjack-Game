package com.blackjack.blackjackgame.game.application.usecase;

import com.blackjack.blackjackgame.game.application.exception.GameNotFoundException;
import com.blackjack.blackjackgame.game.application.port.in.GetGameUseCase;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;

import java.util.Objects;

public class GetGameService implements GetGameUseCase {
    private final GameRepository gameRepository;

    public GetGameService(GameRepository gameRepository) {
        Objects.requireNonNull(gameRepository, "Game repository cannot be null");
        this.gameRepository = gameRepository;
    }

    @Override
    public Game getGameById(GameId gameId) {
        Objects.requireNonNull(gameId, "Game Id cannot be null.");
        return gameRepository.findById(gameId)
                .orElseThrow(()-> new GameNotFoundException(gameId));
    }
}
