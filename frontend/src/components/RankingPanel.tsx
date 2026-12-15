import type { PlayerRankingResponseDto } from '../types/api';

interface RankingPanelProps {
  rankings: PlayerRankingResponseDto[];
  isLoading: boolean;
  currentPlayer: string;
  onRefresh: () => void;
  isOpenMobile: boolean;
  onCloseMobile: () => void;
}

function formatWinRate(value: number): string {
  return `${value.toFixed(1)}%`;
}

export function RankingPanel({
  rankings,
  isLoading,
  currentPlayer,
  onRefresh,
  isOpenMobile,
  onCloseMobile,
}: RankingPanelProps) {
  const normalizedCurrent = currentPlayer.trim().toLowerCase();

  return (
    <>
      {isOpenMobile && (
        <div
          className="ranking-backdrop"
          onClick={onCloseMobile}
          aria-hidden="true"
        />
      )}

      <aside
        className={`ranking-panel ${isOpenMobile ? 'ranking-panel--open' : ''}`}
        aria-label="Clasificación global"
      >
        <div className="ranking-panel__header">
          <div>
            <p className="ranking-panel__eyebrow">MySQL + Caché Caffeine</p>
            <h2 className="ranking-panel__title">Clasificación</h2>
          </div>

          <div className="ranking-panel__actions">
            <button
              type="button"
              className="icon-btn"
              onClick={onRefresh}
              disabled={isLoading}
              title="Actualizar clasificación"
              aria-label="Actualizar clasificación"
            >
              <svg
                viewBox="0 0 24 24"
                className={`icon-svg ${isLoading ? 'is-spinning' : ''}`}
                aria-hidden="true"
              >
                <path
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  d="M21 12a9 9 0 1 1-2.64-6.36M21 3v6h-6"
                />
              </svg>
            </button>

            <button
              type="button"
              className="icon-btn ranking-panel__close"
              onClick={onCloseMobile}
              aria-label="Cerrar clasificación"
            >
              <svg viewBox="0 0 24 24" className="icon-svg" aria-hidden="true">
                <path
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2"
                  strokeLinecap="round"
                  d="M18 6L6 18M6 6l12 12"
                />
              </svg>
            </button>
          </div>
        </div>

        <div className="ranking-panel__body">
          {isLoading && rankings.length === 0 ? (
            <div className="ranking-skeleton-list" aria-busy="true">
              {[0, 1, 2, 3].map((item) => (
                <div key={item} className="ranking-skeleton" />
              ))}
            </div>
          ) : rankings.length === 0 ? (
            <div className="ranking-empty">
              <p className="ranking-empty__title">Sin partidas registradas aún</p>
              <p className="ranking-empty__text">
                Termina tu primera mano y aparecerás aquí automáticamente.
              </p>
            </div>
          ) : (
            <ol className="ranking-list">
              {rankings.map((entry, idx) => {
                const position = idx + 1;
                const isSelf =
                  normalizedCurrent.length > 0 &&
                  entry.playerName.trim().toLowerCase() === normalizedCurrent;

                return (
                  <li
                    key={entry.playerName}
                    className={`ranking-row ${isSelf ? 'ranking-row--self' : ''}`}
                  >
                    <div className="ranking-row__top">
                      <div className="ranking-row__identity">
                        <span
                          className={`ranking-medal ${
                            position <= 3 ? `ranking-medal--${position}` : ''
                          }`}
                        >
                          {position}
                        </span>
                        <span className="ranking-row__name" title={entry.playerName}>
                          {entry.playerName}
                        </span>
                        {isSelf && <span className="ranking-self-tag">Tú</span>}
                      </div>

                      <span className="ranking-row__winrate">
                        {formatWinRate(entry.winRate)}
                      </span>
                    </div>

                    <div className="ranking-bar" aria-hidden="true">
                      <div
                        className="ranking-bar__fill"
                        style={{ width: `${Math.min(Math.max(entry.winRate, 0), 100)}%` }}
                      />
                    </div>

                    <div className="ranking-row__meta">
                      <span>{entry.gamesPlayed} {entry.gamesPlayed === 1 ? 'partida' : 'partidas'}</span>
                      <span className="ranking-row__record">
                        <strong className="record-win">{entry.wins}V</strong>
                        <span className="record-sep">·</span>
                        <strong className="record-draw">{entry.draws}E</strong>
                        <span className="record-sep">·</span>
                        <strong className="record-loss">{entry.losses}D</strong>
                      </span>
                    </div>
                  </li>
                );
              })}
            </ol>
          )}
        </div>

        <div className="ranking-panel__footer">
          Se sincroniza en vivo al terminar cada mano.
        </div>
      </aside>
    </>
  );
}
