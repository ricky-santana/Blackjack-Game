package com.blackjack.blackjackgame.game.application.usecase;

import com.blackjack.blackjackgame.game.application.port.out.DeckProvider;
import com.blackjack.blackjackgame.game.application.port.out.GameEventPublisher;
import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import com.blackjack.blackjackgame.game.domain.model.Deck;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameStatus;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import com.blackjack.blackjackgame.game.domain.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateGameService unit tests")
class CreateGameServiceTest {

    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Messi");

    private Deck noBlackjackDeck;
    private Deck dealerBlackjackDeck;
    private Deck playerBlackjackDeck;

    @Mock
    private GameRepository gameRepository;
    @Mock
    private DeckProvider deckProvider;
    @Mock
    private GameEventPublisher gameEventPublisher;

    @InjectMocks
    private CreateGameService createGameService;

    @BeforeEach
    void setUp() {
        noBlackjackDeck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS)));

        dealerBlackjackDeck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.ACE, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS)));

        playerBlackjackDeck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.KING, Suit.DIAMONDS)));
    }

    @Test
    @DisplayName("Should create and save an IN_PROGRESS game without posting events when there is no initial blackjack")
    void shouldCreateAndSaveGameWithoutPostingEventWhenNoInitialBlackjack() {
        when(deckProvider.provideDeck()).thenReturn(noBlackjackDeck);

        Game game = createGameService.init(PLAYER_NICK_NAME);

        assertEquals(GameStatus.IN_PROGRESS, game.gameStatus());
        assertEquals(PLAYER_NICK_NAME, game.playerNickName());
        verify(deckProvider).provideDeck();
        verify(gameRepository).save(game);
        verifyNoInteractions(gameEventPublisher);
    }

    @Test
    @DisplayName("Should create, save and post event when there is initial blackjack for dealer")
    void shouldCreateSaveGameAndPostEventWhenInitialBlackjackForDealer() {
        when(deckProvider.provideDeck()).thenReturn(dealerBlackjackDeck);

        Game game = createGameService.init(PLAYER_NICK_NAME);

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.DEALER_WINS), game.gameFinalResult());

        InOrder inOrder = inOrder(deckProvider, gameRepository, gameEventPublisher);
        inOrder.verify(deckProvider).provideDeck();
        inOrder.verify(gameRepository).save(game);
        inOrder.verify(gameEventPublisher).postEvent(any(GameFinishedEvent.class));
    }

    @Test
    @DisplayName("Should create, save and post event when there is initial blackjack for player")
    void shouldCreateSaveGameAndPostEventWhenInitialBlackjackForPlayer() {
        when(deckProvider.provideDeck()).thenReturn(playerBlackjackDeck);

        Game game = createGameService.init(PLAYER_NICK_NAME);

        assertEquals(GameStatus.FINISHED, game.gameStatus());
        assertEquals(Optional.of(GameFinalResult.PLAYER_BLACKJACK), game.gameFinalResult());

        InOrder inOrder = inOrder(deckProvider, gameRepository, gameEventPublisher);
        inOrder.verify(deckProvider).provideDeck();
        inOrder.verify(gameRepository).save(game);
        inOrder.verify(gameEventPublisher).postEvent(any(GameFinishedEvent.class));
    }

    @Test
    @DisplayName("Should not post event when saving the game fails")
    void shouldNotPostEventWhenSavingGameFails() {
        when(deckProvider.provideDeck()).thenReturn(dealerBlackjackDeck);
        doThrow(new RuntimeException("Database error")).when(gameRepository).save(any(Game.class));

        assertThrows(RuntimeException.class, () -> createGameService.init(PLAYER_NICK_NAME));

        verifyNoInteractions(gameEventPublisher);
    }
}
