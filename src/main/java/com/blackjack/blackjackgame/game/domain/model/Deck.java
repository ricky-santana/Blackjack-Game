package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.exception.DeckWithNullCardException;
import com.blackjack.blackjackgame.game.domain.exception.EmptyDeckException;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class Deck {
    private final List<Card> cards;

    private Deck(List<Card> cards) {
        Objects.requireNonNull(cards, "Cards cannot be null");

        if(cards.stream().anyMatch(Objects::isNull)){
            throw new DeckWithNullCardException();
        }

        this.cards = new ArrayList<>(cards);
    }

    public static Deck from(List<Card> cards){
        return new Deck(cards);
    }

    public static Deck create(){
        return new Deck(generateCards());
    }

    private static List<Card> generateCards(){
        List<Card> generatedCards = new ArrayList<>();

        for(Suit suit : Suit.values()){
            for (Rank rank : Rank.values()){
                Card card = new Card(rank, suit);
                generatedCards.add(card);
            }
        }

        return generatedCards;
    }

    public void shuffle(){
        Collections.shuffle(this.cards);
    }

    public Card draw(){
        checkEmptyDeck();
        return this.cards.removeFirst();
    }

    public List<Card> remainingCards(){
        return List.copyOf(this.cards);
    }

    public int remainingCardsCount(){
        return this.cards.size();
    }

    private void checkEmptyDeck(){
        if(this.cards.isEmpty()){
            throw new EmptyDeckException();
        }
    }
}
