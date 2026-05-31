# Pruebas de notificaciones (nueva muestra + Brevo / SMTP)

## 1. Pruebas automáticas (sin Brevo ni credenciales)

Desde la raíz del repo `MicroRM`:

```bash
# Solo tests de correo / listener de muestra
mvn -pl microrm-api test "-Dtest=MuestraRegistradaMailNotifierTest,BrevoSmtpNotificationGatewayGreenMailTest"
```

| Clase | Qué valida |
|-------|----------------|
| `MuestraRegistradaMailNotifierTest` | Mockito: destinatarios (laboratorio vs paciente), que no se envíe si no hay gateway o sin destinatario. |
| `BrevoSmtpNotificationGatewayGreenMailTest` | SMTP real contra **GreenMail** en memoria (mismo stack que con Brevo: `JavaMailSender` + `SimpleMailMessage`). |

Suite completa del módulo:

```bash
mvn -pl microrm-api test
```

Dependencia de prueba: **GreenMail** (`com.icegreen:greenmail`), alcance `test`.

## 2. Prueba manual contra Brevo (entorno real)

1. Rota cualquier clave SMTP que haya quedado expuesta y genera una nueva en Brevo.
2. En `docker/.env` (ruta típica `MicroRM/docker/.env`), sin subir secretos a Git:

   - `NOTIFICATIONS_ENABLED=true`
   - `NOTIFICATIONS_FROM_EMAIL` = remitente verificado en Brevo
   - `BREVO_SMTP_LOGIN`, `BREVO_SMTP_KEY`, host/puerto según Brevo
   - `NOTIFICATIONS_MUESTRA_NOTIFY_TO` = tu correo de prueba (recomendado)

3. Arranca la API: **`docker compose`** desde la carpeta `docker/` **o** `mvn spring-boot:run` desde `microrm-api/`.

### Si usas Maven o el IDE (API en 8081)

La API intenta cargar **`docker/.env`** con `spring.config.import` (`../docker/.env` o `./docker/.env`). El directorio de trabajo debe ser **`microrm-api`** o la **raíz del repo** para que encuentre el archivo.

Al registrar una muestra, revisa el log:

- **«Correo de nueva muestra no enviado … gateway inactivo»** → `NOTIFICATIONS_ENABLED` false o falta `BREVO_SMTP_KEY` / credenciales (el bean no se crea).
- **«Omitido correo … defina NOTIFICATIONS_MUESTRA_NOTIFY_TO»** → sin destinatario (ni variable ni correo del paciente).
- **«No se pudo enviar correo»** (+ traza) → error SMTP (clave incorrecta, remitente no verificado en Brevo, bloqueo de red, etc.).

4. Registra una muestra vía **POST** `/api/v1/muestras` (Swagger o el front). Tras el commit debe llegar el correo.

5. Si no llega, revisa spam en Gmail y el log de la API.

Documentación de variables: `documentos/notificaciones-brevo-notification-gateway.md`.
