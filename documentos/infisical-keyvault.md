# Infisical como almacén de secretos (MicroRM)

[Infisical](https://infisical.com/) centraliza secretos y certificados. En MicroRM **no sustituimos** Spring Cloud Vault ni credenciales en código: usamos el **CLI de Infisical** para inyectar variables de entorno en el proceso que ejecuta **Docker Compose**. Así `docker/compose.yaml` sigue igual y los contenedores reciben los mismos nombres de variable que con `docker/.env`.

## Trabajo diario: centralizar en Infisical (recomendado)

1. **En la web de Infisical**, en tu proyecto y entorno (`dev`, etc.), crea secretos cuyo **nombre** sea exactamente el de la variable (mismo texto que en `docker/compose.yaml`). Los valores los editas solo ahí cuando cambien Auth0, SendGrid, contraseñas, etc.
2. **En tu PC**, no hace falta mantener contraseñas ni API keys en `docker/.env`: puedes borrar esas líneas del `.env` local o no usar `.env` para secretos. Lo que Infisical exporte al proceso **tiene prioridad** sobre el archivo `.env` para la sustitución de variables de Compose.
3. **Arranque**: desde `docker/scripts/` usa `.\up-with-infisical.ps1` (o el `.sh` en Linux/macOS) en lugar de `docker compose up` a secas, con `infisical login` o `INFISICAL_TOKEN` configurado.
4. **Lista de nombres** para crear en el panel (copiar/pegar o checklist): ver **[docker/INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md)**.
5. **Organización del proyecto** (entornos, carpeta `/microrm/docker`, identidades): ver **[infisical-organizacion.md](infisical-organizacion.md)**.

Si quieres un `.env` local mínimo solo para cosas no secretas (p. ej. `WAF_PORT`), puedes dejarlo; los secretos siguen viniendo de Infisical al usar el script.

## Requisitos

1. Cuenta en Infisical Cloud (o instancia **self-hosted**).
2. [Infisical CLI](https://infisical.com/docs/cli/overview) instalado en tu máquina (Windows: `winget install Infisical.Infisical` o binario desde la documentación oficial).

## 1. Proyecto y secretos

1. Crea un **proyecto** en Infisical (p. ej. `MicroRM`).
2. Crea o usa un entorno (`dev`, `staging`, `prod` — el *slug* debe coincidir con lo que pasarás a `--env`).
3. Añade secretos con **el mismo nombre** que las variables que ya usa `docker/compose.yaml` / `docker/env.example`, por ejemplo:

| Clave en Infisical | Uso |
|--------------------|-----|
| `POSTGRES_PASSWORD` | Contraseña de PostgreSQL del stack |
| `AUTH0_ISSUER_URI` **o** `AUTH0_DOMAIN` | Auth0: issuer completo **o** solo el host del tenant (la API deriva el issuer si falta la URI) |
| `AUTH0_AUDIENCE` | Identifier de la API (igual que `VITE_AUTH0_AUDIENCE` en el front) |
| `SENDGRID_API_KEY`, `SENDGRID_SMTP_LOGIN` (opcional) | SMTP SendGrid |
| `NOTIFICATIONS_ENABLED`, `NOTIFICATIONS_FROM_EMAIL`, `NOTIFICATIONS_MUESTRA_NOTIFY_TO` | Notificaciones |
| `REDIS_PASSWORD` | Redis, si aplica |

No hace falta duplicar variables que tengan valor por defecto en el compose (p. ej. `POSTGRES_DB`) salvo que quieras fijarlas desde Infisical.

**Ruta de carpetas en Infisical:** el script `docker/scripts/up-with-infisical.ps1` usa por defecto **`/microrm/docker`** (`INFISICAL_SECRET_PATH`). Ajusta en `docker/infisical.run.env` si usas otra carpeta. Detalle: [infisical-organizacion.md § 3](infisical-organizacion.md).

## 2. Enlazar el repositorio (`infisical init`)

En la **raíz del repo** `MicroRM` (donde está el `pom.xml`):

```powershell
cd D:\MicroRM
infisical init
```

El asistente crea **`.infisical.json`** con el proyecto y el workspace. Ese archivo suele **versionarse** (no contiene tokens); los tokens van solo en variables de entorno o en CI.

## 3. Autenticación

### Desarrollo (sesión interactiva)

```powershell
infisical login
```

### CI o Docker sin login interactivo (recomendado: Machine Identity)

1. En Infisical: **Project Settings → Machine Identities** (o flujo equivalente según la versión del panel).
2. Crea una identidad con acceso de **lectura** al entorno y carpeta que uses.
3. Genera **Client ID** y **Client Secret** y obtén un token:

```powershell
$env:INFISICAL_TOKEN = infisical login --method=universal-auth --client-id="<ID>" --client-secret="<SECRET>" --silent --plain
```

También puedes usar un **service token** legado y asignarlo a `INFISICAL_TOKEN` (según documentación actual de tu plan).

### Instancia self-hosted

```powershell
$env:INFISICAL_API_URL = "https://tu-infisical.example.com/api"
```

(Consulta la URL base exacta en la documentación de tu despliegue.)

## 4. Levantar el stack con secretos de Infisical

Desde la raíz del repo, con el CLI en el `PATH` y autenticación resuelta (`infisical login` o `INFISICAL_TOKEN`):

### Opción A — Scripts del repo (recomendado)

**PowerShell** (desde cualquier directorio):

```powershell
cd D:\MicroRM\docker\scripts
$env:INFISICAL_TOKEN = "<token-de-machine-identity>"   # o ya exportado
$env:INFISICAL_PROJECT_ID = "<project-id>"             # obligatorio con token de máquina si no hay .infisical.json
.\up-with-infisical.ps1
```

Argumentos extra se reenvían a `docker compose`, por ejemplo:

```powershell
.\up-with-infisical.ps1 up -d --build
.\up-with-infisical.ps1 logs -f microrm-api
```

**Bash:**

```bash
cd docker/scripts
export INFISICAL_TOKEN=...
export INFISICAL_PROJECT_ID=...   # si aplica
chmod +x ./up-with-infisical.sh
./up-with-infisical.sh up -d --build
```

Variables opcionales:

| Variable | Descripción |
|----------|-------------|
| `INFISICAL_ENV` | Slug del entorno (por defecto `dev`). |
| `INFISICAL_PROJECT_ID` | ID del proyecto; con **machine identity** suele ser necesario si no enlazaste el repo con `infisical init`. |
| `INFISICAL_SECRET_PATH` | Ruta de carpeta en Infisical (por defecto **`/microrm/docker`** en `up-with-infisical.*`). |

### Opción B — Comando manual

Con `.infisical.json` en la raíz del repo:

```powershell
cd D:\MicroRM\docker
infisical run --env dev --path /microrm/docker --project-config-dir ..\ -- docker compose -f compose.yaml up -d --build
```

Con token de máquina y sin `.infisical.json`:

```powershell
$env:INFISICAL_TOKEN = "..."
infisical run --projectId "<PROJECT_ID>" --env dev --project-config-dir D:\MicroRM -- docker compose -f compose.yaml up -d --build
```

Infisical inyecta los secretos en el **entorno del proceso** `docker compose`; el compose sustituye `${VAR}` y pasa `environment:` a los contenedores. **No** copies secretos a `docker/.env` si usas este flujo para esas claves.

## 5. Maven / IDE sin Docker

Para ejecutar la API en local con secretos de Infisical:

```powershell
cd D:\MicroRM
infisical run --env dev --project-config-dir . -- ./mvnw -pl microrm-api spring-boot:run
```

(`application.properties` ya importa `optional:file:../docker/.env`; las variables de entorno tienen prioridad sobre el `.env` en Spring Boot 2.4+.)

## 6. Buenas prácticas

- No subas **`INFISICAL_TOKEN`** ni **client secret** a Git.
- Mantén `docker/.env` solo para valores no sensibles o para fallback en máquinas sin Infisical.

## 7. CI (GitHub Actions)

El workflow [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) puede cargar secretos desde Infisical **antes** de `mvn verify` y de `docker compose config`, usando la acción oficial [`Infisical/secrets-action`](https://github.com/Infisical/secrets-action).

### Método recomendado: OIDC (sin token largo en GitHub)

1. En Infisical, crea una **Machine Identity** con autenticación **OIDC** enlazada a este repositorio y workflow (restricción por `repo`, `sub`, etc., según [documentación GitHub + Infisical](https://infisical.com/docs/documentation/platform/identities/oidc-auth/github)).
2. Asocia la identidad al proyecto con permiso de **lectura** sobre el entorno que usará CI.
3. En GitHub → **Settings → Secrets and variables → Actions → Variables** del repositorio, define:

| Variable | Obligatorio | Descripción |
|----------|-------------|-------------|
| `INFISICAL_PROJECT_SLUG` | Sí (para activar el paso) | Slug del proyecto en Infisical (aparece en la URL / ajustes del proyecto). |
| `INFISICAL_IDENTITY_ID` | Sí (OIDC) | UUID de la Machine Identity (OIDC). |
| `INFISICAL_ENV_SLUG` | No | Por defecto `dev` si la variable está vacía. |
| `INFISICAL_DOMAIN` | No | Por defecto `https://app.infisical.com`. Usa `https://eu.infisical.com` o tu URL self-hosted si aplica. |
| `INFISICAL_SECRET_PATH` | No | Ruta de carpeta de secretos; por defecto `/`. |
| `INFISICAL_AUTH_METHOD` | No | Déjala **sin definir** o distinta de `universal` para usar **OIDC**. Pon `universal` para el método siguiente. |

No hace falta definir secretos en GitHub para OIDC (solo variables). El job declara `id-token: write` para que GitHub emita el JWT que Infisical valida.

### Método alternativo: Universal Auth

1. Machine Identity con método **Universal Auth**; copia **Client ID** y **Client Secret**.
2. Variables de Actions: al menos `INFISICAL_PROJECT_SLUG` (y opcionales igual que arriba).
3. Pon la variable `INFISICAL_AUTH_METHOD` = `universal`.
4. **Secrets** de Actions: `INFISICAL_CLIENT_ID` y `INFISICAL_CLIENT_SECRET`.

### Comportamiento si no configuras Infisical

Si **`INFISICAL_PROJECT_SLUG`** está vacía, los pasos de Infisical **no se ejecutan** y el CI sigue igual que antes (Maven y validación de compose sin secretos remotos).

Los nombres de los secretos en Infisical deben coincidir con variables que consuma el build o el compose si quieres que tengan efecto en CI (p. ej. credenciales para tests de integración futuros).

## Referencias

- [Infisical CLI — `run`](https://infisical.com/docs/cli/commands/run)
- [Docker Compose + Infisical](https://infisical.com/docs/integrations/platforms/docker-compose)
- [GitHub Actions + Infisical](https://infisical.com/docs/integrations/cicd/githubactions)
