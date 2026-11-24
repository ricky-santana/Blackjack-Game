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
        hand.addCard(card);
    }

    public int score(){
        return hand.calculateScore();
    }

    public boolean isBlackjack(){
       return hand.isBlackjack();
    }

    public boolean isTwentyOne(){
        return hand.isTwentyOne();
    }

    public boolean isOver() {
        return hand.isOver();
    }

    public PlayerNickName nickName() {
        return nickName;
    }

    public Hand hand() {
        return hand;
    }

    public List<Card> cards(){
        return hand.cards();
    }
}
