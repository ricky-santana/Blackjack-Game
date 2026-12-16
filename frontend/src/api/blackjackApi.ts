import {
  ApiError,
  type GameResponseDto,
  type HealthProbeResult,
  type HealthResponseDto,
  type PlayerRankingResponseDto,
  type ProblemDetail,
} from '../types/api';

async function parseError(response: Response): Promise<ApiError> {
  const contentType = response.headers.get('content-type') ?? '';

  if (contentType.includes('application/problem+json') || contentType.includes('application/json')) {
    try {
      const problem = (await response.json()) as ProblemDetail;
      const fieldMessages = problem.errors
        ? Object.values(problem.errors).filter(Boolean)
        : [];
      const message =
        fieldMessages.length > 0
          ? fieldMessages.join(' · ')
          : problem.detail || problem.title || `Error HTTP ${response.status}`;

      return new ApiError(message, response.status, problem.title, problem.errors);
    } catch {
      // Fallback below if body is malformed
    }
  }

  return new ApiError(
    `No se pudo completar la operación (HTTP ${response.status}).`,
    response.status,
  );
}

async function requestJson<T>(url: string, init?: RequestInit): Promise<T> {
  let response: Response;

  try {
    response = await fetch(url, {
      ...init,
      headers: {
        Accept: 'application/json',
        ...(init?.body ? { 'Content-Type': 'application/json' } : {}),
        ...init?.headers,
      },
    });
  } catch (error) {
    if (error instanceof DOMException && error.name === 'AbortError') {
      throw error;
    }
    throw new ApiError(
      'No se pudo conectar con el servidor de Blackjack. Comprueba tu conexión e inténtalo de nuevo.',
      0,
      'Error de red',
    );
  }

  if (!response.ok) {
    throw await parseError(response);
  }

  return (await response.json()) as T;
}

export const blackjackApi = {
  createGame(playerNickName: string): Promise<GameResponseDto> {
    return requestJson<GameResponseDto>('/games', {
      method: 'POST',
      body: JSON.stringify({ playerNickName }),
    });
  },

  getGame(id: string, signal?: AbortSignal): Promise<GameResponseDto> {
    return requestJson<GameResponseDto>(`/games/${encodeURIComponent(id)}`, {
      method: 'GET',
      signal,
    });
  },

  hit(id: string): Promise<GameResponseDto> {
    return requestJson<GameResponseDto>(`/games/${encodeURIComponent(id)}/hit`, {
      method: 'POST',
    });
  },

  stand(id: string): Promise<GameResponseDto> {
    return requestJson<GameResponseDto>(`/games/${encodeURIComponent(id)}/stand`, {
      method: 'POST',
    });
  },

  getRanking(signal?: AbortSignal): Promise<PlayerRankingResponseDto[]> {
    return requestJson<PlayerRankingResponseDto[]>('/ranking', {
      method: 'GET',
      signal,
    });
  },

  async checkHealth(signal?: AbortSignal): Promise<boolean> {
    try {
      const data = await requestJson<HealthResponseDto>('/actuator/health', {
        method: 'GET',
        signal,
      });
      return data.status === 'UP';
    } catch {
      return false;
    }
  },

  async probeHealth(signal?: AbortSignal): Promise<HealthProbeResult> {
    const startedAt = performance.now();
    try {
      const response = await fetch('/actuator/health', {
        method: 'GET',
        headers: { Accept: 'application/json' },
        signal,
      });
      const latencyMs = Math.max(1, Math.round(performance.now() - startedAt));
      let payload: HealthResponseDto | null = null;
      try {
        payload = (await response.json()) as HealthResponseDto;
      } catch {
        payload = null;
      }
      return {
        ok: response.ok && payload?.status === 'UP',
        httpStatus: response.status,
        latencyMs,
        payload,
      };
    } catch (error) {
      if (error instanceof DOMException && error.name === 'AbortError') {
        throw error;
      }
      return {
        ok: false,
        httpStatus: 0,
        latencyMs: Math.max(1, Math.round(performance.now() - startedAt)),
        payload: null,
        error: 'No se pudo contactar con /actuator/health.',
      };
    }
  },
};
