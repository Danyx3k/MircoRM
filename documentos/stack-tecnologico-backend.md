# Stack tecnológico del backend MicroRM (documentación corregida)

Texto de referencia para informes y defensa del proyecto. Las versiones y el alcance del CI se toman del **repositorio** (`pom.xml`, `.github/workflows/ci.yml`).

---

## Visión general

El backend de **MicroRM** se desarrolla para el dominio del laboratorio de microbiología: API REST (`microrm-api`), **API Gateway** (`microrm-gateway`), persistencia PostgreSQL, seguridad OAuth2/JWT, integraciones opcionales (Kafka, Redis, notificaciones SMTP, CDC con Debezium) y despliegue local documentado con Docker (incl. WAF ModSecurity). La arquitectura (hexagonal / casos de uso por feature) se implementa en este monorepo Maven.

**Gestión de secretos y catálogos editables:** el modelo de referencia del proyecto incluye **Infisical** como baúl de secretos y **Strapi** como CMS para **mensajes de negocio** y **parámetros** configurables (ver secciones 9 y 10). La organización de carpetas y variables en Infisical está detallada en [infisical-organizacion.md](infisical-organizacion.md).

---

## 1. Java 26

- En el **parent POM** (`pom.xml`) está definido `java.version` **26**.
- En **GitHub Actions** (`.github/workflows/ci.yml`) se usa la distribución **Eclipse Temurin** con `java-version: '26'`.
- La cadena exacta **26.0.1** depende del JDK instalado en cada máquina (desarrollo o CI); lo correcto en documentación es **Java 26** alineado con el proyecto, o “Java 26 (p. ej. Temurin 26.x)” si se quiere ser explícitos.

Java es un lenguaje tipado y maduro, habitual en sistemas con requisitos de mantenibilidad y seguridad. La elección de una versión LTS o actual del JDK sigue la política del equipo y del entorno de despliegue.

---

## 2. Spring Boot 4.x y ecosistema Spring

En el repositorio la versión gestionada es **Spring Boot 4.0.6** (`microrm-parent` → `spring-boot-starter-parent`).

**Importante:** en documentación técnica conviene hablar de **Spring Boot 4.0.x** (es lo que fija dependencias y BOM). “Spring Framework 7.x” puede ser cierto como **dependencia transitiva** emparejada por ese Boot, pero **no** es el número que el equipo fija directamente en el `pom`; quien lea el proyecto verá primero **Spring Boot**.

Submódulos / starters **realmente usados** en `microrm-api` (entre otros):

| Starter / módulo | Uso en MicroRM |
|------------------|----------------|
| `spring-boot-starter-webmvc` | API REST (modelo de peticiones HTTP sobre Servlet stack). |
| `spring-boot-starter-data-jpa` | Acceso a datos con JPA/Hibernate hacia **PostgreSQL**. |
| `spring-boot-starter-security` + `spring-boot-starter-oauth2-resource-server` | Seguridad; en este proyecto la API actúa como **resource server JWT** (p. ej. **Auth0**), no LDAP/Active Directory en el código actual. |
| `spring-boot-starter-validation` | Validación de beans (DTO/request). |
| `spring-boot-starter-actuator` | Salud y metadatos operativos. |
| `spring-boot-starter-kafka` / `spring-boot-starter-data-redis` / `spring-boot-starter-mail` | Integraciones opcionales según configuración. |
| Flyway | Migraciones de esquema. |
| Springdoc OpenAPI | Documentación OpenAPI / Swagger UI. |

**Spring Cloud Gateway** está en el artefacto **`microrm-gateway`**, con BOM **Spring Cloud 2025.1.0** (`spring-cloud-dependencies` en el parent). El arranque con Docker documenta el flujo **WAF → gateway → API**.

---

## 3. IDE (IntelliJ u otro)

El repositorio **no** impone un IDE concreto. Es habitual usar **IntelliJ IDEA** (o VS Code, Eclipse, etc.) con soporte Maven y Java. Lo que sí está versionado es **Maven** (`mvnw`) y el código fuente en **Git**.

---

## 4. MapStruct 1.6.x

En el parent POM: **`mapstruct.version` = 1.6.3** (línea 1.6.x).

MapStruct genera implementaciones de mappers en **tiempo de compilación**, con tipado fuerte. Es adecuado para conversiones explícitas entre capas (p. ej. request HTTP ↔ TO de aplicación, dominio ↔ entidades).

**Nota sobre ISO 15189:** la norma exige control del proceso y trazabilidad; MapStruct ayuda a que las conversiones sean **explícitas y revisables en código**, pero no “certifica” ISO por sí solo. En informes académicos conviene formularlo como **apoyo a buenas prácticas de calidad**, no como cumplimiento automático de la norma.

---

## 5. Calidad de código (SonarQube)

**Estado en el repositorio:** no hay configuración de **SonarQube** en el pipeline de GitHub Actions ni `sonar-project.properties` en el árbol actual. Si el equipo usa **SonarLint / SonarQube** en el IDE o un servidor Sonar externo, debe documentarse como **proceso del equipo**, no como parte del CI versionado en este repo.

Para no incurrir en error: no afirmar “GitHub Actions ejecuta SonarQube” hasta que exista un job que lo haga.

---

## 6. Seguridad dinámica (OWASP ZAP)

**Estado en el repositorio:** el workflow `.github/workflows/ci.yml` **no** incluye OWASP ZAP ni escaneos DAST automatizados.

Sí hay capa **WAF** con **ModSecurity + OWASP CRS** en `docker/compose.yaml` (defensa en profundidad en el perímetro HTTP documentado en `docker/README.md` y `waf/README.md`).

Recomendación para documentación: separar **WAF en runtime** de **ZAP como pentest/DAST manual o futuro job de CI** si se añade.

---

## 7. GitHub y GitHub Actions

- **GitHub:** alojamiento del código y colaboración (pull requests, issues, etc.).
- **Dependabot:** presente en `.github/dependabot.yml` (actualización de dependencias).
- **GitHub Actions** (`.github/workflows/ci.yml`), en la práctica actual:
  - **Job `build-test`:** `mvn -B -ntp verify` (compila y ejecuta tests de **microrm-api** y **microrm-gateway**).
  - **Job `docker-compose-validate`:** valida la sintaxis de `docker/compose.yaml`.

**No** está modelado en el workflow actual: despliegue automático a un servidor Windows, análisis Sonar en CI, ni ZAP. Si existe despliegue manual u otra pipeline, documentarlo aparte con su URL o nombre de workflow.

Sobre **ISO 15189** y trazabilidad: Git y Actions aportan **trazabilidad de cambios y de ejecución de build**; el alcance normativo debe redactarlo el responsable de calidad del laboratorio.

---

## 8. Resumen de correcciones respecto a un borrador anterior

| Afirmación incorrecta o imprecisa | Corrección basada en el repo |
|-----------------------------------|------------------------------|
| “Spring Framework 7.x” como eje principal | Declarar **Spring Boot 4.0.6**; mencionar Spring Framework solo si se explica la relación con el BOM del Boot. |
| “Spring MVC” como nombre del starter | En Boot 4 el artefacto es **`spring-boot-starter-webmvc`**. |
| Active Directory para la API | La API usa **OAuth2 Resource Server / JWT** (configuración típica **Auth0** en `application.properties` / Docker env). |
| GitHub Actions ejecuta SonarQube, ZAP y despliegue | Hoy el CI es **Maven verify** + **validación de compose**; lo demás no está en el YAML. |
| MapStruct “garantiza ISO 15189” | Formular como apoyo a conversiones auditables, no como certificación. |

---

## 9. Infisical — baúl de secretos

**Infisical** es el **gestor de secretos** (vault) de referencia para MicroRM: centraliza contraseñas, tokens de proveedores (Auth0, SendGrid SMTP, etc.) y cualquier valor que **no** deba versionarse en Git ni quedar en texto plano en repositorios públicos.

**Rol en el proyecto**

- Los desarrolladores y el entorno local pueden inyectar secretos al **Docker Compose** y a la API mediante el **CLI de Infisical** (`infisical run`) y variables de entorno, según [infisical-organizacion.md](infisical-organizacion.md) y [infisical-keyvault.md](infisical-keyvault.md).
- La convención de **nombres de variables** (keys) alineadas con `docker/compose.yaml` está en [../docker/INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md).
- El **path de carpeta** recomendado en el proyecto Infisical para el stack Docker es **`/microrm/docker`**; para credenciales del CMS Strapi se recomienda una carpeta separada **`/microrm/strapi`** (mismo proyecto Infisical `MicroRM`, distinto alcance de permisos).

**Qué documentar en informes**

- Que los secretos **no** viven en el código fuente sino en Infisical (o en el gestor corporativo equivalente).
- Que el acceso sigue el principio de **mínimo privilegio** (identidades de máquina solo lectura sobre el path que necesitan).
- Que la trazabilidad de **quién** rotó un secreto queda en la auditoría de Infisical, alineado con buenas prácticas de seguridad en entornos clínicos/laboratorio.

---

## 10. Strapi — catálogo de mensajes y parámetros

**Strapi** es el **CMS headless** de referencia para contenidos que deben poder **cambiarse sin redeployar** el backend: textos de mensajes orientados a usuario (códigos tipo `MRM-xxxx`), textos técnicos si aplica, y **parámetros de negocio** (umbrales, flags, textos legales cortos, etc.) que no justifican una migración SQL cada vez.

**Separación de responsabilidades**

| Origen | Contenido típico |
|--------|-------------------|
| **Strapi** | Mensajes y parámetros **editables por perfil no desarrollador** (coordinación de laboratorio, calidad), versionados en el CMS y consumidos por la API en tiempo de ejecución o con caché controlada. |
| **Código / enum** | Códigos estables de negocio (`MRM-1007`, etc.) como **identificadores**; el texto mostrado puede resolverse desde Strapi por ese código e idioma (`es`, `en`, …). |
| **Base de datos transaccional (PostgreSQL)** | Datos operativos del laboratorio (pacientes, muestras, catálogos microlab transaccionales). |

**Modelo de contenido sugerido (para documentación y diseño del CMS)**

- Colección **mensajes API**: campos mínimos recomendados `codigo` (coincide con el código del mensaje, p. ej. `MRM-1007`), `locale`, `texto` (cuerpo para el usuario). Opcional: `textoTecnico` para soporte o logs.
- Colección **parámetros**: campos `clave` (única por entorno o global), `valor`, opcional `entorno` (`dev` / `staging` / `prod`) para el mismo nombre con distinto valor por ambiente.

**Credenciales Strapi en Infisical**

- La **URL pública o interna** de la API Strapi y el **token de API** (solo lectura para la API de MicroRM) deben almacenarse como secretos; ver la tabla ampliada en [../docker/INFISICAL_SECRET_KEYS.md](../docker/INFISICAL_SECRET_KEYS.md) y la carpeta **`/microrm/strapi`** en [infisical-organizacion.md](infisical-organizacion.md).

**Nota para redacción académica**

- Strapi permite que el laboratorio **ajuste textos y parámetros** acorde a auditorías (p. ej. ISO 15189) sin pasar por un ciclo completo de desarrollo, manteniendo el código enfocado en reglas de negocio estables.

---

## 11. Cómo mantener este documento al día

Tras cada cambio relevante de versiones:

1. Revisar `pom.xml` (parent): `spring-boot-starter-parent`, `java.version`, `mapstruct.version`, `spring-cloud.version`.
2. Revisar `.github/workflows/ci.yml` por nuevos jobs (Sonar, ZAP, deploy).
3. Revisar si la integración **Strapi** o los paths de **Infisical** cambiaron y actualizar las secciones 9–10 y los documentos enlazados.
4. Ajustar este archivo y, si aplica, el README principal del backend.
