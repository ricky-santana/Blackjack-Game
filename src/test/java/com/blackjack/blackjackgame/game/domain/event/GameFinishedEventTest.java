package com.blackjack.blackjackgame.game.domain.event;

import com.blackjack.blackjackgame.game.domain.model.GameFinalResult;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("GameFinishedEvent unit tests")
class GameFinishedEventTest {

    private static final GameId GAME_ID = GameId.generate();
    private static final PlayerNickName PLAYER_NICK_NAME = new PlayerNickName("Messi");

    @Test
    @DisplayName("Should create GameFinishedEvent with valid arguments")
    void shouldCreateGameFinishedEventWhenArgumentsAreValid() {
        GameFinishedEvent event = new GameFinishedEvent(
                GAME_ID,
                PLAYER_NICK_NAME,
                GameFinalResult.PLAYER_WINS);

        assertEquals(GAME_ID, event.gameId());
        assertEquals(PLAYER_NICK_NAME, event.playerNickName());
        assertEquals(GameFinalResult.PLAYER_WINS, event.finalResult());
    }

    @Test
    @DisplayName("Should throw NullPointerException when gameId is null")
    void shouldThrowNullPointerExceptionWhenGameIdIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GameFinishedEvent(null, PLAYER_NICK_NAME, GameFinalResult.PLAYER_WINS));

        assertEquals("Id cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw NullPointerException when playerNickName is null")
    void shouldThrowNullPointerExceptionWhenPlayerNickNameIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GameFinishedEvent(GAME_ID, null, GameFinalResult.PLAYER_WINS));

        assertEquals("Player nick name cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw NullPointerException when finalResult is null")
    void shouldThrowNullPointerExceptionWhenFinalResultIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new GameFinishedEvent(GAME_ID, PLAYER_NICK_NAME, null));

        assertEquals("Final result cannot be null", exception.getMessage());
    }
}
