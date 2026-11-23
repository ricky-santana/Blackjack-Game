package com.blackjack.blackjackgame.game.domain.model;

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

@DisplayName("Dealer unit tests")
class DealerTest {

    @Test
    @DisplayName("Should create dealer with an empty hand")
    void shouldCreateDealerWithEmptyHand() {
        Dealer dealer = Dealer.create();

        assertEquals(0, dealer.score());
        assertEquals(0, dealer.hand().cardsCount());
    }

    @Test
    @DisplayName("Should restore dealer from an existing hand")
    void shouldRestoreDealerFromExistingHand() {
        Hand hand = Hand.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.SPADES)
        ));

        Dealer dealer = Dealer.from(hand);

        assertEquals(17, dealer.score());
        assertEquals(hand, dealer.hand());
    }

    @Test
    @DisplayName("Should throw NullPointerException when restoring dealer with null hand")
    void shouldThrowNullPointerExceptionWhenHandIsNull() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Dealer.from(null));

        assertEquals("Hand cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should receive a card and update score")
    void shouldReceiveCardAndUpdateScore() {
        Dealer dealer = Dealer.create();
        Card card = new Card(Rank.KING, Suit.DIAMONDS);

        dealer.receiveCard(card);

        assertEquals(10, dealer.score());
        assertThat(dealer.hand().cards()).containsExactly(card);
    }

    @Test
    @DisplayName("Should require drawing when score is sixteen or less")
    void shouldReturnTrueForMustDrawWhenScoreIsBelowSeventeen() {
        Dealer dealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SIX, Suit.CLUBS))));

        assertTrue(dealer.mustDraw());
    }

    @Test
    @DisplayName("Should not draw when score reaches hard seventeen")
    void shouldReturnFalseForMustDrawWhenScoreIsSeventeen() {
        Dealer dealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.CLUBS))));

        assertFalse(dealer.mustDraw());
    }

    @Test
    @DisplayName("Should not draw when score reaches soft seventeen with an ace")
    void shouldReturnFalseForMustDrawOnSoftSeventeen() {
        Dealer dealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.ACE, Suit.HEARTS),
                new Card(Rank.SIX, Suit.CLUBS))));

        assertFalse(dealer.mustDraw());
    }

    @Test
    @DisplayName("Should draw cards during playTurn until reaching at least seventeen")
    void shouldDrawCardsUntilReachingAtLeastSeventeen() {
        Dealer dealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.FOUR, Suit.CLUBS))));

        Deck deck = Deck.from(List.of(
                new Card(Rank.TWO, Suit.DIAMONDS),
                new Card(Rank.THREE, Suit.SPADES),
                new Card(Rank.KING, Suit.HEARTS)));

        dealer.playTurn(deck);

        assertEquals(19, dealer.score());
        assertEquals(1, deck.remainingCardsCount());
    }

    @Test
    @DisplayName("Should not draw any card during playTurn when already at seventeen or higher")
    void shouldNotDrawCardsWhenAlreadyAtSeventeen() {
        Dealer dealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.TEN, Suit.HEARTS),
                new Card(Rank.SEVEN, Suit.CLUBS))));

        Deck deck = Deck.from(List.of(new Card(Rank.FIVE, Suit.DIAMONDS)));

        dealer.playTurn(deck);

        assertEquals(17, dealer.score());
        assertEquals(1, deck.remainingCardsCount());
    }

    @Test
    @DisplayName("Should throw NullPointerException when playTurn receives a null deck")
    void shouldThrowNullPointerExceptionWhenDeckIsNull() {
        Dealer dealer = Dealer.create();

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> dealer.playTurn(null));

        assertEquals("Deck cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should expose only first card and its score while game is in progress")
    void shouldExposeOnlyFirstCardWhileGameIsInProgress() {
        Card firstCard = new Card(Rank.TEN, Suit.HEARTS);
        Card hiddenCard = new Card(Rank.SEVEN, Suit.SPADES);
        Dealer dealer = Dealer.from(Hand.from(List.of(firstCard, hiddenCard)));

        assertThat(dealer.visibleCards(GameStatus.IN_PROGRESS)).containsExactly(firstCard);
        assertEquals(1, dealer.hiddenCardsCount(GameStatus.IN_PROGRESS));
        assertEquals(10, dealer.visibleScore(GameStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("Should return empty visible cards and zero hidden cards when hand is empty in progress")
    void shouldHandleEmptyHandWhileGameIsInProgress() {
        Dealer dealer = Dealer.create();

        assertThat(dealer.visibleCards(GameStatus.IN_PROGRESS)).isEmpty();
        assertEquals(0, dealer.hiddenCardsCount(GameStatus.IN_PROGRESS));
        assertEquals(0, dealer.visibleScore(GameStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("Should expose all cards and full score when game is finished")
    void shouldExposeAllCardsWhenGameIsFinished() {
        Card firstCard = new Card(Rank.TEN, Suit.HEARTS);
        Card secondCard = new Card(Rank.SEVEN, Suit.SPADES);
        Dealer dealer = Dealer.from(Hand.from(List.of(firstCard, secondCard)));

        assertThat(dealer.visibleCards(GameStatus.FINISHED)).containsExactly(firstCard, secondCard);
        assertEquals(0, dealer.hiddenCardsCount(GameStatus.FINISHED));
        assertEquals(17, dealer.visibleScore(GameStatus.FINISHED));
    }

    @Test
    @DisplayName("Should throw NullPointerException when game status is null in visibility methods")
    void shouldThrowNullPointerExceptionWhenGameStatusIsNull() {
        Dealer dealer = Dealer.create();

        NullPointerException visibleCardsException = assertThrows(
                NullPointerException.class,
                () -> dealer.visibleCards(null));

        NullPointerException hiddenCountException = assertThrows(
                NullPointerException.class,
                () -> dealer.hiddenCardsCount(null));

        NullPointerException visibleScoreException = assertThrows(
                NullPointerException.class,
                () -> dealer.visibleScore(null));

        assertEquals("Game status cannot be null", visibleCardsException.getMessage());
        assertEquals("Game status cannot be null", hiddenCountException.getMessage());
        assertEquals("Game status cannot be null", visibleScoreException.getMessage());
    }

    @Test
    @DisplayName("Should delegate blackjack and over checks to hand")
    void shouldDelegateBlackjackAndOverChecksToHand() {
        Dealer blackjackDealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.KING, Suit.HEARTS))));

        Dealer bustedDealer = Dealer.from(Hand.from(List.of(
                new Card(Rank.KING, Suit.SPADES),
                new Card(Rank.QUEEN, Suit.HEARTS),
                new Card(Rank.FIVE, Suit.CLUBS))));

        assertTrue(blackjackDealer.isBlackjack());
        assertFalse(blackjackDealer.isOver());
        assertFalse(bustedDealer.isBlackjack());
        assertTrue(bustedDealer.isOver());
    }
}
