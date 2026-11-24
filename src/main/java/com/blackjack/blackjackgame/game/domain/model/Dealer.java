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
        hand.addCard(card);
    }

    public boolean mustDraw() {
        return hand.calculateScore() < STAND_THRESHOLD;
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
            return hand.cards();
        }

        if (hand.cardsCount() == 0) {
            return List.of();
        }

        return List.of(hand.cards().getFirst());
    }

    public int hiddenCardsCount(GameStatus status) {
        notNullGameStatus(status);

        if (status.isFinished() || hand.cardsCount() <= 1) {
            return 0;
        }

        return hand.cardsCount() - 1;
    }

    public int visibleScore(GameStatus status) {
        notNullGameStatus(status);
        return Hand.from(visibleCards(status)).calculateScore();
    }

    public Hand hand() {
        return hand;
    }

    public int score() {
        return hand.calculateScore();
    }

    public boolean isBlackjack() {
        return hand.isBlackjack();
    }

    public boolean isOver() {
        return hand.isOver();
    }

    private void notNullGameStatus(GameStatus status){
        Objects.requireNonNull(status, "Game status cannot be null");
    }
}
