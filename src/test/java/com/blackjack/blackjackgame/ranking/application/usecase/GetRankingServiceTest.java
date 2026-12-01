package com.blackjack.blackjackgame.ranking.application.usecase;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.domain.repository.PlayerRankingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetRankingService unit tests")
class GetRankingServiceTest {

    @Mock
    private PlayerRankingRepository playerRankingRepository;

    @InjectMocks
    private GetRankingService getRankingService;

    @Test
    @DisplayName("Should return ordered list of player rankings")
    void shouldReturnOrderedPlayerRankings() {
        List<PlayerRanking> expected = List.of(
                PlayerRanking.from("Messi", 5, 4, 1, 0),
                PlayerRanking.from("Rivaldo", 4, 2, 1, 1));

        when(playerRankingRepository.findAllOrderedByWins()).thenReturn(expected);

        List<PlayerRanking> result = getRankingService.getRanking();

        assertEquals(expected, result);
        verify(playerRankingRepository).findAllOrderedByWins();
    }

    @Test
    @DisplayName("Should return empty list when no rankings exist")
    void shouldReturnEmptyListWhenNoRankingsExist() {
        when(playerRankingRepository.findAllOrderedByWins()).thenReturn(List.of());

        List<PlayerRanking> result = getRankingService.getRanking();

        assertThat(result).isEmpty();
        verify(playerRankingRepository).findAllOrderedByWins();
    }

    @Test
    @DisplayName("Should throw NullPointerException when instantiating GetRankingService with null repository")
    void shouldThrowNullPointerExceptionWhenRepositoryIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GetRankingService(null));

        assertEquals("Ranking repository cannot be null", exception.getMessage());
    }
}
