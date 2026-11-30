package com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "games")
public class GameDocument {
    @Id
    private final String id;
    private final String playerNickName;
    private final List<EmbeddedCard> playerCards;
    private final List<EmbeddedCard> dealerCards;
    private final List<EmbeddedCard> remainingDeckCards;
    private final String gameStatus;
    private final String gameFinalResult;

    @Version
    private Long version;

    @PersistenceCreator
    public GameDocument(
            String id,
            String playerNickName,
            List<EmbeddedCard> playerCards,
            List<EmbeddedCard> dealerCards,
            List<EmbeddedCard> remainingDeckCards,
            String gameStatus,
            String gameFinalResult,
            Long version) {
        this.id = id;
        this.playerNickName = playerNickName;
        this.playerCards = playerCards;
        this.dealerCards = dealerCards;
        this.remainingDeckCards = remainingDeckCards;
        this.gameStatus = gameStatus;
        this.gameFinalResult = gameFinalResult;
        this.version = version;
    }

    public String getId() {
        return id;
    }

    public String getPlayerNickName() {
        return playerNickName;
    }

    public List<EmbeddedCard> getPlayerCards() {
        return playerCards;
    }

    public List<EmbeddedCard> getDealerCards() {
        return dealerCards;
    }

    public List<EmbeddedCard> getRemainingDeckCards() {
        return remainingDeckCards;
    }

    public String getGameStatus() {
        return gameStatus;
    }

    public String getGameFinalResult() {
        return gameFinalResult;
    }

    public Long getVersion() {
        return version;
    }
}
