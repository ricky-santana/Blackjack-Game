# 🏛️ Arquitectura Hexagonal, DDD y Persistencia Políglota

[← Volver al README principal](../README.md) · [Reglas y API](./GAME_RULES_AND_API.md) · [Testing y Observabilidad](./TESTING_AND_OBSERVABILITY.md) · [Frontend](./FRONTEND.md) · [Despliegue AWS y CI/CD](./DEPLOYMENT_AND_CICD.md)

El backend está estructurado siguiendo **Arquitectura Hexagonal estricta (Puertos y Adaptadores)** combinada con **Vertical Slicing** por módulos de negocio (`game`, `ranking` y `shared`) y principios de **Domain-Driven Design (DDD)**.

---

## 1. Organización por Módulos (*Vertical Slicing*)

```text
src/main/java/com/blackjack/blackjackgame/
├── game/                                  # Módulo 1: Partida de Blackjack (MongoDB)
│   ├── domain/                            # ★ Java 100 % puro (sin Spring, JPA ni Mongo)
│   │   ├── model/                         #   Game (Agregado Raíz), GameSnapshot, Dealer, Player, Hand, Deck, Card...
│   │   ├── event/                         #   GameFinishedEvent
│   │   ├── exception/                     #   Excepciones de reglas de negocio
│   │   └── repository/                    #   GameRepository (puerto de salida)
│   ├── application/                       # ★ Java 100 % puro (casos de uso atómicos)
│   │   ├── port/in/                       #   CreateGameUseCase, GetGameUseCase, HitGameUseCase, StandGameUseCase
│   │   ├── port/out/                      #   DeckProvider, GameEventPublisher
│   │   ├── usecase/                       #   CreateGameService, GetGameService, HitGameService, StandGameService
│   │   └── exception/                     #   GameNotFoundException
│   └── infrastructure/                    # Adaptadores Spring, Web, MongoDB y ensamblaje
│       ├── adapter/in/web/                #   GameController, DTOs, GameWebMapper
│       ├── adapter/out/persistence/       #   GameDocument (@Version), GameDocumentMapper, MongoGameRepositoryAdapter
│       ├── adapter/out/deck/              #   ShuffledDeckProvider
│       ├── adapter/out/event/             #   SpringGameEventPublisher (+ Micrometer)
│       └── config/                        #   GameBeanConfig (Composition Root)
│
├── ranking/                               # Módulo 2: Clasificación acumulada (MySQL + Caffeine)
│   ├── domain/                            # ★ Java 100 % puro (PlayerRanking, RankingOutcome, PlayerRankingRepository)
│   ├── application/                       # ★ Java 100 % puro (RecordResultUseCase, GetRankingUseCase + Services)
│   └── infrastructure/                    # Adaptadores Event, Web, JPA/MySQL, Caché y ensamblaje
│       ├── adapter/in/event/              #   GameFinishedRankingListener (@EventListener + @Transactional)
│       ├── adapter/in/web/                #   RankingController, DTO, RankingWebMapper
│       ├── adapter/out/persistence/       #   PlayerRankingEntity, MySqlRankingRepositoryAdapter (@Cacheable/@CacheEvict)
│       └── config/                        #   RankingBeanConfig (Composition Root)
│
└── shared/                                # Kernel compartido mínimo
    ├── exception/                         #   DomainException, ApplicationException, NotFoundException
    └── infrastructure/                    #   GlobalExceptionHandler (RFC 9457), CacheConfig, CorsConfig, OpenApiConfig
```

---

## 2. Decisiones Clave de Diseño (DDD + SOLID)

### 1. Núcleo 100 % puro + *Composition Root*
* Ninguna clase en `..domain..` ni `..application..` utiliza `@Service`, `@Component`, `@Transactional`, `@Document` ni `@Entity` (verificado automáticamente en cada build por `HexagonalArchitectureTest` con ArchUnit).
* El ensamblaje de dependencias se concentra en `GameBeanConfig` y `RankingBeanConfig` dentro de `infrastructure/config`. Cada `@Bean` recibe interfaces de puertos de salida e instancia el servicio correspondiente devolviendo el puerto de entrada (`*UseCase`), aplicando **Inversión de Dependencias (DIP)** de forma explícita.

### 2. Casos de uso atómicos (SRP / ISP)
* En lugar de un `GameService` monolítico, cada operación dispone de su propia interfaz de entrada y clase de servicio (`CreateGameService`, `GetGameService`, `HitGameService`, `StandGameService`, `RecordResultService`, `GetRankingService`).

### 3. Encapsulamiento del Agregado Raíz con Patrón *Snapshot (Memento)*
* El agregado `Game` protege sus invariantes y **no expone** sus objetos internos mutables (`Player`, `Dealer`, `Hand`, `Deck`).
* Para persistir y reconstruir el agregado en MongoDB sin romper el encapsulamiento ni añadir anotaciones de base de datos al dominio, `Game` ofrece `toSnapshot()` (un `record` inmutable `GameSnapshot` con copias defensivas) y la factoría `Game.fromSnapshot(GameSnapshot)`.

### 4. Desacoplamiento total entre `game` y `ranking`
* El módulo `game` desconoce por completo la existencia del módulo `ranking`.
* Cuando una partida finaliza, `Game.pullGameFinishedEvent()` emite un `GameFinishedEvent(gameId, playerNickName, finalResult)`.
* El único puente de traducción vive en la infraestructura de `ranking` (`GameFinishedRankingListener`), que convierte `GameFinalResult` en `RankingOutcome` (`WIN`, `LOSS`, `DRAW`) e invoca `RecordResultUseCase`.

---

## 3. Persistencia Políglota y Consistencia (*Dual Write*)

```mermaid
flowchart LR
    API["GameController (REST)"] --> UC["Caso de Uso (game.application)"]
    UC -->|"1. Guardar agregado completo"| MONGO[("MongoDB 7.0\ncoleccion: games\n(@Version)")]
    UC -->|"2. Post-Save: GameFinishedEvent"| PUB["SpringGameEventPublisher\n(+ métrica Micrometer)"]
    PUB -->|"3. @EventListener + @Transactional"| LISTENER["GameFinishedRankingListener"]
    LISTENER -->|"4. Actualizar contadores\n+ @CacheEvict"| MYSQL[("MySQL 8.4 + Flyway\ntabla: player_rankings")]
    RANK["RankingController\n(GET /ranking)"] -->|"@Cacheable (Caffeine 120m)"| MYSQL
```

### ¿Por qué dos bases de datos?
* **MongoDB (`games`):** ideal para almacenar el agregado documental completo de cada partida (manos y mazo restante embebidos en un solo documento BSON) con **bloqueo optimista `@Version`** para prevenir modificaciones concurrentes sobre la misma partida.
* **MySQL (`player_rankings`):** ideal para estadísticas agregadas, consultas ordenadas (`ORDER BY wins DESC, games_played ASC`), restricciones de unicidad (`uk_player_rankings_player_name`), transacciones ACID y evolución de esquema versionada con **Flyway** (`V1__create_ranking_table.sql`, con `spring.jpa.hibernate.ddl-auto=validate`).
* **Caché en memoria (Caffeine):** `MySqlRankingRepositoryAdapter` cachea `GET /ranking` (`@Cacheable("ranking")`, `maximumSize=1500, expireAfterWrite=120m`) e invalida automáticamente (`@CacheEvict(value = "ranking", allEntries = true)`) en cuanto se guarda un nuevo resultado.

### Gestión del problema *Dual Write* (NoSQL + SQL)
Al combinar MongoDB y MySQL no existe una transacción ACID distribuida nativa entre ambas bases:
1. **Orden *Post-Save* (cero *Phantom Events*):** los casos de uso (`CreateGameService`, `HitGameService`, `StandGameService`) persisten primero en MongoDB (`gameRepository.save(game)`) y **solo si la escritura tiene éxito** publican `GameFinishedEvent`. Si MongoDB falla, nunca se contamina el ranking.
2. **Atomicidad en el lado SQL:** `GameFinishedRankingListener` ejecuta la actualización de `player_rankings` dentro de una transacción `@Transactional`.
3. **Evolución en arquitecturas a gran escala:** en un sistema mono-BD SQL se emplea `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` junto con `@Transactional(propagation = Propagation.REQUIRES_NEW)`; en una arquitectura políglota distribuida de alta criticidad, el siguiente escalón evolutivo para garantizar entrega *at-least-once* ante caídas entre Mongo y MySQL sería introducir el patrón **Transactional Outbox** con un consumidor idempotente por `gameId`.

---

## 4. Seguridad por Defecto (*Secure-by-Default*)

* **`application.properties` (base / producción):**
  * `spring.jpa.hibernate.ddl-auto=validate` y `spring.jpa.open-in-view=false`.
  * Actuator restringido exclusivamente a `health` con `show-details=never`.
  * `app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:}` cerrado por defecto (sin comodines `*` ni `localhost` en código).
  * `server.forward-headers-strategy=framework` para respetar cabeceras *forwarded* tras proxy/CDN.
* **`application-dev.properties` (solo desarrollo local):**
  * Habilita `health,info,metrics` con `show-details=always`, SQL formateado en logs y orígenes locales (`http://localhost:3000,http://localhost:5173`).
