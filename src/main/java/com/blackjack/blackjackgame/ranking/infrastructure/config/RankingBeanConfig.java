package com.blackjack.blackjackgame.ranking.infrastructure.config;

import com.blackjack.blackjackgame.ranking.application.port.in.GetRankingUseCase;
import com.blackjack.blackjackgame.ranking.application.port.in.RecordResultUseCase;
import com.blackjack.blackjackgame.ranking.application.usecase.GetRankingService;
import com.blackjack.blackjackgame.ranking.application.usecase.RecordResultService;
import com.blackjack.blackjackgame.ranking.domain.repository.PlayerRankingRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RankingBeanConfig {

    @Bean
    public RecordResultUseCase recordResultUseCase(PlayerRankingRepository playerRankingRepository) {
        return new RecordResultService(playerRankingRepository);
    }

    @Bean
    public GetRankingUseCase getRankingUseCase(PlayerRankingRepository playerRankingRepository) {
        return new GetRankingService(playerRankingRepository);
    }
}
