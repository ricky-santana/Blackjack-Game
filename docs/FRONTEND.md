# 🃏 Frontend Web (React + TypeScript + Vite)

[← Volver al README principal](../README.md) · [Reglas y API](./GAME_RULES_AND_API.md) · [Arquitectura](./ARCHITECTURE.md) · [Testing y Observabilidad](./TESTING_AND_OBSERVABILITY.md) · [Despliegue AWS y CI/CD](./DEPLOYMENT_AND_CICD.md)

El frontend (`frontend/`) es una SPA ligera y responsiva diseñada con estética de mesa de casino oscura/esmeralda, conectada en el **mismo origen** a la API Spring Boot sin añadir complejidad de infraestructura ni fricción de CORS.

> **Enfoque de desarrollo:** aunque el foco principal del proyecto es el backend en Java/Spring, esta interfaz se construyó con apoyo de IA como acelerador bajo dirección y validación técnica propia, definiendo el contrato tipado 1:1 frente a los DTOs del servidor, el manejo de errores RFC 9457, la seguridad CORS y el servicio *same-origin* tras Caddy.

---

## 1. Stack y Estructura de Carpetas

* **Stack:** **React 19** + **TypeScript 5 (modo `strict`)** + **Vite 6** + CSS moderno sin dependencias pesadas de UI ni librerías externas de routing.
* **Bundle de producción:** ~`89 kB` JS + ~`8 kB` CSS comprimidos en gzip (~`97 kB` totales, incluyendo la mesa completa y el *Making of* interactivo).

```text
frontend/
├── index.html                        # Metadatos, favicon SVG y tipografías (Playfair Display + Plus Jakarta Sans)
├── vite.config.ts                    # Proxy de desarrollo hacia la API (rewriting Origin)
├── package.json                      # Scripts: dev, build (tsc -b && vite build), typecheck, preview
├── public/
│   └── favicon.svg                   # Icono vectorial de pica dorada
└── src/
    ├── main.tsx                      # Punto de entrada React 19 StrictMode
    ├── App.tsx                       # Navegación SPA (Jugar | Making of), estado de mesa, sesión y atajos de teclado
    ├── types/
    │   └── api.ts                    # Tipos TypeScript 1:1 con DTOs Java, ProblemDetail (RFC 9457) y HealthProbeResult
    ├── api/
    │   └── blackjackApi.ts           # Cliente fetch tipado con rutas relativas, errores RFC 9457 y probe /actuator/health
    ├── data/
    │   └── projectData.ts            # Datos tipados verificados del Making of (arquitectura, PITest, AWS, RAM e incidencias)
    ├── components/
    │   ├── PlayingCard.tsx           # Cartas vectoriales SVG (palos nítidos + reverso de lujo para cartas ocultas)
    │   ├── TableView.tsx             # Mesa de fieltro esmeralda, zona crupier/jugador, reglas S17 y botones
    │   ├── ResultBanner.tsx          # Banner de resolución (Blackjack Natural, Victoria, Derrota, Push)
    │   ├── RankingPanel.tsx          # Clasificación en vivo (rail fijo en escritorio, cajón deslizable en móvil)
    │   └── ProjectShowcase.tsx       # Vista interactiva Making of (/making-of) con 7 capítulos, inspector JSON y diagramas
    └── styles/
        └── index.css                 # Sistema de diseño casino, estilos del Making of, animaciones y breakpoints
```

---

## 2. Funcionalidades y Decisiones de UX

1. **Tipado estricto 1:1 con el backend Java:** `src/types/api.ts` refleja exactamente `GameResponseDto`, `PlayerHandResponseDto`, `DealerHandResponseDto`, `CardResponseDto`, `PlayerRankingResponseDto` y `ProblemDetail`. El compilador (`tsc -b`) valida el contrato en cada build de CI.
2. **Visualización real de la regla anti-trampas:** el componente `TableView` renderiza tantas cartas boca abajo (`FaceDownCard`) como indique `dealerHand.hiddenCardsCount` del servidor y muestra `+ ?` junto a `visibleScore` hasta que el backend transiciona a `FINISHED`.
3. **Recuperación de partida al recargar (`F5`):** el apodo (`blackjack.playerNickName`) y el `gameId` activo (`blackjack.activeGameId`) se guardan en `localStorage`. Al abrir o recargar la página, se llama a `GET /games/{id}` para reanudar exactamente donde quedó la mano (limpiando automáticamente IDs caducados ante `404`).
4. **Prevención de doble clic y atajos de teclado:** los botones **Pedir carta (`H`)**, **Plantarse (`S`)** y **Jugar otra mano (`Enter`)** se bloquean mientras hay una petición en vuelo, evitando conflictos innecesarios de `@Version` en MongoDB.
5. **Clasificación en vivo:** se refresca automáticamente al cerrar cada mano, destaca al jugador activo (`Tú`), muestra barra de `% winRate` y resumen `V · E · D`.
6. **Gestión limpia de errores RFC 9457 (`ProblemDetail`):** `blackjackApi.ts` interpreta `application/problem+json` (incluyendo el mapa `errors` de validaciones `@Valid`) y muestra avisos claros en un banner descartable.
7. **Indicador de salud en vivo:** consulta `GET /actuator/health` al iniciar para reflejar el estado real de la API en la barra superior, junto a un acceso directo a `/swagger-ui.html`.
8. **Navegación SPA (`Jugar` | `Making of`) y vista interactiva `/making-of`:** alterna entre la mesa de Blackjack (`/`) y la presentación técnica (`/making-of`, aceptando también `/proyecto` por compatibilidad) mediante History API (`pushState`/`popstate`) sin añadir librerías de routing, desactivando los atajos de teclado de juego fuera de la mesa. El *Making of* incluye barra fija de 7 capítulos con auto-centrado horizontal en móvil, inspector JSON en vivo de la partida actual, comprobación real de `/actuator/health` con latencia, acceso directo a GitHub Actions y diagramas interactivos de la arquitectura hexagonal y de la topología AWS adaptados a acordeón inline en pantallas pequeñas.

---

## 3. Integración en el Mismo Origen con Caddy y Proxy de Desarrollo

### En producción (mismo origen tras CloudFront + Caddy)
* El cliente `blackjackApi.ts` utiliza **rutas relativas** (`/games`, `/ranking`, `/actuator/health`), sin URLs hardcodeadas.
* **Caddy** sirve `/srv/frontend` (montado en solo lectura desde `./frontend/dist`) con:
  * Compresión **`zstd` y `gzip`**.
  * Caché inmutable de 1 año en `/assets/*` (los archivos con hash de Vite) y `Cache-Control: no-cache` en `/index.html` para propagar nuevos despliegues al instante.
  * *Fallback* SPA (`try_files {path} /index.html`) para cualquier ruta no-API, permitiendo abrir o recargar directamente `/making-of` sin errores `404`.
* Al convivir frontend y backend bajo `https://d20cenhi1qaasn.cloudfront.net`, las llamadas son *same-origin* y no requieren abrir CORS a dominios externos.

### En desarrollo local (`vite.config.ts`)
* `vite.config.ts` define un proxy para `/games`, `/ranking`, `/actuator`, `/swagger-ui` y `/v3` hacia `VITE_API_TARGET` (con valor por defecto hacia la instancia desplegada para probar el front sin arrancar Docker, o hacia `http://localhost:8080` cuando se trabaja contra el backend local).
* **Detalle de seguridad CORS en el proxy:** en peticiones `POST`, el navegador incluye `Origin: http://localhost:5173`. Para evitar que el backend de producción devuelva `403 Invalid CORS request` **sin relajar `CORS_ALLOWED_ORIGINS` en producción**, el proxy de Vite reescribe la cabecera `Origin` hacia `apiTarget` durante desarrollo local.

### Comandos del frontend

```bash
cd frontend

# Instalar dependencias
npm ci

# Desarrollo local (conectado a API por defecto)
npm run dev

# Desarrollo local contra backend local en localhost:8080
VITE_API_TARGET=http://localhost:8080 npm run dev

# Verificación de tipos y build de producción (genera frontend/dist)
npm run build
```
