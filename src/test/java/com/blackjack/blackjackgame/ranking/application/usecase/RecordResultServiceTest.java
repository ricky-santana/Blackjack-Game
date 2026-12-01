package com.blackjack.blackjackgame.ranking.application.usecase;

import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.domain.model.RankingOutcome;
import com.blackjack.blackjackgame.ranking.domain.repository.PlayerRankingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecordResultService unit tests")
class RecordResultServiceTest {

    @Mock
    private PlayerRankingRepository playerRankingRepository;

    @InjectMocks
    private RecordResultService recordResultService;

    @Test
    @DisplayName("Should create and save new player ranking when player does not exist yet")
    void shouldCreateAndSaveNewPlayerRankingWhenPlayerDoesNotExist() {
        when(playerRankingRepository.findByPlayerName("Messi")).thenReturn(Optional.empty());

        recordResultService.record("Messi", RankingOutcome.WIN);

        ArgumentCaptor<PlayerRanking> captor = ArgumentCaptor.forClass(PlayerRanking.class);
        verify(playerRankingRepository).save(captor.capture());

        PlayerRanking saved = captor.getValue();
        assertEquals("Messi", saved.playerName());
        assertEquals(1, saved.gamesPlayed());
        assertEquals(1, saved.wins());
        assertEquals(0, saved.losses());
        assertEquals(0, saved.draws());
    }

    @Test
    @DisplayName("Should update and save existing player ranking when player already exists")
    void shouldUpdateAndSaveExistingPlayerRankingWhenPlayerExists() {
        PlayerRanking existing = PlayerRanking.from("Messi", 2, 1, 1, 0);
        when(playerRankingRepository.findByPlayerName("Messi")).thenReturn(Optional.of(existing));

        recordResultService.record("Messi", RankingOutcome.LOSS);

        assertEquals(3, existing.gamesPlayed());
        assertEquals(1, existing.wins());
        assertEquals(2, existing.losses());
        assertEquals(0, existing.draws());
        verify(playerRankingRepository).save(existing);
    }

    @Test
    @DisplayName("Should trim surrounding whitespace from player name before lookup")
    void shouldTrimPlayerNameBeforeLookupAndSave() {
        when(playerRankingRepository.findByPlayerName("Messi")).thenReturn(Optional.empty());

        recordResultService.record("  Messi  ", RankingOutcome.DRAW);

        verify(playerRankingRepository).findByPlayerName("Messi");

        ArgumentCaptor<PlayerRanking> captor = ArgumentCaptor.forClass(PlayerRanking.class);
        verify(playerRankingRepository).save(captor.capture());
        assertEquals("Messi", captor.getValue().playerName());
        assertEquals(1, captor.getValue().draws());
    }

    @Test
    @DisplayName("Should throw NullPointerException when player name is null")
    void shouldThrowNullPointerExceptionWhenPlayerNameIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> recordResultService.record(null, RankingOutcome.WIN));

        assertEquals("Player name cannot be null", exception.getMessage());
        verifyNoInteractions(playerRankingRepository);
    }

    @Test
    @DisplayName("Should throw NullPointerException when ranking outcome is null")
    void shouldThrowNullPointerExceptionWhenOutcomeIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> recordResultService.record("Messi", null));

        assertEquals("Ranking outcome cannot be null", exception.getMessage());
        verifyNoInteractions(playerRankingRepository);
    }

    @Test
    @DisplayName("Should throw NullPointerException when instantiating RecordResultService with null repository")
    void shouldThrowNullPointerExceptionWhenRepositoryIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new RecordResultService(null));

        assertEquals("Ranking repository cannot be null", exception.getMessage());
    }
}
