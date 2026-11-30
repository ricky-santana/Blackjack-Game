package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;

import java.util.List;
import java.util.Objects;

public record GameSnapshot(
        GameId id,
        PlayerNickName playerNickName,
        List<Card> playerCards,
        List<Card> dealerCards,
        List<Card> remainingDeckCards,
        GameStatus gameStatus,
        GameFinalResult gameFinalResult) {

    public GameSnapshot {
        Objects.requireNonNull(id, "Id cannot be null");
        Objects.requireNonNull(playerNickName, "Player nick name cannot be null");
        Objects.requireNonNull(playerCards, "Player cards cannot be null");
        Objects.requireNonNull(dealerCards, "Dealer cards cannot be null");
        Objects.requireNonNull(remainingDeckCards, "Remaining deck cards cannot be null");
        Objects.requireNonNull(gameStatus, "Game status cannot be null");

        playerCards = List.copyOf(playerCards);
        dealerCards = List.copyOf(dealerCards);
        remainingDeckCards = List.copyOf(remainingDeckCards);
    }
}
