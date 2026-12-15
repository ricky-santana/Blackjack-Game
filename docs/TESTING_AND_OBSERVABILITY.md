# 🧪 Estrategia de Testing, Calidad y Observabilidad

[← Volver al README principal](../README.md) · [Reglas y API](./GAME_RULES_AND_API.md) · [Arquitectura](./ARCHITECTURE.md) · [Frontend](./FRONTEND.md) · [Despliegue AWS y CI/CD](./DEPLOYMENT_AND_CICD.md)

La calidad del backend se valida de forma automatizada en cada build (`./mvnw -B verify`) mediante **24 clases de test** que cubren desde las reglas puras del dominio hasta pruebas *End-to-End* contra contenedores reales de MongoDB y MySQL, blindadas por **ArchUnit** y un *Quality Gate* de cobertura **JaCoCo ≥ 90 %**.

---

## 1. Pirámide de Tests (24 Clases Verificadas)

| Capa / Tipo | Clases de Test | Qué garantiza |
| :--- | :---: | :--- |
| **Dominio puro (`game` + `ranking`)** | **9 clases** (`CardTest`, `DeckTest`, `HandTest`, `DealerTest`, `PlayerTest`, `PlayerNickNameTest`, `GameTest`, `GameFinishedEventTest`, `PlayerRankingTest`) | Reglas del Blackjack (Ases `11/1`, S17, *Auto-Stand* en 21, Blackjack natural, visibilidad anti-trampas, invariantes de `PlayerRanking`) sin arrancar Spring ni bases de datos. |
| **Casos de uso (`application`)** | **6 clases** (`CreateGameServiceTest`, `GetGameServiceTest`, `HitGameServiceTest`, `StandGameServiceTest`, `GetRankingServiceTest`, `RecordResultServiceTest`) | Orquestación con Mockito, orden *Post-Save* (guardar en MongoDB antes de publicar `GameFinishedEvent`) y propagación de `GameNotFoundException`. |
| **Adaptadores (`infrastructure`)** | **6 clases** (`GameControllerTest`, `RankingControllerTest`, `GameDocumentMapperTest`, `RankingPersistenceMapperTest`, `SpringGameEventPublisherTest`, `GameFinishedRankingListenerTest`) | Contrato HTTP con `@WebMvcTest` y `ProblemDetail`, mappers bidireccionales vía `GameSnapshot`, publicación de métrica `SimpleMeterRegistry` y listener de ranking. |
| **Arquitectura (`ArchUnit`)** | **1 clase** (`HexagonalArchitectureTest`) | **6 reglas automatizadas** que impiden contaminar `domain` y `application` con frameworks o acoplar `game` con `ranking`. |
| **Integración E2E (`Testcontainers`)** | **2 clases** (`BlackjackEndToEndIntegrationTest`, `BlackjackgameApplicationTests`) | Flujo completo HTTP → Spring MVC → MongoDB 7.0 real → Evento → MySQL 8.4 real + Flyway + Caché Caffeine. |

---

## 2. Tests Deterministas del Azar (`DeckProvider`)

El mayor enemigo de los tests en un juego de cartas es el azar (`Collections.shuffle()`). Para eliminarlo sin romper el diseño:
* El caso de uso solicita el mazo a través del puerto de salida `DeckProvider` (en producción `ShuffledDeckProvider` baraja las 52 cartas).
* En los tests unitarios y en `BlackjackEndToEndIntegrationTest` (`@MockitoBean private DeckProvider deckProvider`), se inyectan mazos fijos con `Deck.from(List.of(...))`, permitiendo reproducir con 100 % de determinismo Blackjack natural, *Auto-Stand* en 21, regla S17 del crupier, degradación múltiple de Ases y bloqueo optimista `@Version`.

---

## 3. Reglas Automatizadas de Arquitectura (`HexagonalArchitectureTest`)

ArchUnit analiza el bytecode de `com.blackjack.blackjackgame` (excluyendo tests) y falla el build ante cualquier infracción de estas **6 reglas**:

1. **`domainShouldNotDependOnFrameworks`:** `..domain..` no puede depender de `org.springframework..`, `jakarta.persistence..` ni `jakarta.validation..`.
2. **`applicationShouldNotDependOnFrameworks`:** `..application..` tampoco puede depender de ninguno de esos frameworks.
3. **`domainShouldNotDependOnApplicationOrInfrastructure`:** `..domain..` es el núcleo más interno y no importa `..application..` ni `..infrastructure..`.
4. **`applicationShouldNotDependOnInfrastructure`:** `..application..` depende únicamente de puertos e interfaces, jamás de adaptadores concretos.
5. **`gameModuleShouldNotDependOnRankingModule`:** el módulo `game` ignora completamente a `ranking`.
6. **`rankingDomainAndApplicationShouldNotDependOnGameModule`:** solo `ranking.infrastructure` (`GameFinishedRankingListener`) traduce `GameFinishedEvent` al lenguaje del dominio de `ranking`.

---

## 4. Integración Real con Testcontainers y *Quality Gate* JaCoCo

* **Versiones fijadas (`TestcontainersConfiguration`):** `@ServiceConnection` levanta contenedores efímeros reales de **`mongo:7.0`** y **`mysql:8.4`**, idénticos a los de producción, ejecutando las migraciones de **Flyway** y probando la invalidación real de la caché **Caffeine**.
* **JaCoCo (`pom.xml`):**
  * Plugin `jacoco-maven-plugin` (`0.8.13`) enlazado a la fase `verify`.
  * Regla obligatoria: **cobertura mínima de líneas `>= 90 %` (`0.90`)** a nivel de `BUNDLE`. Si un cambio reduce la cobertura por debajo del 90 %, el build de Maven y el pipeline de GitHub Actions fallan automáticamente antes de empaquetar o desplegar.
  * El reporte HTML/XML se guarda en `target/site/jacoco` y se sube como artefacto (`jacoco-report`) en cada ejecución de CI.

---

## 5. Observabilidad Nivel 3 (Sin Contaminar el Dominio)

Toda la observabilidad reside exclusivamente en la capa `infrastructure`, manteniendo `domain` y `application` libres de `SLF4J` y `Micrometer`:

### Logging estructurado correlacionado por `gameId`
Formato `clave=valor` listo para agregadores de logs (CloudWatch, ELK, Loki), trazando de extremo a extremo la transición entre MongoDB y MySQL **sin loguear jamás cartas ocultas ni el mazo restante**:
* `GameController`: `Game created gameId=... player=... status=...`, `Player hit gameId=... status=...`, `Player stand gameId=... status=... result=...`.
* `SpringGameEventPublisher`: `Publishing GameFinishedEvent gameId=... player=... result=...`.
* `GameFinishedRankingListener`: `Updating ranking player=... outcome=... gameId=...`.

### Métrica personalizada de negocio (Micrometer)
* `SpringGameEventPublisher` incrementa el contador **`blackjack.games.finished`** etiquetado con `result` (`PLAYER_BLACKJACK`, `PLAYER_WINS`, `DEALER_WINS`, `DRAW`).
* Verificado en test unitario con `SimpleMeterRegistry` (`SpringGameEventPublisherTest`) y consultable en desarrollo en `/actuator/metrics/blackjack.games.finished`.
* En producción, Actuator restringe su exposición únicamente a `/actuator/health` (`show-details=never`).

---

## 6. Comandos de Verificación Local

```bash
# Ejecutar toda la suite (unitarios, ArchUnit, Testcontainers y umbral JaCoCo >= 90 %)
./mvnw verify

# Ver reporte de cobertura generado en navegador (macOS)
open target/site/jacoco/index.html
```
