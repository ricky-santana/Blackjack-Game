package com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web;

import com.blackjack.blackjackgame.ranking.application.port.in.GetRankingUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web.mapper.RankingWebMapper;
import com.blackjack.blackjackgame.shared.infrastructure.web.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RankingController.class)
@Import({RankingWebMapper.class, GlobalExceptionHandler.class})
@DisplayName("RankingController web tests")
class RankingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetRankingUseCase getRankingUseCase;

    @Test
    @DisplayName("Should return 200 with ordered player rankings on GET /ranking")
    void shouldReturnOrderedPlayerRankings() throws Exception {
        List<PlayerRanking> rankings = List.of(
                PlayerRanking.from("Messi", 3, 2, 1, 0),
                PlayerRanking.from("Rivaldo", 2, 1, 0, 1));

        when(getRankingUseCase.getRanking()).thenReturn(rankings);

        mockMvc.perform(get("/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].playerName").value("Messi"))
                .andExpect(jsonPath("$[0].gamesPlayed").value(3))
                .andExpect(jsonPath("$[0].wins").value(2))
                .andExpect(jsonPath("$[0].losses").value(1))
                .andExpect(jsonPath("$[0].draws").value(0))
                .andExpect(jsonPath("$[0].winRate").value(66.67))
                .andExpect(jsonPath("$[1].playerName").value("Rivaldo"))
                .andExpect(jsonPath("$[1].winRate").value(50.0));

        verify(getRankingUseCase).getRanking();
    }

    @Test
    @DisplayName("Should return 200 with empty list when no rankings exist")
    void shouldReturnEmptyListWhenNoRankingsExist() throws Exception {
        when(getRankingUseCase.getRanking()).thenReturn(List.of());

        mockMvc.perform(get("/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(getRankingUseCase).getRanking();
    }
}
