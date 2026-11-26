package com.blackjack.blackjackgame.game.application.usecase;

import com.blackjack.blackjackgame.game.application.exception.GameNotFoundException;
import com.blackjack.blackjackgame.game.application.port.in.HitGameUseCase;
import com.blackjack.blackjackgame.game.application.port.out.GameEventPublisher;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;

import java.util.Objects;

public class HitGameService implements HitGameUseCase {
    private final GameRepository gameRepository;
    private final GameEventPublisher gameEventPublisher;

    public HitGameService(GameRepository gameRepository, GameEventPublisher gameEventPublisher) {
        Objects.requireNonNull(gameRepository, "Game repository cannot be null");
        Objects.requireNonNull(gameEventPublisher, "Game event publisher cannot be null");

        this.gameRepository = gameRepository;
        this.gameEventPublisher = gameEventPublisher;
    }

    @Override
    public Game hit(GameId gameId) {
        Objects.requireNonNull(gameId, "Game Id cannot be null.");

        Game game = gameRepository.findById(gameId)
                .orElseThrow(()-> new GameNotFoundException(gameId));

        game.hit();
        gameRepository.save(game);
        game.pullGameFinishedEvent().ifPresent(gameEventPublisher::postEvent);

        return game;
    }
}
