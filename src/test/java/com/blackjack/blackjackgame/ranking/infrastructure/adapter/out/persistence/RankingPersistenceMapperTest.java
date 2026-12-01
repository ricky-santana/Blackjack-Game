package com.blackjack.blackjackgame.ranking.infrastructure.adapter.out.persistence;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("RankingPersistenceMapper unit tests")
class RankingPersistenceMapperTest {

    private RankingPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new RankingPersistenceMapper();
    }

    @Test
    @DisplayName("Should map PlayerRanking domain model to new PlayerRankingEntity with null id and version")
    void shouldMapDomainToNewEntity() {
        PlayerRanking ranking = PlayerRanking.from("Messi", 5, 3, 1, 1);

        PlayerRankingEntity entity = mapper.toNewEntity(ranking);

        assertNull(entity.getId());
        assertNull(entity.getVersion());
        assertEquals("Messi", entity.getPlayerName());
        assertEquals(5, entity.getGamesPlayed());
        assertEquals(3, entity.getWins());
        assertEquals(1, entity.getLosses());
        assertEquals(1, entity.getDraws());
    }

    @Test
    @DisplayName("Should map PlayerRankingEntity back to PlayerRanking domain model")
    void shouldMapEntityToDomain() {
        PlayerRankingEntity entity = new PlayerRankingEntity(1L, "Messi", 5, 3, 1, 1, 2L);

        PlayerRanking ranking = mapper.toDomain(entity);

        assertEquals("Messi", ranking.playerName());
        assertEquals(5, ranking.gamesPlayed());
        assertEquals(3, ranking.wins());
        assertEquals(1, ranking.losses());
        assertEquals(1, ranking.draws());
        assertEquals(60.0, ranking.winRate());
    }

    @Test
    @DisplayName("Should throw NullPointerException when mapping null PlayerRanking to entity")
    void shouldThrowNullPointerExceptionWhenPlayerRankingIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> mapper.toNewEntity(null));

        assertEquals("Player ranking cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw NullPointerException when mapping null PlayerRankingEntity to domain")
    void shouldThrowNullPointerExceptionWhenEntityIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> mapper.toDomain(null));

        assertEquals("Player ranking entity cannot be null", exception.getMessage());
    }
}
