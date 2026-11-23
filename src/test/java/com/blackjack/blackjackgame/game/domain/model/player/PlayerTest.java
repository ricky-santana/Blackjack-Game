package com.blackjack.blackjackgame.game.domain.model.player;

import com.blackjack.blackjackgame.game.domain.model.Hand;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Player unit tests")
class PlayerTest {

    @Test
    @DisplayName("Should create player with nickname and an empty hand")
    void shouldCreatePlayerWithEmptyHand() {
        PlayerNickName nickName = new PlayerNickName("Leo");

        Player player = Player.create(nickName);

        assertEquals(nickName, player.nickName());
        assertEquals(0, player.score());
        assertThat(player.cards()).isEmpty();
    }

    @Test
    @DisplayName("Should restore player from existing nickname and hand")
    void shouldRestorePlayerFromExistingHand() {
        PlayerNickName nickName = new PlayerNickName("Leo");
        Hand hand = Hand.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.EIGHT, Suit.SPADES)));

        Player player = Player.from(nickName, hand);

        assertEquals(nickName, player.nickName());
        assertEquals(hand, player.hand());
        assertEquals(18, player.score());
    }

    @Test
    @DisplayName("Should throw NullPointerException when creating player with null nickname")
    void shouldThrowNullPointerExceptionWhenNickNameIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Player.create(null));

        assertEquals("Nickname cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw NullPointerException when restoring player with null hand")
    void shouldThrowNullPointerExceptionWhenHandIsNull() {
        PlayerNickName nickName = new PlayerNickName("Leo");

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Player.from(nickName, null));

        assertEquals("Hand cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should receive a card and update hand and score")
    void shouldReceiveCardAndUpdateScore() {
        Player player = Player.create(new PlayerNickName("Leo"));
        Card card = new Card(Rank.ACE, Suit.HEARTS);

        player.receiveCard(card);

        assertEquals(11, player.score());
        assertThat(player.cards()).containsExactly(card);
    }

    @Test
    @DisplayName("Should delegate blackjack check to hand")
    void shouldDelegateBlackjackCheckToHand() {
        Player player = Player.from(
                new PlayerNickName("Leo"),
                Hand.from(List.of(
                        new Card(Rank.ACE, Suit.SPADES),
                        new Card(Rank.KING, Suit.HEARTS))));

        assertTrue(player.isBlackjack());
        assertTrue(player.isTwentyOne());
        assertFalse(player.isOver());
    }

    @Test
    @DisplayName("Should delegate twenty-one with three cards check to hand")
    void shouldDelegateTwentyOneCheckToHand() {
        Player player = Player.from(
                new PlayerNickName("Leo"),
                Hand.from(List.of(
                        new Card(Rank.SEVEN, Suit.SPADES),
                        new Card(Rank.SEVEN, Suit.HEARTS),
                        new Card(Rank.SEVEN, Suit.DIAMONDS))));

        assertFalse(player.isBlackjack());
        assertTrue(player.isTwentyOne());
        assertFalse(player.isOver());
    }

    @Test
    @DisplayName("Should delegate over check to hand when score exceeds twenty-one")
    void shouldDelegateOverCheckToHand() {
        Player player = Player.from(
                new PlayerNickName("Leo"),
                Hand.from(List.of(
                        new Card(Rank.KING, Suit.SPADES),
                        new Card(Rank.QUEEN, Suit.HEARTS),
                        new Card(Rank.FIVE, Suit.CLUBS))));

        assertTrue(player.isOver());
        assertFalse(player.isTwentyOne());
        assertFalse(player.isBlackjack());
    }
}
