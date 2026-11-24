package com.blackjack.blackjackgame.game.application.port.out;


import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;

public interface GameEventPublisher {
    void postEvent(GameFinishedEvent eventToPost);
}
