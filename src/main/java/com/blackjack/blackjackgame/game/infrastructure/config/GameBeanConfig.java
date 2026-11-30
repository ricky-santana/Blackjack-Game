package com.blackjack.blackjackgame.game.infrastructure.config;

import com.blackjack.blackjackgame.game.application.port.in.CreateGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.GetGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.HitGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.StandGameUseCase;
import com.blackjack.blackjackgame.game.application.port.out.DeckProvider;
import com.blackjack.blackjackgame.game.application.port.out.GameEventPublisher;
import com.blackjack.blackjackgame.game.application.usecase.CreateGameService;
import com.blackjack.blackjackgame.game.application.usecase.GetGameService;
import com.blackjack.blackjackgame.game.application.usecase.HitGameService;
import com.blackjack.blackjackgame.game.application.usecase.StandGameService;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GameBeanConfig {

    @Bean
    public CreateGameUseCase createGameUseCase(
            GameRepository gameRepository,
            DeckProvider deckProvider,
            GameEventPublisher gameEventPublisher) {
        return new CreateGameService(gameRepository, deckProvider, gameEventPublisher);
    }

    @Bean
    public GetGameUseCase getGameUseCase(GameRepository gameRepository) {
        return new GetGameService(gameRepository);
    }

    @Bean
    public HitGameUseCase hitGameUseCase(GameRepository gameRepository, GameEventPublisher gameEventPublisher) {
        return new HitGameService(gameRepository, gameEventPublisher);
    }

    @Bean
    public StandGameUseCase standGameUseCase(GameRepository gameRepository, GameEventPublisher gameEventPublisher) {
        return new StandGameService(gameRepository, gameEventPublisher);
    }
}
