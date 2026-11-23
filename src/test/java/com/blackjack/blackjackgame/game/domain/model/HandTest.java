package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.exception.HandWithNullCardException;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.card.Rank;
import com.blackjack.blackjackgame.game.domain.model.card.Suit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Hand unit tests")
class HandTest {

    @Test
    @DisplayName("Should create an empty first hand")
    void shouldCreateEmptyFirstHand() {
        Hand hand = Hand.firstHand();

        assertEquals(0, hand.cardsCount());
        assertEquals(0, hand.calculateScore());
        assertThat(hand.cards()).isEmpty();
    }

    @Test
    @DisplayName("Should restore hand from an existing list of cards")
    void shouldRestoreHandFromCards() {
        List<Card> cards = List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.CLUBS)
        );

        Hand hand = Hand.from(cards);

        assertEquals(2, hand.cardsCount());
        assertEquals(cards, hand.cards());
    }

    @Test
    @DisplayName("Should make a defensive copy when restoring from a mutable list")
    void shouldMakeDefensiveCopyWhenRestoringFromMutableList() {
        List<Card> originalCards = new ArrayList<>(List.of(
                new Card(Rank.KING, Suit.SPADES),
                new Card(Rank.FIVE, Suit.DIAMONDS)
        ));

        Hand hand = Hand.from(originalCards);
        originalCards.clear();

        assertEquals(2, hand.cardsCount());
    }

    @Test
    @DisplayName("Should throw NullPointerException when restoring from a null list")
    void shouldThrowNullPointerExceptionWhenRestoringFromNullList() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Hand.from(null)
        );

        assertEquals("Cards cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw HandWithNullCardException when restoring with null cards")
    void shouldThrowHandWithNullCardExceptionWhenRestoringWithNullCards() {
        List<Card> cardsWithNull = new ArrayList<>(Arrays.asList(
                new Card(Rank.NINE, Suit.HEARTS),
                null
        ));

        HandWithNullCardException exception = assertThrows(
                HandWithNullCardException.class,
                () -> Hand.from(cardsWithNull)
        );

        assertEquals("Hand contains null card/s", exception.getMessage());
    }

    @Test
    @DisplayName("Should add a card to the hand")
    void shouldAddCardToHand() {
        Hand hand = Hand.firstHand();
        Card card = new Card(Rank.QUEEN, Suit.DIAMONDS);

        hand.addCard(card);

        assertEquals(1, hand.cardsCount());
        assertThat(hand.cards()).containsExactly(card);
    }

    @Test
    @DisplayName("Should allow adding cards to a hand restored from an unmodifiable list")
    void shouldAllowAddingCardToHandRestoredFromUnmodifiableList() {
        Hand hand = Hand.from(List.of(new Card(Rank.FIVE, Suit.CLUBS)));
        Card addedCard = new Card(Rank.SIX, Suit.HEARTS);

        hand.addCard(addedCard);

        assertEquals(2, hand.cardsCount());
        assertEquals(11, hand.calculateScore());
    }

    @Test
    @DisplayName("Should throw NullPointerException when adding a null card")
    void shouldThrowNullPointerExceptionWhenAddingNullCard() {
        Hand hand = Hand.firstHand();

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> hand.addCard(null)
        );

        assertEquals("Card cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should return an unmodifiable list in cards()")
    void shouldReturnUnmodifiableCardsList() {
        Hand hand = Hand.from(List.of(new Card(Rank.FOUR, Suit.SPADES)));

        assertThrows(UnsupportedOperationException.class, () -> hand.cards().clear());
    }

    @Test
    @DisplayName("Should calculate score for numeric and face cards")
    void shouldCalculateScoreForNumericAndFaceCards() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.SEVEN, Suit.HEARTS),
                new Card(Rank.KING, Suit.CLUBS)
        ));

        assertEquals(17, hand.calculateScore());
    }

    @Test
    @DisplayName("Should count ace as eleven when total does not exceed twenty-one")
    void shouldCountAceAsElevenWhenTotalDoesNotExceedTwentyOne() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.EIGHT, Suit.HEARTS)
        ));

        assertEquals(19, hand.calculateScore());
    }

    @Test
    @DisplayName("Should convert ace from eleven to one when total exceeds twenty-one")
    void shouldConvertAceFromElevenToOneWhenTotalExceedsTwentyOne() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.EIGHT, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.DIAMONDS)
        ));

        assertEquals(14, hand.calculateScore());
    }

    @Test
    @DisplayName("Should convert only one ace to one when holding two aces")
    void shouldConvertOnlyOneAceWhenHoldingTwoAces() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.ACE, Suit.HEARTS)
        ));

        assertEquals(12, hand.calculateScore());
    }

    @Test
    @DisplayName("Should convert multiple aces to one when needed to avoid busting")
    void shouldConvertMultipleAcesToOneWhenNeeded() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.ACE, Suit.HEARTS),
                new Card(Rank.TEN, Suit.CLUBS)
        ));

        assertEquals(12, hand.calculateScore());
    }

    @Test
    @DisplayName("Should recognize natural blackjack with two cards totaling twenty-one")
    void shouldRecognizeNaturalBlackjackWithTwoCards() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.KING, Suit.HEARTS)
        ));

        assertEquals(21, hand.calculateScore());
        assertTrue(hand.isBlackjack());
        assertTrue(hand.isTwentyOne());
        assertFalse(hand.isOver());
    }

    @Test
    @DisplayName("Should not recognize twenty-one with three cards as natural blackjack")
    void shouldNotRecognizeTwentyOneWithThreeCardsAsBlackjack() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.SEVEN, Suit.SPADES),
                new Card(Rank.SEVEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.DIAMONDS)
        ));

        assertEquals(21, hand.calculateScore());
        assertFalse(hand.isBlackjack());
        assertTrue(hand.isTwentyOne());
        assertFalse(hand.isOver());
    }

    @Test
    @DisplayName("Should detect hand is over when score exceeds twenty-one")
    void shouldDetectHandIsOverWhenScoreExceedsTwentyOne() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.KING, Suit.SPADES),
                new Card(Rank.QUEEN, Suit.HEARTS),
                new Card(Rank.TWO, Suit.CLUBS)
        ));

        assertEquals(22, hand.calculateScore());
        assertTrue(hand.isOver());
        assertFalse(hand.isTwentyOne());
        assertFalse(hand.isBlackjack());
    }
}
