package com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataGameRepository extends MongoRepository<GameDocument, String> {
}
