# 🧪 Estrategia de Testing, Calidad y Observabilidad

[← Volver al README principal](../README.md) · [Reglas y API](./GAME_RULES_AND_API.md) · [Arquitectura](./ARCHITECTURE.md) · [Frontend](./FRONTEND.md) · [Despliegue AWS y CI/CD](./DEPLOYMENT_AND_CICD.md)

La calidad del backend se valida de forma automatizada en cada build (`./mvnw -B verify` + PITest) mediante **24 clases de test** que cubren desde las reglas puras del dominio hasta pruebas *End-to-End* contra contenedores reales de MongoDB y MySQL, blindadas por **ArchUnit**, un *Quality Gate* de cobertura **JaCoCo ≥ 90 %** y **Mutation Testing con PITest (96 % de mutantes muertos, umbral ≥ 85 %)**.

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
  * **Resultados reales medidos (`60/60` clases):** **`98 %`** de instrucciones (`2.678/2.731`), **`91 %`** de ramas (`100/109`), **`97.7 %`** de líneas (`672/688`) y **`96.8 %`** de métodos (`215/222`).
  * El reporte HTML/XML se guarda en `target/site/jacoco` y se sube como artefacto (`jacoco-report`) en cada ejecución de CI.

![Reporte de cobertura JaCoCo 0.8.13](./images/jacoco.png)

---

## 5. Mutation Testing con PITest (`pitest-maven`)

Mientras **JaCoCo (`>= 90 %`)** verifica qué líneas se ejecutan, **PITest** (`pitest-maven:1.30.2` + `pitest-junit5-plugin:1.2.3`) inyecta mutaciones en el bytecode (invierte condicionales, altera fronteras como `< 17` o `> 21`, elimina llamadas `void`, sustituye valores de retorno) y comprueba que los tests realmente fallen y **maten** cada mutante.

### Alcance y diseño de la configuración (`pom.xml`)
* **Foco en el núcleo hexagonal puro:** `<targetClasses>` y `<targetTests>` apuntan exclusivamente a `..domain..` y `..application..` de `game` y `ranking` (**19 clases de producción** y **15 clases de test unitarios**), excluyendo Testcontainers y ArchUnit para ejecutar la suite de mutación completa en pocos segundos tanto en local como en CI.
* ***Quality Gate* en GitHub Actions:** umbral obligatorio `<mutationThreshold>85</mutationThreshold>` en el job `verify`, subiendo el reporte HTML/XML como artefacto (`pitest-report`, retención 14 días).

### Resultados reales verificados (`target/pit-reports/index.html`)

| Paquete | Clases | Line Coverage | Mutation Coverage | Test Strength |
| :--- | :---: | :---: | :---: | :---: |
| `game.application.usecase` | 4 | `100 %` (`47/47`) | **`100 %`** (`15/15`) | `100 %` (`15/15`) |
| `game.domain.model` | 7 | `99 %` (`187/189`) | **`94 %`** (`114/121`) | `97 %` (`114/117`) |
| `game.domain.model.card` | 3 | `97 %` (`33/34`) | **`80 %`** (`4/5`) | `100 %` (`4/4`) |
| `game.domain.model.player` | 2 | `100 %` (`24/24`) | **`100 %`** (`14/14`) | `100 %` (`14/14`) |
| `ranking.application.usecase` | 2 | `100 %` (`17/17`) | **`100 %`** (`4/4`) | `100 %` (`4/4`) |
| `ranking.domain.model` | 1 | `100 %` (`34/34`) | **`100 %`** (`29/29`) | `100 %` (`29/29`) |
| **Total núcleo (`domain` + `application`)** | **19** | **`99 %` (`342/345`)** | **`96 %` (`180/188`)** | **`98 %` (`180/183`)** |

*Destacan con **100 % de Mutation Coverage**: el agregado raíz `Game` (`52/52`), `PlayerRanking` (`29/29`), `Deck` (`10/10`), `Player`/`PlayerNickName` (`14/14`) y el 100 % de los casos de uso de `game` y `ranking`.*

![Reporte de Mutation Testing con PITest 1.30.2](./images/pitest.png)

---

## 6. Observabilidad Nivel 3 (Sin Contaminar el Dominio)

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

## 7. Comandos de Verificación Local

```bash
# Ejecutar toda la suite (unitarios, ArchUnit, Testcontainers y umbral JaCoCo >= 90 %)
./mvnw verify

# Ejecutar mutation testing con PITest sobre domain y application (umbral >= 85 %)
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage

# Ver reportes generados en navegador (macOS)
open target/site/jacoco/index.html
open target/pit-reports/index.html
```
