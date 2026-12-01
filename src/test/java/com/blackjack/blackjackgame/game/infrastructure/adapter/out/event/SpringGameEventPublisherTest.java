package com.blackjack.blackjackgame.game.infrastructure.adapter.out.event;

import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringGameEventPublisher unit tests")
class SpringGameEventPublisherTest {

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    private SimpleMeterRegistry meterRegistry;
    private SpringGameEventPublisher publisher;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        publisher = new SpringGameEventPublisher(applicationEventPublisher, meterRegistry);
    }

    @Test
    @DisplayName("Should publish event once and increment finished games metric with result tag")
    void shouldPublishEventAndIncrementMetric() {
        GameFinishedEvent event = new GameFinishedEvent(
                GameId.generate(),
                new PlayerNickName("Messi"),
                GameFinalResult.PLAYER_BLACKJACK);

        publisher.postEvent(event);

        verify(applicationEventPublisher).publishEvent(event);
        double count = meterRegistry.get("blackjack.games.finished")
                .tag("result", "PLAYER_BLACKJACK")
                .counter()
                .count();
        assertEquals(1.0, count);
    }

    @Test
    @DisplayName("Should throw NullPointerException when posting null event")
    void shouldThrowNullPointerExceptionWhenEventIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> publisher.postEvent(null));

        assertEquals("GameFinishedEvent cannot be null", exception.getMessage());
        verifyNoInteractions(applicationEventPublisher);
    }

    @Test
    @DisplayName("Should throw NullPointerException when instantiating publisher with null dependencies")
    void shouldThrowNullPointerExceptionWhenDependenciesAreNull() {
        NullPointerException publisherException = assertThrows(
                NullPointerException.class,
                () -> new SpringGameEventPublisher(null, meterRegistry));

        NullPointerException registryException = assertThrows(
                NullPointerException.class,
                () -> new SpringGameEventPublisher(applicationEventPublisher, null));

        assertEquals("Event publisher cannot be null", publisherException.getMessage());
        assertEquals("Meter registry cannot be null", registryException.getMessage());
    }
}
