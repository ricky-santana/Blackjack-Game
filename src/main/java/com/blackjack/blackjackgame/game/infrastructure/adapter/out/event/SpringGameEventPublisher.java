package com.blackjack.blackjackgame.game.infrastructure.adapter.out.event;

import com.blackjack.blackjackgame.game.application.port.out.GameEventPublisher;
import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class SpringGameEventPublisher implements GameEventPublisher {
    private final ApplicationEventPublisher eventPublisher;

    public SpringGameEventPublisher(ApplicationEventPublisher eventPublisher) {
        Objects.requireNonNull(eventPublisher, "Event publisher cannot be null");
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void postEvent(GameFinishedEvent eventToPost) {
        Objects.requireNonNull(eventToPost, "GameFinishedEvent cannot be null");
        eventPublisher.publishEvent(eventToPost);
    }
}
