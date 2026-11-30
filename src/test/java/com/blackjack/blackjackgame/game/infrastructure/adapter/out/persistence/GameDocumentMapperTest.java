package com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence;

import com.blackjack.blackjackgame.game.domain.model.Deck;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameStatus;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GameDocumentMapper unit tests")
class GameDocumentMapperTest {

    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Messi");

    private GameDocumentMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new GameDocumentMapper();
    }

    @Test
    @DisplayName("Should map an in-progress game to document preserving hidden dealer cards, remaining deck and version")
    void shouldMapInProgressGameToDocumentPreservingAllCardsAndVersion() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS),
                new Card(Rank.TWO, Suit.HEARTS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        GameDocument document = mapper.toDocument(game, 3L);

        assertEquals(game.id().id().toString(), document.getId());
        assertEquals("Messi", document.getPlayerNickName());
        assertEquals("IN_PROGRESS", document.getGameStatus());
        assertNull(document.getGameFinalResult());
        assertEquals(3L, document.getVersion());
        assertThat(document.getPlayerCards()).containsExactly(
                new EmbeddedCard("EIGHT", "SPADES"),
                new EmbeddedCard("SIX", "DIAMONDS"));
        assertThat(document.getDealerCards()).containsExactly(
                new EmbeddedCard("TEN", "HEARTS"),
                new EmbeddedCard("SEVEN", "CLUBS"));
        assertThat(document.getRemainingDeckCards()).containsExactly(
                new EmbeddedCard("TWO", "HEARTS"));
    }

    @Test
    @DisplayName("Should map a finished game to document with its final result")
    void shouldMapFinishedGameToDocumentWithFinalResult() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.KING, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        GameDocument document = mapper.toDocument(game, null);

        assertEquals("FINISHED", document.getGameStatus());
        assertEquals("PLAYER_BLACKJACK", document.getGameFinalResult());
        assertNull(document.getVersion());
    }

    @Test
    @DisplayName("Should restore exact in-progress domain game and deck order from document")
    void shouldRestoreExactInProgressGameFromDocument() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS),
                new Card(Rank.NINE, Suit.HEARTS)));

        Game original = Game.create(PLAYER_NICK_NAME, deck);
        GameDocument document = mapper.toDocument(original, 0L);

        Game restored = mapper.toDomain(document);

        assertEquals(original.id(), restored.id());
        assertEquals(PLAYER_NICK_NAME, restored.playerNickName());
        assertEquals(GameStatus.IN_PROGRESS, restored.gameStatus());
        assertTrue(restored.gameFinalResult().isEmpty());
        assertEquals(11, restored.playerScore());
        assertEquals(1, restored.dealerHiddenCardsCount());
        assertEquals(10, restored.dealerVisibleScore());

        restored.hit();

        assertEquals(20, restored.playerScore());
    }

    @Test
    @DisplayName("Should restore finished domain game from document with final result and revealed dealer cards")
    void shouldRestoreFinishedGameFromDocument() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game original = Game.create(PLAYER_NICK_NAME, deck);
        original.stand();
        GameDocument document = mapper.toDocument(original, 1L);

        Game restored = mapper.toDomain(document);

        assertEquals(GameStatus.FINISHED, restored.gameStatus());
        assertEquals(Optional.of(GameFinalResult.PLAYER_WINS), restored.gameFinalResult());
        assertEquals(19, restored.playerScore());
        assertEquals(17, restored.dealerVisibleScore());
        assertEquals(0, restored.dealerHiddenCardsCount());
    }

    @Test
    @DisplayName("Should throw NullPointerException when mapping null game to document")
    void shouldThrowNullPointerExceptionWhenGameIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> mapper.toDocument(null, null));

        assertEquals("Game cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw NullPointerException when mapping null document to domain")
    void shouldThrowNullPointerExceptionWhenDocumentIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> mapper.toDomain(null));

        assertEquals("Game document cannot be null", exception.getMessage());
    }
}
