package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web;

import com.blackjack.blackjackgame.game.application.exception.GameNotFoundException;
import com.blackjack.blackjackgame.game.application.port.in.CreateGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.GetGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.HitGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.StandGameUseCase;
import com.blackjack.blackjackgame.game.domain.exception.InvalidActionException;
import com.blackjack.blackjackgame.game.domain.model.Deck;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.mapper.GameWebMapper;
import com.blackjack.blackjackgame.shared.infrastructure.web.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
@Import({GameWebMapper.class, GlobalExceptionHandler.class})
@DisplayName("GameController web tests")
class GameControllerTest {

    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Messi");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateGameUseCase createGameUseCase;
    @MockitoBean
    private GetGameUseCase getGameUseCase;
    @MockitoBean
    private HitGameUseCase hitGameUseCase;
    @MockitoBean
    private StandGameUseCase standGameUseCase;

    @Test
    @DisplayName("Should create game and return 201 hiding dealer second card and deck")
    void shouldCreateGameAndReturnCreatedWithHiddenDealerCard() throws Exception {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS),
                new Card(Rank.TWO, Suit.HEARTS)));

        Game createdGame = Game.create(PLAYER_NICK_NAME, deck);
        when(createGameUseCase.init(PLAYER_NICK_NAME)).thenReturn(createdGame);

        mockMvc.perform(post("/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerNickName": "Messi"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(createdGame.id().id().toString()))
                .andExpect(jsonPath("$.playerNickName").value("Messi"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.finalResult").value(nullValue()))
                .andExpect(jsonPath("$.playerHand.cards.length()").value(2))
                .andExpect(jsonPath("$.playerHand.score").value(14))
                .andExpect(jsonPath("$.dealerHand.visibleCards.length()").value(1))
                .andExpect(jsonPath("$.dealerHand.visibleCards[0].rank").value("TEN"))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(1))
                .andExpect(jsonPath("$.dealerHand.visibleScore").value(10))
                .andExpect(jsonPath("$.remainingDeckCards").doesNotExist())
                .andExpect(jsonPath("$.deck").doesNotExist());

        verify(createGameUseCase).init(PLAYER_NICK_NAME);
    }

    @Test
    @DisplayName("Should return 400 with ProblemDetail validation errors when playerNickName is blank")
    void shouldReturnBadRequestWhenPlayerNickNameIsBlank() throws Exception {
        mockMvc.perform(post("/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerNickName": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.playerNickName").value("Player nickname cannot be blank"));

        verifyNoInteractions(createGameUseCase);
    }

    @Test
    @DisplayName("Should return 200 with current game state on GET /games/{id}")
    void shouldGetGameByIdAndReturnOk() throws Exception {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        when(getGameUseCase.getGameById(game.id())).thenReturn(game);

        mockMvc.perform(get("/games/{id}", game.id().id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(game.id().id().toString()))
                .andExpect(jsonPath("$.playerNickName").value("Messi"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(1));

        verify(getGameUseCase).getGameById(game.id());
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when game is not found")
    void shouldReturnNotFoundWhenGameDoesNotExist() throws Exception {
        GameId missingId = GameId.generate();
        when(getGameUseCase.getGameById(missingId)).thenThrow(new GameNotFoundException(missingId));

        mockMvc.perform(get("/games/{id}", missingId.id()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("Game not found with this Id: " + missingId.id()));
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail when path id is not a valid UUID")
    void shouldReturnBadRequestWhenPathIdIsNotValidUuid() throws Exception {
        mockMvc.perform(get("/games/{id}", "not-a-valid-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Parameter"))
                .andExpect(jsonPath("$.detail").value("Invalid value for parameter 'id'"));

        verifyNoInteractions(getGameUseCase);
    }

    @Test
    @DisplayName("Should hit game and return 200 with updated player hand")
    void shouldHitGameAndReturnOk() throws Exception {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS),
                new Card(Rank.SEVEN, Suit.HEARTS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        game.hit();
        when(hitGameUseCase.hit(game.id())).thenReturn(game);

        mockMvc.perform(post("/games/{id}/hit", game.id().id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.playerHand.cards.length()").value(3))
                .andExpect(jsonPath("$.playerHand.score").value(18))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(1));

        verify(hitGameUseCase).hit(game.id());
    }

    @Test
    @DisplayName("Should stand game and return 200 with final result and revealed dealer cards")
    void shouldStandGameAndReturnFinishedGame() throws Exception {
        Deck deck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.TEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.NINE, Suit.DIAMONDS)));

        Game game = Game.create(PLAYER_NICK_NAME, deck);
        game.stand();
        when(standGameUseCase.stand(game.id())).thenReturn(game);

        mockMvc.perform(post("/games/{id}/stand", game.id().id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.finalResult").value("PLAYER_WINS"))
                .andExpect(jsonPath("$.playerHand.score").value(19))
                .andExpect(jsonPath("$.dealerHand.visibleCards.length()").value(2))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(0))
                .andExpect(jsonPath("$.dealerHand.visibleScore").value(17));

        verify(standGameUseCase).stand(game.id());
    }

    @Test
    @DisplayName("Should return 409 ProblemDetail when hitting on a finished game")
    void shouldReturnConflictWhenActionIsInvalid() throws Exception {
        GameId gameId = GameId.generate();
        when(hitGameUseCase.hit(gameId)).thenThrow(new InvalidActionException("Game is finished."));

        mockMvc.perform(post("/games/{id}/hit", gameId.id()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"))
                .andExpect(jsonPath("$.detail").value("Cannot perform this action. Game is finished."));
    }

    @Test
    @DisplayName("Should return 409 ProblemDetail when optimistic locking conflict occurs")
    void shouldReturnConflictWhenOptimisticLockingFails() throws Exception {
        GameId gameId = GameId.generate();
        when(hitGameUseCase.hit(gameId)).thenThrow(new OptimisticLockingFailureException("Version mismatch"));

        mockMvc.perform(post("/games/{id}/hit", gameId.id()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Concurrent Modification"));
    }
}
