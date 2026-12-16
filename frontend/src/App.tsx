import { useCallback, useEffect, useState } from 'react';
import { blackjackApi } from './api/blackjackApi';
import { ProjectShowcase } from './components/ProjectShowcase';
import { RankingPanel } from './components/RankingPanel';
import { TableView } from './components/TableView';
import {
  ApiError,
  type GameResponseDto,
  type PlayerRankingResponseDto,
} from './types/api';

type AppRoute = 'table' | 'project';

const STORAGE_NICKNAME_KEY = 'blackjack.playerNickName';
const STORAGE_GAME_ID_KEY = 'blackjack.activeGameId';

function getRouteFromPathname(pathname: string): AppRoute {
  const normalized = pathname.replace(/\/+$/, '') || '/';
  return normalized === '/proyecto' || normalized === '/making-of' ? 'project' : 'table';
}

function readStorage(key: string): string {
  try {
    return window.localStorage.getItem(key) ?? '';
  } catch {
    return '';
  }
}

function writeStorage(key: string, value: string | null) {
  try {
    if (value === null) {
      window.localStorage.removeItem(key);
    } else {
      window.localStorage.setItem(key, value);
    }
  } catch {
    // Ignore storage quota / privacy errors
  }
}

export function App() {
  const [route, setRoute] = useState<AppRoute>(() =>
    getRouteFromPathname(window.location.pathname),
  );
  const [nickname, setNickname] = useState<string>(() => readStorage(STORAGE_NICKNAME_KEY));
  const [game, setGame] = useState<GameResponseDto | null>(null);
  const [rankings, setRankings] = useState<PlayerRankingResponseDto[]>([]);
  const [isLoadingRanking, setIsLoadingRanking] = useState<boolean>(true);
  const [isRestoring, setIsRestoring] = useState<boolean>(() =>
    Boolean(readStorage(STORAGE_GAME_ID_KEY)),
  );
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [isRankingOpen, setIsRankingOpen] = useState<boolean>(false);
  const [apiStatus, setApiStatus] = useState<'checking' | 'up' | 'down'>('checking');
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const loadRanking = useCallback(async (signal?: AbortSignal) => {
    setIsLoadingRanking(true);
    try {
      const data = await blackjackApi.getRanking(signal);
      setRankings(data);
    } catch (error) {
      if (error instanceof DOMException && error.name === 'AbortError') return;
      // Do not overwrite an active gameplay error with a background ranking error
    } finally {
      if (!signal?.aborted) {
        setIsLoadingRanking(false);
      }
    }
  }, []);

  useEffect(() => {
    const controller = new AbortController();

    void blackjackApi.checkHealth(controller.signal).then((healthy) => {
      if (!controller.signal.aborted) {
        setApiStatus(healthy ? 'up' : 'down');
      }
    });

    void loadRanking(controller.signal);

    const savedGameId = readStorage(STORAGE_GAME_ID_KEY);
    if (savedGameId) {
      void blackjackApi
        .getGame(savedGameId, controller.signal)
        .then((restored) => {
          if (controller.signal.aborted) return;
          setGame(restored);
          setNickname(restored.playerNickName);
          writeStorage(STORAGE_NICKNAME_KEY, restored.playerNickName);
          if (restored.status === 'FINISHED') {
            writeStorage(STORAGE_GAME_ID_KEY, null);
          }
        })
        .catch((error) => {
          if (error instanceof DOMException && error.name === 'AbortError') return;
          writeStorage(STORAGE_GAME_ID_KEY, null);
        })
        .finally(() => {
          if (!controller.signal.aborted) {
            setIsRestoring(false);
          }
        });
    }

    return () => controller.abort();
  }, [loadRanking]);

  const handleNicknameChange = (value: string) => {
    setNickname(value);
    if (errorMessage) setErrorMessage(null);
  };

  const handleStartGame = useCallback(async () => {
    const trimmed = nickname.trim();
    if (!trimmed || isSubmitting) return;

    setIsSubmitting(true);
    setErrorMessage(null);

    try {
      const created = await blackjackApi.createGame(trimmed);
      setGame(created);
      setNickname(created.playerNickName);
      writeStorage(STORAGE_NICKNAME_KEY, created.playerNickName);
      writeStorage(
        STORAGE_GAME_ID_KEY,
        created.status === 'IN_PROGRESS' ? created.id : null,
      );
      setApiStatus('up');

      if (created.status === 'FINISHED') {
        void loadRanking();
      }
    } catch (error) {
      setErrorMessage(
        error instanceof ApiError
          ? error.message
          : 'Ocurrió un error inesperado al iniciar la partida.',
      );
    } finally {
      setIsSubmitting(false);
    }
  }, [nickname, isSubmitting, loadRanking]);

  const handleHit = useCallback(async () => {
    if (!game || game.status !== 'IN_PROGRESS' || isSubmitting) return;

    setIsSubmitting(true);
    setErrorMessage(null);

    try {
      const updated = await blackjackApi.hit(game.id);
      setGame(updated);

      if (updated.status === 'FINISHED') {
        writeStorage(STORAGE_GAME_ID_KEY, null);
        void loadRanking();
      }
    } catch (error) {
      setErrorMessage(
        error instanceof ApiError
          ? error.message
          : 'No se pudo pedir carta. Inténtalo de nuevo.',
      );
    } finally {
      setIsSubmitting(false);
    }
  }, [game, isSubmitting, loadRanking]);

  const handleStand = useCallback(async () => {
    if (!game || game.status !== 'IN_PROGRESS' || isSubmitting) return;

    setIsSubmitting(true);
    setErrorMessage(null);

    try {
      const updated = await blackjackApi.stand(game.id);
      setGame(updated);
      writeStorage(STORAGE_GAME_ID_KEY, null);
      void loadRanking();
    } catch (error) {
      setErrorMessage(
        error instanceof ApiError
          ? error.message
          : 'No se pudo cerrar el turno. Inténtalo de nuevo.',
      );
    } finally {
      setIsSubmitting(false);
    }
  }, [game, isSubmitting, loadRanking]);

  const handleChangePlayer = () => {
    if (isSubmitting) return;
    setGame(null);
    writeStorage(STORAGE_GAME_ID_KEY, null);
    setErrorMessage(null);
  };

  const navigateTo = useCallback((nextRoute: AppRoute) => {
    const targetPath = nextRoute === 'project' ? '/making-of' : '/';
    if (window.location.pathname !== targetPath) {
      window.history.pushState({}, '', targetPath);
    }
    setRoute(nextRoute);
    setIsRankingOpen(false);
    window.scrollTo({ top: 0, behavior: 'instant' });
  }, []);

  useEffect(() => {
    document.title =
      route === 'project'
        ? 'Royal 21 · Making of'
        : 'Royal 21 · Blackjack';
  }, [route]);

  useEffect(() => {
    const onPopState = () => {
      setRoute(getRouteFromPathname(window.location.pathname));
      setIsRankingOpen(false);
    };
    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (route !== 'table' || isRankingOpen || isSubmitting || !game) return;
      const target = event.target as HTMLElement | null;
      if (
        target &&
        (target.tagName === 'INPUT' ||
          target.tagName === 'TEXTAREA' ||
          target.isContentEditable)
      ) {
        return;
      }

      if (game.status === 'IN_PROGRESS') {
        if (event.key.toLowerCase() === 'h') {
          event.preventDefault();
          void handleHit();
        } else if (event.key.toLowerCase() === 's') {
          event.preventDefault();
          void handleStand();
        }
      } else if (game.status === 'FINISHED' && event.key === 'Enter') {
        event.preventDefault();
        void handleStartGame();
      }
    };

    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [route, game, isRankingOpen, isSubmitting, handleHit, handleStand, handleStartGame]);

  const apiStatusLabel =
    apiStatus === 'up'
      ? 'En vivo'
      : apiStatus === 'checking'
        ? 'Conectando'
        : 'Sin conexión';

  return (
    <div className="app-shell">
      <header className={`topbar ${route === 'project' ? 'topbar--project' : 'topbar--table'}`}>
        <div className="topbar__brand">
          <button
            type="button"
            className="brand-home-btn"
            onClick={() => navigateTo('table')}
            aria-label="Ir a la mesa de Blackjack"
          >
            <div className="brand-crest" aria-hidden="true">
              ♠
            </div>
            <div>
              <div className="brand-title">ROYAL 21</div>
              <div className="brand-subtitle">BLACKJACK</div>
            </div>
          </button>
          <span
            className={`status-pill status-pill--${apiStatus}`}
            title={`Estado de la API Spring Boot: ${apiStatusLabel}`}
            aria-label={`Estado de la API Spring Boot: ${apiStatusLabel}`}
          >
            <span className="status-pill__dot" aria-hidden="true" />
            <span className="status-pill__text">{apiStatusLabel}</span>
          </span>
        </div>

        <nav className="topbar__nav" aria-label="Vistas principales">
          <button
            type="button"
            className={`nav-pill ${route === 'table' ? 'nav-pill--active' : ''}`}
            onClick={() => navigateTo('table')}
            aria-current={route === 'table' ? 'page' : undefined}
          >
            Jugar
          </button>
          <button
            type="button"
            className={`nav-pill ${route === 'project' ? 'nav-pill--active' : ''}`}
            onClick={() => navigateTo('project')}
            aria-current={route === 'project' ? 'page' : undefined}
          >
            Making of
          </button>
        </nav>

        <div className="topbar__controls">
          {route === 'table' && game && (
            <button
              type="button"
              className="player-chip"
              onClick={handleChangePlayer}
              disabled={game.status === 'IN_PROGRESS' || isSubmitting}
              title={
                game.status === 'IN_PROGRESS'
                  ? 'Termina la mano actual para cambiar de jugador'
                  : 'Cambiar de jugador'
              }
            >
              <span className="player-chip__dot" />
              <span>{game.playerNickName}</span>
            </button>
          )}

          <a
            href="/swagger-ui.html"
            target="_blank"
            rel="noreferrer"
            className="topbar__link"
          >
            API Docs
          </a>

          {route === 'table' && (
            <button
              type="button"
              className="btn btn--outline ranking-trigger"
              onClick={() => setIsRankingOpen(true)}
            >
              <span>Ranking</span>
              {rankings.length > 0 && (
                <span className="ranking-trigger__count">{rankings.length}</span>
              )}
            </button>
          )}
        </div>
      </header>

      {route === 'table' && errorMessage && (
        <div className="error-toast" role="alert">
          <span className="error-toast__text">{errorMessage}</span>
          <button
            type="button"
            className="error-toast__close"
            onClick={() => setErrorMessage(null)}
            aria-label="Cerrar aviso"
          >
            ×
          </button>
        </div>
      )}

      {route === 'project' ? (
        <ProjectShowcase
          lastGame={game}
          apiStatus={apiStatus}
          rankingsCount={rankings.length}
          onNavigateToTable={() => navigateTo('table')}
        />
      ) : (
        <main className="workspace">
          <TableView
            game={game}
            nickname={nickname}
            onNicknameChange={handleNicknameChange}
            onStartGame={() => void handleStartGame()}
            onHit={() => void handleHit()}
            onStand={() => void handleStand()}
            onChangePlayer={handleChangePlayer}
            isSubmitting={isSubmitting}
            isRestoring={isRestoring}
          />

          <RankingPanel
            rankings={rankings}
            isLoading={isLoadingRanking}
            currentPlayer={game?.playerNickName || nickname}
            onRefresh={() => void loadRanking()}
            isOpenMobile={isRankingOpen}
            onCloseMobile={() => setIsRankingOpen(false)}
          />
        </main>
      )}
    </div>
  );
}

export default App;
