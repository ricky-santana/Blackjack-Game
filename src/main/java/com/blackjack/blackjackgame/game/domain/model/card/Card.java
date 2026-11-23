package com.blackjack.blackjackgame.game.domain.model.card;

import java.util.Objects;

public record Card(
        Rank rank,
        Suit suit) {

    public Card {
        Objects.requireNonNull(rank, "Rank cannot be null");
        Objects.requireNonNull(suit, "Suit cannot be null");
    }

    public int rankValue() {
        return rank.value();
    }

    public boolean isAce(){
        return (this.rank == Rank.ACE);
    }
}
