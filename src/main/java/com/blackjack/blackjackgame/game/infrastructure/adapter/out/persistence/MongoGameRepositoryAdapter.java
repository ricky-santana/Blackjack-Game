package com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence;

import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;
import org.springframework.stereotype.Repository;

import java.util.Objects;
import java.util.Optional;

@Repository
public class MongoGameRepositoryAdapter implements GameRepository {
    private final SpringDataGameRepository springDataGameRepository;
    private final GameDocumentMapper gameDocumentMapper;

    public MongoGameRepositoryAdapter(SpringDataGameRepository springDataGameRepository, GameDocumentMapper gameDocumentMapper) {
        Objects.requireNonNull(springDataGameRepository, "Spring Data game repository cannot be null");
        Objects.requireNonNull(gameDocumentMapper, "Game document mapper cannot be null");

        this.springDataGameRepository = springDataGameRepository;
        this.gameDocumentMapper = gameDocumentMapper;
    }

    @Override
    public void save(Game game) {
        Objects.requireNonNull(game, "Game cannot be null");

        Long currentVersion = springDataGameRepository.findById(game.id().id().toString())
                .map(GameDocument::getVersion)
                .orElse(null);

        GameDocument document = gameDocumentMapper.toDocument(game, currentVersion);
        springDataGameRepository.save(document);
    }

    @Override
    public Optional<Game> findById(GameId gameId) {
        Objects.requireNonNull(gameId, "Game Id cannot be null");

        return springDataGameRepository.findById(gameId.id().toString())
                .map(gameDocumentMapper::toDomain);
    }
}
