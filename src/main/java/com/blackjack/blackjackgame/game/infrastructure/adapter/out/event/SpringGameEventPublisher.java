package com.blackjack.blackjackgame.game.infrastructure.adapter.out.event;

import com.blackjack.blackjackgame.game.application.port.out.GameEventPublisher;
import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SpringGameEventPublisher implements GameEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(SpringGameEventPublisher.class);
    private static final String GAMES_FINISHED_METRIC = "blackjack.games.finished";
    private static final String RESULT_TAG = "result";

    private final ApplicationEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;

    public SpringGameEventPublisher(ApplicationEventPublisher eventPublisher, MeterRegistry meterRegistry) {
        Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
        Objects.requireNonNull(meterRegistry, "Meter registry cannot be null");

        this.eventPublisher = eventPublisher;
        this.meterRegistry = meterRegistry;
    }

    @Override
    public void postEvent(GameFinishedEvent eventToPost) {
        Objects.requireNonNull(eventToPost, "GameFinishedEvent cannot be null");

        log.info(
                "Publishing GameFinishedEvent gameId={} player={} result={}",
                eventToPost.gameId().id(),
                eventToPost.playerNickName().nickName(),
                eventToPost.finalResult());

        meterRegistry.counter(GAMES_FINISHED_METRIC, RESULT_TAG, eventToPost.finalResult().name())
                .increment();

        eventPublisher.publishEvent(eventToPost);
    }
}
