package com.blackjack.blackjackgame.game.application.usecase;

import com.blackjack.blackjackgame.game.application.exception.GameNotFoundException;
import com.blackjack.blackjackgame.game.domain.model.Deck;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetGameService unit tests")
class GetGameServiceTest {
    private Game game;

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GetGameService getGameService;

    @BeforeEach
    void setUp() {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS)));

        PlayerNickName playerNickName = new PlayerNickName("Rivaldo");

        game = Game.create(playerNickName, deck);
    }

    @Test
    @DisplayName("Should get the game by ID")
    void shouldGetGameById() {
        when(gameRepository.findById(game.id())).thenReturn(Optional.of(game));

        Game resultGame = getGameService.getGameById(game.id());

        assertEquals(game, resultGame);
        verify(gameRepository).findById(game.id());
    }

    @Test
    @DisplayName("Should throw GameNotFoundException when game does not exist")
    void shouldThrowGameNotFoundExceptionWhenGameDoesNotExist() {
        GameId missingId = GameId.generate();
        when(gameRepository.findById(missingId)).thenReturn(Optional.empty());

        GameNotFoundException exception = assertThrows(
                GameNotFoundException.class,
                () -> getGameService.getGameById(missingId));

        assertEquals("Game not found with this Id: " + missingId.id(), exception.getMessage());
        verify(gameRepository).findById(missingId);
    }

    @Test
    @DisplayName("Should throw NullPointerException when GameID is null")
    void shouldThrowNullPointerExceptionWhenGameIdIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> getGameService.getGameById(null));

        assertEquals("Game Id cannot be null.", exception.getMessage());
        verifyNoInteractions(gameRepository);
    }

    @Test
    @DisplayName("Should throw NullPointerException when trying to instantiate GetGameService with null GameRepository")
    void shouldThrowNullPointerExceptionWhenRepositoryIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GetGameService(null));

        assertEquals("Game repository cannot be null", exception.getMessage());
    }
}
