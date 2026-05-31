# Notification gateway con Brevo (MicroRM API)

El **notification gateway** de MicroRM envía correo transaccional usando el **relay SMTP de Brevo** (`smtp-relay.brevo.com`, puerto **587**, STARTTLS). La API no usa la REST API v3 de Brevo; solo SMTP, alineado con la arquitectura descrita en `Arquitectura de software MiroRM.md`.

## 1. Ajustes en el panel de Brevo

1. Cuenta en [Brevo](https://www.brevo.com/) (antes Sendinblue).
2. **Senders** → dar de alta y **verificar** el remitente que usará MicroRM (dominio o correo individual).
3. **SMTP & API** → **SMTP** → generar o copiar:
   - **Servidor SMTP:** `smtp-relay.brevo.com`
   - **Puerto:** `587`
   - **Login SMTP** (usuario)
   - **Clave SMTP** (contraseña del relay; no es obligatoriamente la misma que la API key `xkeysib-…`, según lo que muestre Brevo).

## 2. Variables de entorno (Docker / servidor)

| Variable | Obligatorio si `NOTIFICATIONS_ENABLED=true` | Descripción |
|----------|-----------------------------------------------|-------------|
| `NOTIFICATIONS_ENABLED` | No | `true` para activar el gateway. Por defecto `false`. |
| `NOTIFICATIONS_FROM_EMAIL` | Sí (al enviar) | Remitente **verificado** en Brevo. |
| `BREVO_SMTP_HOST` | No | Por defecto `smtp-relay.brevo.com`. |
| `BREVO_SMTP_PORT` | No | Por defecto `587`. |
| `BREVO_SMTP_LOGIN` | Sí | Usuario SMTP de Brevo. |
| `BREVO_SMTP_KEY` | Sí | Clave SMTP de Brevo. |
| `NOTIFICATIONS_MUESTRA_NOTIFY_TO` | No | Correo(s) del laboratorio que reciben el aviso al **registrar una muestra** (varios separados por coma). Si está vacío, se intenta enviar al **correo del paciente** (si consta en la ficha). Si no hay destinatario, no se envía (solo log informativo). |

Propiedades equivalentes en `application.properties`: `app.microrm.notifications.*` (ver `microrm-api/src/main/resources/application.properties`).

## 3. Uso en código

Inyectar `NotificationGateway` (solo existe el bean cuando `NOTIFICATIONS_ENABLED=true` y credenciales válidas). Ejemplo:

```java
// Optional<NotificationGateway> si el envío es opcional según entorno
notificationGateway.sendPlainText(List.of("dest@hospital.org"), asunto, cuerpo);
```

Tras registrar una muestra, `MuestraRegistradaMailNotifier` envía automáticamente un correo (tras el `COMMIT`) si el gateway está activo y hay destinatario (`NOTIFICATIONS_MUESTRA_NOTIFY_TO` o correo del paciente).

Si las notificaciones están desactivadas, no se registra `NotificationGateway`; use `ObjectProvider<NotificationGateway>` o comprobación de perfil para no fallar el arranque.

## 4. Límites y buenas prácticas

- Plan gratuito de Brevo: revisar cupo diario de envíos.
- No commitear `.env` con claves SMTP.
- Errores SMTP: `sendPlainText` lanza excepción; el listener de nueva muestra la captura y deja **constancia en log** sin revertir el registro de la muestra.

## 5. Pruebas

Ver **`documentos/pruebas-notificaciones-muestra.md`** (Maven + GreenMail + prueba manual con Brevo).

### 5.1 Ping SMTP real contra Brevo (Maven en tu máquina)

Clase de prueba: `BrevoSmtpLivePingTest` (solo se ejecuta si activas el flag).

```powershell
# Exporta en esta sesión las mismas variables que en docker/.env (NOTIFICATIONS_*, BREVO_*), o cárgalas con tu script habitual.
$env:BREVO_SMTP_INTEGRATION_TEST = 'true'
# Opcional: destino explícito del ping (si no, se usa el primer correo de NOTIFICATIONS_MUESTRA_NOTIFY_TO)
$env:BREVO_SMTP_TEST_TO = 'tu-buzon@ejemplo.com'
cd D:\MicroRM\microrm-api
mvn test -Dtest=BrevoSmtpLivePingTest
```

Si el test falla con **`SSLHandshakeException`** / **`No subject alternative DNS name matching smtp-relay.brevo.com`**, el TCP a Brevo puede ser correcto pero el **certificado TLS que ve Java no corresponde al hostname de Brevo**. Suele deberse a **inspección HTTPS/TLS del antivirus o de la red corporativa** (MITM) en Windows, no a credenciales incorrectas. Prueba: desactivar temporalmente el escaneo SSL del antivirus para comprobar, o ejecutar el envío **desde el contenedor** `microrm-api` en Docker (Linux), donde a menudo no aplica ese interceptador. No desactives la verificación de hostname en producción.

## 6. Checklist: correo al registrar una **nueva muestra**

Comportamiento en código: tras un `POST /api/v1/muestras` exitoso, la API publica `MuestraRegistradaEvent` y, **después del commit**, `MuestraRegistradaMailNotifier` envía un correo por SMTP (Brevo) si el gateway está activo y hay destinatario.

1. **Brevo → Senders:** verifica el correo que usarás como remitente (`NOTIFICATIONS_FROM_EMAIL`).
2. **Brevo → SMTP & API:** copia **Login** y **clave SMTP** (`BREVO_SMTP_LOGIN`, `BREVO_SMTP_KEY`).
3. En **`MicroRM/docker/.env`** (no subir a Git), define al menos:
   - `NOTIFICATIONS_ENABLED=true`
   - `NOTIFICATIONS_FROM_EMAIL=...` (mismo remitente verificado)
   - `BREVO_SMTP_LOGIN=...` y `BREVO_SMTP_KEY=...`
   - `NOTIFICATIONS_MUESTRA_NOTIFY_TO=...` (recomendado: buzón donde quieres recibir el aviso; si lo dejas vacío, solo se envía si el **paciente** tiene correo en ficha)
4. **Docker Desktop:** desde la carpeta `docker/`, `docker compose up -d --build` (o `docker compose up -d --force-recreate microrm-api` si solo cambiaste el `.env`).
5. Revisa logs del contenedor `microrm-api`: mensaje **«Correo de nueva muestra enviado»** o el error concreto si falla SMTP.
6. **Front en local:** con el stack en Docker, no hace falta `VITE_PROXY_API_TARGET`; el proxy por defecto usa `8080`/`8081` (ver `docker/README.md`).

Si `NOTIFICATIONS_ENABLED=true` pero faltan login o clave SMTP, la API **no arranca** (fallo al crear el bean de correo).
