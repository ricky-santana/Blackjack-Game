import type { GameResponseDto, ProblemDetail } from '../types/api';

export interface ChapterItem {
  id: string;
  num: string;
  label: string;
}

export interface KpiStat {
  value: string;
  label: string;
  detail: string;
}

export interface RuleCard {
  tag: string;
  title: string;
  description: string;
}

export interface EndpointSpec {
  method: 'GET' | 'POST';
  path: string;
  status: string;
  summary: string;
}

export interface ArchitectureLayer {
  id: 'domain' | 'application' | 'infrastructure' | 'composition';
  shortTitle: string;
  badge: string;
  title: string;
  tagline: string;
  summary: string;
  rules: string[];
  classes: string[];
}

export interface TestStrategyCard {
  tag: string;
  title: string;
  description: string;
  technologies: string[];
}

export interface PitestRow {
  pkg: string;
  classes: number;
  linePct: number;
  lineRatio: string;
  mutationPct: number;
  mutationRatio: string;
  strengthPct: number;
  strengthRatio: string;
}

export interface JacocoMetricItem {
  label: string;
  value: string;
  detail: string;
}

export interface JacocoRow {
  pkg: string;
  classes: number;
  instPct: number;
  branchText: string;
  linesText: string;
}

export interface InfraNode {
  id: 'client' | 'cloudfront' | 'caddy' | 'app' | 'databases';
  step: string;
  title: string;
  subtitle: string;
  protocol: string;
  summary: string;
  highlights: string[];
}

export interface CiJobSpec {
  id: string;
  step: string;
  name: string;
  runner: string;
  trigger: string;
  duration: string;
  details: string[];
}

export interface ContainerMemoryStat {
  name: string;
  role: string;
  usedMiB: number;
  limitMiB: number;
  pct: number;
  tuning: string;
}

export interface IncidentSpec {
  id: string;
  badge: string;
  title: string;
  symptom: string;
  rootCause: string;
  solution: string[];
  result: string;
}

export interface RoadmapSpec {
  phase: string;
  title: string;
  description: string;
  items: string[];
}

export const GITHUB_REPO_URL = 'https://github.com/ricky-santana/Blackjack-Game';
export const GITHUB_ACTIONS_URL = 'https://github.com/ricky-santana/Blackjack-Game/actions';

export interface AuthorProfile {
  name: string;
  role: string;
  linkedinUrl?: string;
}

export const AUTHOR_PROFILE: AuthorProfile = {
  name: 'Richard Santana',
  role: 'Backend Developer · Java & Spring Boot',
  // linkedinUrl: 'https://www.linkedin.com/in/...', // Descomentar cuando esté listo
};

export const CHAPTERS: ChapterItem[] = [
  { id: 'sec-resumen', num: '01', label: 'Resumen' },
  { id: 'sec-api', num: '02', label: 'Reglas y API' },
  { id: 'sec-arquitectura', num: '03', label: 'Arquitectura' },
  { id: 'sec-calidad', num: '04', label: 'Test Strategy' },
  { id: 'sec-frontend', num: '05', label: 'Frontend' },
  { id: 'sec-aws', num: '06', label: 'AWS y CI/CD' },
  { id: 'sec-roadmap', num: '07', label: 'Roadmap' },
];

export const HERO_KPIS: KpiStat[] = [
  {
    value: '0 Deps',
    label: 'Dominio Java 21 Puro',
    detail: 'Hexagonal + MongoDB 7.0 y MySQL 8.4 desacoplados',
  },
  {
    value: '96%',
    label: 'PITest Core · ≥ 90 % Global',
    detail: '24 clases de test · JaCoCo, ArchUnit y Testcontainers',
  },
  {
    value: 'AWS',
    label: 'EC2 t4g.small ARM64',
    detail: '4 contenedores Docker · 2 vCPU · 2 GiB RAM',
  },
  {
    value: 'CI/CD',
    label: '4 Jobs en GitHub Actions',
    detail: 'Build ARM64 nativo, Quality Gates y doble smoke test',
  },
];

export const STACK_ITEMS: string[] = [
  'Java 21',
  'Spring Boot 4.1.2',
  'MongoDB 7.0',
  'MySQL 8.4',
  'Flyway',
  'Caffeine',
  'ArchUnit',
  'Testcontainers',
  'JaCoCo',
  'PITest',
  'React 19 + TypeScript',
  'Caddy 2',
  'AWS EC2 ARM64',
  'CloudFront',
  'GitHub Actions',
];

export const GAME_RULES: RuleCard[] = [
  {
    tag: 'S17',
    title: 'Crupier se planta en 17',
    description:
      'Al cerrarse el turno del jugador, la banca descubre su carta oculta y roba cartas únicamente mientras su puntuación sea menor o igual a 16.',
  },
  {
    tag: '11 / 1',
    title: 'As dinámico en dominio',
    description:
      'El objeto de dominio Hand calcula el mejor valor posible de cada As: vale 11 por defecto y se ajusta automáticamente a 1 si la mano superaría 21.',
  },
  {
    tag: 'AUTO 21',
    title: 'Auto-Stand al clavar 21',
    description:
      'Si el jugador alcanza exactamente 21 puntos tras pedir carta, el agregado Game cierra su turno de inmediato y resuelve el turno del crupier.',
  },
  {
    tag: 'SEGURIDAD',
    title: 'Anti-trampas por diseño',
    description:
      'El dominio decide qué cartas son visibles según el estado. En IN_PROGRESS nunca sale el mazo ni la carta oculta; solo se envía hiddenCardsCount.',
  },
];

export const API_ENDPOINTS: EndpointSpec[] = [
  {
    method: 'POST',
    path: '/games',
    status: '201',
    summary:
      'Inicia una partida nueva ({ "playerNickName": "..." }), reparte las 4 cartas iniciales y resuelve al instante si hay Blackjack natural.',
  },
  {
    method: 'GET',
    path: '/games/{id}',
    status: '200',
    summary: 'Recupera una partida existente por su UUID desde MongoDB (usado al recargar el navegador).',
  },
  {
    method: 'POST',
    path: '/games/{id}/hit',
    status: '200',
    summary: 'Pide carta para el jugador, evalúa bust (> 21) y aplica Auto-Stand si clava 21.',
  },
  {
    method: 'POST',
    path: '/games/{id}/stand',
    status: '200',
    summary:
      'Planta al jugador, ejecuta la regla S17 del crupier y resuelve la mano (emitiendo GameFinishedEvent, al igual que un Blackjack inicial o un cierre en /hit).',
  },
  {
    method: 'GET',
    path: '/ranking',
    status: '200',
    summary: 'Devuelve el ranking global (MySQL + caché Caffeine) ordenado por victorias desc. y partidas asc.',
  },
];

export const SAMPLE_IN_PROGRESS_GAME: GameResponseDto = {
  id: '9c1d4c68-2b6a-4f31-8b4d-84c6f9c021ab',
  playerNickName: 'Richard',
  status: 'IN_PROGRESS',
  finalResult: null,
  playerHand: {
    cards: [
      { rank: 'TEN', suit: 'SPADES' },
      { rank: 'SEVEN', suit: 'HEARTS' },
    ],
    score: 17,
  },
  dealerHand: {
    visibleCards: [{ rank: 'KING', suit: 'DIAMONDS' }],
    hiddenCardsCount: 1,
    visibleScore: 10,
  },
};

export const SAMPLE_PROBLEM_DETAIL: ProblemDetail = {
  type: 'about:blank',
  title: 'Business Rule Violation',
  status: 409,
  detail: 'Cannot perform this action. Game is finished.',
  instance: '/games/9c1d4c68-2b6a-4f31-8b4d-84c6f9c021ab/hit',
};

export const ARCHITECTURE_LAYERS: ArchitectureLayer[] = [
  {
    id: 'domain',
    shortTitle: 'Domain',
    badge: 'Núcleo · Java 100 % puro',
    title: 'Domain Layer (Agregados, Reglas y Eventos)',
    tagline: 'Sin Spring, JPA, MongoDB, Jackson ni SLF4J.',
    summary:
      'Encapsula todas las invariantes del Blackjack y del ranking. El agregado raíz Game se rehidrata mediante el patrón Snapshot/Memento (GameSnapshot) sin exponer setters públicos ni abrir su estado interno.',
    rules: [
      'Aislamiento validado en cada build por ArchUnit (HexagonalArchitectureTest).',
      'El agregado Game recibe Deck desde fuera para permitir tests 100 % deterministas.',
      'Vertical Slicing estricto: los módulos game y ranking jamás importan clases del dominio vecino.',
    ],
    classes: [
      'Game',
      'GameSnapshot',
      'Hand',
      'Deck',
      'Card / Rank / Suit',
      'GameFinalResult',
      'GameFinishedEvent',
      'PlayerRanking',
      'GameRepository',
      'PlayerRankingRepository',
    ],
  },
  {
    id: 'application',
    shortTitle: 'Application',
    badge: 'Orquestación · Puertos y Casos de Uso',
    title: 'Application Layer (Use Cases & Ports)',
    tagline: 'Casos de uso y contratos desacoplados.',
    summary:
      'Orquesta los casos de uso en Java puro entre repositorios, proveedor de baraja y publicador de eventos. La publicación de GameFinishedEvent ocurre estrictamente Post-Save tras persistir la partida en MongoDB.',
    rules: [
      'Puertos de entrada pequeños y enfocados (CreateGameUseCase, HitGameUseCase, StandGameUseCase, RecordResultUseCase).',
      'Puertos de salida desacoplados (DeckProvider, GameEventPublisher) y contratos de repositorio del dominio.',
      '100 % de cobertura de mutación PITest en todos los servicios de aplicación de game y ranking.',
    ],
    classes: [
      'CreateGameService',
      'GetGameService',
      'HitGameService',
      'StandGameService',
      'RecordResultService',
      'GetRankingService',
      'DeckProvider',
      'GameEventPublisher',
    ],
  },
  {
    id: 'infrastructure',
    shortTitle: 'Infrastructure',
    badge: 'Adaptadores · Spring Boot, MongoDB y MySQL',
    title: 'Infrastructure Layer (REST, Persistencia y Observabilidad)',
    tagline: 'HTTP, MongoDB, MySQL, caché y métricas.',
    summary:
      'Alberga los controladores REST, el manejo global RFC 9457 (ProblemDetail), los adaptadores de MongoDB 7.0 (@Document + @Version) y MySQL 8.4 (JPA + Flyway + Caffeine), además de SLF4J y Micrometer.',
    rules: [
      'GameDocument usa bloqueo optimista (@Version) en la colección games de MongoDB.',
      'MySqlRankingRepositoryAdapter aplica @Cacheable("ranking") (TTL 120m, máx. 1500) y @CacheEvict al actualizar.',
      'SpringGameEventPublisher incrementa blackjack.games.finished (Micrometer) y GameFinishedRankingListener conecta ambos slices.',
    ],
    classes: [
      'GameController',
      'RankingController',
      'GlobalExceptionHandler',
      'MongoGameRepositoryAdapter',
      'MySqlRankingRepositoryAdapter',
      'SpringGameEventPublisher',
      'GameFinishedRankingListener',
      'GameDocument / PlayerRankingEntity',
    ],
  },
  {
    id: 'composition',
    shortTitle: 'Composition Root',
    badge: 'Ensamblado · Wiring explícito',
    title: 'Composition Root (Configuración desacoplada)',
    tagline: 'Ensamblado manual de beans desde fuera.',
    summary:
      'En lugar de ensuciar los casos de uso con @Service o @Component, las clases de configuración instancian explícitamente los servicios de aplicación inyectándoles sus adaptadores de salida.',
    rules: [
      'Separación limpia por módulo: GameBeanConfig y RankingBeanConfig.',
      'Permite instanciar casos de uso en tests unitarios con un simple new sin levantar el contexto de Spring.',
      'Configuración transversal en shared: CorsConfig, CacheConfig y OpenApiConfig.',
    ],
    classes: [
      'GameBeanConfig',
      'RankingBeanConfig',
      'CorsConfig',
      'CacheConfig',
      'OpenApiConfig',
    ],
  },
];

export const TEST_STRATEGY_CARDS: TestStrategyCard[] = [
  {
    tag: 'Unitarios y Capa Web',
    title: 'Dominio determinista, casos de uso y HTTP',
    description:
      '9 tests unitarios de dominio con mazos fijos (Deck.from(...), cero flakiness), 6 de casos de uso mockeando DeckProvider y 6 de infraestructura validando controladores REST, mappers, listeners y métricas.',
    technologies: ['JUnit 5', 'Mockito', 'AssertJ', '@WebMvcTest', 'SimpleMeterRegistry'],
  },
  {
    tag: 'Tests de Arquitectura',
    title: '6 reglas hexagonales ejecutables',
    description:
      'HexagonalArchitectureTest rompe el build si domain o application importan Spring, JPA o Jakarta Validation, si se invierte la dirección entre capas o si el módulo game depende de ranking (solo ranking.infrastructure escucha GameFinishedEvent).',
    technologies: ['ArchUnit', 'HexagonalArchitectureTest', 'Maven Verify'],
  },
  {
    tag: 'Integración E2E y Cobertura',
    title: 'Entorno real con contenedores y Gate ≥ 90 %',
    description:
      '2 suites End-to-End levantan bases de datos reales idénticas a producción probando migraciones y caché. El pipeline falla si la cobertura global de líneas cae del 90 %.',
    technologies: ['Testcontainers', 'mongo:7.0', 'mysql:8.4', 'Flyway', 'JaCoCo ≥ 90 %'],
  },
  {
    tag: 'Tests de Mutación',
    title: 'Calidad real de aserciones (96 %)',
    description:
      'Muta el bytecode de domain y application (fronteras < 17, > 21, condicionales y retornos) para comprobar que los tests detectan bugs reales, con umbral obligatorio ≥ 85 % en CI.',
    technologies: ['PITest 1.30.2', 'pitest-junit5', 'Gate CI ≥ 85 %'],
  },
];

export const PITEST_ROWS: PitestRow[] = [
  {
    pkg: 'game.application.usecase',
    classes: 4,
    linePct: 100,
    lineRatio: '47/47',
    mutationPct: 100,
    mutationRatio: '15/15',
    strengthPct: 100,
    strengthRatio: '15/15',
  },
  {
    pkg: 'game.domain.model',
    classes: 7,
    linePct: 99,
    lineRatio: '187/189',
    mutationPct: 94,
    mutationRatio: '114/121',
    strengthPct: 97,
    strengthRatio: '114/117',
  },
  {
    pkg: 'game.domain.model.card',
    classes: 3,
    linePct: 97,
    lineRatio: '33/34',
    mutationPct: 80,
    mutationRatio: '4/5',
    strengthPct: 100,
    strengthRatio: '4/4',
  },
  {
    pkg: 'game.domain.model.player',
    classes: 2,
    linePct: 100,
    lineRatio: '24/24',
    mutationPct: 100,
    mutationRatio: '14/14',
    strengthPct: 100,
    strengthRatio: '14/14',
  },
  {
    pkg: 'ranking.application.usecase',
    classes: 2,
    linePct: 100,
    lineRatio: '17/17',
    mutationPct: 100,
    mutationRatio: '4/4',
    strengthPct: 100,
    strengthRatio: '4/4',
  },
  {
    pkg: 'ranking.domain.model',
    classes: 1,
    linePct: 100,
    lineRatio: '34/34',
    mutationPct: 100,
    mutationRatio: '29/29',
    strengthPct: 100,
    strengthRatio: '29/29',
  },
];

export const JACOCO_SUMMARY: JacocoMetricItem[] = [
  { label: 'Instrucciones', value: '98%', detail: '2.678 / 2.731' },
  { label: 'Ramas', value: '91%', detail: '100 / 109' },
  { label: 'Líneas', value: '97.7%', detail: '672 / 688' },
  { label: 'Clases', value: '60/60', detail: '100 % cubiertas' },
];

export const JACOCO_HIGHLIGHT_ROWS: JacocoRow[] = [
  {
    pkg: 'game.domain.model',
    classes: 8,
    instPct: 98,
    branchText: '94 %',
    linesText: '198/199',
  },
  {
    pkg: 'game.infrastructure.adapter.out.persistence',
    classes: 4,
    instPct: 100,
    branchText: '100 %',
    linesText: '66/66',
  },
  {
    pkg: 'ranking.infrastructure.adapter.out.persistence',
    classes: 3,
    instPct: 100,
    branchText: 'n/a',
    linesText: '62/62',
  },
  {
    pkg: 'game.application.usecase',
    classes: 4,
    instPct: 100,
    branchText: 'n/a',
    linesText: '47/47',
  },
  {
    pkg: 'ranking.domain.model',
    classes: 2,
    instPct: 100,
    branchText: '77 %',
    linesText: '38/38',
  },
  {
    pkg: 'game.infrastructure.adapter.in.web',
    classes: 1,
    instPct: 100,
    branchText: 'n/a',
    linesText: '35/35',
  },
  {
    pkg: 'shared.infrastructure.web.exception',
    classes: 1,
    instPct: 75,
    branchText: '50 %',
    linesText: '23/32',
  },
];

export const INFRA_NODES: InfraNode[] = [
  {
    id: 'client',
    step: '01',
    title: 'Navegador Web',
    subtitle: 'SPA React 19 + Swagger',
    protocol: 'HTTPS (TLS 1.3)',
    summary:
      'El usuario consume la mesa de Blackjack, el Making of (/making-of) y la API REST bajo un único origen HTTPS sin configuraciones de CORS complejas en cliente.',
    highlights: [
      'URL pública: https://d20cenhi1qaasn.cloudfront.net/',
      'Sesión recuperable al recargar mediante localStorage + GET /games/{id}.',
      'Sin bloqueos de firewalls corporativos por IP desnuda ni errores Mixed Content.',
    ],
  },
  {
    id: 'cloudfront',
    step: '02',
    title: 'Amazon CloudFront',
    subtitle: 'Borde CDN + Terminación TLS',
    protocol: 'HTTP/2 · Redirect HTTPS',
    summary:
      'Evita exponer una IP pública por HTTP plano (bloqueada por firewalls corporativos y navegadores) terminando TLS oficial de AWS en el borde dentro de la capa Always Free ($0/mes sin WAF).',
    highlights: [
      'Cache policy: CachingDisabled (datos dinámicos de partida y ranking siempre frescos).',
      'Origin request policy: AllViewerAndCloudFrontHeaders-2022-06 (reenvía CloudFront-Forwarded-Proto).',
      'Todos los métodos HTTP permitidos (GET, HEAD, OPTIONS, PUT, POST, PATCH, DELETE).',
    ],
  },
  {
    id: 'caddy',
    step: '03',
    title: 'Caddy 2 (EC2 :80)',
    subtitle: 'Proxy inverso + Servidor SPA',
    protocol: 'zstd / gzip · Red Docker',
    summary:
      'Único punto de entrada HTTP de la instancia EC2. Sirve el bundle estático del frontend con caché inmutable en /assets/* y enruta la API a Spring Boot.',
    highlights: [
      'Traduce CloudFront-Forwarded-Proto: https -> X-Forwarded-Proto: https para SpringDoc/OpenAPI.',
      'Fallback SPA (try_files {path} /index.html) para que /making-of funcione en recarga directa.',
      'Consumo medido en producción: solo 12.1 MiB de RAM (límite 128 MiB).',
    ],
  },
  {
    id: 'app',
    step: '04',
    title: 'Spring Boot 4 (ARM64)',
    subtitle: 'Java 21 · Perfil prod',
    protocol: 'app:8080 (solo interno)',
    summary:
      'Imagen Docker multi-stage compilada de forma nativa para linux/arm64 (Graviton2) ejecutándose con usuario sin privilegios (spring) y JVM ajustada a 2 GiB.',
    highlights: [
      'JAVA_TOOL_OPTIONS: -Xms128m -Xmx448m -XX:+UseSerialGC (límite 640 MiB).',
      'server.forward-headers-strategy=framework + Actuator restringido solo a /actuator/health.',
      'Puerto 8080 jamás expuesto al exterior; accesible únicamente desde Caddy.',
    ],
  },
  {
    id: 'databases',
    step: '05',
    title: 'MongoDB 7.0 + MySQL 8.4',
    subtitle: 'Persistencia Políglota Privada',
    protocol: 'Red interna Docker',
    summary:
      'Ambas bases de datos viven en la red privada de Docker sin puertos públicos (3306/27017 cerrados), con volúmenes persistentes y límites de RAM afinados.',
    highlights: [
      'MongoDB 7.0: WiredTiger cache 0.25 GB, autenticación activa, healthcheck cada 60s (start_interval 5s).',
      'MySQL 8.4: innodb-buffer-pool-size=128M, performance-schema=OFF, migraciones Flyway.',
      'Host AWS EC2 t4g.small (2 vCPU ARM64, 2 GiB RAM + 2 GiB Swap vm.swappiness=10, AWS Budgets $10/mes).',
    ],
  },
];

export const CI_JOBS: CiJobSpec[] = [
  {
    id: 'verify',
    step: 'JOB 1',
    name: 'verify',
    runner: 'ubuntu-latest · JDK 21',
    trigger: 'PR y Push',
    duration: '1m 17s',
    details: [
      './mvnw -B verify (24 clases de test, ArchUnit y Testcontainers)',
      'Quality Gates: JaCoCo >= 90 % y PITest Mutation >= 85 %',
      'Sube jacoco-report y pitest-report como artefactos',
    ],
  },
  {
    id: 'frontend-build',
    step: 'JOB 2',
    name: 'frontend-build',
    runner: 'ubuntu-latest · Node 24',
    trigger: 'En paralelo',
    duration: '14s',
    details: [
      'npm ci && npm run build (tsc -b && vite build)',
      'Valida tipado estricto TypeScript 5 frente a los DTOs',
      'En push a main publica frontend/dist como artefacto (en PR solo valida compilación y tipos).',
    ],
  },
  {
    id: 'docker-build',
    step: 'JOB 3',
    name: 'docker-build',
    runner: 'ubuntu-24.04-arm (nativo)',
    trigger: 'Tras verify',
    duration: '23s',
    details: [
      'Compila imagen linux/arm64 real sin emulación QEMU (6s de build con 47 % caché)',
      'En PR valida el build (push: false); en main publica en GHCR',
      'Etiqueta :latest y :<commit-sha> con caché de capas GHA',
    ],
  },
  {
    id: 'deploy',
    step: 'JOB 4',
    name: 'deploy',
    runner: 'SSH + SCP a AWS EC2',
    trigger: 'Solo push a main / manual',
    duration: '26s',
    details: [
      'Sincroniza compose, Caddyfile y frontend-dist.tar.gz preservando inode',
      'Login efímero en GHCR con trap docker logout EXIT',
      'Recrea app sin tocar BD y pasa doble smoke test (/health y /)',
    ],
  },
];

export const CONTAINER_MEMORY_STATS: ContainerMemoryStat[] = [
  {
    name: 'blackjack-caddy',
    role: 'Proxy inverso + SPA estática',
    usedMiB: 12.14,
    limitMiB: 128,
    pct: 9.5,
    tuning: 'Alpine · zstd/gzip',
  },
  {
    name: 'blackjack-mysql',
    role: 'Ranking + Flyway',
    usedMiB: 213.0,
    limitMiB: 512,
    pct: 41.6,
    tuning: 'InnoDB 128M · perf-schema OFF',
  },
  {
    name: 'blackjack-mongo',
    role: 'Agregado Game + @Version',
    usedMiB: 286.8,
    limitMiB: 450,
    pct: 63.7,
    tuning: 'WiredTiger 0.25 GB · HC 60s',
  },
  {
    name: 'blackjack-app',
    role: 'Spring Boot 4 + Caffeine',
    usedMiB: 358.1,
    limitMiB: 640,
    pct: 56.0,
    tuning: '-Xms128m -Xmx448m SerialGC',
  },
];

export const PRODUCTION_INCIDENTS: IncidentSpec[] = [
  {
    id: 'mongo-cpu',
    badge: 'Incidencia #1 · Rendimiento',
    title: 'Picos del 41 % de CPU en reposo en MongoDB (t4g.small)',
    symptom:
      'Al inspeccionar el servidor recién desplegado con docker stats sin tráfico activo, blackjack-mongo consumía picos de CPU del 41.12 %.',
    rootCause:
      'El healthcheck ejecutaba mongosh (binario Node.js/V8 pesado) cada 10 segundos: 8.640 arranques diarios erosionando créditos de CPU en una instancia burstable.',
    solution: [
      'Reconfiguración del healthcheck en mongo y mysql a interval: 60s (6× menos ejecuciones en reposo).',
      'Uso de start_interval: 5s durante start_period (20s / 25s) para mantener despliegues rápidos.',
    ],
    result: 'CPU en reposo estabilizada, eliminando el consumo innecesario de créditos de la instancia Graviton2.',
  },
  {
    id: 'swagger-mixed-content',
    badge: 'Incidencia #2 · Seguridad TLS',
    title: 'Mixed Content en Swagger UI tras Amazon CloudFront (http:// vs https://)',
    symptom:
      'Al probar endpoints desde Swagger UI sobre HTTPS, el navegador fallaba con Failed to fetch porque OpenAPI generaba las URLs con esquema http://.',
    rootCause:
      'Causa doble: CloudFront conectaba con Caddy en HTTP :80 sin server.forward-headers-strategy en Spring, y la política inicial AllViewer no reenviaba CloudFront-Forwarded-Proto.',
    solution: [
      'CloudFront: cambio de Origin request policy a AllViewerAndCloudFrontHeaders-2022-06.',
      'Caddyfile: detección de header CloudFront-Forwarded-Proto https y envío de header_up X-Forwarded-Proto https.',
      'Spring Boot: activación de server.forward-headers-strategy=framework en application.properties.',
    ],
    result: 'Swagger UI y toda la especificación OpenAPI resuelven directamente en https:// sin errores de navegador.',
  },
];

export const ROADMAP_ITEMS: RoadmapSpec[] = [
  {
    phase: 'Producto y Cuentas',
    title: 'Módulo account y sistema de apuestas',
    description:
      'Evolucionar el juego hacia sesiones persistentes de usuario manteniendo el mismo Vertical Slicing hexagonal sin acoplar el módulo game.',
    items: [
      'Registro y login ligero con hash BCrypt.',
      'Billetera de fichas persistente y apuestas configurables por mano.',
      'Historial individual de sesiones vinculado a cuenta.',
    ],
  },
  {
    phase: 'Escalabilidad',
    title: 'Patrón Transactional Outbox',
    description:
      'Si el módulo ranking se extrajera a un microservicio independiente, sustituir el evento en memoria por mensajería resiliente.',
    items: [
      'Persistencia atómica de partida + evento outbox en MongoDB.',
      'Publicación asíncrona con entrega at-least-once e idempotencia por gameId.',
    ],
  },
  {
    phase: 'Identidad Web',
    title: 'Dominio propio con certificado dedicado',
    description:
      'El stack ya está preparado tanto para asociar un dominio en CloudFront (ACM) como para activar TLS automático directo en Caddy.',
    items: [
      'Sin cambios en la aplicación ni en las rutas relativas del frontend.',
      'Configuración lista mediante ACM/Caddyfile y CORS_ALLOWED_ORIGINS por variables de entorno, sin tocar código.',
    ],
  },
];
