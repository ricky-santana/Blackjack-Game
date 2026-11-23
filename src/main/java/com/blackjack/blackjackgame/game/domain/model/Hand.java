package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.exception.HandWithNullCardException;
import com.blackjack.blackjackgame.game.domain.model.card.Card;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Hand {
    private final List<Card> cards;

    private Hand(List<Card> cards) {
        Objects.requireNonNull(cards, "Cards cannot be null");

        if (cards.stream().anyMatch(Objects::isNull)) {
            throw new HandWithNullCardException();
        }

        this.cards = new ArrayList<>(cards);
    }

    public static Hand firstHand() {
        return new Hand(List.of());
    }

    public static Hand from(List<Card> cards) {
        return new Hand(cards);
    }

    public void addCard(Card card) {
        Objects.requireNonNull(card, "Card cannot be null");
        this.cards.add(card);
    }

    public int calculateScore() {
        int aceCount = 0;
        int score = 0;

        for (Card card : cards) {
            if (card.isAce()) {
                aceCount++;
            }
            score += card.rankValue();
        }

        while (score > 21 && aceCount > 0) {
            score -= 10;
            aceCount--;
        }
        return score;
    }

    public boolean isBlackjack() {
        return (cards.size() == 2 && isTwentyOne());
    }

    public boolean isTwentyOne() {
        return calculateScore() == 21;
    }

    public boolean isOver() {
        return calculateScore() > 21;
    }

    public List<Card> cards() {
        return List.copyOf(this.cards);
    }

    public int cardsCount() {
        return this.cards.size();
    }
}
