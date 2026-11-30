package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.mapper;

import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto.CardResponseDto;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto.DealerHandResponseDto;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto.GameResponseDto;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto.PlayerHandResponseDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class GameWebMapper {

    public GameResponseDto toResponse(Game game) {
        Objects.requireNonNull(game, "Game cannot be null");

        PlayerHandResponseDto playerHand = new PlayerHandResponseDto(
                toCardDtos(game.playerCards()),
                game.playerScore());

        DealerHandResponseDto dealerHand = new DealerHandResponseDto(
                toCardDtos(game.dealerVisibleCards()),
                game.dealerHiddenCardsCount(),
                game.dealerVisibleScore());

        String finalResult = game.gameFinalResult()
                .map(Enum::name)
                .orElse(null);

        return new GameResponseDto(
                game.id().id().toString(),
                game.playerNickName().nickName(),
                game.gameStatus().name(),
                finalResult,
                playerHand,
                dealerHand);
    }

    private List<CardResponseDto> toCardDtos(List<Card> cards) {
        return cards.stream()
                .map(card -> new CardResponseDto(card.rank().name(), card.suit().name()))
                .toList();
    }
}
