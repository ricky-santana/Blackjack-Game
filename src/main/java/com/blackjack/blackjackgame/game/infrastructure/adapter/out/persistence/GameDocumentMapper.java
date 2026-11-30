package com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence;

import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.GameSnapshot;
import com.blackjack.blackjackgame.game.domain.model.GameStatus;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public class GameDocumentMapper {

    public GameDocument toDocument(Game game, Long version) {
        Objects.requireNonNull(game, "Game cannot be null");

        GameSnapshot snapshot = game.toSnapshot();
        String finalResult = snapshot.gameFinalResult() != null ?
                snapshot.gameFinalResult().name() :
                null;

        return new GameDocument(
                snapshot.id().id().toString(),
                snapshot.playerNickName().nickName(),
                toEmbeddedCards(snapshot.playerCards()),
                toEmbeddedCards(snapshot.dealerCards()),
                toEmbeddedCards(snapshot.remainingDeckCards()),
                snapshot.gameStatus().name(),
                finalResult,
                version);
    }

    public Game toDomain(GameDocument document) {
        Objects.requireNonNull(document, "Game document cannot be null");

        GameFinalResult finalResult = document.getGameFinalResult() != null ?
                GameFinalResult.valueOf(document.getGameFinalResult()) :
                null;

        GameSnapshot snapshot = new GameSnapshot(
                GameId.from(UUID.fromString(document.getId())),
                new PlayerNickName(document.getPlayerNickName()),
                toCards(document.getPlayerCards()),
                toCards(document.getDealerCards()),
                toCards(document.getRemainingDeckCards()),
                GameStatus.valueOf(document.getGameStatus()),
                finalResult);

        return Game.fromSnapshot(snapshot);
    }

    private List<EmbeddedCard> toEmbeddedCards(List<Card> cards) {
        return cards.stream()
                .map(card -> new EmbeddedCard(card.rank().name(), card.suit().name()))
                .toList();
    }

    private List<Card> toCards(List<EmbeddedCard> embeddedCards) {
        return embeddedCards.stream()
                .map(card -> new Card(Rank.valueOf(card.rank()), Suit.valueOf(card.suit())))
                .toList();
    }
}
