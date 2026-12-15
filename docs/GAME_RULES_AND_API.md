# ♠️ Reglas del Blackjack y Contrato REST

[← Volver al README principal](../README.md) · [Arquitectura](./ARCHITECTURE.md) · [Testing y Observabilidad](./TESTING_AND_OBSERVABILITY.md) · [Frontend](./FRONTEND.md) · [Despliegue AWS y CI/CD](./DEPLOYMENT_AND_CICD.md)

Este documento detalla las reglas de negocio implementadas en el dominio de `game` y la especificación completa de la API REST expuesta por `GameController` y `RankingController`.

---

## 1. Reglas de Negocio Implementadas

Toda la lógica del juego reside en el núcleo de dominio puro (`Game`, `Dealer`, `Player`, `Hand`, `Deck`, `Card`, `Rank`, `Suit`) sin depender de Spring ni de la capa web.

### Baraja y valoración de cartas (`Deck`, `Card`, `Hand`)
* Baraja estándar de **52 cartas** (4 palos: `HEARTS`, `DIAMONDS`, `SPADES`, `CLUBS` × 13 rangos: `TWO` a `ACE`).
* **Valores:**
  * `TWO`..`TEN`: valor numérico (`2` a `10`).
  * `JACK`, `QUEEN`, `KING`: **`10` puntos**.
  * `ACE`: **`11` puntos** mientras la mano no supere `21`; cada As se degrada automáticamente a **`1` punto** (`-10`) si el total supera `21`.

### Ciclo de vida de la partida (`GameStatus` y `GameFinalResult`)
1. **Reparto inicial (`POST /games`):** se reparten 2 cartas al jugador (ambas visibles) y 2 al crupier (1 visible y 1 oculta), quedando 48 cartas en el mazo.
2. **Evaluación de Blackjack natural:** si tras el reparto inicial alguno suma `21` con 2 cartas, la partida finaliza inmediatamente (`FINISHED`):
   * Solo jugador `21` → **`PLAYER_BLACKJACK`**
   * Solo crupier `21` → **`DEALER_WINS`**
   * Ambos `21` → **`DRAW`**
   * Ninguno `21` → la partida queda **`IN_PROGRESS`** (`finalResult = null`).
3. **Pedir carta (`POST /games/{id}/hit`):**
   * Si el jugador supera `21` (*Bust*) → finaliza inmediatamente con **`DEALER_WINS`** (el crupier no roba).
   * Si el jugador clava **`21` (*Auto-Stand*)** → su turno se cierra automáticamente y el crupier juega de inmediato su mano.
   * Si suma `< 21` → continúa en **`IN_PROGRESS`**.
4. **Plantarse (`POST /games/{id}/stand`):** cierra el turno del jugador y ejecuta el turno automático del crupier.
5. **Turno del crupier — Regla S17 (*Stand on All 17s*):**
   * Se destapa su carta oculta.
   * Roba cartas mientras sume **`< 17`** y se planta obligatoriamente en cuanto alcanza **`>= 17`** (tanto 17 duro como 17 blando).
6. **Resolución final (`GameFinalResult`):**

| Situación | `status` | `finalResult` | `didPlayerWin()` |
| :--- | :---: | :---: | :---: |
| Jugador clava 21 inicial (2 cartas) y crupier no | `FINISHED` | `PLAYER_BLACKJACK` | `true` |
| Jugador se planta (o llega a 21) y crupier supera 21 | `FINISHED` | `PLAYER_WINS` | `true` |
| Ambos `<= 21` y puntuación jugador `>` crupier | `FINISHED` | `PLAYER_WINS` | `true` |
| Jugador supera 21 al pedir carta (`hit`) | `FINISHED` | `DEALER_WINS` | `false` |
| Crupier tiene 21 inicial o supera la puntuación del jugador (`<= 21`) | `FINISHED` | `DEALER_WINS` | `false` |
| Ambos terminan con la misma puntuación (`<= 21`) | `FINISHED` | `DRAW` | `false` |

### Regla anti-trampas en el dominio
La visibilidad de las cartas no se calcula en el controlador ni en el frontend: es responsabilidad directa del dominio (`Dealer` / `Game`):
* **Mientras `status == IN_PROGRESS`:** `dealerHand.visibleCards` contiene únicamente la primera carta, `hiddenCardsCount = 1`, y `visibleScore` refleja solo la carta visible.
* **Cuando `status == FINISHED`:** `dealerHand.visibleCards` expone la mano completa del crupier, `hiddenCardsCount = 0`, y `visibleScore` muestra su puntuación real.
* **Mazo restante (`remainingDeckCards`):** persiste en MongoDB para continuar o auditar la partida, pero **jamás** forma parte de `GameResponseDto` ni de los logs.

---

## 2. Contrato de la API REST

* **Producción (HTTPS):** `https://d20cenhi1qaasn.cloudfront.net`
* **Documentación interactiva OpenAPI / Swagger UI:** `https://d20cenhi1qaasn.cloudfront.net/swagger-ui.html`
* **Salud de la aplicación (Actuator):** `GET /actuator/health` → `{"groups":["liveness","readiness"],"status":"UP"}`

### Resumen de endpoints

| Método | Ruta | Descripción | Código éxito |
| :---: | :--- | :--- | :---: |
| `POST` | `/games` | Crea una nueva partida y reparte las cartas iniciales | `201 Created` |
| `GET` | `/games/{id}` | Recupera el estado actual de una partida por su UUID | `200 OK` |
| `POST` | `/games/{id}/hit` | Pide una carta para el jugador (con *Auto-Stand* en 21) | `200 OK` |
| `POST` | `/games/{id}/stand` | Planta al jugador, ejecuta el turno S17 del crupier y resuelve | `200 OK` |
| `GET` | `/ranking` | Devuelve la clasificación ordenada por victorias desc. y partidas asc. | `200 OK` |

---

### Ejemplos de peticiones y respuestas

#### 1. Crear partida (`POST /games`)
**Request:**
```json
{
  "playerNickName": "Richard"
}
```
*Validaciones (`CreateGameRequestDto`):* `@NotBlank` y `@Size(max = 50)`.

**Response (`201 Created`, partida en curso):**
```json
{
  "id": "621ec50a-98ff-47f0-b076-eeaed2dcaea9",
  "playerNickName": "Richard",
  "status": "IN_PROGRESS",
  "finalResult": null,
  "playerHand": {
    "cards": [
      { "rank": "ACE", "suit": "SPADES" },
      { "rank": "SIX", "suit": "DIAMONDS" }
    ],
    "score": 17
  },
  "dealerHand": {
    "visibleCards": [
      { "rank": "FOUR", "suit": "DIAMONDS" }
    ],
    "hiddenCardsCount": 1,
    "visibleScore": 4
  }
}
```

#### 2. Pedir carta (`POST /games/{id}/hit`) y Plantarse (`POST /games/{id}/stand`)
No requieren cuerpo JSON. Devuelven el `GameResponseDto` actualizado. Al pasar a `FINISHED`, el backend persiste en MongoDB y actualiza automáticamente el ranking en MySQL:

**Response (`200 OK`, partida finalizada tras `stand`):**
```json
{
  "id": "621ec50a-98ff-47f0-b076-eeaed2dcaea9",
  "playerNickName": "Richard",
  "status": "FINISHED",
  "finalResult": "PLAYER_WINS",
  "playerHand": {
    "cards": [
      { "rank": "ACE", "suit": "SPADES" },
      { "rank": "SIX", "suit": "DIAMONDS" },
      { "rank": "TWO", "suit": "SPADES" }
    ],
    "score": 19
  },
  "dealerHand": {
    "visibleCards": [
      { "rank": "FOUR", "suit": "DIAMONDS" },
      { "rank": "ACE", "suit": "HEARTS" },
      { "rank": "SEVEN", "suit": "CLUBS" },
      { "rank": "TWO", "suit": "DIAMONDS" },
      { "rank": "QUEEN", "suit": "DIAMONDS" }
    ],
    "hiddenCardsCount": 0,
    "visibleScore": 24
  }
}
```

#### 3. Clasificación global (`GET /ranking`)
Ordenada en MySQL mediante `findAllByOrderByWinsDescGamesPlayedAsc()` (a igual número de victorias, posiciona arriba al jugador más eficiente):

**Response (`200 OK`):**
```json
[
  {
    "playerName": "Richard",
    "gamesPlayed": 5,
    "wins": 3,
    "losses": 1,
    "draws": 1,
    "winRate": 60.0
  }
]
```

---

## 3. Manejo de Errores con `ProblemDetail` (RFC 9457)

`GlobalExceptionHandler` centraliza todos los errores en formato estándar `application/problem+json` sin acoplarse a módulos concretos:

| Excepción / Causa | HTTP Status | `title` |
| :--- | :---: | :--- |
| Validación de DTO (`@Valid`) | `400 Bad Request` | `Validation Error` *(incluye mapa `errors` campo → mensaje)* |
| Parámetro de ruta inválido (UUID mal formado) | `400 Bad Request` | `Invalid Parameter` |
| `NotFoundException` (`GameNotFoundException`) | `404 Not Found` | `Resource Not Found` |
| `DomainException` (p. ej. `hit`/`stand` en partida `FINISHED`) | `409 Conflict` | `Business Rule Violation` |
| `OptimisticLockingFailureException` (`@Version` en MongoDB) | `409 Conflict` | `Concurrent Modification` |
| `DataIntegrityViolationException` (restricción SQL `UNIQUE`) | `409 Conflict` | `Data Conflict` |
| Error interno no controlado | `500 Internal Server Error` | `Internal Server Error` |

**Ejemplo de respuesta `400 Bad Request`:**
```json
{
  "type": "about:blank",
  "title": "Validation Error",
  "status": 400,
  "detail": "Validation failed",
  "instance": "/games",
  "errors": {
    "playerNickName": "Player nickname cannot be blank"
  }
}
```
