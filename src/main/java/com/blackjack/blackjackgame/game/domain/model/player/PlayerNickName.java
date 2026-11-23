package com.blackjack.blackjackgame.game.domain.model.player;

import com.blackjack.blackjackgame.game.domain.exception.BlankNickNameException;

import java.util.Objects;

public record PlayerNickName (String nickName){

    public PlayerNickName {
        Objects.requireNonNull(nickName, "Nick Name cannot be null");

        if (nickName.isBlank()) {
            throw new BlankNickNameException();
        }
        nickName = nickName.trim();
    }
}
