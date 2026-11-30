package com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence;

import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MongoGameRepositoryAdapter implements GameRepository {

    @Override
    public void save(Game game) {

    }

    @Override
    public Optional<Game> findById(GameId gameId) {
        return Optional.empty();
    }
}
