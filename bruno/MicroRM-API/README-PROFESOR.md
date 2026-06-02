# Bruno + MicroRM — guía para mostrar al profesor

Colección lista en esta carpeta: abre **`MicroRM-API`** en Bruno (Open Collection → elige el directorio que contiene `bruno.json`).

Para **WAF, API Gateway (8080), Debezium** y comparar con la API directa (**8081**), usa la colección hermana **`../MicroRM-Infra`** y su **`README-STACK.md`**.

## 1. Qué instalar

1. Descarga **Bruno** desde [usebruno.com](https://www.usebruno.com/) (app de escritorio).
2. Asegura que el backend **microrm-api** esté corriendo (por defecto **puerto 8081**).

## 2. Arrancar la API (antes de la demo)

Desde la raíz del repo **MicroRM** (donde está `mvnw.cmd`):

```powershell
cd D:\MicroRM
.\mvnw.cmd -f microrm-api/pom.xml spring-boot:run
```

Requisitos: **PostgreSQL** con BD `microrm` (o la que tengas en `DB_*`) y migraciones Flyway aplicadas. Si usas Docker del proyecto, levanta los servicios que indique tu `README` o `docker-compose`.

## 3. Abrir la colección en Bruno

1. Bruno → **Open Collection** (o **Import**).
2. Carpeta: `D:\MicroRM\bruno\MicroRM-API` (debe verse el archivo `bruno.json`).
3. Arriba a la derecha, elige el entorno **Local** (archivo `environments/Local.bru`).
4. Variable **`baseUrl`**: por defecto `http://localhost:8081`. Si cambiaste `API_PORT`, ajusta aquí.

## 4. Auth0 / JWT (muy importante)

En `microrm-api/src/main/resources/application.properties`:

- **`app.microrm.auth.enabled=false`** (valor por defecto): **no** hace falta token para pacientes, muestras ni listados. Los **catálogos** son públicos siempre en esta config.
- **`app.microrm.auth.enabled=true`**: casi todos los `GET/POST/PUT` bajo `/api/v1/...` exigen **`Authorization: Bearer <access_token>`** (mismo flujo que el front con Auth0).

**Cómo poner el token en Bruno (si Auth está activo):**

1. Obtén un access token de Auth0 (por ejemplo desde el front ya logueado en red DevTools → petición al API → cabecera `Authorization`, o desde Auth0 Dashboard / cliente de prueba).
2. En Bruno → entorno **Local** → variable **`accessToken`**: pega solo el JWT (sin la palabra `Bearer`).
3. La petición **04-sesion / Colaborador actual** ya usa `Bearer {{accessToken}}`. Para el resto, en Bruno puedes añadir **Auth → Bearer** en cada request o definir auth en la carpeta/colección (según versión de Bruno).

Si Auth está **desactivado**, la petición de sesión con Bearer puede devolver error o ignorar el token; para la demo con profe suele bastar **Auth desactivado** en local.

## 5. URLs base (todas bajo `{{baseUrl}}`)

| Uso | URL |
|-----|-----|
| Salud | `GET /actuator/health` |
| Contrato OpenAPI | `GET /v3/api-docs` |
| Swagger UI (navegador) | `http://localhost:8081/swagger-ui/index.html` |
| Catálogos | prefijo `GET /api/v1/catalogos/...` |
| Pacientes | prefijo `GET|POST|PUT /api/v1/pacientes/...` |
| Muestras | prefijo `GET|POST|PUT /api/v1/muestras/...` |
| Sesión colaborador | `GET /api/v1/sesion/colaborador` |

No hay `context-path`: la raíz es directamente el puerto (p. ej. `8081`).

## 6. Orden sugerido de la demo (consultas)

1. **00-salud / Actuator health** — comprueba que el servidor responde.
2. **00-salud / OpenAPI JSON** — opcional: muestra el contrato generado por SpringDoc.
3. **01-catalogos** — en este orden:
   - `tipos-documento`, `sexos`, `eps` (datos para formulario paciente).
   - `tipos-muestra?q=...`, `sitios-anatomicos?q=...` (autocomplete muestra).
4. **02-pacientes**
   - `Lista resumen` — listado corto.
   - `Con muestras` — mismo listado que usa el front “Pacientes y muestras”.
   - `Por identificacion` — edita el documento en la URL (ejemplo `1036941333`).
   - `Registrar POST` — crea paciente; cambia `numeroIdentificacion` si ya existe (debe ser único).
   - `Por UUID` / `Actualizar PUT` — copia un `id` real de una respuesta anterior y pégalo en la URL.
5. **03-muestras**
   - Antes del POST: copia del JSON de catálogos o de un paciente existente los UUID de **`idPaciente`**, **`idTipoMuestra`**, **`idSitioAnatomico`** y sustitúyelos en **Registrar POST** y en los PUT.
   - `fechaHoraToma`: ISO-8601 (p. ej. con `Z` en UTC está bien).
6. **04-sesion**
   - **Colaborador actual** — con `AUTH_ENABLED=false` (desarrollo): no lleva Bearer; el API devuelve un colaborador de desarrollo.
   - **Colaborador actual Bearer Auth0** — con Auth habilitado: pega el JWT en `accessToken` del entorno **Local**.

## 7. Cuerpos de ejemplo

**POST `/api/v1/pacientes`** — campos alineados al `RegisterPacienteRequest`:

- `numeroIdentificacion`, `nombre`, `apellido`, `fechaNacimiento` (fecha `YYYY-MM-DD`)
- `codigoTipoDocumento` (ej. `CC`), `sexo` (nombre del catálogo, ej. `Masculino`), `codigoEps` (ej. `EPS001`)
- opcionales: `celular`, `correo`, `observacionClinica`

**POST `/api/v1/muestras`**:

- `idPaciente`, `idTipoMuestra`, `idSitioAnatomico` (UUID)
- `fechaHoraToma` (instante ISO)

Códigos de catálogo sembrados en migraciones (ejemplos): tipos documento `CC`, `PA`, …; EPS `EPS001`, …; sexos por **nombre** `Masculino`, `Femenino`, `Otro`.

## 8. Qué enseñar al profesor (mensaje corto)

- **Arquitectura**: REST versionada `v1`, catálogos desacoplados, pacientes y muestras como recursos.
- **Contrato**: OpenAPI en `/v3/api-docs` y Swagger UI.
- **Herramienta**: Bruno reproduce las mismas URLs que el SPA, con entorno `baseUrl` y opcional `accessToken`.
- **Seguridad**: catálogos públicos en cadena dedicada; resto con JWT cuando `AUTH_ENABLED=true`.

## 9. Problemas frecuentes

| Síntoma | Qué revisar |
|---------|----------------|
| Connection refused | API no arrancada o puerto distinto de `baseUrl`. |
| 401 / MRM-3000 | Auth habilitado y falta Bearer o token expirado. |
| 403 colaborador | Token válido pero correo Auth0 no está en tabla colaborador microlab. |
| 409 / duplicado | Cambia `numeroIdentificacion` en POST paciente. |
| 404 paciente/muestra | UUID de URL incorrecto; copia desde respuestas previas. |

---

Si tras abrir la colección Bruno marca error de sintaxis en algún `.bru`, avisa la versión de Bruno y el archivo; el formato puede variar ligeramente entre versiones.
