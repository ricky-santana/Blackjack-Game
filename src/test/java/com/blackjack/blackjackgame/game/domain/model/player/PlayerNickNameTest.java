package com.blackjack.blackjackgame.game.domain.model.player;

import com.blackjack.blackjackgame.game.domain.exception.BlankNickNameException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("PlayerNickName unit tests")
class PlayerNickNameTest {

    @Test
    @DisplayName("Should trim surrounding whitespace when nickname is valid")
    void shouldTrimSurroundingWhitespaceWhenNickNameIsValid() {
        PlayerNickName nickName = new PlayerNickName("  Leo  ");

        assertEquals("Leo", nickName.nickName());
    }

    @Test
    @DisplayName("Should throw NullPointerException when nickname is null")
    void shouldThrowNullPointerExceptionWhenNickNameIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new PlayerNickName(null));

        assertEquals("Nick Name cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw BlankNickNameException when nickname is empty")
    void shouldThrowBlankNickNameExceptionWhenNickNameIsEmpty() {
        BlankNickNameException exception = assertThrows(
                BlankNickNameException.class,
                () -> new PlayerNickName(""));

        assertEquals("Nickname cannot be blank.", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw BlankNickNameException when nickname is whitespace only")
    void shouldThrowBlankNickNameExceptionWhenNickNameIsWhitespaceOnly() {
        BlankNickNameException exception = assertThrows(
                BlankNickNameException.class,
                () -> new PlayerNickName("   "));

        assertEquals("Nickname cannot be blank.", exception.getMessage());
    }
}
