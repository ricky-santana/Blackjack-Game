package com.blackjack.blackjackgame.game.infrastructure.adapter.in.web;

import com.blackjack.blackjackgame.game.application.port.in.CreateGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.GetGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.HitGameUseCase;
import com.blackjack.blackjackgame.game.application.port.in.StandGameUseCase;
import com.blackjack.blackjackgame.game.domain.model.Game;
import com.blackjack.blackjackgame.game.domain.model.GameId;
import com.blackjack.blackjackgame.game.domain.model.player.PlayerNickName;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto.CreateGameRequestDto;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.dto.GameResponseDto;
import com.blackjack.blackjackgame.game.infrastructure.adapter.in.web.mapper.GameWebMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/games")
public class GameController {
    private static final Logger log = LoggerFactory.getLogger(GameController.class);

    private final CreateGameUseCase createGameUseCase;
    private final GetGameUseCase getGameUseCase;
    private final HitGameUseCase hitGameUseCase;
    private final StandGameUseCase standGameUseCase;
    private final GameWebMapper gameWebMapper;

    public GameController(
            CreateGameUseCase createGameUseCase,
            GetGameUseCase getGameUseCase,
            HitGameUseCase hitGameUseCase,
            StandGameUseCase standGameUseCase,
            GameWebMapper gameWebMapper) {
        Objects.requireNonNull(createGameUseCase, "Create game use case cannot be null");
        Objects.requireNonNull(getGameUseCase, "Get game use case cannot be null");
        Objects.requireNonNull(hitGameUseCase, "Hit game use case cannot be null");
        Objects.requireNonNull(standGameUseCase, "Stand game use case cannot be null");
        Objects.requireNonNull(gameWebMapper, "Game web mapper cannot be null");

        this.createGameUseCase = createGameUseCase;
        this.getGameUseCase = getGameUseCase;
        this.hitGameUseCase = hitGameUseCase;
        this.standGameUseCase = standGameUseCase;
        this.gameWebMapper = gameWebMapper;
    }

    @PostMapping
    public ResponseEntity<GameResponseDto> createGame(@Valid @RequestBody CreateGameRequestDto request) {
        PlayerNickName playerNickName = new PlayerNickName(request.playerNickName());
        Game createdGame = createGameUseCase.init(playerNickName);

        log.info(
                "Game created gameId={} player={} status={}",
                createdGame.id().id(),
                createdGame.playerNickName().nickName(),
                createdGame.gameStatus());

        GameResponseDto response = gameWebMapper.toResponse(createdGame);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameResponseDto> getGameById(@PathVariable UUID id) {
        Game foundGame = getGameUseCase.getGameById(GameId.from(id));
        GameResponseDto response = gameWebMapper.toResponse(foundGame);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/hit")
    public ResponseEntity<GameResponseDto> hit(@PathVariable UUID id) {
        Game updatedGame = hitGameUseCase.hit(GameId.from(id));

        log.info("Player hit gameId={} status={}", updatedGame.id().id(), updatedGame.gameStatus());

        GameResponseDto response = gameWebMapper.toResponse(updatedGame);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/stand")
    public ResponseEntity<GameResponseDto> stand(@PathVariable UUID id) {
        Game updatedGame = standGameUseCase.stand(GameId.from(id));

        log.info(
                "Player stand gameId={} status={} result={}",
                updatedGame.id().id(),
                updatedGame.gameStatus(),
                updatedGame.gameFinalResult().orElse(null));

        GameResponseDto response = gameWebMapper.toResponse(updatedGame);

        return ResponseEntity.ok(response);
    }
}
