package com.blackjack.blackjackgame.game.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@DisplayName("Instances of Cards, with all combos of Rank & Suit")
public class CardTest {


    @ParameterizedTest
    @EnumSource(Rank.class)
    @DisplayName("Should create cards with all kind of Rank")
    public void shouldCreateCorrectlyAllCardsWithDifferentRanks(Rank rank){
        Card card = new Card(rank, Suit.HEARTS);

        assertEquals(rank, card.rank());
        assertEquals(rank.value(), card.rankValue());
        assertEquals(Suit.HEARTS, card.suit());
        assertEquals(rank == Rank.ACE ,card.isAce() );
    }

    @ParameterizedTest
    @EnumSource(Suit.class)
    @DisplayName("Should create cards with all kind of Suits")
        public void shouldCreateCorrectlyAllCardsWithDifferentSuits(Suit suit){
            Card card = new Card(Rank.EIGHT, suit);

            assertEquals(suit, card.suit());
            assertEquals(card.rank().value(), card.rankValue());
            assertEquals(Rank.EIGHT, card.rank());
            assertEquals(card.rank() == Rank.ACE, card.isAce());
        }

    @Test
    @DisplayName("Should throw NullPointerException when rank is null")
    public void shouldThrowNullPointerExceptionWhenRankIsNull(){
        NullPointerException exception = assertThrows(
                NullPointerException.class, () -> new Card(null, Suit.HEARTS));

        assertEquals("Rank cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw NullPointerException when suit is null")
    public void shouldThrowNullPointerExceptionWhenSuitIsNull(){
        NullPointerException exception = assertThrows(
                NullPointerException.class, () -> new Card(Rank.ACE, null));

        assertEquals("Suit cannot be null", exception.getMessage());
    }
}
