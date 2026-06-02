# microrm-api (Spring Boot)

Backend **MicroRM** con paquetes alineados al **diagrama de arquitectura MicroRM** (capa presentación separada de persistencia).

- **Paquete raíz:** `co.hospital.MicroRM`

Alineación con el **diagrama de paquetes del arquetipo** (draw.io): ver `documentos/alineacion-diagrama-paquetes-arquetipo.md`.

## Estructura principal (diagrama de referencia)

| Capa en el diagrama | Paquete |
|---------------------|---------|
| `infrastructure` → **controller** | `co.hospital.MicroRM.infrastructure.controller` (REST, `@RestControllerAdvice`, respuestas HTTP por módulo) |
| `features` → `application` → **inputport** → Interactor | `...application.inputport.interactor` |
| `features` → `application` → **inputport** (puertos) | `...application.inputport` (interfaces `*InputPort`) |
| `features` → `application` → **usecase** → domain / impl | `...application.usecase.domain`, `...application.usecase.impl` |
| `infrastructure` → **persistence** → repository, adapter, entity, sql, mapper | `...infrastructure.persistence.repository`, `...adapter.sql.jpa`, `...entity`, `...sql`, `...mapper` |
| **crossscutting** | `...crossscutting` |

Los **DTO REST** (requests/responses) viven en `infrastructure.controller.<módulo>` junto a los controllers. Los **TO de aplicación** (entrada a casos de uso) están en `features.<caso>.application.inputport.dto`. Los mappers MapStruct de request → input TO están en `infrastructure.controller.<módulo>.mapper`; el mapeo dominio ↔ entidad JPA va en `features.<caso>.application.usecase.mapper` y los mappers JPA en `infrastructure.persistence.mapper` (patrón alineado a UcoParking).

**Fechas y zona horaria:** en persistencia y dominio se usan `Instant` / `TIMESTAMPTZ` (un instante inequívoco). En las **respuestas JSON** de paciente y muestra, los campos de fecha-hora se exponen como `OffsetDateTime` en **America/Bogota** (ISO-8601 con `-05:00`), usando `MicroRMBusinessTime.toOffsetDateTime`. Los **POST** pueden seguir enviando `fechaHoraToma` como `Instant` en JSON (p. ej. terminado en `Z`). `spring.jackson.time-zone` y `hibernate.jdbc.time_zone` están en `America/Bogota` en `application.properties`.

## Comandos

```powershell
cd D:\MicroRM
.\mvnw.cmd -f microrm-api/pom.xml clean compile
.\mvnw.cmd -f microrm-api/pom.xml spring-boot:run
```

## Colección Bruno (demo / profesor)

En el repo:

- **`bruno/MicroRM-API`**: peticiones REST del dominio (pacientes, muestras, catálogos). Ver **`README-PROFESOR.md`**.
- **`bruno/MicroRM-Infra`**: **WAF (8080)**, comparación con **API directa (8081)**, actuator del **Spring Cloud Gateway**, prefijo **`/micro-rm`**, **Debezium**. Ver **`README-STACK.md`**.
