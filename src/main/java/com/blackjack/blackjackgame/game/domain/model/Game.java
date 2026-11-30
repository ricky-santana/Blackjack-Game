package com.blackjack.blackjackgame.game.domain.model;

import com.blackjack.blackjackgame.game.domain.event.GameFinishedEvent;
import com.blackjack.blackjackgame.game.domain.exception.InvalidActionException;
import com.blackjack.blackjackgame.game.domain.exception.InvalidGameStateException;
import com.blackjack.blackjackgame.game.domain.model.card.Card;
import com.blackjack.blackjackgame.game.domain.model.player.Player;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Game {
    private final GameId id;
    private final Player player;
    private final Dealer dealer;
    private final Deck deck;
    private GameStatus gameStatus;
    private GameFinalResult gameFinalResult;

    private Game(GameId id, Player player, Dealer dealer, Deck deck, GameStatus gameStatus, GameFinalResult gameFinalResult) {
        Objects.requireNonNull(id, "Id cannot be null");
        Objects.requireNonNull(player, "Player cannot be null");
        Objects.requireNonNull(dealer, "Dealer cannot be null");
        Objects.requireNonNull(deck, "Deck cannot be null");
        Objects.requireNonNull(gameStatus, "Game status cannot be null");

        validateGameState(gameStatus, gameFinalResult);

        this.id = id;
        this.player = player;
        this.dealer = dealer;
        this.deck = deck;
        this.gameStatus = gameStatus;
        this.gameFinalResult = gameFinalResult;
    }

    public static Game create(PlayerNickName playerNickName, Deck deck) {
        Game game = new Game(
                GameId.generate(),
                Player.create(playerNickName),
                Dealer.create(),
                deck,
                GameStatus.IN_PROGRESS,
                (null));

        game.initialCards();
        game.evaluateInitialBlackjack();

        return game;
    }

    public static Game from(GameId id, Player player, Dealer dealer, Deck deck, GameStatus gameStatus, GameFinalResult gameFinalResult) {
        return new Game(id, player, dealer, deck, gameStatus, gameFinalResult);
    }

    public static Game fromSnapshot(GameSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "Game snapshot cannot be null");

        return new Game(
                snapshot.id(),
                Player.from(snapshot.playerNickName(), Hand.from(snapshot.playerCards())),
                Dealer.from(Hand.from(snapshot.dealerCards())),
                Deck.from(snapshot.remainingDeckCards()),
                snapshot.gameStatus(),
                snapshot.gameFinalResult());
    }

    private void validateGameState(GameStatus gameStatus, GameFinalResult finalResult) {
        if ((gameStatus.isInProgress() && finalResult != null) ||
                gameStatus.isFinished() && finalResult == null) {
            throw new InvalidGameStateException();
        }
    }

    private void initialCards() {
        dealer.receiveCard(deck.draw());
        player.receiveCard(deck.draw());
        dealer.receiveCard(deck.draw());
        player.receiveCard(deck.draw());
    }

    private void evaluateInitialBlackjack() {
        if (player.isBlackjack() && dealer.isBlackjack()) {
            gameOverState(GameFinalResult.DRAW);
            return;
        }
        if (player.isBlackjack()) {
            gameOverState(GameFinalResult.PLAYER_BLACKJACK);
        }
        if (dealer.isBlackjack()) {
            gameOverState(GameFinalResult.DEALER_WINS);
        }
    }

    private void gameOverState(GameFinalResult result) {
        gameStatus = GameStatus.FINISHED;
        gameFinalResult = result;
    }

    public void hit() {
        gameInProgressOrThrow();

        player.receiveCard(deck.draw());

        if (player.isOver()) {
            gameOverState(GameFinalResult.DEALER_WINS);
            return;
        }

        if (player.isTwentyOne()) {
            dealerLastChance();
        }
    }

    public void stand() {
        gameInProgressOrThrow();
        dealerLastChance();
    }

    private void gameInProgressOrThrow() {
        if (gameStatus.isFinished()) {
            throw new InvalidActionException("Game is finished.");
        }
    }

    private void dealerLastChance() {
        dealer.playTurn(deck);
        gameOverState(whoWins());
    }

    private GameFinalResult whoWins() {
        if (dealer.isOver() || player.score() > dealer.score()) {
            return GameFinalResult.PLAYER_WINS;
        }
        if (dealer.score() > player.score()) {
            return GameFinalResult.DEALER_WINS;
        }
        return GameFinalResult.DRAW;
    }

    public GameId id() {
        return id;
    }

    public PlayerNickName playerNickName() {
        return player.nickName();
    }

    public int playerScore() {
        return player.score();
    }

    public List<Card> playerCards() {
        return player.cards();
    }

    public GameStatus gameStatus() {
        return gameStatus;
    }

    public Optional<GameFinalResult> gameFinalResult() {
        return Optional.ofNullable(gameFinalResult);
    }

    public List<Card> dealerVisibleCards() {
        return dealer.visibleCards(gameStatus);
    }

    public int dealerHiddenCardsCount() {
        return dealer.hiddenCardsCount(gameStatus);
    }

    public int dealerVisibleScore() {
        return dealer.visibleScore(gameStatus);
    }

    public Optional<GameFinishedEvent> pullGameFinishedEvent() {
        if (gameStatus.isInProgress()) {
            return Optional.empty();
        }

        GameFinishedEvent eventToPull = new GameFinishedEvent(
                id,
                player.nickName(),
                gameFinalResult,
                player.score(),
                dealer.score(),
                Instant.now());

        return Optional.of(eventToPull);
    }

    public GameSnapshot toSnapshot() {
        return new GameSnapshot(
                id,
                player.nickName(),
                player.cards(),
                dealer.hand().cards(),
                deck.remainingCards(),
                gameStatus,
                gameFinalResult);
    }
}
