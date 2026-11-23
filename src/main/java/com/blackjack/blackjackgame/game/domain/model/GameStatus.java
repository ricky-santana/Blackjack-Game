package com.blackjack.blackjackgame.game.domain.model;

public enum GameStatus {
    IN_PROGRESS,
    FINISHED;

    public boolean isInProgress(){
        return this == IN_PROGRESS;
    }

    public boolean isFinished(){
        return this == FINISHED;
    }

}
