package com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.event;

import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.ranking.application.port.in.RecordResultUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.RankingOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Component
public class GameFinishedRankingListener {
    private static final Logger log = LoggerFactory.getLogger(GameFinishedRankingListener.class);

    private final RecordResultUseCase recordResultUseCase;

    public GameFinishedRankingListener(RecordResultUseCase recordResultUseCase) {
        Objects.requireNonNull(recordResultUseCase, "Record result use case cannot be null");
        this.recordResultUseCase = recordResultUseCase;
    }

    @EventListener
    @Transactional
    public void onGameFinished(GameFinishedEvent event) {
        Objects.requireNonNull(event, "Game finished event cannot be null");
        RankingOutcome outcome = mapOutcome(event.finalResult());

        log.info(
                "Updating ranking player={} outcome={} gameId={}",
                event.playerNickName().nickName(),
                outcome,
                event.gameId().id());

        recordResultUseCase.record(event.playerNickName().nickName(), outcome);
    }

    private RankingOutcome mapOutcome(GameFinalResult finalResult) {
        return switch (finalResult) {
            case PLAYER_WINS, PLAYER_BLACKJACK -> RankingOutcome.WIN;
            case DEALER_WINS -> RankingOutcome.LOSS;
            case DRAW -> RankingOutcome.DRAW;
        };
    }
}
