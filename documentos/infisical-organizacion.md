# Organización del proyecto en Infisical (MicroRM)

Esta guía define **cómo nombrar el proyecto**, **entornos**, **carpetas (paths)** y **identidades** para que todo el equipo y el CI usen el mismo criterio. Los nombres de las **variables** (keys de cada secreto) siguen siendo los de `docker/compose.yaml`; ver [INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md).

---

## 1. Proyecto en Infisical

| Qué | Recomendación |
|-----|----------------|
| **Nombre del proyecto** | `MicroRM` (o `microrm`; lo importante es que todos usen el mismo al enlazar con `infisical init`) |
| **Descripción** | API + Docker stack: Postgres, Kafka, Redis, notificaciones SendGrid, Auth0 |

No mezcles en el mismo proyecto Infisical otros productos (p. ej. UcoParking): cada aplicación, su proyecto.

---

## 2. Entornos (Environments)

Usa **slugs** estables y cortos; el CLI usa `--env <slug>` (variable `INFISICAL_ENV`).

| Slug | Uso típico |
|------|------------|
| `dev` | Máquinas de desarrollo, Docker local, pruebas del equipo |
| `staging` | Entorno de integración / preproducción |
| `prod` | Producción (permisos más restrictivos en identidades) |

**Regla:** los valores de `POSTGRES_PASSWORD`, `AUTH0_*`, `SENDGRID_*`, etc. pueden **diferir** entre `dev` y `prod`; los **nombres** de las keys son los mismos en todos los entornos.

---

## 3. Carpetas dentro del proyecto (Secret folders / path)

Evita poner decenas de secretos en la raíz `/` del proyecto: es difícil de mantener y de asignar permisos por carpeta.

### Estructura recomendada

```text
MicroRM (proyecto)
├── dev | staging | prod   ← entornos de Infisical (pestañas)
└── (carpetas de secretos, path)
    ├── /microrm/docker      ← todo lo que consume docker/compose.yaml
    └── /microrm/strapi      ← URL y token de API de Strapi (mensajes y parámetros); ver [stack-tecnologico-backend.md](stack-tecnologico-backend.md) §9–10
```

| Path en Infisical | Contenido |
|-------------------|-----------|
| **`/microrm/docker`** | Todas las variables listadas en [INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md) bajo “stack Docker”: `POSTGRES_PASSWORD`, `AUTH0_ISSUER_URI`, claves SMTP/notificaciones, puertos opcionales, etc. |
| **`/microrm/strapi`** | Secretos para el CMS **Strapi** usado como catálogo de **mensajes** y **parámetros** editables: al menos `STRAPI_BASE_URL` y `STRAPI_API_TOKEN` (ver la misma lista de keys en INFISICAL). Separar de `/microrm/docker` permite dar a la API de MicroRM una identidad de máquina que **solo** lee Strapi sin acceso a credenciales de base de datos. |

**Reservas para el futuro** (opcional, cuando haga falta):

| Path | Uso futuro |
|------|------------|
| `/microrm/ci` | Secretos solo para pipelines (si algún job necesita claves distintas del stack Docker) |
| `/microrm/strapi` | Credenciales del CMS Strapi (mensajes y parámetros); ver [INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md) |

### Cómo se usa el path con el CLI

Los scripts `docker/scripts/up-with-infisical.*` pasan `--path` al `infisical run`. El valor por defecto en los scripts es **`/microrm/docker`** (sobrescribe con `INFISICAL_SECRET_PATH` en `docker/infisical.run.env` o en la sesión).

```powershell
$env:INFISICAL_SECRET_PATH = '/microrm/docker'   # opcional; ya es el default del script
cd D:\MicroRM\docker\scripts
.\up-with-infisical.ps1 up -d --build
```

En Bash:

```bash
export INFISICAL_SECRET_PATH=/microrm/docker
cd docker/scripts && ./up-with-infisical.sh up -d --build
```

Para no repetirlo: copia `docker/infisical.run.env.example` a `docker/infisical.run.env` (este segundo archivo **no** debe subirse a Git si contiene IDs; ver plantilla), carga las variables en tu sesión y ejecuta el script.

---

## 4. Identidades de máquina (Machine Identities)

| Identidad | Entornos | Path permitido | Permiso |
|-----------|-----------|------------------|---------|
| `microrm-docker-dev` | `dev` | `/microrm/docker` | Lectura |
| `microrm-ci-github` | `dev` (o el que use el workflow) | `/microrm/docker` | Lectura |
| `microrm-strapi-readonly` | `dev` (y el que corresponda) | `/microrm/strapi` | Lectura |

- **Desarrollo humano:** suele bastar `infisical login` interactivo.
- **CI (GitHub Actions):** OIDC o Universal Auth según [infisical-keyvault.md § 7](infisical-keyvault.md).

No des permisos de **escritura** a identidades que solo levantan Docker o ejecutan tests.

---

## 5. Convención de nombres de secretos (keys)

- **Mismo nombre** que la variable de entorno en Linux/Compose: `POSTGRES_PASSWORD`, no `postgres-password`.
- **Sin** prefijos tipo `DOCKER_` salvo que en el futuro cambiéis el compose para leerlas así (hoy no aplica).
- **Un secreto = una variable** (valor simple). Si Infisical ofrece “secret references”, usadlas solo si conocéis el impacto en el CLI.

---

## 6. Checklist al crear el proyecto desde cero

1. Crear proyecto **MicroRM**.
2. Crear entornos **`dev`**, **`staging`**, **`prod`** (los que vayáis a usar).
3. En cada entorno, crear carpeta **`/microrm/docker`** (o el path que elijáis de forma única en el equipo).
4. Dentro de esa carpeta, crear secretos con las keys de [INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md).
5. `infisical init` en la raíz del repo MicroRM y comprobar acceso con `infisical secrets --env dev --path /microrm/docker` (o el comando equivalente de vuestra versión del CLI).
6. Exportar `INFISICAL_SECRET_PATH=/microrm/docker` y probar `.\up-with-infisical.ps1 config` (debe resolver variables sin error).

---

## 7. Referencias cruzadas

| Documento | Contenido |
|-----------|-------------|
| [infisical-keyvault.md](infisical-keyvault.md) | CLI, `infisical init`, tokens, CI |
| [../docker/INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md) | Lista de nombres de variables |
| [../docker/README.md](../docker/README.md) | Arranque Docker + Infisical |
