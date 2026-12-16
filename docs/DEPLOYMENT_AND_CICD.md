# ☁️ Despliegue en AWS, Seguridad y Pipeline CI/CD

[← Volver al README principal](../README.md) · [Reglas y API](./GAME_RULES_AND_API.md) · [Arquitectura](./ARCHITECTURE.md) · [Testing y Observabilidad](./TESTING_AND_OBSERVABILITY.md) · [Frontend](./FRONTEND.md)

Este documento recoge las decisiones de infraestructura en la nube, la configuración real de producción en **AWS EC2 + Amazon CloudFront**, el pipeline **CI/CD en GitHub Actions**, las métricas medidas en vivo y las incidencias reales detectadas y resueltas en producción.

---

## 1. Arquitectura de Producción en AWS

```mermaid
flowchart TB
    USER["Navegador / Cliente\n(HTTPS :443)"] --> CF["Amazon CloudFront\nd20cenhi1qaasn.cloudfront.net\nTerminación TLS AWS · CachingDisabled"]
    CF -->|"HTTP :80 + CloudFront-Forwarded-Proto: https"| CADDY["Caddy (caddy:2-alpine)\nEC2 t4g.small · 128 MiB limit"]
    CADDY -->|"/ (estático zstd/gzip)"| FRONT["Frontend SPA\n/srv/frontend (solo lectura)"]
    CADDY -->|"/games*, /ranking*, /actuator*, /swagger-ui*, /v3/api-docs* + X-Forwarded-Proto"| APP["Spring Boot 4.1.2 (Java 21)\nperfil prod · 640 MiB limit"]
    subgraph DOCKER["Red interna privada de Docker (sin puertos públicos)"]
        APP --> MONGO[("MongoDB 7.0 ARM64\nauth + WiredTiger 0.25 GB\n450 MiB limit")]
        APP --> MYSQL[("MySQL 8.4 ARM64 + Flyway\nperformance-schema=OFF\n512 MiB limit")]
    end
```

---

## 2. Decisiones Cloud y Control de Costes

### Por qué AWS EC2 bajo el *Free Plan* (frente a otras opciones)
* **Oracle Cloud Always Free:** inicialmente evaluado (cuota ARM reducida en junio de 2026 a `2 OCPU / 12 GB RAM`), descartado por fricción operativa en el acceso/gestión de cuenta.
* **PaaS gratuitos (Render, Koyeb, Railway):** descartados como arquitectura principal por sus límites habituales de `512 MB` de RAM por servicio, suspensión por inactividad (*cold starts* elevados en JVM) y escasez actual de capas gratuitas nativas para MySQL gestionado.
* **AWS EC2 (*Free Plan* — 6 meses / 184 días con créditos de `$100` a `$200 USD`):**
  * **Arquitectura portable sin *vendor lock-in*:** todo el stack corre contenerizado con `docker-compose.prod.yml` en una única EC2, sin depender de servicios propietarios de pago (ni RDS, ni ALB, ni ECS, ni NAT Gateway, ni Route 53). Si al finalizar el periodo de créditos se desea migrar a otro VPS Linux, basta trasladar `docker-compose.prod.yml`, `Caddyfile` y `.env`.
  * **Gobierno de costes (`AWS Budgets`):** presupuesto mensual configurado (`blackjack-monthly-budget`, umbral `$10 USD`) con alertas por correo electrónico ante cualquier cargo que exceda los créditos del *Free Plan* (el consumo estimado de `~$18–19/mes` entre `t4g.small`, disco `30 GiB gp3` e IPv4 pública queda cubierto por créditos; el tráfico saliente lo cubren los `100 GB/mes` gratuitos de AWS + `1 TB/mes` de CloudFront).

### Especificaciones de la instancia EC2 (`t4g.small` ARM64)
* **Instancia:** `t4g.small` (AWS Graviton2, arquitectura **ARM64 / `aarch64`**, `2 vCPU`, `2 GiB RAM`).
* **Región:** Europa (Estocolmo) — `eu-north-1`.
* **Sistema operativo:** `Ubuntu Server 26.04.1 LTS` (`resolute`, `64-bit Arm`).
* **Almacenamiento:** `30 GiB` EBS `gp3` (sin EFS/FSx).
* **Puesta a punto del servidor:**
  * **Swap de `2 GiB`** (`/swapfile` persistido en `/etc/fstab` con `vm.swappiness=10` en `/etc/sysctl.d/99-swap.conf`) como colchón de arranque para JVM + MongoDB + MySQL.
  * **Docker Engine (`29.10.2`) + Docker Compose Plugin (`v5.8.1`)** desde el repositorio oficial para Ubuntu `resolute` (`arm64`).
  * **Directorio aislado (`~/blackjack`):** solo almacena `docker-compose.prod.yml`, `Caddyfile`, `frontend/dist/` y `.env` (`chmod 600`, con contraseñas aleatorias de 40 caracteres hexadecimales generadas mediante `openssl rand -hex 20`). No se instala JDK/Maven ni se clona el código fuente en la EC2.
* **Seguridad de red:**
  * Acceso SSH exclusivo con par de claves **`ED25519`**, sin rol IAM adjunto a la EC2 (principio de mínimo privilegio).
  * *Security Group* limitado a puertos **`22` (SSH)**, **`80` (HTTP)** y **`443` (HTTPS)**.
  * Ni MongoDB (`27017`), ni MySQL (`3306`), ni Spring Boot (`8080`) exponen puertos al exterior.
  * **Operación 24/7 sin *Elastic IP*:** al operar la instancia continuamente sin paradas *Stop/Start*, la IPv4 pública se conserva incluso ante reinicios del sistema operativo.

### Terminación TLS con Amazon CloudFront (HTTPS oficial a `$0`)
* **Motivación:** el acceso directo por IP en HTTP era bloqueado por cortafuegos corporativos (`not-resolved`) e inviable para aplicaciones web modernas en HTTPS. Se descartaron dominios comodín/dinámicos (`sslip.io`, `DuckDNS`) para mantener una arquitectura cloud profesional sin coste de dominio.
* **Configuración de `blackjack-cloudfront` (`https://d20cenhi1qaasn.cloudfront.net`):**
  * Cubierto por el nivel **Always Free** de CloudFront (`1 TB/mes` de salida y `10M` peticiones/mes).
  * **Origen (`Other`):** DNS público de la EC2, protocolo **`HTTP only` (puerto `80`)**, `Origin Shield: No`.
  * **Comportamiento (`Default (*)`):** `Redirect HTTP to HTTPS`, métodos **`GET, HEAD, OPTIONS, PUT, POST, PATCH, DELETE`**, **`Cache policy: CachingDisabled`** y **`Origin request policy: AllViewerAndCloudFrontHeaders-2022-06`**.
  * **Control de costes:** `AWS WAF` desactivado (*Do not enable security protections*) para mantener la distribución a `$0/mes` y evitar los `~$14/mes` estimados del WAF de pago.

---

## 3. Optimización de Contenedores en `docker-compose.prod.yml`

* **Separación estricta de entornos:** `docker-compose.yml` para desarrollo local vs `docker-compose.prod.yml` para producción (con `.dockerignore` excluyendo `frontend/`, `.github/` y `target/` del contexto Docker de Java).
* **Ajuste fino de memoria para `2 GiB RAM`:**
  * `mongo:7.0`: `--wiredTigerCacheSizeGB 0.25`, `mem_limit: 450m`, autenticación obligatoria (`authSource=admin`).
  * `mysql:8.4`: `--innodb-buffer-pool-size=128M`, `--performance-schema=OFF` (~300 MB ahorrados), `mem_limit: 512m`.
  * `app`: `SPRING_PROFILES_ACTIVE=prod`, `JAVA_TOOL_OPTIONS="-Xms128m -Xmx448m -XX:+UseSerialGC"`, `mem_limit: 640m`.
  * `caddy:2-alpine`: montaje `./frontend/dist:/srv/frontend:ro`, `mem_limit: 128m`.
* **Resiliencia y disco:** `restart: unless-stopped`, rotación de logs (`json-file`, `max-size: 10m`, `max-file: 3`) y *healthchecks* en MongoDB y MySQL antes de arrancar `app`.

### Consumo real medido en producción (`docker stats --no-stream` + `free -h`)

| Contenedor | Memoria usada / Límite | % Límite | Notas |
| :--- | :---: | :---: | :--- |
| `blackjack-caddy` | `12.1 MiB / 128 MiB` | `9.5 %` | Proxy inverso + estático SPA |
| `blackjack-app` | `358.1 MiB / 640 MiB` | `56.0 %` | Spring Boot 4.1.2 + Java 21 |
| `blackjack-mongo` | `286.8 MiB / 450 MiB` | `63.7 %` | WiredTiger acotado a `0.25 GB` |
| `blackjack-mysql` | `213.0 MiB / 512 MiB` | `41.6 %` | `performance-schema=OFF` |
| **Sistema (`free -h`)** | **`1.3 GiB / 1.8 GiB`** (`490 MiB` libres) | — | **Swap usado:** `93 MiB / 2.0 GiB` |

---

## 4. Pipeline CI/CD en GitHub Actions (`.github/workflows/ci.yml`)

**Principio operativo:** la EC2 **nunca compila código** (ni Maven ni Vite ni `docker build`). Todo el *build* ocurre en GitHub Actions y la EC2 únicamente recibe los artefactos verificados.

```mermaid
flowchart LR
    PUSH["Push / PR a main"] --> VERIFY["1. verify\n(ubuntu-latest · JDK 21)\n./mvnw -B verify + PITest >= 85%\nArchUnit · Testcontainers · JaCoCo >= 90%"]
    PUSH --> FRONT["2. frontend-build\n(ubuntu-latest · Node 24)\nnpm ci && npm run build\nartefacto frontend-dist"]
    VERIFY --> DOCKER["3. docker-build\n(ubuntu-24.04-arm · nativo ARM64)\nBuild + Push a GHCR\n(:latest y :commit-sha)"]
    DOCKER -->|"solo push / manual"| DEPLOY["4. deploy\n(SSH + SCP a AWS EC2)\nactualiza dist + pull app + up -d\ndoble smoke test (/health y /)"]
    FRONT -->|"solo push / manual"| DEPLOY
```

### Ejecución real verificada en producción (`2m 16s` · `3` artefactos)

![Ejecución real del pipeline CI/CD en GitHub Actions](./images/ci-cd.png)

* **Tiempos medidos por job en `push` a `main`:** `frontend-build` (`14s`) en paralelo con `verify` (`1m 17s`, incluyendo ArchUnit, Testcontainers, JaCoCo y PITest) → `docker-build` nativo ARM64 (`23s`, build Docker `6s` con `47 %` caché de capas) → `deploy` en AWS EC2 con doble *smoke test* (`26s`).

### Detalles clave de seguridad y fiabilidad del CD
* **Flujo validado de extremo a extremo (PR → Merge a `main`):** verificado mediante rama dedicada (`feat/pitest-mutation-testing`): en *Pull Request* se ejecutan `verify` (con JaCoCo + PITest y subida de `jacoco-report` y `pitest-report`), `frontend-build` y `docker-build` (`push: false`), omitiendo `deploy`; al hacer *Merge* a `main`, se lanzan los 4 jobs completos y se actualiza producción automáticamente.
* **Runner nativo ARM64 (`ubuntu-24.04-arm`):** construye la imagen `linux/arm64` sin emulación QEMU y la publica en **GitHub Container Registry (`ghcr.io`)** con caché de capas (`type=gha`).
* **Credenciales efímeras en la EC2:** el job `deploy` autentica temporalmente contra `ghcr.io` en la EC2 usando `GITHUB_TOKEN` (`packages: read`, válido para repos públicos o privados) y garantiza `docker logout ghcr.io` al salir mediante `trap ... EXIT`.
* **Actualización sin pérdida de datos ni downtime de BD:** se transfiere el bundle del front en un único `tar.gz`, se renueva el contenido de `~/blackjack/frontend/dist/` preservando el *inode* del *bind mount* (eliminando assets con hashes antiguos), se recrea únicamente `app` y se recarga Caddy. **MongoDB y MySQL mantienen sus volúmenes y siguen activos.**
* **Doble *smoke test* automático:** tras el despliegue, el workflow verifica desde el contenedor `caddy` tanto `http://app:8080/actuator/health` (`"status":"UP"`, hasta 90 s) como `http://127.0.0.1/` (confirmando que Caddy sirve el `index.html` del frontend).

---

## 5. Incidencias Reales Detectadas y Resueltas en Producción

### Incidencia 1: Picos de CPU del `41 %` en reposo en `blackjack-mongo` (`t4g.small`)
* **Síntoma:** al monitorizar el servidor recién desplegado con `docker stats`, `blackjack-mongo` mostraba picos de CPU del `41.12 %` sin tráfico activo.
* **Causa raíz:** el *healthcheck* ejecutaba `mongosh` (un binario Node.js/V8 pesado) cada `10s` (`8.640` invocaciones diarias), lo cual desgasta créditos de CPU en una instancia *burstable* (`t4g.small`).
* **Solución:** se reconfiguraron los *healthchecks* de `mongo` y `mysql` en `docker-compose.prod.yml` a **`interval: 60s`** (6× menos ejecuciones en reposo) con **`start_interval: 5s`** (`start_period: 20s` / `25s`) para mantener arranques rápidos durante los despliegues.

### Incidencia 2: *Mixed Content* en Swagger UI tras Amazon CloudFront (`http://` vs `https://`)
* **Síntoma:** al ejecutar endpoints desde Swagger UI (`https://d20cenhi1qaasn.cloudfront.net/swagger-ui.html`), el navegador fallaba con `Failed to fetch` porque OpenAPI generaba las URLs con esquema `http://` (sin `s`).
* **Causa raíz (doble):**
  1. CloudFront hablaba con Caddy por `HTTP :80` y Spring Boot no tenía activado el procesamiento de cabeceras *forwarded*.
  2. La política inicial de CloudFront (`AllViewer`) reenviaba cabeceras del navegador pero **no** incluía las cabeceras propias generadas por CloudFront como `CloudFront-Forwarded-Proto`.
* **Solución coordinada en 3 capas:**
  1. **Amazon CloudFront:** cambiar `Origin request policy` a **`AllViewerAndCloudFrontHeaders-2022-06`**.
  2. **Caddy (`Caddyfile`):** detectar `header CloudFront-Forwarded-Proto https` y reenviar `header_up X-Forwarded-Proto https` a `app:8080`.
  3. **Spring Boot (`application.properties`):** activar `server.forward-headers-strategy=framework`.
* **Resultado:** Swagger UI y todas las respuestas OpenAPI resuelven directamente por `https://` sin errores *Mixed Content*.

---

## 6. Mantenimiento de Datos en Producción (Flyway vs Operación Directa y Caché)

* **Flyway (`V1__create_ranking_table.sql`):** se reserva estrictamente para evolución de esquema (nunca se modifican migraciones aplicadas; nuevos cambios crean `V2__...sql`).
* **Consultas/limpiezas puntuales en producción:** al no exponer puertos `3306` ni `27017`, se operan por SSH mediante `docker exec` sobre `blackjack-mysql` o `blackjack-mongo`.
* **Coherencia con Caché Caffeine (`120m`):** ante cualquier edición manual directa en MySQL fuera de la API, conviene reiniciar únicamente el contenedor `app` (`docker compose -f docker-compose.prod.yml restart app`) para vaciar la caché en memoria sin esperar al TTL ni tocar las bases de datos.
