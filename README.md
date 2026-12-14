# permission-service





Servicio Spring Boot (Java 21, Gradle) con Postgres. Incluye formatter (Spotless), linter (Checkstyle), cobertura (JaCoCo) y CI (GitHub Actions).

## Requisitos
- Java 21 (Temurin recomendado)
- Docker y Docker Compose
- Git





## Servicios locales
- Postgres 16 en `docker-compose.yml` (usuario `app`, password `app`, DB `permissions`)
- Adminer en `http://localhost:8080`

## Configuración de aplicación
Archivo `src/main/resources/application.yml` apunta a Postgres local. Variables override opcionales:
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`

## Ejecutar para levantar
- Docker: `docker compose up -d`
- Spring: `./gradlew bootRun`

## Builds
- Compilar y testear: `./gradlew build`
- Sólo formatear código: `./gradlew spotlessApply`

## Formatter / Linter / Coverage
- Verificar formato: `./gradlew spotlessCheck`
- Linter (Checkstyle): `./gradlew checkstyleMain checkstyleTest`
- Análisis estático (reporta, no corta el build, como en PrintScript): `./gradlew pmdMain spotbugsMain`
- Cobertura (JaCoCo):
  - Reporte HTML: `build/reports/jacoco/test/html/index.html`
  - Verificación: `./gradlew jacocoTestCoverageVerification` (umbral 80 %, corre sola después de `test`)
- Todo junto: `./gradlew check`

## Hooks de Git
- Instalar: `./gradlew installGitHooks` (o `./scripts/install-hooks.sh`; el primer `./gradlew build` también los instala). Configura `core.hooksPath = .githooks`.
- Hooks versionados en `.githooks/`, iguales a los de PrintScript:
  - `pre-commit`: `spotlessApply`, re-stagea lo formateado y corre `check -x test`
  - `pre-push`: `./gradlew test` (con cobertura)

## CI/CD (GitHub Actions)
- `ci-both.yml`: en cada pull request a `dev`/`main` llama al CI reusable de `workflows-and-actions` (Spotless, Checkstyle, PMD, SpotBugs, tests y cobertura >= 80 %).
- `cd-dev.yml` / `cd-prod.yml`: en cada push a `dev`/`main` corren ese mismo CI y, solo si pasa, deployan.

## Base de datos (Docker)
- Levantar Postgres: `docker compose up -d postgres`
- Adminer: `docker compose up -d adminer` → `http://localhost:8080`

## Troubleshooting
- Si falla `spotless*`: ejecutar `./gradlew spotlessApply`.
- Si falla cobertura en `check`: `./gradlew test jacocoTestReport` y abrir el reporte HTML para identificar clases sin cubrir.







