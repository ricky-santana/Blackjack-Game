package com.blackjack.blackjackgame.game.domain.model;

import java.util.Objects;
import java.util.UUID;

public record GameId(UUID id) {

    public GameId {
        Objects.requireNonNull(id, "ID cannot be null");
    }

    public static GameId generate(){
        return new GameId(UUID.randomUUID());
    }

    public static GameId from(UUID id){
        return new GameId(id);
    }

}
