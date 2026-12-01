package com.blackjack.blackjackgame.ranking.infrastructure.adapter.in.event;

import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import com.blackjack.blackjackgame.ranking.application.port.in.RecordResultUseCase;
import com.blackjack.blackjackgame.ranking.domain.model.RankingOutcome;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("GameFinishedRankingListener unit tests")
class GameFinishedRankingListenerTest {

    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Messi");

    @Mock
    private RecordResultUseCase recordResultUseCase;

    @InjectMocks
    private GameFinishedRankingListener listener;

    @Test
    @DisplayName("Should map PLAYER_WINS event to WIN outcome")
    void shouldMapPlayerWinsToWinOutcome() {
        GameFinishedEvent event = new GameFinishedEvent(
                GameId.generate(),
                PLAYER_NICK_NAME,
                GameFinalResult.PLAYER_WINS);

        listener.onGameFinished(event);

        verify(recordResultUseCase).record("Messi", RankingOutcome.WIN);
    }

    @Test
    @DisplayName("Should map PLAYER_BLACKJACK event to WIN outcome")
    void shouldMapPlayerBlackjackToWinOutcome() {
        GameFinishedEvent event = new GameFinishedEvent(
                GameId.generate(),
                PLAYER_NICK_NAME,
                GameFinalResult.PLAYER_BLACKJACK);

        listener.onGameFinished(event);

        verify(recordResultUseCase).record("Messi", RankingOutcome.WIN);
    }

    @Test
    @DisplayName("Should map DEALER_WINS event to LOSS outcome")
    void shouldMapDealerWinsToLossOutcome() {
        GameFinishedEvent event = new GameFinishedEvent(
                GameId.generate(),
                PLAYER_NICK_NAME,
                GameFinalResult.DEALER_WINS);

        listener.onGameFinished(event);

        verify(recordResultUseCase).record("Messi", RankingOutcome.LOSS);
    }

    @Test
    @DisplayName("Should map DRAW event to DRAW outcome")
    void shouldMapDrawToDrawOutcome() {
        GameFinishedEvent event = new GameFinishedEvent(
                GameId.generate(),
                PLAYER_NICK_NAME,
                GameFinalResult.DRAW);

        listener.onGameFinished(event);

        verify(recordResultUseCase).record("Messi", RankingOutcome.DRAW);
    }

    @Test
    @DisplayName("Should throw NullPointerException when event is null")
    void shouldThrowNullPointerExceptionWhenEventIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> listener.onGameFinished(null));

        assertEquals("Game finished event cannot be null", exception.getMessage());
        verifyNoInteractions(recordResultUseCase);
    }

    @Test
    @DisplayName("Should throw NullPointerException when instantiating listener with null use case")
    void shouldThrowNullPointerExceptionWhenUseCaseIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GameFinishedRankingListener(null));

        assertEquals("Record result use case cannot be null", exception.getMessage());
    }
}
