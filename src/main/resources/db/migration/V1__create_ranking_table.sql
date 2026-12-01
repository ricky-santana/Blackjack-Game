CREATE TABLE player_rankings
(
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_name  VARCHAR(50) NOT NULL,
    games_played INT         NOT NULL DEFAULT 0,
    wins         INT         NOT NULL DEFAULT 0,
    losses       INT         NOT NULL DEFAULT 0,
    draws        INT         NOT NULL DEFAULT 0,
    version      BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT uk_player_rankings_player_name UNIQUE (player_name)
);