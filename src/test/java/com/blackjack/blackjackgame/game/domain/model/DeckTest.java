package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.exception.DeckWithNullCardException;
import com.blackjack.blackjackgame.game.domain.exception.EmptyDeckException;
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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Deck unit tests")
class DeckTest {

    @Test
    @DisplayName("Should create a standard 52-card deck without duplicates")
    void shouldCreateDeck() {
        Deck deck = Deck.create();

        assertEquals(52, deck.remainingCardsCount());
        assertThat(deck.remainingCards()).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("Should restore an existing deck preserving card order")
    void shouldRestoreDeck() {
        Deck createdDeck = Deck.create();
        Deck restoredDeck = Deck.from(createdDeck.remainingCards());

        assertEquals(createdDeck.remainingCards(), restoredDeck.remainingCards());
    }

    @Test
    @DisplayName("Should make a defensive copy when restoring from a mutable list")
    void shouldMakeDefensiveCopyWhenRestoringFromMutableList() {
        List<Card> originalCards = new ArrayList<>(List.of(
                new Card(Rank.ACE, Suit.SPADES),
                new Card(Rank.KING, Suit.HEARTS)
        ));

        Deck deck = Deck.from(originalCards);
        originalCards.clear();

        assertEquals(2, deck.remainingCardsCount());
    }

    @Test
    @DisplayName("Should throw NullPointerException when restoring from a null list")
    void shouldThrowNullPointerExceptionWhenRestoringFromNullList() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Deck.from(null)
        );

        assertEquals("Cards cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw DeckWithNullCardException when restoring with null cards")
    void shouldThrowDeckWithNullCardExceptionWhenRestoringWithNullCards() {
        Card regularCard = new Card(Rank.SEVEN, Suit.HEARTS);
        List<Card> cardsListWithNull = new ArrayList<>(Arrays.asList(regularCard, null));

        DeckWithNullCardException exception = assertThrows(
                DeckWithNullCardException.class,
                () -> Deck.from(cardsListWithNull)
        );

        assertEquals("This deck contains null card/s", exception.getMessage());
    }

    @Test
    @DisplayName("Should shuffle the deck keeping all 52 original cards")
    void shouldShuffleTheDeck() {
        Deck originalDeck = Deck.create();
        Deck shuffledDeck = Deck.create();

        shuffledDeck.shuffle();

        assertEquals(originalDeck.remainingCardsCount(), shuffledDeck.remainingCardsCount());
        assertThat(shuffledDeck.remainingCards())
                .isNotEqualTo(originalDeck.remainingCards())
                .containsExactlyInAnyOrderElementsOf(originalDeck.remainingCards());
    }

    @Test
    @DisplayName("Should draw cards in FIFO order and decrease remaining count")
    void shouldDrawCardsInOrder() {
        Card firstCard = new Card(Rank.ACE, Suit.SPADES);
        Card secondCard = new Card(Rank.TEN, Suit.HEARTS);
        Deck deck = Deck.from(List.of(firstCard, secondCard));

        assertEquals(2, deck.remainingCardsCount());
        assertEquals(firstCard, deck.draw());
        assertEquals(1, deck.remainingCardsCount());
        assertEquals(secondCard, deck.draw());
        assertEquals(0, deck.remainingCardsCount());
    }

    @Test
    @DisplayName("Should reflect remaining cards after drawing")
    void shouldShowTheCorrectRemainingCards() {
        Deck standardDeck = Deck.create();
        Deck testingDeck = Deck.create();

        testingDeck.draw();

        assertNotEquals(standardDeck.remainingCardsCount(), testingDeck.remainingCardsCount());
        assertThat(testingDeck.remainingCards()).isNotEqualTo(standardDeck.remainingCards());
    }

    @Test
    @DisplayName("Should throw EmptyDeckException when drawing from an empty deck")
    void shouldThrowEmptyDeckExceptionWhenDrawingFromEmptyDeck() {
        Deck deck = Deck.from(List.of());

        EmptyDeckException exception = assertThrows(EmptyDeckException.class, deck::draw);

        assertEquals("Empty Deck.", exception.getMessage());
    }

    @Test
    @DisplayName("Should return an unmodifiable list in remainingCards()")
    void shouldThrowUnsupportedOperationExceptionWhenModifyingRemainingCards() {
        Deck deck = Deck.create();

        assertThrows(UnsupportedOperationException.class, () -> deck.remainingCards().clear());
    }
}
