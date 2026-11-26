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
@DisplayName("StandGameService unit tests")
class StandGameServiceTest {

    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Rivaldo");

    @Mock
    private GameRepository gameRepository;
    @Mock
    private GameEventPublisher gameEventPublisher;

    @InjectMocks
    private StandGameService standGameService;

    @Test
    @DisplayName("Should stand, save and post event when finishing game")
    void shouldStandSaveAndPostEventWhenFinishingGame() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        when(gameRepository.findById(game.id())).thenReturn(Optional.of(game));

        Game result = standGameService.stand(game.id());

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
                () -> standGameService.stand(missingId));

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
                () -> standGameService.stand(finishedGame.id()));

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
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        when(gameRepository.findById(game.id())).thenReturn(Optional.of(game));
        doThrow(new RuntimeException("Database error")).when(gameRepository).save(game);

        assertThrows(RuntimeException.class, () -> standGameService.stand(game.id()));

        verifyNoInteractions(gameEventPublisher);
    }

    @Test
    @DisplayName("Should throw NullPointerException when GameId is null")
    void shouldThrowNullPointerExceptionWhenGameIdIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> standGameService.stand(null));

        assertEquals("Game Id cannot be null.", exception.getMessage());
        verifyNoInteractions(gameRepository, gameEventPublisher);
    }

    @Test
    @DisplayName("Should throw NullPointerException when instantiating StandGameService with null dependencies")
    void shouldThrowNullPointerExceptionWhenDependenciesAreNull() {
        NullPointerException repoException = assertThrows(
                NullPointerException.class,
                () -> new StandGameService(null, gameEventPublisher));

        NullPointerException publisherException = assertThrows(
                NullPointerException.class,
                () -> new StandGameService(gameRepository, null));

        assertEquals("Game repository cannot be null", repoException.getMessage());
        assertEquals("Game event publisher cannot be null", publisherException.getMessage());
    }
}
