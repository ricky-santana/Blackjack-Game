package com.blackjack.blackjackgame.game.application.usecase;

import com.blackjack.blackjackgame.game.application.exception.GameNotFoundException;
import com.blackjack.blackjackgame.game.application.port.out.GameEventPublisher;
import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import com.blackjack.blackjackgame.game.domain.exception.InvalidActionException;
import com.blackjack.blackjackgame.game.domain.model.Deck;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.GameStatus;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("HitGameService unit tests")
class HitGameServiceTest {

    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Ronaldinho");

    @Mock
    private GameRepository gameRepository;
    @Mock
    private GameEventPublisher gameEventPublisher;

    @InjectMocks
    private HitGameService hitGameService;

    @Test
    @DisplayName("Should hit and save without posting event when game remains in progress")
    void shouldHitAndSaveWithoutPostingEventWhenGameRemainsInProgress() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS),
                new Card(Rank.SEVEN, Suit.HEARTS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        when(gameRepository.findById(game.id())).thenReturn(Optional.of(game));

        Game result = hitGameService.hit(game.id());

        assertEquals(GameStatus.IN_PROGRESS, result.gameStatus());
        assertEquals(18, result.playerScore());
        verify(gameRepository).findById(game.id());
        verify(gameRepository).save(game);
        verifyNoInteractions(gameEventPublisher);
    }

    @Test
    @DisplayName("Should hit, save and post event when player busts")
    void shouldHitSaveAndPostEventWhenPlayerBusts() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS),
                new Card(Rank.FIVE, Suit.SPADES)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        when(gameRepository.findById(game.id())).thenReturn(Optional.of(game));

        Game result = hitGameService.hit(game.id());

        assertEquals(GameStatus.FINISHED, result.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DEALER_WINS), result.gameFinalResult());

        InOrder inOrder = inOrder(gameRepository, gameEventPublisher);
        inOrder.verify(gameRepository).findById(game.id());
        inOrder.verify(gameRepository).save(game);
        inOrder.verify(gameEventPublisher).postEvent(any(GameFinishedEvent.class));
    }

    @Test
    @DisplayName("Should auto-stand, save and post event when player reaches twenty-one on hit")
    void shouldAutoStandSaveAndPostEventWhenPlayerReachesTwentyOne() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.SPADES),
                new Card(Rank.FIVE, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS),
                new Card(Rank.SIX, Suit.HEARTS),
                new Card(Rank.FOUR, Suit.SPADES)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        when(gameRepository.findById(game.id())).thenReturn(Optional.of(game));

        Game result = hitGameService.hit(game.id());

        assertEquals(GameStatus.FINISHED, result.gameStatus());
        assertEquals(Optional.of(GameFinalResult.PLAYER_WINS), result.gameFinalResult());

        InOrder inOrder = inOrder(gameRepository, gameEventPublisher);
        inOrder.verify(gameRepository).findById(game.id());
        inOrder.verify(gameRepository).save(game);
        inOrder.verify(gameEventPublisher).postEvent(any(GameFinishedEvent.class));
    }

    @Test
    @DisplayName("Should throw GameNotFoundException when game does not exist")
    void shouldThrowGameNotFoundExceptionWhenGameDoesNotExist() {
        GameId missingId = GameId.generate();
        when(gameRepository.findById(missingId)).thenReturn(Optional.empty());

        GameNotFoundException exception = assertThrows(
                GameNotFoundException.class,
                () -> hitGameService.hit(missingId));

        assertEquals("Game not found with this Id: " + missingId.id(), exception.getMessage());
        verify(gameRepository, never()).save(any());
        verifyNoInteractions(gameEventPublisher);
    }

    @Test
    @DisplayName("Should throw InvalidActionException without saving or posting event when game is already finished")
    void shouldThrowInvalidActionExceptionWhenGameIsAlreadyFinished() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.ACE, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS)));

        Game finishedGame = Game.create(PLAYER_NICK_NAME, deck);
        when(gameRepository.findById(finishedGame.id())).thenReturn(Optional.of(finishedGame));

        InvalidActionException exception = assertThrows(
                InvalidActionException.class,
                () -> hitGameService.hit(finishedGame.id()));

        assertEquals("Cannot perform this action. Game is finished.", exception.getMessage());
        verify(gameRepository, never()).save(any());
        verifyNoInteractions(gameEventPublisher);
    }

    @Test
    @DisplayName("Should not post event when saving game fails")
    void shouldNotPostEventWhenSavingGameFails() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.EIGHT, Suit.DIAMONDS),
                new Card(Rank.FIVE, Suit.SPADES)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        when(gameRepository.findById(game.id())).thenReturn(Optional.of(game));
        doThrow(new RuntimeException("Database error")).when(gameRepository).save(game);

        assertThrows(RuntimeException.class, () -> hitGameService.hit(game.id()));

        verifyNoInteractions(gameEventPublisher);
    }

    @Test
    @DisplayName("Should throw NullPointerException when GameId is null")
    void shouldThrowNullPointerExceptionWhenGameIdIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> hitGameService.hit(null));

        assertEquals("Game Id cannot be null.", exception.getMessage());
        verifyNoInteractions(gameRepository, gameEventPublisher);
    }

    @Test
    @DisplayName("Should throw NullPointerException when instantiating HitGameService with null dependencies")
    void shouldThrowNullPointerExceptionWhenDependenciesAreNull() {
        NullPointerException repoException = assertThrows(
                NullPointerException.class,
                () -> new HitGameService(null, gameEventPublisher));

        NullPointerException publisherException = assertThrows(
                NullPointerException.class,
                () -> new HitGameService(gameRepository, null));

        assertEquals("Game repository cannot be null", repoException.getMessage());
        assertEquals("Game event publisher cannot be null", publisherException.getMessage());
    }
}
