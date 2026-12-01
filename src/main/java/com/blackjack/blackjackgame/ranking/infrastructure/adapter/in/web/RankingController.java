package com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web;

import com.blackjack.blackjackgame.ranking.application.port.in.GetRankingUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.PlayerRanking;
import com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web.dto.PlayerRankingResponseDto;
import com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.web.mapper.RankingWebMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/ranking")
public class RankingController {
    private final GetRankingUseCase getRankingUseCase;
    private final RankingWebMapper rankingWebMapper;

    public RankingController(
            GetRankingUseCase getRankingUseCase,
            RankingWebMapper rankingWebMapper) {
        Objects.requireNonNull(getRankingUseCase, "Get ranking use case cannot be null");
        Objects.requireNonNull(rankingWebMapper, "Ranking web mapper cannot be null");

        this.getRankingUseCase = getRankingUseCase;
        this.rankingWebMapper = rankingWebMapper;
    }

    @GetMapping
    public ResponseEntity<List<PlayerRankingResponseDto>> getRanking() {
        List<PlayerRanking> rankings = getRankingUseCase.getRanking();
        List<PlayerRankingResponseDto> response = rankingWebMapper.toResponseList(rankings);

        return ResponseEntity.ok(response);
    }
}
