import type { CardResponseDto, Rank, Suit } from '../types/api';

const RANK_LABELS: Record<Rank, string> = {
  TWO: '2',
  THREE: '3',
  FOUR: '4',
  FIVE: '5',
  SIX: '6',
  SEVEN: '7',
  EIGHT: '8',
  NINE: '9',
  TEN: '10',
  JACK: 'J',
  QUEEN: 'Q',
  KING: 'K',
  ACE: 'A',
};

const SUIT_NAMES_ES: Record<Suit, string> = {
  HEARTS: 'Corazones',
  DIAMONDS: 'Diamantes',
  SPADES: 'Picas',
  CLUBS: 'Tréboles',
};

const RANK_NAMES_ES: Record<Rank, string> = {
  TWO: '2',
  THREE: '3',
  FOUR: '4',
  FIVE: '5',
  SIX: '6',
  SEVEN: '7',
  EIGHT: '8',
  NINE: '9',
  TEN: '10',
  JACK: 'Jota',
  QUEEN: 'Reina',
  KING: 'Rey',
  ACE: 'As',
};

function isRedSuit(suit: Suit): boolean {
  return suit === 'HEARTS' || suit === 'DIAMONDS';
}

function isCourtRank(rank: Rank): boolean {
  return rank === 'JACK' || rank === 'QUEEN' || rank === 'KING';
}

function SuitIcon({ suit, className }: { suit: Suit; className?: string }) {
  switch (suit) {
    case 'HEARTS':
      return (
        <svg viewBox="0 0 24 24" className={className} aria-hidden="true">
          <path
            fill="currentColor"
            d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"
          />
        </svg>
      );
    case 'DIAMONDS':
      return (
        <svg viewBox="0 0 24 24" className={className} aria-hidden="true">
          <path fill="currentColor" d="M12 2L20.5 12L12 22L3.5 12L12 2Z" />
        </svg>
      );
    case 'SPADES':
      return (
        <svg viewBox="0 0 24 24" className={className} aria-hidden="true">
          <path
            fill="currentColor"
            d="M12 2C8.5 6.8 3.5 10 3.5 14.2C3.5 17.1 5.7 19.2 8.3 19.2C9.8 19.2 11 18.5 11.7 17.4C11.5 19.1 10.8 20.5 9.6 21.5H14.4C13.2 20.5 12.5 19.1 12.3 17.4C13 18.5 14.2 19.2 15.7 19.2C18.3 19.2 20.5 17.1 20.5 14.2C20.5 10 15.5 6.8 12 2Z"
          />
        </svg>
      );
    case 'CLUBS':
      return (
        <svg viewBox="0 0 24 24" className={className} aria-hidden="true">
          <path
            fill="currentColor"
            d="M12 2.5C9.7 2.5 7.9 4.3 7.9 6.6C7.9 7.8 8.4 8.9 9.2 9.6C8.6 9.4 7.9 9.2 7.2 9.2C4.9 9.2 3.1 11 3.1 13.3C3.1 15.6 4.9 17.4 7.2 17.4C9.1 17.4 10.7 16.2 11.2 14.5C11.1 17.1 10.4 19.7 9.1 21.5H14.9C13.6 19.7 12.9 17.1 12.8 14.5C13.3 16.2 14.9 17.4 16.8 17.4C19.1 17.4 20.9 15.6 20.9 13.3C20.9 11 19.1 9.2 16.8 9.2C16.1 9.2 15.4 9.4 14.8 9.6C15.6 8.9 16.1 7.8 16.1 6.6C16.1 4.3 14.3 2.5 12 2.5Z"
          />
        </svg>
      );
  }
}

interface PlayingCardProps {
  card: CardResponseDto;
  index: number;
  highlight?: boolean;
}

export function PlayingCard({ card, index, highlight = false }: PlayingCardProps) {
  const rankLabel = RANK_LABELS[card.rank];
  const red = isRedSuit(card.suit);
  const court = isCourtRank(card.rank);
  const ace = card.rank === 'ACE';

  return (
    <div
      className={`playing-card ${red ? 'playing-card--red' : 'playing-card--black'} ${
        highlight ? 'playing-card--highlight' : ''
      }`}
      style={{ animationDelay: `${Math.min(index * 75, 360)}ms` }}
      role="img"
      aria-label={`${RANK_NAMES_ES[card.rank]} de ${SUIT_NAMES_ES[card.suit]}`}
    >
      <div className="playing-card__corner playing-card__corner--top">
        <span className="playing-card__rank">{rankLabel}</span>
        <SuitIcon suit={card.suit} className="playing-card__pip-small" />
      </div>

      <div className="playing-card__center">
        {court ? (
          <div className="playing-card__court">
            <span className="playing-card__court-letter">{rankLabel}</span>
            <SuitIcon suit={card.suit} className="playing-card__court-suit" />
          </div>
        ) : (
          <SuitIcon
            suit={card.suit}
            className={ace ? 'playing-card__pip-ace' : 'playing-card__pip-center'}
          />
        )}
      </div>

      <div className="playing-card__corner playing-card__corner--bottom" aria-hidden="true">
        <span className="playing-card__rank">{rankLabel}</span>
        <SuitIcon suit={card.suit} className="playing-card__pip-small" />
      </div>
    </div>
  );
}

export function FaceDownCard({ index }: { index: number }) {
  return (
    <div
      className="playing-card playing-card--back"
      style={{ animationDelay: `${Math.min(index * 75, 360)}ms` }}
      role="img"
      aria-label="Carta oculta del crupier"
    >
      <div className="playing-card__back-frame">
        <div className="playing-card__back-pattern" />
        <div className="playing-card__back-medallion">
          <span>21</span>
        </div>
      </div>
    </div>
  );
}
