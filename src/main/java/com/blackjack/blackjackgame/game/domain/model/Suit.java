package com.blackjack.blackjackgame.game.domain.model;

public enum Suit {
    HEARTS("Hearts"),
    DIAMONDS("Diamonds"),
    SPADES("Spades"),
    CLUBS("Clubs");

    private final String suitInStrings;

    Suit(String suitInStrings) {
        this.suitInStrings = suitInStrings;
    }

    public String displayName() {
        return suitInStrings;
    }
}


