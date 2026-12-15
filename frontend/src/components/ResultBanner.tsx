import type { GameResponseDto } from '../types/api';

interface ResultBannerProps {
  game: GameResponseDto;
}

export function ResultBanner({ game }: ResultBannerProps) {
  if (game.status !== 'FINISHED' || !game.finalResult) {
    return null;
  }

  const playerScore = game.playerHand.score;
  const dealerScore = game.dealerHand.visibleScore;

  let variant: 'blackjack' | 'win' | 'lose' | 'draw';
  let title: string;
  let subtitle: string;

  switch (game.finalResult) {
    case 'PLAYER_BLACKJACK':
      variant = 'blackjack';
      title = '¡Blackjack Natural!';
      subtitle = '21 de salida. Mano imbatible.';
      break;
    case 'PLAYER_WINS':
      variant = 'win';
      title = '¡Has ganado la mano!';
      subtitle =
        dealerScore > 21
          ? `El crupier se pasó de 21 con ${dealerScore} puntos.`
          : `Superaste a la banca: ${playerScore} contra ${dealerScore}.`;
      break;
    case 'DEALER_WINS':
      variant = 'lose';
      title = 'Gana la banca';
      subtitle =
        playerScore > 21
          ? `Te pasaste de 21 con ${playerScore} puntos.`
          : `El crupier cerró en ${dealerScore} frente a tus ${playerScore}.`;
      break;
    case 'DRAW':
      variant = 'draw';
      title = 'Empate (Push)';
      subtitle = `Ambos termináis la mano con ${playerScore} puntos.`;
      break;
  }

  return (
    <div className={`result-banner result-banner--${variant}`} role="status" aria-live="polite">
      <div className="result-banner__title">{title}</div>
      <div className="result-banner__subtitle">{subtitle}</div>
    </div>
  );
}
