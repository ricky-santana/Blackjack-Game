package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import com.blackjack.blackjackgame.game.domain.exception.InvalidActionException;
import com.blackjack.blackjackgame.game.domain.exception.InvalidGameStateException;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.domain.model.player.Player;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Game unit tests")
class GameTest {

    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Messi");

    @Test
    @DisplayName("Should start game in progress, deal four cards and hide dealer second card")
    void shouldStartGameInProgressAndHideDealersSecondCard() {
        Card dealerFirst = new Card(Rank.TEN, Suit.HEARTS);
        Card playerFirst = new Card(Rank.EIGHT, Suit.SPADES);
        Card dealerHidden = new Card(Rank.SEVEN, Suit.CLUBS);
        Card playerSecond = new Card(Rank.SIX, Suit.DIAMONDS);
        Card remainingCard = new Card(Rank.TWO, Suit.HEARTS);

        Deck deck = Deck.from(List.of(dealerFirst, playerFirst, dealerHidden, playerSecond, remainingCard));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        assertNotNull(game.id());
        assertEquals(PLAYER_NICK_NAME, game.playerNickName());
        assertEquals(GameStatus.IN_PROGRESS, game.gameStatus());
        assertTrue(game.gameFinalResult().isEmpty());
        assertEquals(14, game.playerScore());
        assertThat(game.playerCards()).containsExactly(playerFirst, playerSecond);
        assertThat(game.dealerVisibleCards()).containsExactly(dealerFirst);
        assertEquals(1, game.dealerHiddenCardsCount());
        assertEquals(10, game.dealerVisibleScore());
        assertEquals(1, deck.remainingCardsCount());
    }

    @Test
    @DisplayName("Should finish with PLAYER_BLACKJACK when only player gets initial blackjack")
    void shouldFinishWithPlayerBlackjackWhenOnlyPlayerHasInitialBlackjack() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.NINE, Suit.HEARTS),
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.KING, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.PLAYER_BLACKJACK), game.gameFinalResult());
        assertEquals(0, game.dealerHiddenCardsCount());
        assertEquals(16, game.dealerVisibleScore());
    }

    @Test
    @DisplayName("Should finish with DEALER_WINS when only dealer gets initial blackjack")
    void shouldFinishWithDealerWinsWhenOnlyDealerHasInitialBlackjack() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.ACE, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.QUEEN, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DEALER_WINS), game.gameFinalResult());
        assertEquals(0, game.dealerHiddenCardsCount());
        assertEquals(21, game.dealerVisibleScore());
    }

    @Test
    @DisplayName("Should finish with DRAW when both player and dealer get initial blackjack")
    void shouldFinishWithDrawWhenBothHaveInitialBlackjack() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.ACE, Suit.HEARTS),
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.KING, Suit.CLUBS),
                new Card(Rank.QUEEN, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DRAW), game.gameFinalResult());
    }

    @Test
    @DisplayName("Should keep game in progress when hit leaves player score below twenty-one")
    void shouldKeepGameInProgressWhenHitStaysBelowTwentyOne() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS),
                new Card(Rank.SEVEN, Suit.HEARTS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.hit();

        assertEquals(GameStatus.IN_PROGRESS, game.gameStatus());
        assertTrue(game.gameFinalResult().isEmpty());
        assertEquals(18, game.playerScore());
        assertEquals(3, game.playerCards().size());
        assertEquals(1, game.dealerHiddenCardsCount());
    }

    @Test
    @DisplayName("Should finish with DEALER_WINS immediately without dealer drawing when player busts on hit")
    void shouldFinishWithDealerWinsWhenPlayerBustsOnHit() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.FIVE, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SIX, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS),
                new Card(Rank.FIVE, Suit.SPADES),
                new Card(Rank.TWO, Suit.CLUBS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.hit();

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DEALER_WINS), game.gameFinalResult());
        assertEquals(24, game.playerScore());
        assertEquals(11, game.dealerVisibleScore());
        assertEquals(1, deck.remainingCardsCount());
    }

    @Test
    @DisplayName("Should auto-stand and win when player reaches twenty-one on hit and dealer scores less")
    void shouldAutoStandAndWinWhenPlayerHitsTwentyOneAndDealerScoresLess() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.SPADES),
                new Card(Rank.FIVE, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS),
                new Card(Rank.SIX, Suit.HEARTS),
                new Card(Rank.FOUR, Suit.SPADES)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.hit();

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.PLAYER_WINS), game.gameFinalResult());
        assertEquals(21, game.playerScore());
        assertEquals(19, game.dealerVisibleScore());
        assertEquals(0, game.dealerHiddenCardsCount());
    }

    @Test
    @DisplayName("Should auto-stand and draw when player reaches twenty-one on hit and dealer also reaches twenty-one")
    void shouldAutoStandAndDrawWhenPlayerHitsTwentyOneAndDealerMatchesTwentyOne() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.SPADES),
                new Card(Rank.SIX, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS),
                new Card(Rank.SIX, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.SPADES)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.hit();

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DRAW), game.gameFinalResult());
        assertEquals(21, game.playerScore());
        assertEquals(21, game.dealerVisibleScore());
    }

    @Test
    @DisplayName("Should finish with PLAYER_WINS on stand when dealer busts")
    void shouldFinishWithPlayerWinsOnStandWhenDealerBusts() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SIX, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS),
                new Card(Rank.NINE, Suit.HEARTS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.stand();

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.PLAYER_WINS), game.gameFinalResult());
        assertEquals(25, game.dealerVisibleScore());
    }

    @Test
    @DisplayName("Should finish with PLAYER_WINS on stand when player has higher score")
    void shouldFinishWithPlayerWinsOnStandWhenPlayerHasHigherScore() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.stand();

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.PLAYER_WINS), game.gameFinalResult());
        assertEquals(19, game.playerScore());
        assertEquals(17, game.dealerVisibleScore());
    }

    @Test
    @DisplayName("Should finish with DEALER_WINS on stand when dealer has higher score")
    void shouldFinishWithDealerWinsOnStandWhenDealerHasHigherScore() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.NINE, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.stand();

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DEALER_WINS), game.gameFinalResult());
    }

    @Test
    @DisplayName("Should finish with DRAW on stand when player and dealer have equal score")
    void shouldFinishWithDrawOnStandWhenScoresAreEqual() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.EIGHT, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        game.stand();

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DRAW), game.gameFinalResult());
    }

    @Test
    @DisplayName("Should throw InvalidActionException when hitting on a finished game")
    void shouldThrowInvalidActionExceptionWhenHittingOnFinishedGame() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.EIGHT, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS),
                new Card(Rank.TWO, Suit.CLUBS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        game.stand();

        InvalidActionException exception = assertThrows(InvalidActionException.class, game::hit);

        assertEquals("Cannot perform this action. Game is finished.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw InvalidActionException when standing on a finished game")
    void shouldThrowInvalidActionExceptionWhenStandingOnFinishedGame() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.EIGHT, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        game.stand();

        InvalidActionException exception = assertThrows(InvalidActionException.class, game::stand);

        assertEquals("Cannot perform this action. Game is finished.", exception.getMessage());
    }

    @Test
    @DisplayName("Should restore game from existing state without dealing new cards")
    void shouldRestoreGameFromExistingState() {
        GameId gameId = GameId.generate();
        Player player = Player.from(PLAYER_NICK_NAME, Hand.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.SPADES))));

        Dealer dealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.NINE, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS))));

        Deck deck = Deck.from(List.of(new Card(Rank.TWO, Suit.HEARTS)));

        Game game = Game.from(gameId, player, dealer, deck, GameStatus.IN_PROGRESS, null);

        assertEquals(gameId, game.id());
        assertEquals(PLAYER_NICK_NAME, game.playerNickName());
        assertEquals(player.cards(), game.playerCards());
        assertEquals(17, game.playerScore());
        assertEquals(GameStatus.IN_PROGRESS, game.gameStatus());
        assertTrue(game.gameFinalResult().isEmpty());
        assertEquals(1, deck.remainingCardsCount());
    }

    @Test
    @DisplayName("Should throw InvalidGameStateException when game is in progress with a final result")
    void shouldThrowInvalidGameStateExceptionWhenInProgressWithFinalResult() {
        GameId gameId = GameId.generate();
        Player player = Player.create(PLAYER_NICK_NAME);
        Dealer dealer = Dealer.create();
        Deck deck = Deck.create();

        assertThrows(
                InvalidGameStateException.class,
                () -> Game.from(gameId, player, dealer, deck, GameStatus.IN_PROGRESS, GameFinalResult.PLAYER_WINS));
    }

    @Test
    @DisplayName("Should throw InvalidGameStateException when game is finished without a final result")
    void shouldThrowInvalidGameStateExceptionWhenFinishedWithoutFinalResult() {
        GameId gameId = GameId.generate();
        Player player = Player.create(PLAYER_NICK_NAME);
        Dealer dealer = Dealer.create();
        Deck deck = Deck.create();

        assertThrows(
                InvalidGameStateException.class,
                () -> Game.from(gameId, player, dealer, deck, GameStatus.FINISHED, null));
    }

    @Test
    @DisplayName("Should throw NullPointerException when creating game with null deck")
    void shouldThrowNullPointerExceptionWhenDeckIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Game.create(PLAYER_NICK_NAME, null));

        assertEquals("Deck cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should return empty optional when pulling finished event on an in-progress game")
    void shouldReturnEmptyEventWhenGameIsInProgress() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);

        assertTrue(game.pullGameFinishedEvent().isEmpty());
    }

    @Test
    @DisplayName("Should return GameFinishedEvent with final game details when game is finished")
    void shouldReturnGameFinishedEventWhenGameIsFinished() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        game.stand();

        Optional<GameFinishedEvent> event = game.pullGameFinishedEvent();

        assertTrue(event.isPresent());
        assertEquals(game.id(), event.get().gameId());
        assertEquals(PLAYER_NICK_NAME, event.get().playerNickName());
        assertEquals(GameFinalResult.PLAYER_WINS, event.get().finalResult());
        assertEquals(19, event.get().playerScore());
        assertEquals(17, event.get().dealerScore());
        assertNotNull(event.get().occurredAt());
    }

    @Test
    @DisplayName("Should export full immutable snapshot and restore exact game state from it")
    void shouldExportAndRestoreGameFromSnapshot() {
        Card dealerFirst = new Card(Rank.TEN, Suit.HEARTS);
        Card playerFirst = new Card(Rank.EIGHT, Suit.SPADES);
        Card dealerHidden = new Card(Rank.SEVEN, Suit.CLUBS);
        Card playerSecond = new Card(Rank.SIX, Suit.DIAMONDS);
        Card remainingCard = new Card(Rank.TWO, Suit.HEARTS);

        Deck deck = Deck.from(List.of(dealerFirst, playerFirst, dealerHidden, playerSecond, remainingCard));
        Game original = Game.create(PLAYER_NICK_NAME, deck);

        GameSnapshot snapshot = original.toSnapshot();
        Game restored = Game.fromSnapshot(snapshot);

        assertEquals(original.id(), snapshot.id());
        assertEquals(PLAYER_NICK_NAME, snapshot.playerNickName());
        assertThat(snapshot.playerCards()).containsExactly(playerFirst, playerSecond);
        assertThat(snapshot.dealerCards()).containsExactly(dealerFirst, dealerHidden);
        assertThat(snapshot.remainingDeckCards()).containsExactly(remainingCard);
        assertEquals(GameStatus.IN_PROGRESS, snapshot.gameStatus());
        assertNull(snapshot.gameFinalResult());
        assertEquals(original.id(), restored.id());
        assertEquals(original.playerScore(), restored.playerScore());
        assertEquals(original.dealerVisibleScore(), restored.dealerVisibleScore());
        assertEquals(1, restored.dealerHiddenCardsCount());
    }

    @Test
    @DisplayName("Should throw NullPointerException when restoring game from null snapshot")
    void shouldThrowNullPointerExceptionWhenSnapshotIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Game.fromSnapshot(null));

        assertEquals("Game snapshot cannot be null", exception.getMessage());
    }
}
