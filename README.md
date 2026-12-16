# ♠️ Royal 21 — Blackjack Full-Stack (Spring Boot + React + AWS)

[![CI/CD](https://github.com/ricky-santana/Blackjack-Game/actions/workflows/ci.yml/badge.svg)](https://github.com/ricky-santana/Blackjack-Game/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 4.1.2](https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![MongoDB 7.0](https://img.shields.io/badge/MongoDB-7.0-47A248?logo=mongodb&logoColor=white)
![MySQL 8.4](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![React 19 + TS](https://img.shields.io/badge/React%2019-TypeScript-61DAFB?logo=react&logoColor=black)
![AWS EC2 + CloudFront](https://img.shields.io/badge/AWS-EC2%20ARM64%20%2B%20CloudFront-FF9900?logo=amazonaws&logoColor=white)
![JaCoCo 98%](https://img.shields.io/badge/JaCoCo%20Coverage-98%25%20(%E2%89%A590%25)-2ea44f)
![PITest 96%](https://img.shields.io/badge/PITest%20Mutation-96%25%20(%E2%89%A585%25)-2ea44f)

Aplicación **Full-Stack de Blackjack** construida con estándares de producción: **Arquitectura Hexagonal estricta + DDD**, **persistencia políglota (MongoDB + MySQL)**, **tests deterministas y End-to-End con Testcontainers**, frontend en **React + TypeScript** y despliegue automatizado (**CI/CD**) en **AWS EC2 ARM64** tras **Amazon CloudFront (HTTPS)**.

---

## 🌐 Demo en Vivo (Producción AWS)

* **Jugar ahora (Mesa de Blackjack):** [https://d20cenhi1qaasn.cloudfront.net/](https://d20cenhi1qaasn.cloudfront.net/)
* **Making of interactivo (Arquitectura, PITest y AWS):** [https://d20cenhi1qaasn.cloudfront.net/making-of](https://d20cenhi1qaasn.cloudfront.net/making-of)
* **API Docs interactiva (Swagger UI / OpenAPI):** [https://d20cenhi1qaasn.cloudfront.net/swagger-ui.html](https://d20cenhi1qaasn.cloudfront.net/swagger-ui.html)
* **Estado de salud (Spring Actuator):** [https://d20cenhi1qaasn.cloudfront.net/actuator/health](https://d20cenhi1qaasn.cloudfront.net/actuator/health)

---

## 📚 Documentación Detallada (`/docs`)

Toda la documentación técnica del proyecto está organizada de forma modular en la carpeta `docs/`:

| Documento | Qué cubre |
| :--- | :--- |
| **[♠️ Reglas del Blackjack y Contrato REST](./docs/GAME_RULES_AND_API.md)** | Reglas S17, As dinámico (`11/1`), *Auto-Stand* en 21, anti-trampas en dominio, los 5 endpoints con ejemplos JSON y errores RFC 9457 (`ProblemDetail`). |
| **[🏛️ Arquitectura Hexagonal, DDD y Persistencia Políglota](./docs/ARCHITECTURE.md)** | *Vertical Slicing* (`game`, `ranking`, `shared`), *Composition Root*, patrón *Snapshot*, MongoDB + MySQL + Flyway + Caffeine, consistencia *Post-Save* (*Dual Write*) y evolución a *Transactional Outbox*. |
| **[🧪 Testing, Calidad y Observabilidad](./docs/TESTING_AND_OBSERVABILITY.md)** | Pirámide de **24 clases de test**, `DeckProvider` determinista, las **6 reglas de ArchUnit**, **Testcontainers** (`mongo:7.0` + `mysql:8.4`), **JaCoCo ≥ 90 %**, **PITest Mutation Testing (96 %)**, logging por `gameId` y métrica Micrometer. |
| **[🃏 Frontend Web (React + TypeScript + Vite)](./docs/FRONTEND.md)** | Mesa de casino y vista interactiva **Making of** (`/making-of`), navegación SPA (`Jugar` / `Making of`), tipado 1:1 con DTOs Java, cartas vectoriales SVG, recuperación de partida y servicio en el mismo origen con Caddy. |
| **[☁️ Despliegue en AWS, Seguridad y Pipeline CI/CD](./docs/DEPLOYMENT_AND_CICD.md)** | Decisiones cloud, EC2 `t4g.small` ARM64 + Swap + AWS Budgets, Amazon CloudFront HTTPS, métricas reales (`docker stats`), pipeline de **4 jobs** y **2 incidencias reales resueltas en producción**. |

---

## ✨ Aspectos Clave de Ingeniería

* **Arquitectura Hexagonal estricta y *Vertical Slicing*:** las capas `domain` y `application` son **Java 100 % puro** (sin Spring, JPA ni MongoDB), ensambladas explícitamente mediante *Composition Root* (`GameBeanConfig`, `RankingBeanConfig`) y protegidas por **6 reglas ArchUnit**.
* **Modelo de dominio rico y anti-trampas:** el agregado raíz `Game` encapsula sus invariantes (patrón *Snapshot/Memento* `GameSnapshot`), aplica la regla **S17** del crupier y **Auto-Stand en 21**, y decide qué cartas son visibles para no filtrar jamás la carta oculta ni el mazo restante.
* **Persistencia políglota optimizada:** **MongoDB 7.0** almacena el agregado completo de cada partida con bloqueo optimista (`@Version`), mientras que **MySQL 8.4** (migrado con **Flyway**) mantiene el ranking acumulado cacheado con **Caffeine** (`@Cacheable` / `@CacheEvict`), conectado por eventos de dominio en orden *Post-Save*.
* **Calidad verificada en cada cambio:** **24 clases de test** (unitarios deterministas, `@WebMvcTest`, ArchUnit y E2E reales con **Testcontainers**), cobertura **JaCoCo 98 % instrucciones / 91 % ramas / 97.7 % líneas** (*Quality Gate* `≥ 90 %`) y **Mutation Testing con PITest** (**96 %** mutantes muertos / **98 %** *Test Strength* en `domain` y `application`, umbral obligatorio `≥ 85 %` en CI).
* **Producción real y portable en AWS (`$0` extra en CDN):** una única instancia **EC2 `t4g.small` ARM64** con Docker Compose (`app`, `mongo`, `mysql`, `caddy`), bases de datos sin puertos públicos, **Amazon CloudFront** para terminación TLS, optimizaciones de RAM/CPU basadas en métricas reales y **CI/CD automático en 4 jobs (`2m 16s`)** (runner nativo `ubuntu-24.04-arm` + GHCR + doble *smoke test*).

### Pipeline CI/CD en producción (GitHub Actions · `2m 16s`)

![Ejecución real del pipeline CI/CD en GitHub Actions](./docs/images/ci-cd.png)

---

## 🔌 Resumen de Endpoints REST

| Método | Endpoint | Descripción |
| :---: | :--- | :--- |
| `POST` | `/games` | Inicia una nueva partida (`{ "playerNickName": "..." }`) |
| `GET` | `/games/{id}` | Recupera una partida por su UUID |
| `POST` | `/games/{id}/hit` | Pide carta (con *Auto-Stand* automático al sumar 21) |
| `POST` | `/games/{id}/stand` | Planta al jugador, resuelve el turno S17 del crupier y actualiza el ranking |
| `GET` | `/ranking` | Clasificación global ordenada por victorias desc. y partidas asc. |

> Ver ejemplos completos de peticiones, respuestas y errores RFC 9457 (`ProblemDetail`) en **[docs/GAME_RULES_AND_API.md](./docs/GAME_RULES_AND_API.md)**.

---

## 🛠️ Stack Tecnológico

| Área | Tecnologías |
| :--- | :--- |
| **Backend** | Java 21 · Spring Boot 4.1.2 (Spring MVC) · Spring Validation · SpringDoc OpenAPI 3.2 · Spring Actuator |
| **Persistencia y Caché** | MongoDB 7.0 (`Spring Data MongoDB`) · MySQL 8.4 (`Spring Data JPA`) · Flyway · Caffeine Cache |
| **Testing y Observabilidad** | JUnit 5 · Mockito · AssertJ · ArchUnit · Testcontainers (`mongo:7.0`, `mysql:8.4`) · JaCoCo (`>= 90%`) · PITest (`96%` mutation) · SLF4J · Micrometer |
| **Frontend** | React 19 · TypeScript 5 (`strict`) · Vite 6 · Cartas vectoriales SVG · CSS responsivo |
| **Infraestructura y CI/CD** | Docker & Docker Compose · Caddy 2 · GitHub Actions (`ubuntu-24.04-arm`) · GHCR · AWS EC2 (`t4g.small` ARM64) · Amazon CloudFront · AWS Budgets |

---

## 🚀 Ejecución Local y Tests

### Requisitos
* **Docker** y **Docker Compose** (para levantar MongoDB, MySQL y ejecutar Testcontainers).
* **Java 21** (opcional si ejecutas solo con Docker; necesario para `./mvnw verify`).
* **Node.js 22+** (para ejecutar el frontend en modo desarrollo).

### 1. Levantar Backend + MongoDB + MySQL con Docker Compose
```bash
cp .env.example .env
docker compose up --build
```
* API local: `http://localhost:8080`
* Swagger UI local: `http://localhost:8080/swagger-ui.html`
* Métricas Actuator (perfil `dev`): `http://localhost:8080/actuator/metrics/blackjack.games.finished`

### 2. Levantar el Frontend en desarrollo (conectado a tu backend local)
```bash
cd frontend
npm ci
VITE_API_TARGET=http://localhost:8080 npm run dev
```
* Mesa de Blackjack local (`Jugar`): `http://localhost:5173`
* Making of interactivo local: `http://localhost:5173/making-of`

### 3. Ejecutar tests, ArchUnit, Testcontainers, JaCoCo (`>= 90 %`) y PITest (`>= 85 %`)
```bash
# Suite completa + cobertura JaCoCo >= 90 %
./mvnw verify

# Mutation testing con PITest sobre domain y application
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage
```
*(Requiere Docker activo para los contenedores efímeros de MongoDB 7.0 y MySQL 8.4).*

---

## 📂 Estructura del Repositorio

```text
.
├── .github/workflows/ci.yml     # Pipeline CI/CD (verify, frontend-build, docker-build ARM64, deploy SSH)
├── docs/                        # Documentación técnica detallada por área
├── frontend/                    # SPA en React 19 + TypeScript + Vite
├── src/
│   ├── main/java/.../
│   │   ├── game/                # Módulo de partidas (Hexagonal + MongoDB)
│   │   ├── ranking/             # Módulo de clasificación (Hexagonal + MySQL + Caffeine)
│   │   └── shared/              # Excepciones base, ProblemDetail, CORS, Cache, OpenAPI
│   ├── main/resources/          # Perfiles (prod/dev) y migraciones Flyway (V1__create_ranking_table.sql)
│   └── test/                    # 24 clases de test (Unitarios, WebMvc, ArchUnit, Testcontainers E2E)
├── Dockerfile                   # Multi-stage Java 21 JRE (usuario no-root "spring")
├── docker-compose.yml           # Entorno de desarrollo local
├── docker-compose.prod.yml      # Entorno de producción en AWS EC2 (límites de RAM, sin puertos de BD)
├── Caddyfile                    # Proxy inverso API + servidor estático SPA + X-Forwarded-Proto
├── .env.example                 # Plantilla de variables para desarrollo local
└── .env.prod.example            # Plantilla de variables para producción
```

---

## 🗺️ Evolución Prevista (Roadmap)

* **Módulo `account` (Fase 5):** registro y login ligero con `BCrypt`, billetera de fichas acumuladas y apuestas por mano.
* **Evolución distribuida:** patrón **Transactional Outbox** para entornos multi-servicio asíncronos y asociación de dominio personalizado.
