package com.blackjack.blackjackgame.game.domain.model;

public enum GameFinalResult {
    DEALER_WINS,
    PLAYER_WINS,
    PLAYER_BLACKJACK,
    DRAW;

    public boolean didPlayerWin() {
        return this == PLAYER_BLACKJACK || this == PLAYER_WINS;
    }
}
