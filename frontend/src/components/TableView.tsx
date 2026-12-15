import { type FormEvent } from 'react';
import type { CardResponseDto, GameResponseDto } from '../types/api';
import { FaceDownCard, PlayingCard } from './PlayingCard';
import { ResultBanner } from './ResultBanner';

interface TableViewProps {
  game: GameResponseDto | null;
  nickname: string;
  onNicknameChange: (value: string) => void;
  onStartGame: () => void;
  onHit: () => void;
  onStand: () => void;
  onChangePlayer: () => void;
  isSubmitting: boolean;
  isRestoring: boolean;
}

const WELCOME_CARDS: CardResponseDto[] = [
  { rank: 'ACE', suit: 'SPADES' },
  { rank: 'KING', suit: 'HEARTS' },
];

function isSoftHand(cards: CardResponseDto[], score: number): boolean {
  const hasAce = cards.some((card) => card.rank === 'ACE');
  if (!hasAce) return false;

  const hardMin = cards.reduce((sum, card) => {
    switch (card.rank) {
      case 'ACE':
        return sum + 1;
      case 'TWO':
        return sum + 2;
      case 'THREE':
        return sum + 3;
      case 'FOUR':
        return sum + 4;
      case 'FIVE':
        return sum + 5;
      case 'SIX':
        return sum + 6;
      case 'SEVEN':
        return sum + 7;
      case 'EIGHT':
        return sum + 8;
      case 'NINE':
        return sum + 9;
      default:
        return sum + 10;
    }
  }, 0);

  return score > hardMin && score <= 21;
}

export function TableView({
  game,
  nickname,
  onNicknameChange,
  onStartGame,
  onHit,
  onStand,
  onChangePlayer,
  isSubmitting,
  isRestoring,
}: TableViewProps) {
  const handleFormSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onStartGame();
  };

  if (isRestoring) {
    return (
      <section className="casino-table casino-table--centered" aria-busy="true">
        <div className="felt-grain" aria-hidden="true" />
        <div className="restore-box">
          <div className="spinner-gold" />
          <p>Recuperando tu partida en curso...</p>
        </div>
      </section>
    );
  }

  if (!game) {
    const trimmed = nickname.trim();

    return (
      <section className="casino-table casino-table--centered">
        <div className="felt-grain" aria-hidden="true" />
        <div className="felt-arc" aria-hidden="true" />

        <div className="seat-card">
          <div className="seat-card__fan" aria-hidden="true">
            {WELCOME_CARDS.map((card, index) => (
              <div
                key={`${card.rank}-${card.suit}`}
                className={`seat-card__fan-item seat-card__fan-item--${index}`}
              >
                <PlayingCard card={card} index={index} highlight={index === 0} />
              </div>
            ))}
          </div>

          <p className="seat-card__eyebrow">MESA PRIVADA · REGLA S17</p>
          <h1 className="seat-card__title">Siéntate a jugar</h1>
          <p className="seat-card__desc">
            Introduce tu apodo para repartir una mano contra la banca y registrar tu porcentaje de
            victorias en la clasificación global.
          </p>

          <form className="seat-form" onSubmit={handleFormSubmit}>
            <label htmlFor="player-nickname" className="sr-only">
              Apodo del jugador
            </label>
            <input
              id="player-nickname"
              type="text"
              className="seat-form__input"
              placeholder="Tu apodo (ej. Richard)"
              value={nickname}
              onChange={(event) => onNicknameChange(event.target.value)}
              maxLength={50}
              autoComplete="nickname"
              autoFocus
              disabled={isSubmitting}
            />
            <button
              type="submit"
              className="btn btn--gold btn--lg"
              disabled={isSubmitting || trimmed.length === 0}
            >
              {isSubmitting ? 'Repartiendo...' : 'Repartir cartas'}
            </button>
          </form>

          <div className="rules-strip">
            <span className="rule-pill">Crupier se planta en 17 (S17)</span>
            <span className="rule-pill">Auto-Stand al clavar 21</span>
            <span className="rule-pill">Mazo validado en servidor</span>
          </div>
        </div>
      </section>
    );
  }

  const isInProgress = game.status === 'IN_PROGRESS';
  const playerScore = game.playerHand.score;
  const dealerScore = game.dealerHand.visibleScore;
  const playerSoft = isInProgress && isSoftHand(game.playerHand.cards, playerScore);
  const playerBust = playerScore > 21;
  const playerTwentyOne = playerScore === 21;
  const dealerBust = dealerScore > 21;

  const hiddenCards = Array.from({ length: game.dealerHand.hiddenCardsCount }, (_, idx) => idx);

  return (
    <section className="casino-table">
      <div className="felt-grain" aria-hidden="true" />
      <div className="felt-arc" aria-hidden="true" />

      {/* Zona Crupier */}
      <div className="hand-zone hand-zone--dealer">
        <div className="hand-zone__header">
          <div className="hand-zone__label-group">
            <span className="hand-zone__role">CRUPIER</span>
            {game.dealerHand.hiddenCardsCount > 0 && (
              <span className="hand-zone__subbadge">1 carta oculta</span>
            )}
          </div>
          <div
            className={`score-badge ${dealerBust ? 'score-badge--bust' : ''} ${
              dealerScore === 21 && game.status === 'FINISHED' ? 'score-badge--gold' : ''
            }`}
          >
            <span>{dealerScore}</span>
            {game.dealerHand.hiddenCardsCount > 0 && (
              <span className="score-badge__hidden">+ ?</span>
            )}
          </div>
        </div>

        <div className="card-row">
          {game.dealerHand.visibleCards.map((card, index) => (
            <PlayingCard
              key={`dealer-${card.rank}-${card.suit}-${index}`}
              card={card}
              index={index}
            />
          ))}
          {hiddenCards.map((hiddenIdx) => (
            <FaceDownCard
              key={`dealer-hidden-${hiddenIdx}`}
              index={game.dealerHand.visibleCards.length + hiddenIdx}
            />
          ))}
        </div>
      </div>

      {/* Centro de la mesa: inscripción o banner de resultado */}
      <div className="table-center">
        {isInProgress ? (
          <div className="felt-inscription">
            <span className="felt-inscription__main">
              BLACKJACK · EL CRUPIER SE PLANTA EN TODOS LOS 17
            </span>
            <span className="felt-inscription__sub">
              {playerSoft
                ? `Tienes ${playerScore} blando (As cuenta como 11) · Puedes pedir sin pasarte`
                : 'Elige tu jugada: pedir carta (H) o plantarte (S)'}
            </span>
          </div>
        ) : (
          <ResultBanner game={game} />
        )}
      </div>

      {/* Zona Jugador */}
      <div className="hand-zone hand-zone--player">
        <div className="hand-zone__header">
          <div className="hand-zone__label-group">
            <span className="hand-zone__role">{game.playerNickName}</span>
            {playerSoft && <span className="hand-zone__subbadge hand-zone__subbadge--soft">Blando</span>}
          </div>
          <div
            className={`score-badge ${playerBust ? 'score-badge--bust' : ''} ${
              playerTwentyOne ? 'score-badge--gold' : ''
            }`}
          >
            <span>{playerScore}</span>
          </div>
        </div>

        <div className="card-row">
          {game.playerHand.cards.map((card, index) => (
            <PlayingCard
              key={`player-${card.rank}-${card.suit}-${index}`}
              card={card}
              index={index}
              highlight={
                game.finalResult === 'PLAYER_BLACKJACK' ||
                (playerTwentyOne && game.status === 'FINISHED')
              }
            />
          ))}
        </div>
      </div>

      {/* Controles de juego */}
      <div className="action-dock">
        {isInProgress ? (
          <>
            <button
              type="button"
              className="btn btn--gold btn--action"
              onClick={onHit}
              disabled={isSubmitting}
            >
              <span>{isSubmitting ? 'Jugando...' : 'Pedir carta'}</span>
              <kbd className="kbd-hint">H</kbd>
            </button>

            <button
              type="button"
              className="btn btn--stand btn--action"
              onClick={onStand}
              disabled={isSubmitting}
            >
              <span>Plantarse</span>
              <kbd className="kbd-hint">S</kbd>
            </button>
          </>
        ) : (
          <>
            <button
              type="button"
              className="btn btn--gold btn--action"
              onClick={onStartGame}
              disabled={isSubmitting}
            >
              <span>{isSubmitting ? 'Repartiendo...' : 'Jugar otra mano'}</span>
              <kbd className="kbd-hint">↵</kbd>
            </button>

            <button
              type="button"
              className="btn btn--ghost"
              onClick={onChangePlayer}
              disabled={isSubmitting}
            >
              Cambiar jugador
            </button>
          </>
        )}
      </div>
    </section>
  );
}
