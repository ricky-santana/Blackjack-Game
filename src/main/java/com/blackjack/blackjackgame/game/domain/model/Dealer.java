package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.model.card.Card;

import java.util.List;
import java.util.Objects;

public class Dealer {
    private static final int STAND_THRESHOLD = 17;
    private final Hand hand;

    private Dealer(Hand hand) {
        Objects.requireNonNull(hand, "Hand cannot be null");
        this.hand = hand;
    }

    public static Dealer create() {
        return new Dealer(Hand.firstHand());
    }

    public static Dealer from(Hand hand) {
        return new Dealer(hand);
    }

    public void receiveCard(Card card) {
        this.hand.addCard(card);
    }

    public boolean mustDraw() {
        return this.hand.calculateScore() < STAND_THRESHOLD;
    }

    public void playTurn(Deck deck) {
        Objects.requireNonNull(deck, "Deck cannot be null");

        while (mustDraw()) {
            receiveCard(deck.draw());
        }
    }

    public List<Card> visibleCards(GameStatus status) {
        notNullGameStatus(status);

        if (status.isFinished()) {
            return this.hand.cards();
        }

        if (this.hand.cardsCount() == 0) {
            return List.of();
        }

        return List.of(this.hand.cards().getFirst());
    }

    public int hiddenCardsCount(GameStatus status) {
        notNullGameStatus(status);

        if (status.isFinished() || this.hand.cardsCount() <= 1) {
            return 0;
        }

        return this.hand.cardsCount() - 1;
    }

    public int visibleScore(GameStatus status) {
        notNullGameStatus(status);
        return Hand.from(visibleCards(status)).calculateScore();
    }

    public Hand hand() {
        return this.hand;
    }

    public int score() {
        return this.hand.calculateScore();
    }

    public boolean isBlackjack() {
        return this.hand.isBlackjack();
    }

    public boolean isOver() {
        return this.hand.isOver();
    }

    private void notNullGameStatus(GameStatus status){
        Objects.requireNonNull(status, "Game status cannot be null");
    }
}
