package com.blackjack.blackjackgame;

import com.blackjack.blackjackgame.game.application.port.out.DeckProvider;
import com.blackjack.blackjackgame.game.domain.model.Deck;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence.EmbeddedCard;
import com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence.GameDocument;
import com.blackjack.blackjackgame.game.infrastructure.adapter.out.persistence.SpringDataGameRepository;
import com.blackjack.blackjackgame.ranking.infrastructure.adapter.out.persistence.SpringDataRankingRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@DisplayName("Blackjack end-to-end integration tests with MongoDB and MySQL")
class BlackjackEndToEndIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataGameRepository springDataGameRepository;

    @Autowired
    private SpringDataRankingRepository springDataRankingRepository;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private DeckProvider deckProvider;

    @BeforeEach
    void cleanState() {
        springDataGameRepository.deleteAll();
        springDataRankingRepository.deleteAll();

        Cache rankingCache = cacheManager.getCache("ranking");
        if (rankingCache != null) {
            rankingCache.clear();
        }
    }

    @Test
    @DisplayName("Should play full game persisting state in MongoDB and updating ranking in MySQL via domain event")
    void shouldPlayFullGamePersistInMongoAndUpdateRankingInMySql() throws Exception {
        Deck deterministicDeck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.SPADES),
                new Card(Rank.SIX, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS),
                new Card(Rank.SEVEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.TWO, Suit.CLUBS)));

        when(deckProvider.provideDeck()).thenReturn(deterministicDeck);

        MvcResult createResult = mockMvc.perform(post("/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerNickName": "Messi"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.finalResult").value(nullValue()))
                .andExpect(jsonPath("$.playerHand.score").value(11))
                .andExpect(jsonPath("$.dealerHand.visibleCards.length()").value(1))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(1))
                .andExpect(jsonPath("$.dealerHand.visibleScore").value(10))
                .andExpect(jsonPath("$.remainingDeckCards").doesNotExist())
                .andReturn();

        String gameId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");

        GameDocument storedAfterCreate = springDataGameRepository.findById(gameId).orElseThrow();
        assertThat(storedAfterCreate.getDealerCards()).containsExactly(
                new EmbeddedCard("TEN", "HEARTS"),
                new EmbeddedCard("SIX", "CLUBS"));
        assertThat(storedAfterCreate.getRemainingDeckCards()).containsExactly(
                new EmbeddedCard("SEVEN", "HEARTS"),
                new EmbeddedCard("EIGHT", "SPADES"),
                new EmbeddedCard("TWO", "CLUBS"));

        mockMvc.perform(get("/games/{id}", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(gameId))
                .andExpect(jsonPath("$.playerHand.score").value(11))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(1));

        mockMvc.perform(post("/games/{id}/hit", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.playerHand.cards.length()").value(3))
                .andExpect(jsonPath("$.playerHand.score").value(18))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(1));

        mockMvc.perform(get("/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/games/{id}/stand", gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.finalResult").value("PLAYER_WINS"))
                .andExpect(jsonPath("$.playerHand.score").value(18))
                .andExpect(jsonPath("$.dealerHand.visibleCards.length()").value(3))
                .andExpect(jsonPath("$.dealerHand.hiddenCardsCount").value(0))
                .andExpect(jsonPath("$.dealerHand.visibleScore").value(24));

        GameDocument storedAfterStand = springDataGameRepository.findById(gameId).orElseThrow();
        assertEquals("FINISHED", storedAfterStand.getGameStatus());
        assertEquals("PLAYER_WINS", storedAfterStand.getGameFinalResult());
        assertEquals(2L, storedAfterStand.getVersion());
        assertThat(storedAfterStand.getRemainingDeckCards()).containsExactly(
                new EmbeddedCard("TWO", "CLUBS"));

        mockMvc.perform(get("/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].playerName").value("Messi"))
                .andExpect(jsonPath("$[0].gamesPlayed").value(1))
                .andExpect(jsonPath("$[0].wins").value(1))
                .andExpect(jsonPath("$[0].losses").value(0))
                .andExpect(jsonPath("$[0].draws").value(0))
                .andExpect(jsonPath("$[0].winRate").value(100.0));
    }

    @Test
    @DisplayName("Should evict ranking cache and accumulate stats in MySQL across multiple finished games")
    void shouldEvictRankingCacheAndAccumulateStatsAcrossMultipleGames() throws Exception {
        Deck playerBlackjackDeck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.KING, Suit.DIAMONDS)));

        Deck dealerBlackjackDeck = Deck.from(List.of(
                new Card(Rank.ACE, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES),
                new Card(Rank.KING, Suit.CLUBS),
                new Card(Rank.SIX, Suit.DIAMONDS)));

        when(deckProvider.provideDeck()).thenReturn(playerBlackjackDeck, dealerBlackjackDeck);

        mockMvc.perform(post("/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerNickName": "Messi"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.finalResult").value("PLAYER_BLACKJACK"));

        mockMvc.perform(get("/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gamesPlayed").value(1))
                .andExpect(jsonPath("$[0].wins").value(1))
                .andExpect(jsonPath("$[0].winRate").value(100.0));

        mockMvc.perform(post("/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerNickName": "Messi"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.finalResult").value("DEALER_WINS"));

        mockMvc.perform(get("/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].playerName").value("Messi"))
                .andExpect(jsonPath("$[0].gamesPlayed").value(2))
                .andExpect(jsonPath("$[0].wins").value(1))
                .andExpect(jsonPath("$[0].losses").value(1))
                .andExpect(jsonPath("$[0].draws").value(0))
                .andExpect(jsonPath("$[0].winRate").value(50.0));
    }

    @Test
    @DisplayName("Should return ProblemDetail 409 for action on finished game and 404 for unknown game id")
    void shouldReturnProblemDetailForInvalidActionAndMissingGame() throws Exception {
        Deck playerBlackjackDeck = Deck.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.CLUBS),
                new Card(Rank.KING, Suit.DIAMONDS)));

        when(deckProvider.provideDeck()).thenReturn(playerBlackjackDeck);

        MvcResult createResult = mockMvc.perform(post("/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerNickName": "Messi"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String finishedGameId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/games/{id}/hit", finishedGameId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"));

        mockMvc.perform(get("/games/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}
