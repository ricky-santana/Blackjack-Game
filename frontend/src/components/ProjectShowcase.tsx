import { useEffect, useRef, useState } from 'react';
import { blackjackApi } from '../api/blackjackApi';
import {
  API_ENDPOINTS,
  ARCHITECTURE_LAYERS,
  AUTHOR_PROFILE,
  CHAPTERS,
  CI_JOBS,
  CONTAINER_MEMORY_STATS,
  GAME_RULES,
  GITHUB_ACTIONS_URL,
  GITHUB_REPO_URL,
  HERO_KPIS,
  INFRA_NODES,
  JACOCO_HIGHLIGHT_ROWS,
  JACOCO_SUMMARY,
  PITEST_ROWS,
  PRODUCTION_INCIDENTS,
  ROADMAP_ITEMS,
  SAMPLE_IN_PROGRESS_GAME,
  SAMPLE_PROBLEM_DETAIL,
  STACK_ITEMS,
  TEST_STRATEGY_CARDS,
  type ArchitectureLayer,
  type InfraNode,
} from '../data/projectData';
import type { GameResponseDto, HealthProbeResult } from '../types/api';

interface ProjectShowcaseProps {
  lastGame: GameResponseDto | null;
  apiStatus: 'checking' | 'up' | 'down';
  rankingsCount: number;
  onNavigateToTable: () => void;
}

export function ProjectShowcase({
  lastGame,
  apiStatus,
  rankingsCount,
  onNavigateToTable,
}: ProjectShowcaseProps) {
  const [activeChapter, setActiveChapter] = useState<string>(CHAPTERS[0].id);
  const [inspectorTab, setInspectorTab] = useState<'game' | 'problem'>('game');
  const [qualityTab, setQualityTab] = useState<'pitest' | 'jacoco'>('pitest');
  const [selectedLayerId, setSelectedLayerId] = useState<ArchitectureLayer['id']>('domain');
  const [selectedInfraId, setSelectedInfraId] = useState<InfraNode['id']>('cloudfront');
  const [healthProbe, setHealthProbe] = useState<HealthProbeResult | null>(null);
  const [isProbingHealth, setIsProbingHealth] = useState<boolean>(false);
  const chapterNavRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const container = chapterNavRef.current;
    if (!container) return;
    const activePill = container.querySelector<HTMLElement>(
      `[data-chapter-id="${activeChapter}"]`,
    );
    if (!activePill) return;
    const targetLeft =
      activePill.offsetLeft - container.clientWidth / 2 + activePill.clientWidth / 2;
    container.scrollTo({
      left: Math.max(0, targetLeft),
      behavior: 'smooth',
    });
  }, [activeChapter]);

  useEffect(() => {
    const elements = CHAPTERS.map((chapter) => document.getElementById(chapter.id)).filter(
      (el): el is HTMLElement => el !== null,
    );

    if (elements.length === 0 || typeof IntersectionObserver === 'undefined') return;

    const observer = new IntersectionObserver(
      (entries) => {
        const visible = entries
          .filter((entry) => entry.isIntersecting)
          .sort((a, b) => a.boundingClientRect.top - b.boundingClientRect.top);

        if (visible.length > 0) {
          setActiveChapter(visible[0].target.id);
        }
      },
      {
        rootMargin: '-18% 0px -65% 0px',
        threshold: 0.05,
      },
    );

    elements.forEach((el) => observer.observe(el));
    return () => observer.disconnect();
  }, []);

  const scrollToChapter = (id: string) => {
    setActiveChapter(id);
    const el = document.getElementById(id);
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  };

  const handleProbeHealth = async () => {
    if (isProbingHealth) return;
    setIsProbingHealth(true);
    try {
      const result = await blackjackApi.probeHealth();
      setHealthProbe(result);
    } finally {
      setIsProbingHealth(false);
    }
  };

  const selectedLayer =
    ARCHITECTURE_LAYERS.find((layer) => layer.id === selectedLayerId) ?? ARCHITECTURE_LAYERS[0];
  const selectedInfra =
    INFRA_NODES.find((node) => node.id === selectedInfraId) ?? INFRA_NODES[0];

  const inspectedGame = lastGame ?? SAMPLE_IN_PROGRESS_GAME;
  const isShowingLiveGame = lastGame !== null;

  const renderLayerDetail = (layer: ArchitectureLayer, modifierClass: string) => (
    <article className={`surface-card detail-panel ${modifierClass}`} role="tabpanel">
      <span className="tag-badge">{layer.badge}</span>
      <h3 className="detail-panel__title">{layer.title}</h3>
      <p className="detail-panel__summary">{layer.summary}</p>

      <h4 className="detail-panel__subhead">Principios aplicados</h4>
      <ul className="bullet-list">
        {layer.rules.map((rule) => (
          <li key={rule}>{rule}</li>
        ))}
      </ul>

      <h4 className="detail-panel__subhead">Clases clave verificadas en código</h4>
      <div className="chip-cloud">
        {layer.classes.map((cls) => (
          <code key={cls} className="code-chip">
            {cls}
          </code>
        ))}
      </div>
    </article>
  );

  const renderInfraDetail = (node: InfraNode, modifierClass: string) => (
    <div className={`infra-detail ${modifierClass}`} role="tabpanel">
      <div className="infra-detail__head">
        <div>
          <span className="tag-badge">{node.protocol}</span>
          <h3 className="infra-detail__title">{node.title}</h3>
        </div>
        <span className="infra-detail__sub">{node.subtitle}</span>
      </div>
      <p className="surface-card__text">{node.summary}</p>
      <ul className="bullet-list">
        {node.highlights.map((item) => (
          <li key={item}>{item}</li>
        ))}
      </ul>
    </div>
  );

  return (
    <main className="project-page" aria-label="Presentación técnica del proyecto Royal 21">
      <nav className="chapter-bar" aria-label="Navegación por capítulos">
        <div className="chapter-bar__inner" ref={chapterNavRef}>
          {CHAPTERS.map((chapter) => {
            const isActive = activeChapter === chapter.id;
            return (
              <button
                key={chapter.id}
                type="button"
                data-chapter-id={chapter.id}
                className={`chapter-pill ${isActive ? 'chapter-pill--active' : ''}`}
                onClick={() => scrollToChapter(chapter.id)}
                aria-current={isActive ? 'location' : undefined}
              >
                <span className="chapter-pill__num">{chapter.num}</span>
                <span>{chapter.label}</span>
              </button>
            );
          })}
        </div>
      </nav>

      {/* ============================================================
          01 · HERO / RESUMEN EJECUTIVO
         ============================================================ */}
      <section id="sec-resumen" className="project-section project-hero">
        <div className="felt-grain" aria-hidden="true" />
        <div className="project-hero__content">
          <div className="project-hero__meta">
            <span className="project-eyebrow">MAKING OF · INGENIERÍA Y DESPLIEGUE</span>
            <span className="project-live-chip">
              <span
                className={`project-live-chip__dot project-live-chip__dot--${apiStatus}`}
                aria-hidden="true"
              />
              {apiStatus === 'up'
                ? rankingsCount > 0
                  ? `API activa · ${rankingsCount} ${rankingsCount === 1 ? 'jugador' : 'jugadores'} en ranking MySQL`
                  : 'API Spring Boot activa en AWS'
                : apiStatus === 'checking'
                  ? 'Comprobando entorno en vivo...'
                  : 'API sin respuesta'}
            </span>
          </div>

          <h1 className="project-hero__title">
            Royal 21 — Arquitectura, testing y despliegue en producción
          </h1>

          <p className="project-hero__lead">
            Proyecto concebido desde una <strong>API REST en Java 21 con Arquitectura Hexagonal</strong>{' '}
            y llevado hasta producción real: <strong>persistencia políglota</strong>, estrategia de{' '}
            <strong>testing multinivel con pruebas de mutación</strong>, frontend en{' '}
            <strong>React + TypeScript</strong> y entrega continua sobre{' '}
            <strong>AWS ARM64</strong>.
          </p>

          <p className="author-signature">
            <span className="author-signature__dash" aria-hidden="true">
              —
            </span>
            <span>
              Por <strong className="author-signature__name">{AUTHOR_PROFILE.name}</strong>
              <span className="author-signature__sep" aria-hidden="true">
                ·
              </span>
              <span className="author-signature__role">{AUTHOR_PROFILE.role}</span>
            </span>
            {AUTHOR_PROFILE.linkedinUrl && (
              <a
                href={AUTHOR_PROFILE.linkedinUrl}
                target="_blank"
                rel="noreferrer"
                className="inline-gold-link author-signature__link"
              >
                LinkedIn →
              </a>
            )}
          </p>

          <div className="project-hero__actions">
            <a
              href={GITHUB_REPO_URL}
              target="_blank"
              rel="noreferrer"
              className="btn btn--gold btn--lg project-link-btn"
            >
              Ver código en GitHub
            </a>
            <a
              href="/swagger-ui.html"
              target="_blank"
              rel="noreferrer"
              className="btn btn--ghost btn--lg project-link-btn"
            >
              Abrir Swagger UI
            </a>
            <a
              href={GITHUB_ACTIONS_URL}
              target="_blank"
              rel="noreferrer"
              className="btn btn--ghost btn--lg project-link-btn"
            >
              Ver CI/CD (Actions)
            </a>
          </div>

          <div className="kpi-grid">
            {HERO_KPIS.map((kpi) => (
              <article key={kpi.label} className="kpi-card">
                <div className="kpi-card__value">{kpi.value}</div>
                <div className="kpi-card__label">{kpi.label}</div>
                <p className="kpi-card__detail">{kpi.detail}</p>
              </article>
            ))}
          </div>

          <div className="stack-line" aria-label="Stack tecnológico">
            {STACK_ITEMS.map((item, idx) => (
              <span key={item} className="stack-line__item">
                {item}
                {idx < STACK_ITEMS.length - 1 && (
                  <span className="stack-line__sep" aria-hidden="true">
                    ·
                  </span>
                )}
              </span>
            ))}
          </div>
        </div>
      </section>

      {/* ============================================================
          02 · EL JUEGO, REGLAS Y CONTRATO REST
         ============================================================ */}
      <section id="sec-api" className="project-section">
        <header className="section-header">
          <span className="section-header__index" aria-hidden="true">
            02
          </span>
          <div className="section-header__body">
            <span className="section-header__num">DOMINIO Y CONTRATO HTTP</span>
            <h2 className="section-header__title">Reglas de Blackjack, Anti-trampas y API REST</h2>
            <p className="section-header__desc">
              Toda la lógica de partida vive encapsulada en el servidor. El navegador nunca recibe el
              mazo ni la carta oculta del crupier, y los errores siguen el estándar{' '}
              <strong>RFC 9457 (ProblemDetail)</strong>.
            </p>
          </div>
        </header>

        <div className="hairline-grid">
          {GAME_RULES.map((rule) => (
            <article key={rule.title} className="hairline-cell">
              <span className="tag-badge">{rule.tag}</span>
              <h3 className="hairline-cell__title">{rule.title}</h3>
              <p className="surface-card__text">{rule.description}</p>
            </article>
          ))}
        </div>

        <div className="split-grid">
          <article className="surface-card surface-card--flush">
            <div className="surface-card__head">
              <div>
                <span className="mini-eyebrow">5 ENDPOINTS REST · SPRINGDOC OPENAPI 3.2</span>
                <h3 className="surface-card__title">Superficie de la API</h3>
              </div>
              <a
                href="/swagger-ui.html"
                target="_blank"
                rel="noreferrer"
                className="inline-gold-link"
              >
                Probar en Swagger →
              </a>
            </div>

            <div className="endpoint-list">
              {API_ENDPOINTS.map((ep) => (
                <div key={`${ep.method}-${ep.path}`} className="endpoint-row">
                  <div className="endpoint-row__top">
                    <span
                      className={`http-badge http-badge--${ep.method.toLowerCase()}`}
                    >
                      {ep.method}
                    </span>
                    <code className="endpoint-row__path">{ep.path}</code>
                    <span className="endpoint-row__status">HTTP {ep.status}</span>
                  </div>
                  <p className="endpoint-row__summary">{ep.summary}</p>
                </div>
              ))}
            </div>

            <div className="surface-card__foot-note">
              Validación con <code>@Valid</code> + <code>GlobalExceptionHandler</code>: responde{' '}
              <code>400</code> (datos o parámetros inválidos), <code>404</code> (
              <code>NotFoundException</code>) y <code>409</code> (<code>DomainException</code> y
              colisiones de concurrencia <code>@Version</code> / <code>UNIQUE</code>) en formato{' '}
              <code>application/problem+json</code>.
            </div>
          </article>

          <article className="surface-card surface-card--flush inspector-card">
            <div className="surface-card__head">
              <div>
                <span className="mini-eyebrow">INSPECTOR INTERACTIVO EN VIVO</span>
                <h3 className="surface-card__title">Contrato JSON y Anti-trampas</h3>
              </div>
              <div className="seg-tabs" role="tablist" aria-label="Tipo de respuesta JSON">
                <button
                  type="button"
                  role="tab"
                  aria-selected={inspectorTab === 'game'}
                  className={`seg-tab ${inspectorTab === 'game' ? 'seg-tab--active' : ''}`}
                  onClick={() => setInspectorTab('game')}
                >
                  {isShowingLiveGame ? 'Tu partida (vivo)' : 'GameResponseDto'}
                </button>
                <button
                  type="button"
                  role="tab"
                  aria-selected={inspectorTab === 'problem'}
                  className={`seg-tab ${inspectorTab === 'problem' ? 'seg-tab--active' : ''}`}
                  onClick={() => setInspectorTab('problem')}
                >
                  RFC 9457 (409)
                </button>
              </div>
            </div>

            <div className="inspector-body">
              <div className="inspector-meta">
                {inspectorTab === 'game' ? (
                  isShowingLiveGame ? (
                    <span className="live-tag live-tag--real">
                      ● Payload real de tu sesión ({inspectedGame.status})
                    </span>
                  ) : (
                    <span className="live-tag live-tag--sample">
                      Ejemplo IN_PROGRESS ·{' '}
                      <button
                        type="button"
                        className="inline-text-btn"
                        onClick={onNavigateToTable}
                      >
                        reparte una mano para inspeccionarla en vivo
                      </button>
                    </span>
                  )
                ) : (
                  <span className="live-tag live-tag--error">
                    application/problem+json · InvalidActionException
                  </span>
                )}
              </div>

              <pre className="code-block">
                <code>
                  {JSON.stringify(
                    inspectorTab === 'game' ? inspectedGame : SAMPLE_PROBLEM_DETAIL,
                    null,
                    2,
                  )}
                </code>
              </pre>

              {inspectorTab === 'game' && (
                <p className="inspector-callout">
                  {inspectedGame.status === 'IN_PROGRESS' ? (
                    <>
                      Observa <code>dealerHand.hiddenCardsCount: {inspectedGame.dealerHand.hiddenCardsCount}</code> y
                      la ausencia total de campo <code>deck</code>: incluso abriendo DevTools es
                      imposible ver la carta tapada o predecir la siguiente carta.
                    </>
                  ) : (
                    <>
                      Al finalizar la mano (<code>FINISHED</code>), el dominio destapa las cartas
                      del crupier (<code>hiddenCardsCount: 0</code>), pero el mazo restante (
                      <code>deck</code>) jamás viaja en la respuesta HTTP.
                    </>
                  )}
                </p>
              )}

              <div className="health-probe">
                <div className="health-probe__top">
                  <div>
                    <div className="health-probe__title">Comprobación real de Spring Actuator</div>
                    <div className="health-probe__sub">
                      Lanza un <code>GET /actuator/health</code> contra el servidor actual
                    </div>
                  </div>
                  <button
                    type="button"
                    className="btn btn--outline"
                    onClick={() => void handleProbeHealth()}
                    disabled={isProbingHealth}
                  >
                    {isProbingHealth ? 'Consultando...' : 'Probar /actuator/health'}
                  </button>
                </div>

                {healthProbe && (
                  <div
                    className={`health-probe__result ${healthProbe.ok ? 'health-probe__result--ok' : 'health-probe__result--fail'}`}
                    aria-live="polite"
                  >
                    <div className="health-probe__stats">
                      <span>HTTP {healthProbe.httpStatus || 'ERR'}</span>
                      <span>{healthProbe.latencyMs} ms</span>
                      <span>{healthProbe.ok ? 'UP' : 'ERROR'}</span>
                    </div>
                    <code className="health-probe__json">
                      {healthProbe.payload
                        ? JSON.stringify(healthProbe.payload)
                        : healthProbe.error}
                    </code>
                  </div>
                )}
              </div>
            </div>
          </article>
        </div>
      </section>

      {/* ============================================================
          03 · DISEÑO BACKEND: HEXAGONAL + DDD + PERSISTENCIA POLÍGLOTA
         ============================================================ */}
      <section id="sec-arquitectura" className="project-section project-section--framed">
        <header className="section-header">
          <span className="section-header__index" aria-hidden="true">
            03
          </span>
          <div className="section-header__body">
            <span className="section-header__num">DISEÑO BACKEND</span>
            <h2 className="section-header__title">
              Arquitectura Hexagonal, Vertical Slicing y Persistencia Políglota
            </h2>
            <p className="section-header__desc">
              Haz clic en cada capa para inspeccionar sus responsabilidades, sus reglas de aislamiento
              y las clases reales del repositorio.
            </p>
          </div>
        </header>

        <div className="explorer-grid">
          <div className="layer-selector" role="tablist" aria-label="Capas de la arquitectura">
            {ARCHITECTURE_LAYERS.map((layer, index) => {
              const isSelected = layer.id === selectedLayer.id;
              return (
                <div key={layer.id} className="layer-item">
                  <button
                    type="button"
                    role="tab"
                    aria-selected={isSelected}
                    className={`layer-node ${isSelected ? 'layer-node--active' : ''}`}
                    onClick={() => setSelectedLayerId(layer.id)}
                  >
                    <div className="layer-node__head">
                      <span className="layer-node__index">0{index + 1}</span>
                      <span className="layer-node__title">{layer.shortTitle}</span>
                      <span className="layer-node__cue layer-node__cue--desktop" aria-hidden="true">
                        {isSelected ? '→' : '›'}
                      </span>
                      <span className="layer-node__cue layer-node__cue--mobile" aria-hidden="true">
                        {isSelected ? '↓' : '›'}
                      </span>
                    </div>
                    <div className="layer-node__tagline">{layer.tagline}</div>
                  </button>
                  {isSelected && renderLayerDetail(layer, 'detail-panel--mobile')}
                </div>
              );
            })}
          </div>

          {renderLayerDetail(selectedLayer, 'detail-panel--desktop')}
        </div>

        <div className="split-grid">
          <article className="surface-card">
            <span className="tag-badge">PERSISTENCIA POLÍGLOTA</span>
            <h3 className="surface-card__title">MongoDB 7.0 + MySQL 8.4 + Flyway + Caffeine</h3>
            <p className="surface-card__text">
              Elección deliberada para aplicar cada motor a su patrón óptimo de acceso y resolver en
              la práctica la coordinación entre NoSQL y SQL:
            </p>
            <div className="polyglot-pair">
              <div className="polyglot-box">
                <div className="polyglot-box__name">MongoDB 7.0 · Colección games</div>
                <p className="surface-card__text">
                  Guarda el agregado completo <code>GameDocument</code> (jugador, crupier, mazo y
                  estado) en una sola operación sin joins, con <code>@Version</code> para bloqueo
                  optimista ante peticiones simultáneas.
                </p>
              </div>
              <div className="polyglot-box">
                <div className="polyglot-box__name">MySQL 8.4 · Tabla player_rankings</div>
                <p className="surface-card__text">
                  Mantiene acumulados relacionales versionados con <strong>Flyway</strong> (
                  <code>V1__create_ranking_table.sql</code>), ordenados por{' '}
                  <code>wins DESC, games_played ASC</code> y cacheados en memoria con{' '}
                  <strong>Caffeine</strong> (<code>120m</code>, <code>max 1500</code>) para absorber
                  lecturas repetidas de <code>GET /ranking</code> sin golpear MySQL, invalidando al
                  instante con <code>@CacheEvict</code> tras cada partida.
                </p>
              </div>
            </div>
          </article>

          <article className="surface-card">
            <span className="tag-badge">CONSISTENCIA ENTRE SLICES</span>
            <h3 className="surface-card__title">
              Eventos Post-Save (Dual Write) y ruta hacia Outbox
            </h3>
            <p className="surface-card__text">
              Los módulos <code>game</code> y <code>ranking</code> están desacoplados: al terminar
              una partida, el caso de uso persiste primero en MongoDB y solo tras confirmar el{' '}
              <code>save()</code> publica <code>GameFinishedEvent</code>. En infraestructura,{' '}
              <code>GameFinishedRankingListener</code> traduce el resultado e invoca{' '}
              <code>RecordResultUseCase</code> sobre MySQL.
            </p>
            <p className="surface-card__text">
              <strong>Trade-off explícito:</strong> al escribir en dos motores distintos sin 2PC,
              un fallo inmediato tras MongoDB podría dejar el ranking desfasado. Es un compromiso
              asumido en monolito modular, documentado con una evolución limpia al patrón{' '}
              <strong>Transactional Outbox</strong> si el sistema pasara a microservicios.
            </p>
          </article>
        </div>
      </section>

      {/* ============================================================
          04 · TEST STRATEGY
         ============================================================ */}
      <section id="sec-calidad" className="project-section">
        <header className="section-header">
          <span className="section-header__index" aria-hidden="true">
            04
          </span>
          <div className="section-header__body">
            <span className="section-header__num">VERIFICACIÓN Y CALIDAD</span>
            <h2 className="section-header__title">
              Test Strategy — 5 Niveles de Verificación
            </h2>
            <p className="section-header__desc">
              Un 90 % de cobertura de líneas solo confirma qué código se ejecuta, no si los tests
              detectarían un bug real. Por eso combinamos <strong>tests unitarios deterministas</strong>
              , <strong>capa web y adaptadores</strong>, <strong>tests de arquitectura</strong>,{' '}
              <strong>integración End-to-End</strong> con contenedores reales y{' '}
              <strong>tests de mutación (96 %)</strong> sobre el núcleo.
            </p>
          </div>
        </header>

        <div className="card-grid card-grid--4">
          {TEST_STRATEGY_CARDS.map((card) => (
            <article key={card.title} className="surface-card strategy-card">
              <span className="tag-badge">{card.tag}</span>
              <h3 className="surface-card__title">{card.title}</h3>
              <p className="surface-card__text">{card.description}</p>
              <div className="strategy-card__tech" aria-label={`Tecnologías de ${card.tag}`}>
                {card.technologies.map((tech) => (
                  <code key={tech} className="tech-chip">
                    {tech}
                  </code>
                ))}
              </div>
            </article>
          ))}
        </div>

        <article className="surface-card surface-card--flush">
          <div className="surface-card__head">
            <div>
              <span className="mini-eyebrow">
                {qualityTab === 'pitest'
                  ? 'REPORTE REAL DE PITEST · NÚCLEO HEXAGONAL (DOMAIN + APPLICATION)'
                  : 'REPORTE REAL DE JACOCO 0.8.13 · PROYECTO COMPLETO (60 CLASES)'}
              </span>
              <h3 className="surface-card__title">
                {qualityTab === 'pitest'
                  ? 'Mutation Coverage: 96 % (180/188) · Test Strength: 98 % (180/183)'
                  : 'Instrucciones: 98 % · Ramas: 91 % · Líneas: 97.7 % (672/688)'}
              </h3>
            </div>
            <div className="report-head-controls">
              <div className="seg-tabs" role="tablist" aria-label="Reporte de verificación">
                <button
                  type="button"
                  role="tab"
                  aria-selected={qualityTab === 'pitest'}
                  className={`seg-tab ${qualityTab === 'pitest' ? 'seg-tab--active' : ''}`}
                  onClick={() => setQualityTab('pitest')}
                >
                  PITest (96 %)
                </button>
                <button
                  type="button"
                  role="tab"
                  aria-selected={qualityTab === 'jacoco'}
                  className={`seg-tab ${qualityTab === 'jacoco' ? 'seg-tab--active' : ''}`}
                  onClick={() => setQualityTab('jacoco')}
                >
                  JaCoCo (98 %)
                </button>
              </div>
              <span className="verified-badge">
                {qualityTab === 'pitest' ? 'Gate CI: ≥ 85 %' : 'Gate CI: ≥ 90 %'}
              </span>
            </div>
          </div>

          {qualityTab === 'pitest' ? (
            <>
              <div className="table-scroll">
                <table className="metrics-table">
                  <thead>
                    <tr>
                      <th>Paquete</th>
                      <th className="num-col">Clases</th>
                      <th className="num-col">Líneas</th>
                      <th>Mutation Coverage</th>
                      <th className="num-col">Test Strength</th>
                    </tr>
                  </thead>
                  <tbody>
                    {PITEST_ROWS.map((row) => (
                      <tr key={row.pkg}>
                        <td>
                          <code className="pkg-code">{row.pkg}</code>
                        </td>
                        <td className="num-col">{row.classes}</td>
                        <td className="num-col">
                          {row.linePct}% <span className="muted-ratio">({row.lineRatio})</span>
                        </td>
                        <td>
                          <div className="metric-bar-cell">
                            <div className="metric-bar">
                              <div
                                className="metric-bar__fill"
                                style={{ width: `${row.mutationPct}%` }}
                              />
                            </div>
                            <span className="metric-bar__label">
                              <strong>{row.mutationPct}%</strong>{' '}
                              <span className="muted-ratio">({row.mutationRatio})</span>
                            </span>
                          </div>
                        </td>
                        <td className="num-col">
                          {row.strengthPct}%{' '}
                          <span className="muted-ratio">({row.strengthRatio})</span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                  <tfoot>
                    <tr>
                      <td>
                        <strong>Total núcleo (domain + application)</strong>
                      </td>
                      <td className="num-col">
                        <strong>19</strong>
                      </td>
                      <td className="num-col">
                        <strong>99%</strong> <span className="muted-ratio">(342/345)</span>
                      </td>
                      <td>
                        <div className="metric-bar-cell">
                          <div className="metric-bar">
                            <div
                              className="metric-bar__fill metric-bar__fill--gold"
                              style={{ width: '96%' }}
                            />
                          </div>
                          <span className="metric-bar__label">
                            <strong>96%</strong> <span className="muted-ratio">(180/188)</span>
                          </span>
                        </div>
                      </td>
                      <td className="num-col">
                        <strong>98%</strong> <span className="muted-ratio">(180/183)</span>
                      </td>
                    </tr>
                  </tfoot>
                </table>
              </div>

              <div className="surface-card__foot-note">
                <strong>100 % Mutation Coverage</strong> en el agregado raíz <code>Game</code>{' '}
                (52/52), <code>PlayerRanking</code> (29/29), <code>Deck</code> (10/10),{' '}
                <code>Player/PlayerNickName</code> (14/14) y el 100 % de los casos de uso de{' '}
                <code>game</code> y <code>ranking</code>.
              </div>
            </>
          ) : (
            <>
              <div className="jacoco-summary-strip">
                {JACOCO_SUMMARY.map((item) => (
                  <div key={item.label} className="jacoco-stat">
                    <span className="jacoco-stat__value">{item.value}</span>
                    <span className="jacoco-stat__label">{item.label}</span>
                    <span className="jacoco-stat__detail">{item.detail}</span>
                  </div>
                ))}
              </div>

              <div className="table-scroll">
                <table className="metrics-table">
                  <thead>
                    <tr>
                      <th>Paquetes principales</th>
                      <th className="num-col">Clases</th>
                      <th>Instrucciones</th>
                      <th className="num-col">Ramas</th>
                      <th className="num-col">Líneas</th>
                    </tr>
                  </thead>
                  <tbody>
                    {JACOCO_HIGHLIGHT_ROWS.map((row) => (
                      <tr key={row.pkg}>
                        <td>
                          <code className="pkg-code">{row.pkg}</code>
                        </td>
                        <td className="num-col">{row.classes}</td>
                        <td>
                          <div className="metric-bar-cell">
                            <div className="metric-bar">
                              <div
                                className="metric-bar__fill"
                                style={{ width: `${row.instPct}%` }}
                              />
                            </div>
                            <span className="metric-bar__label">
                              <strong>{row.instPct}%</strong>
                            </span>
                          </div>
                        </td>
                        <td className="num-col">{row.branchText}</td>
                        <td className="num-col">
                          <span className="muted-ratio">{row.linesText}</span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                  <tfoot>
                    <tr>
                      <td>
                        <strong>Total proyecto (todos los paquetes)</strong>
                      </td>
                      <td className="num-col">
                        <strong>60</strong>
                      </td>
                      <td>
                        <div className="metric-bar-cell">
                          <div className="metric-bar">
                            <div
                              className="metric-bar__fill metric-bar__fill--gold"
                              style={{ width: '98%' }}
                            />
                          </div>
                          <span className="metric-bar__label">
                            <strong>98%</strong> <span className="muted-ratio">(2.678/2.731)</span>
                          </span>
                        </div>
                      </td>
                      <td className="num-col">
                        <strong>91%</strong>
                      </td>
                      <td className="num-col">
                        <strong>97.7%</strong> <span className="muted-ratio">(672/688)</span>
                      </td>
                    </tr>
                  </tfoot>
                </table>
              </div>

              <div className="surface-card__foot-note">
                El resto de paquetes (<code>mapper</code>, <code>config</code>, <code>event</code>,{' '}
                <code>dto</code>, <code>exception</code> y casos de uso de <code>ranking</code>)
                alcanzan el <strong>100 %</strong> de cobertura de instrucciones y líneas. Reporte
                generado por <code>JaCoCo 0.8.13</code> y subido como artefacto en cada ejecución de
                CI.
              </div>
            </>
          )}
        </article>

        <div className="observability-strip">
          <div className="observability-strip__content">
            <span className="tag-badge">OBSERVABILIDAD NIVEL 3</span>
            <p className="surface-card__text">
              Reside exclusivamente en infraestructura sin contaminar el dominio: logs estructurados{' '}
              <code>clave=valor</code> correlacionados por <code>gameId</code> (sin exponer jamás
              cartas ocultas ni el mazo) y contador de negocio{' '}
              <code>blackjack.games.finished</code> etiquetado por <code>result</code>.
            </p>
          </div>
          <div className="observability-strip__tech">
            <code className="tech-chip">SLF4J</code>
            <code className="tech-chip">Micrometer</code>
            <code className="tech-chip">Spring Actuator</code>
          </div>
        </div>
      </section>

      {/* ============================================================
          05 · FRONTEND Y EXPERIENCIA DE USUARIO
         ============================================================ */}
      <section id="sec-frontend" className="project-section">
        <header className="section-header">
          <span className="section-header__index" aria-hidden="true">
            05
          </span>
          <div className="section-header__body">
            <span className="section-header__num">INTERFAZ WEB</span>
            <h2 className="section-header__title">
              React 19, TypeScript Estricto y Servicio Same-Origin tras Caddy
            </h2>
            <p className="section-header__desc">
              Aunque el núcleo del proyecto es el backend Java/Spring, construí esta interfaz con
              apoyo de IA como acelerador, dirigiendo cada decisión de diseño, el contrato tipado 1:1
              contra los DTOs del servidor, la seguridad CORS y el servicio same-origin tras Caddy.
            </p>
          </div>
        </header>

        <div className="hairline-grid">
          <article className="hairline-cell">
            <span className="tag-badge">TIPADO 1:1</span>
            <h3 className="hairline-cell__title">React 19 + TS 5 strict</h3>
            <p className="surface-card__text">
              Sin Redux ni librerías pesadas de routing: interfaces TypeScript alineadas campo a
              campo con <code>GameResponseDto</code>, <code>PlayerRankingResponseDto</code> y{' '}
              <code>ProblemDetail</code>.
            </p>
          </article>

          <article className="hairline-cell">
            <span className="tag-badge">UX DE MESA</span>
            <h3 className="hairline-cell__title">Cartas SVG y recuperación</h3>
            <p className="surface-card__text">
              Baraja vectorial SVG, atajos de teclado (<code>H</code>, <code>S</code>,{' '}
              <code>Enter</code>), soporte <code>prefers-reduced-motion</code> y reanudación
              automática de partida al recargar vía <code>localStorage</code>.
            </p>
          </article>

          <article className="hairline-cell">
            <span className="tag-badge">CADDY 2 SPA</span>
            <h3 className="hairline-cell__title">Mismo origen y caché</h3>
            <p className="surface-card__text">
              Compresión <code>zstd</code>/<code>gzip</code>, caché inmutable de 1 año en{' '}
              <code>/assets/*</code>, <code>no-cache</code> en <code>/index.html</code> y{' '}
              <code>try_files</code> para que <code>/making-of</code> funcione en recarga directa.
            </p>
          </article>

          <article className="hairline-cell">
            <span className="tag-badge">CORS ESTRICTO</span>
            <h3 className="hairline-cell__title">Producción cerrada + Proxy Vite</h3>
            <p className="surface-card__text">
              Producción restringe <code>CORS_ALLOWED_ORIGINS</code> exclusivamente al dominio HTTPS
              de CloudFront (sin <code>*</code> ni <code>localhost</code>); en local,{' '}
              <code>vite.config.ts</code> reescribe <code>Origin</code> para desarrollar sin relajar
              la seguridad real.
            </p>
          </article>
        </div>
      </section>

      {/* ============================================================
          06 · INFRAESTRUCTURA AWS, CI/CD, RAM REAL E INCIDENCIAS
         ============================================================ */}
      <section id="sec-aws" className="project-section project-section--framed">
        <header className="section-header">
          <span className="section-header__index" aria-hidden="true">
            06
          </span>
          <div className="section-header__body">
            <span className="section-header__num">INFRAESTRUCTURA Y CI/CD</span>
            <h2 className="section-header__title">
              AWS ARM64, Pipeline en 4 Jobs e Incidencias en Producción
            </h2>
            <p className="section-header__desc">
              Despliegue real en una única instancia EC2. Pulsa cada nodo para ver cómo viaja una
              petición desde el navegador hasta MongoDB y MySQL.
            </p>
          </div>
        </header>

        {/* Interactive Production Topology */}
        <div className="surface-card">
          <div className="topology-header">
            <span className="mini-eyebrow">TOPOLOGÍA EN PRODUCCIÓN</span>
            <span className="topology-region">AWS eu-north-1 (Estocolmo) · EC2 t4g.small ARM64</span>
          </div>

          <div className="infra-flow" role="tablist" aria-label="Nodos de infraestructura">
            {INFRA_NODES.map((node, idx) => {
              const isSelected = node.id === selectedInfra.id;
              return (
                <div key={node.id} className="infra-flow__item">
                  <button
                    type="button"
                    role="tab"
                    aria-selected={isSelected}
                    className={`infra-node ${isSelected ? 'infra-node--active' : ''}`}
                    onClick={() => setSelectedInfraId(node.id)}
                  >
                    <div className="infra-node__head">
                      <span className="infra-node__step">{node.step}</span>
                      <span className="infra-node__cue" aria-hidden="true">
                        {isSelected ? '↓' : '›'}
                      </span>
                    </div>
                    <span className="infra-node__title">{node.title}</span>
                    <span className="infra-node__sub">{node.subtitle}</span>
                    <span className="infra-node__proto">{node.protocol}</span>
                  </button>
                  {isSelected && renderInfraDetail(node, 'infra-detail--mobile')}
                  {idx < INFRA_NODES.length - 1 && (
                    <span className="infra-arrow" aria-hidden="true">
                      →
                    </span>
                  )}
                </div>
              );
            })}
          </div>

          {renderInfraDetail(selectedInfra, 'infra-detail--desktop')}
        </div>

        {/* 4-Job CI/CD Pipeline */}
        <article className="surface-card">
          <div className="surface-card__head surface-card__head--inline">
            <div>
              <span className="mini-eyebrow">GITHUB ACTIONS · .github/workflows/ci.yml</span>
              <h3 className="surface-card__title">
                Pipeline CI/CD en 4 Jobs (la EC2 nunca compila código)
              </h3>
            </div>
            <div className="pipeline-head-meta">
              <span className="verified-badge">
                Validado en main · 2m 16s · 3 artefactos
              </span>
              <a
                href={GITHUB_ACTIONS_URL}
                target="_blank"
                rel="noreferrer"
                className="inline-gold-link"
              >
                Ver ejecuciones en Actions →
              </a>
            </div>
          </div>

          <div className="pipeline-grid">
            {CI_JOBS.map((job) => (
              <div key={job.id} className="pipeline-card">
                <div className="pipeline-card__top">
                  <span className="pipeline-card__step">{job.step}</span>
                  <span className="pipeline-card__duration">{job.duration}</span>
                </div>
                <div className="pipeline-card__name">{job.name}</div>
                <div className="pipeline-card__meta">
                  <span className="pipeline-card__runner">{job.runner}</span>
                  <span className="pipeline-card__trigger">{job.trigger}</span>
                </div>
                <ul className="pipeline-card__list">
                  {job.details.map((line) => (
                    <li key={line}>{line}</li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        </article>

        {/* Real Production RAM + Resolved Incidents */}
        <div className="split-grid">
          <article className="surface-card">
            <span className="tag-badge">MÉTRICAS REALES · DOCKER STATS</span>
            <h3 className="surface-card__title">Consumo de RAM afinado en 2 GiB (t4g.small)</h3>
            <p className="surface-card__text">
              Los 4 contenedores operan con holgura en los <code>1.8 GiB</code> útiles de RAM. Como
              Ubuntu en EC2 trae <code>0 B</code> de swap por defecto, se aprovisionó manualmente{' '}
              <code>/swapfile</code> de <code>2.0 GiB</code> (<code>/etc/fstab</code>) con{' '}
              <code>vm.swappiness=10</code> como colchón anti-OOM en despliegues sin penalizar disco
              en reposo, junto a alerta AWS Budgets (<code>$10/mes</code>).
            </p>

            <div className="ram-list">
              {CONTAINER_MEMORY_STATS.map((stat) => (
                <div key={stat.name} className="ram-row">
                  <div className="ram-row__top">
                    <div>
                      <code className="ram-row__name">{stat.name}</code>
                      <span className="ram-row__role"> · {stat.role}</span>
                    </div>
                    <span className="ram-row__values">
                      <strong>{stat.usedMiB.toFixed(1)} MiB</strong> / {stat.limitMiB} MiB
                    </span>
                  </div>
                  <div className="metric-bar metric-bar--tall">
                    <div
                      className={`metric-bar__fill ${stat.pct > 60 ? 'metric-bar__fill--gold' : ''}`}
                      style={{ width: `${stat.pct}%` }}
                    />
                  </div>
                  <div className="ram-row__foot">
                    <span>{stat.tuning}</span>
                    <span>{stat.pct.toFixed(1)} % del límite</span>
                  </div>
                </div>
              ))}
            </div>

            <div className="host-summary-strip">
              <span>Contenedores: <strong>~870 MiB</strong></span>
              <span>Host total (SO + Docker): <strong>1.3 GiB</strong> / 1.8 GiB</span>
              <span>Swap: <strong>93 MiB</strong> / 2.0 GiB</span>
            </div>
          </article>

          <article className="surface-card">
            <span className="tag-badge">APRENDIZAJE EN PRODUCCIÓN</span>
            <h3 className="surface-card__title">2 Incidencias Reales Detectadas y Resueltas</h3>

            <div className="incident-stack">
              {PRODUCTION_INCIDENTS.map((inc) => (
                <div key={inc.id} className="incident-card">
                  <span className="incident-card__badge">{inc.badge}</span>
                  <h4 className="incident-card__title">{inc.title}</h4>
                  <p className="incident-card__line">
                    <strong>Síntoma:</strong> {inc.symptom}
                  </p>
                  <p className="incident-card__line">
                    <strong>Causa raíz:</strong> {inc.rootCause}
                  </p>
                  <ul className="incident-card__sol">
                    {inc.solution.map((step) => (
                      <li key={step}>{step}</li>
                    ))}
                  </ul>
                  <p className="incident-card__result">✓ {inc.result}</p>
                </div>
              ))}
            </div>
          </article>
        </div>
      </section>

      {/* ============================================================
          07 · ROADMAP (FASE 5) + CTA FINAL
         ============================================================ */}
      <section id="sec-roadmap" className="project-section">
        <header className="section-header">
          <span className="section-header__index" aria-hidden="true">
            07
          </span>
          <div className="section-header__body">
            <span className="section-header__num">PRÓXIMOS PASOS</span>
            <h2 className="section-header__title">Evolución prevista</h2>
            <p className="section-header__desc">
              Líneas de trabajo abiertas sobre la arquitectura actual.
            </p>
          </div>
        </header>

        <div className="card-grid card-grid--3">
          {ROADMAP_ITEMS.map((item) => (
            <article key={item.title} className="surface-card">
              <span className="tag-badge">{item.phase}</span>
              <h3 className="surface-card__title">{item.title}</h3>
              <p className="surface-card__text">{item.description}</p>
              <ul className="bullet-list bullet-list--compact">
                {item.items.map((bullet) => (
                  <li key={bullet}>{bullet}</li>
                ))}
              </ul>
            </article>
          ))}
        </div>

        <div className="closing-cta">
          <div className="felt-grain" aria-hidden="true" />
          <div className="closing-cta__content">
            <h2 className="closing-cta__title">Pruébalo contra el servidor en AWS</h2>
            <p className="closing-cta__desc">
              Cada jugada persiste en MongoDB 7.0, dispara eventos de dominio hacia MySQL 8.4 +
              Caffeine y puedes volver aquí en cualquier momento para inspeccionar su JSON real.
            </p>
            <div className="project-hero__actions">
              <button type="button" className="btn btn--gold btn--lg" onClick={onNavigateToTable}>
                <span>♠ Volver a la Mesa</span>
              </button>
              <a
                href="/swagger-ui.html"
                target="_blank"
                rel="noreferrer"
                className="btn btn--ghost btn--lg project-link-btn"
              >
                Swagger UI
              </a>
              <a
                href={GITHUB_REPO_URL}
                target="_blank"
                rel="noreferrer"
                className="btn btn--ghost btn--lg project-link-btn"
              >
                GitHub
              </a>
              <a
                href={GITHUB_ACTIONS_URL}
                target="_blank"
                rel="noreferrer"
                className="btn btn--ghost btn--lg project-link-btn"
              >
                CI/CD Actions
              </a>
              {AUTHOR_PROFILE.linkedinUrl && (
                <a
                  href={AUTHOR_PROFILE.linkedinUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="btn btn--ghost btn--lg project-link-btn"
                >
                  LinkedIn
                </a>
              )}
            </div>
            <p className="closing-cta__author">
              Desarrollado por <strong>{AUTHOR_PROFILE.name}</strong> · {AUTHOR_PROFILE.role}
            </p>
          </div>
        </div>
      </section>
    </main>
  );
}
