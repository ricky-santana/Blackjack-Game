package com.blackjack.blackjackgame.game.domain.model.player;

import com.blackjack.blackjackgame.game.domain.model.Hand;
import com.blackjack.blackjackgame.game.domain.model.card.Card;

import java.util.List;
import java.util.Objects;

public class Player {
    private final PlayerNickName nickName;
    private final Hand hand;

    private Player(PlayerNickName nickName, Hand hand) {
        Objects.requireNonNull(nickName, "Nickname cannot be null");
        Objects.requireNonNull(hand, "Hand cannot be null");

        this.nickName = nickName;
        this.hand = hand;
    }

    public static Player create(PlayerNickName nickName){
        return new Player (nickName, Hand.firstHand());
    }

    public static Player from(PlayerNickName nickName, Hand hand){
        return new Player(nickName, hand);
    }

    public void receiveCard(Card card){
        this.hand.addCard(card);
    }

    public int score(){
        return this.hand.calculateScore();
    }

    public boolean isBlackjack(){
       return this.hand.isBlackjack();
    }

    public boolean isTwentyOne(){
        return this.hand.isTwentyOne();
    }

    public boolean isOver() {
        return this.hand.isOver();
    }

    public PlayerNickName nickName() {
        return this.nickName;
    }

    public Hand hand() {
        return this.hand;
    }

    public List<Card> cards(){
        return this.hand.cards();
    }
}
