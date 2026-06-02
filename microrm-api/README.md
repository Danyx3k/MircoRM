# microrm-api (Spring Boot)

Backend **MicroRM** con paquetes alineados al **diagrama de arquitectura MicroRM** (capa presentación separada de persistencia).

- **Paquete raíz:** `co.hospital.MicroRM`

## Estructura principal (diagrama de referencia)

| Capa en el diagrama | Paquete |
|---------------------|---------|
| `infrastructure` → **controller** | `co.hospital.MicroRM.infrastructure.controller` (REST, `@RestControllerAdvice`, respuestas HTTP por módulo) |
| `features` → `application` → **inputport** → Interactor | `...application.inputport.interactor` |
| `features` → `application` → **inputport** (puertos) | `...application.inputport` (interfaces `*InputPort`) |
| `features` → `application` → **usecase** → domain / impl | `...application.usecase.domain`, `...application.usecase.impl` |
| `infrastructure` → **persistence** → repository, adapter, entity, sql, mapper | `...infrastructure.persistence.repository`, `...adapter.sql.jpa`, `...entity`, `...sql`, `...mapper` |
| **crossscutting** | `...crossscutting` |

Los DTO de request/response compartidos con la API REST siguen hoy en `infrastructure.persistence.mapper.dto` (persistencia/consulta); si el curso exige `inputport.dto` por caso de uso, se puede migrar en un siguiente paso.

## Comandos

```powershell
cd microrm-api
.\mvnw.cmd clean compile
.\mvnw.cmd spring-boot:run
```
