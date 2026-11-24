package com.blackjack.blackjackgame.game.application.port.out;

import com.blackjack.blackjackgame.game.domain.model.Deck;

public interface DeckProvider {
    Deck provideDeck();
}
