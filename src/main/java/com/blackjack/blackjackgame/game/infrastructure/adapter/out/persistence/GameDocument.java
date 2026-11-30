package com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "games")
public class GameDocument {
    @Id
    private String id;
    private String playerNickName;
    private List<EmbeddedCard> playerCards;
    private List<EmbeddedCard> dealerCards;
    private List<EmbeddedCard> remainingDeckCards;
    private String gameStatus;
    private String gameFinalResult;

    @Version
    private Long version;

    @PersistenceCreator
    public GameDocument() {
    }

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

    public void setId(String id) {
        this.id = id;
    }

    public void setPlayerNickName(String playerNickName) {
        this.playerNickName = playerNickName;
    }

    public void setPlayerCards(List<EmbeddedCard> playerCards) {
        this.playerCards = playerCards;
    }

    public void setDealerCards(List<EmbeddedCard> dealerCards) {
        this.dealerCards = dealerCards;
    }

    public void setRemainingDeckCards(List<EmbeddedCard> remainingDeckCards) {
        this.remainingDeckCards = remainingDeckCards;
    }

    public void setGameStatus(String gameStatus) {
        this.gameStatus = gameStatus;
    }

    public void setGameFinalResult(String gameFinalResult) {
        this.gameFinalResult = gameFinalResult;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
