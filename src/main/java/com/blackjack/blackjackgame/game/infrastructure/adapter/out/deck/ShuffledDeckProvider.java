package com.blackjack.blackjackgame.game.infrastructure.adapter.out.deck;

import com.blackjack.blackjackgame.game.application.port.out.DeckProvider;
import com.blackjack.blackjackgame.game.domain.model.Deck;
import org.springframework.stereotype.Component;

@Component
public class ShuffledDeckProvider implements DeckProvider {

    @Override
    public Deck provideDeck() {
        Deck deck = Deck.create();
        deck.shuffle();
        return deck;
    }
}
