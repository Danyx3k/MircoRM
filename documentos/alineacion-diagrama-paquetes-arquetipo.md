# Alineación con el diagrama de paquetes (arquetipo de referencia)

Referencia: diagrama *Arquetipo de referencia-Diagrama de paquetes* (draw.io).  
Raíz del diagrama: `co.sanvicente` → en MicroRM se mantiene **`co.hospital.MicroRM`** (equivalente institucional).

## 1. Árbol que representa el diagrama (nombres corregidos)

```
co.hospital.MicroRM                    # diagrama: co.sanvicente
├── crosscutting                       # diagrama: "Croscoutting"
├── features                           # diagrama: "fetures"
│   └── <caso de uso>                  # diagrama: carpeta "MircoRM" = un módulo por caso
│       └── application                # diagrama: "aplicaction"
│           ├── inputport
│           │   ├── interactor        # diagrama: Interactor
│           │   ├── dto               # diagrama: dto
│           │   └── mapper            # diagrama: mapper (lado entrada / TO)
│           └── usecase
│               ├── domain
│               ├── impl
│               └── mapper             # diagrama: mapper (dominio ↔ persistencia)
├── application                        # diagrama: bloque inferior "Aplication" (opcional / kernel compartido)
│   ├── inputport
│   └── usecase
└── infrastructure
    ├── controller
    └── persistence
        ├── repository
        ├── adapter
        ├── entity
        ├── mapper
        └── sql
```

El diagrama dibuja **dos** bloques `infrastructure`: uno solo con `controller` y otro con `persistence`. En código basta **un** `infrastructure` con esas dos ramas (como tienes ahora).

## 2. Mapa diagrama ↔ MicroRM actual (`microrm-api`)

| Diagrama (idea) | MicroRM hoy | Estado |
|-------------------|-------------|--------|
| `crosscutting` | `crossscutting` (typo histórico) | Mismo rol; renombrar a `crosscutting` sería **cosmético** (mucho impacto en imports). |
| `features.<caso>.application` | `features.paciente.registernewpatient.application`, etc. | **Alineado** (caso de uso por carpeta). |
| `inputport` + `Interactor` | `...inputport` + `...inputport.interactor` | **Alineado**. |
| `inputport.dto` | `features.paciente.application.inputport.dto` (compartido por casos del agregado) | **Aceptable**: el diagrama mezcla dto bajo el caso; vosotros agrupáis DTO de paciente bajo `features.paciente.application...`. |
| `inputport.mapper` | MapStruct en `infrastructure.controller.<módulo>.mapper` | **Diferencia**: el diagrama sugiere mapper bajo *inputport*; UcoParking/arquetipo suele poner **request → TO** en *controller*. Decisión: o **documentáis** que “mapper HTTP” vive en controller, o **movéis** esos mappers a `features.<caso>.application.inputport.mapper`. |
| `usecase.domain` / `impl` / `mapper` | Presentes bajo cada caso | **Alineado**. |
| `infrastructure.controller` | `infrastructure.controller` (+ `advice`) | **Alineado** (`advice` es transversal; puede quedarse aquí o en `crosscutting`). |
| `persistence.repository` | `infrastructure.persistence.repository` | **Alineado**. |
| `persistence.adapter` | `...repository.adapter.sql.jpa` (y jdbc) | **Más anidado** que el diagrama; semánticamente es el **adapter** del hexágono. Opcional: aplanar a `persistence.adapter.jpa`. |
| `persistence.entity` | `persistence.entity` + `persistence.sql.entity` (JPA) | **Dos capas**: entidad de dominio persistencia vs JPA; el diagrama solo muestra una carpeta `entity` — podéis explicar al profe “doble entidad” o unificar nombres en la memoria del curso. |
| `persistence.mapper` | `persistence.mapper` (`MapperJPA`) | **Alineado** (vacío de DTO REST tras la migración a controller). |
| `persistence.sql` | `persistence.sql` (repos Spring Data) | **Alineado**. |
| `persistence.query` | Servicios `ListPacientesConsultaService`, etc. | **No sale en el diagrama**; encaja como *read side* de infraestructura o como *application service* — para el profe: decidís regla (“consultas en `persistence.query`”) y la mantenéis. |
| Bloque `application` suelto (raíz) | No existe como paquete raíz | **Opcional** del diagrama; no hace falta duplicar si todo está bajo `features.*.application`. |

## 3. Qué haría el profesor al revisar (mensaje corto)

1. **Hexágono claro**: `features` = aplicación por caso; `infrastructure` = adapters (HTTP + BD).  
2. **Dependencias**: `features` no debería importar `controller`; los controllers llaman a `inputport`.  
3. **Mappers**: acordar una sola historia (TO en application, HTTP en controller) y reflejarla en el diagrama o en el código.

## 4. Pasos concretos si queréis “igual que el dibujo” al 100%

Orden sugerido (cada uno = PR pequeño):

1. **Documentar** en el README del API la convención de paquetes (este archivo + diagrama).  
2. **Opcional**: renombrar `crossscutting` → `crosscutting` (buscar/reemplazar en todo el módulo).  
3. **Opcional**: mover `RegisterPacienteRequestMapper` a `features.paciente....inputport.mapper` si el curso exige mapper bajo `inputport` (implica que la capa application conozca los records de request o una interfaz intermedia).  
4. **Opcional**: aplanar `repository.adapter.sql.jpa` → `persistence.adapter.jpa` solo si el profe lo pide explícitamente.  
5. **No tocar** sin motivo: `query`, `security`, `config`, `messaging` — añadirlos al diagrama como subpaquetes de `infrastructure` para la entrega.

## 5. Resumen

El backend **ya sigue la idea** del diagrama (features por caso, application con inputport/usecase, infrastructure con controller y persistence). Las diferencias son **nombres** (crossscutting), **detalle de mappers** (controller vs inputport) y **profundidad** de `adapter`/`entity`. No hace falta un mega-refactor salvo que el profesor exija coincidencia literal de nombres de carpetas.

Si queréis, el siguiente paso puede ser un **PR solo de documentación** (README + este archivo) o un **refactor acotado** (por ejemplo mappers bajo `inputport`).
