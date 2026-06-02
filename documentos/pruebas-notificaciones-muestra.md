# Pruebas de notificaciones (nueva muestra + SendGrid / SMTP)

## 1. Pruebas automáticas (sin SendGrid ni credenciales reales)

```powershell
cd D:\MicroRM
mvn -pl microrm-api test "-Dtest=MuestraRegistradaMailNotifierTest,SendGridSmtpNotificationGatewayGreenMailTest"
```

| Clase | Qué valida |
|-------|----------------|
| `MuestraRegistradaMailNotifierTest` | Lógica del notificador con gateway simulado / desactivado. |
| `SendGridSmtpNotificationGatewayGreenMailTest` | SMTP contra **GreenMail** en memoria (`JavaMailSender` + `SimpleMailMessage`). |

## 2. Prueba manual contra SendGrid (entorno real)

1. Rota cualquier API key expuesta y crea una nueva en SendGrid.
2. Variables mínimas (PowerShell o `docker/.env`):

   - `NOTIFICATIONS_ENABLED=true`
   - `NOTIFICATIONS_FROM_EMAIL` = remitente verificado
   - `SENDGRID_API_KEY`, `SENDGRID_SMTP_LOGIN` (p. ej. `apikey`), host/puerto si no usas los por defecto

3. Arranca la API con esas variables y registra una muestra vía API o Bruno.

## 3. Diagnóstico rápido

- **«Correo de nueva muestra no enviado … gateway inactivo»** → `NOTIFICATIONS_ENABLED` false o falta `SENDGRID_API_KEY` (el bean no se crea).

- **«No se pudo enviar correo»** (+ traza) → error SMTP (clave incorrecta, remitente no verificado, bloqueo de red, etc.).

Documentación de variables: `documentos/notificaciones-sendgrid-notification-gateway.md`.
