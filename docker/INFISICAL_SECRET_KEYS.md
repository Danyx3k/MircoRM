# Nombres de secretos para Infisical (MicroRM / Docker + front)

Crea en Infisical **un secreto por fila**: el **nombre** (key) debe ser **exactamente** el de la tabla. El valor solo en Infisical.

**Carpeta recomendada:** `/microrm/docker` (mismo path para **API Docker** y **FrontMicroRm** con `infisical run --path /microrm/docker`). Ver [documentos/infisical-organizacion.md](../documentos/infisical-organizacion.md).

Exporta antes de levantar el stack:

```powershell
$env:INFISICAL_SECRET_PATH = '/microrm/docker'
cd D:\MicroRM\docker\scripts
.\up-with-infisical.ps1 up -d --build
```

Front (desde `FrontMicroRm/frontend`):

```powershell
infisical run --env=dev --path=/microrm/docker -- npm run dev
```

---

## Checklist alineado al proyecto (dev)

| Key | Uso |
|-----|-----|
| `POSTGRES_DB` | Nombre de la base en Postgres |
| `POSTGRES_USER` | Usuario Postgres |
| `POSTGRES_PASSWORD` | Contraseña Postgres |
| `REDIS_PASSWORD` | Contraseña Redis (`requirepass`); debe coincidir con lo que usa `microrm-api` |
| `AUTH0_AUDIENCE` | Identifier de la API Auth0 (ej. `https://microrm-api/`) |
| `AUTH0_DOMAIN` | **Opcional si ya defines** `AUTH0_ISSUER_URI`. Host del tenant sin `https://` (ej. `dev-xxx.us.auth0.com`); la API construye el issuer OpenID |
| `AUTH0_ISSUER_URI` | **Opcional si defines** `AUTH0_DOMAIN`. Issuer completo con barra final (ej. `https://dev-xxx.us.auth0.com/`) |
| `NOTIFICATIONS_FROM_EMAIL` | Remitente verificado en SendGrid |
| `SENDGRID_API_KEY` | API Key SendGrid (permiso Mail Send); contraseña SMTP |
| `SENDGRID_SMTP_HOST` | Por defecto `smtp.sendgrid.net` si omites |
| `SENDGRID_SMTP_LOGIN` | Suele ser el literal `apikey` |
| `SENDGRID_SMTP_PORT` | Opcional (587 por defecto en código) |
| `VITE_AUTH0_DOMAIN` | Front: dominio Auth0 (sin `https://`) |
| `VITE_AUTH0_CLIENT_ID` | Front: Client ID de la SPA |
| `VITE_AUTH0_AUDIENCE` | Front: mismo valor que `AUTH0_AUDIENCE` |

**Notificaciones opcionales (no son “secretos” pero suelen ir en el mismo entorno):** `NOTIFICATIONS_ENABLED`, `NOTIFICATIONS_MUESTRA_NOTIFY_TO`.

---

## Otras keys (stack, puertos, Strapi)

Para el resto de variables del compose (Kafka, puertos, ModSecurity, etc.) ver `docker/env.example` y la sección ampliada histórica en el historial de Git si la necesitáis.

**Strapi** (carpeta `/microrm/strapi` si separáis permisos):

| Key | Uso |
|-----|-----|
| `STRAPI_BASE_URL` | URL del CMS |
| `STRAPI_API_TOKEN` | Token de API Strapi (solo lectura recomendada) |

---

## Referencia rápida

- Plantilla local comentada: `docker/env.example`
- CLI e identidades: [documentos/infisical-keyvault.md](../documentos/infisical-keyvault.md)
- SendGrid SMTP: [documentos/notificaciones-sendgrid-notification-gateway.md](../documentos/notificaciones-sendgrid-notification-gateway.md)
