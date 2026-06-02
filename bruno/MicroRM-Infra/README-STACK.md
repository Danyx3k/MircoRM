# Bruno — WAF, API Gateway y stack Docker (MicroRM)

Colección complementaria a **`../MicroRM-API`**. Sirve para **comparar** la misma ruta contra la API directa (**8081**) y contra la entrada **WAF → Gateway → API** (**8080**), y para tocar servicios auxiliares del compose.

## Requisito

Tener levantado el stack desde `docker/` (ver `docker/README.md`):

```powershell
cd D:\MicroRM\docker
copy env.example .env
docker compose up -d --build
docker compose ps
```

## Entornos (arriba en Bruno)

| Entorno | `baseUrl` / variables | Uso |
|---------|------------------------|-----|
| **WAF entrada 8080** | `http://localhost:8080` | Tráfico real del front: **ModSecurity (CRS) → Nginx → Spring Cloud Gateway → microrm-api**. |
| **API directo 8081** | `http://localhost:8081` | Salta WAF y gateway; útil para depurar la API sola. |
| **Debezium Connect** | `connectUrl` = `http://localhost:8083` | Solo las peticiones de la carpeta **04-debezium**. |

## Cómo enseñar el flujo al profesor

1. Elige entorno **API directo 8081** y ejecuta **01-comparar-rutas / Health** y **Catalogos EPS**.
2. Cambia a **WAF entrada 8080** y ejecuta **los mismos requests**: mismas rutas (`/actuator/health`, `/api/v1/catalogos/eps`), otro “salto” de red.
3. **02-gateway / Actuator gateway routes**: lista las rutas declaradas en `microrm-gateway` (`/api/**`, `/actuator/**`, OpenAPI, rewrite `/micro-rm/**`).  
   - Conviene tener seleccionado **WAF 8080** (el gateway es quien expone ese actuator de gateway). Con **8081** suele responder la **API** y **no** incluye `gateway/routes` (puede dar 404).
4. **02-gateway / Prefijo micro-rm rewrite**: solo tiene sentido con **8080** (el rewrite está en el gateway). Ejemplo: `/micro-rm/api/v1/catalogos/sexos` → upstream `/api/v1/catalogos/sexos`.
5. **Auth0**: en `docker/.env` suele ir `AUTH_ENABLED=true`. Entonces los GET a `/api/v1/pacientes/...` necesitan **Bearer**. Usa **03-waf-demo / Pacientes lista Bearer Auth0** y pega el JWT en `accessToken`. Si en tu `.env` desactivaste auth, usa **Pacientes lista** (sin Bearer).
6. **04-debezium**: entorno **Debezium Connect** → `GET /connectors` comprueba que Kafka Connect esté arriba (si el servicio no está levantado, fallará la conexión).

## Mapa de puertos (host)

| Puerto | Servicio |
|--------|-----------|
| **8080** | WAF (entrada única documentada) |
| **8081** | microrm-api (depuración directa) |
| **8083** | Debezium Connect |
| **9092** | Kafka broker (no es HTTP REST estándar para Bruno) |
| **6379** | Redis (protocolo Redis, no REST) |

## Swagger

- Tras el stack: `http://localhost:8080/swagger-ui/index.html` (vía WAF+gateway).
- Directo API: `http://localhost:8081/swagger-ui/index.html`.

## ModSecurity (WAF)

Si una petición devuelve **403** con cuerpo HTML o bloqueo CRS, revisa `docker/waf/README.md` y reglas de exclusión. Los GET JSON sencillos suelen pasar con paranoia por defecto.

## Notification gateway (SendGrid)

No es un HTTP separado: es **SMTP desde microrm-api** cuando `NOTIFICATIONS_ENABLED=true`. Documentación `documentos/notificaciones-sendgrid-notification-gateway.md` y pruebas `mvn -pl microrm-api test` descritas en `documentos/pruebas-notificaciones-muestra.md`.
