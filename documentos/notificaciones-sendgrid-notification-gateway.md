# Notification gateway con SendGrid (MicroRM API)

El **notification gateway** envía correo transaccional por **SMTP de SendGrid** (`smtp.sendgrid.net`, puerto **587**, STARTTLS). La API usa `JavaMailSender`, no la REST API v3 de SendGrid.

## 1. Ajustes en SendGrid

1. Cuenta en [SendGrid](https://sendgrid.com/).
2. **Settings → API Keys → Create API Key** con permiso **Mail Send** (o restricción equivalente).
3. **Settings → Sender Authentication**: verifica el dominio o el remitente que usarás en `NOTIFICATIONS_FROM_EMAIL`.
4. SMTP (documentación SendGrid):
   - **Server:** `smtp.sendgrid.net`
   - **Port:** `587`
   - **Username:** `apikey` (literal)
   - **Password:** la API Key creada en el paso 2

## 2. Variables de entorno

| Variable | Obligatorio si `NOTIFICATIONS_ENABLED=true` | Descripción |
|----------|-----------------------------------------------|-------------|
| `NOTIFICATIONS_FROM_EMAIL` | Sí (al enviar) | Remitente verificado. |
| `SENDGRID_API_KEY` | Sí | API Key (contraseña SMTP). |
| `SENDGRID_SMTP_LOGIN` | No | Por defecto `apikey` en `application.properties`. |
| `SENDGRID_SMTP_HOST` | No | Por defecto `smtp.sendgrid.net`. |
| `SENDGRID_SMTP_PORT` | No | Por defecto `587`. |

## 3. Docker / Infisical

Las mismas variables deben existir en `docker/compose.yaml` (servicio `microrm-api`) o inyectarse con `docker/scripts/up-with-infisical.ps1` desde Infisical (path `/microrm/docker`).

## 4. Pruebas

Ver **`documentos/pruebas-notificaciones-muestra.md`** (GreenMail + ping opcional contra SendGrid real).

### Ping SMTP real (Maven en tu máquina)

Clase: `SendGridSmtpLivePingTest` (solo si `SENDGRID_SMTP_INTEGRATION_TEST=true`).

```powershell
$env:SENDGRID_SMTP_INTEGRATION_TEST = 'true'
$env:SENDGRID_SMTP_TEST_TO = 'tu-buzon@ejemplo.com'
cd microrm-api
mvn test -Dtest=SendGridSmtpLivePingTest
```

Si falla con **SSLHandshakeException** en Windows corporativo, suele ser inspección TLS del antivirus o proxy; probar desde el contenedor Linux o revisar certificados intermedios.

## 5. Flujo en aplicación

Tras un `POST /api/v1/muestras` exitoso, la API publica `MuestraRegistradaEvent` y, **después del commit**, `MuestraRegistradaMailNotifier` envía correo si el gateway está activo y hay destinatario.
