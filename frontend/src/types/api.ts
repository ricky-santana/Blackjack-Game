export type Rank =
  | 'TWO'
  | 'THREE'
  | 'FOUR'
  | 'FIVE'
  | 'SIX'
  | 'SEVEN'
  | 'EIGHT'
  | 'NINE'
  | 'TEN'
  | 'JACK'
  | 'QUEEN'
  | 'KING'
  | 'ACE';

export type Suit = 'HEARTS' | 'DIAMONDS' | 'SPADES' | 'CLUBS';

export type GameStatus = 'IN_PROGRESS' | 'FINISHED';

export type GameFinalResult =
  | 'DEALER_WINS'
  | 'PLAYER_WINS'
  | 'PLAYER_BLACKJACK'
  | 'DRAW';

export interface CardResponseDto {
  rank: Rank;
  suit: Suit;
}

export interface PlayerHandResponseDto {
  cards: CardResponseDto[];
  score: number;
}

export interface DealerHandResponseDto {
  visibleCards: CardResponseDto[];
  hiddenCardsCount: number;
  visibleScore: number;
}

export interface GameResponseDto {
  id: string;
  playerNickName: string;
  status: GameStatus;
  finalResult: GameFinalResult | null;
  playerHand: PlayerHandResponseDto;
  dealerHand: DealerHandResponseDto;
}

export interface PlayerRankingResponseDto {
  playerName: string;
  gamesPlayed: number;
  wins: number;
  losses: number;
  draws: number;
  winRate: number;
}

export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  errors?: Record<string, string>;
}

export interface HealthResponseDto {
  status: string;
  groups?: string[];
}

export interface HealthProbeResult {
  ok: boolean;
  httpStatus: number;
  latencyMs: number;
  payload: HealthResponseDto | null;
  error?: string;
}

export class ApiError extends Error {
  readonly status: number;
  readonly title?: string;
  readonly fieldErrors?: Record<string, string>;

  constructor(
    message: string,
    status: number,
    title?: string,
    fieldErrors?: Record<string, string>,
  ) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.title = title;
    this.fieldErrors = fieldErrors;
  }
}
