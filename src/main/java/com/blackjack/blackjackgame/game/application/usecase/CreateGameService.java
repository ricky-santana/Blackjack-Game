package com.blackjack.blackjackgame.game.application.usecase;


import com.blackjack.blackjackgame.game.application.port.in.CreateGameUseCase;
import com.blackjack.blackjackgame.game.application.port.out.DeckProvider;
import com.blackjack.blackjackgame.game.application.port.out.GameEventPublisher;
import com.blackjack.blackjackgame.game.domain.model.Deck;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;

import java.util.Objects;

public class CreateGameService implements CreateGameUseCase {
    private final GameRepository gameRepository;
    private final DeckProvider deckProvider;
    private final GameEventPublisher gameEventPublisher;

    public CreateGameService(GameRepository gameRepository, DeckProvider deckProvider, GameEventPublisher gameEventPublisher) {
        Objects.requireNonNull(gameRepository, "Game repository cannot be null");
        Objects.requireNonNull(deckProvider, "Deck provider cannot be null");
        Objects.requireNonNull(gameEventPublisher, "Game event publisher cannot be null");

        this.gameRepository = gameRepository;
        this.deckProvider = deckProvider;
        this.gameEventPublisher = gameEventPublisher;
    }

    @Override
    public Game init(PlayerNickName playerNickName) {
        Objects.requireNonNull(playerNickName, "Player nick name cannot be null");

        Deck deck = deckProvider.provideDeck();
        Game game = Game.create(playerNickName, deck);

        gameRepository.save(game);

        game.pullGameFinishedEvent().ifPresent(gameEventPublisher::postEvent);

        return game;
    }
}
