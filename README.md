# LabReserve

Sistema web para gestionar la disponibilidad y la reserva de laboratorios
universitarios. El proyecto se desarrolla como portafolio profesional y como
base técnica para un plan de tesis.

## Estado actual

El proyecto incluye actualmente:

- Java 21 y Spring Boot.
- Maven.
- PostgreSQL 17 mediante Docker Compose.
- Migraciones de base de datos con Flyway.
- Persistencia con Spring Data JPA.
- Validación y API REST con Spring MVC.
- Endpoint de salud con Spring Boot Actuator.
- Prueba de arranque con una base H2 aislada.
- Catálogo REST de sedes, pabellones y laboratorios.
- Validaciones, reglas de desactivación y respuestas de error estandarizadas.

## Requisitos

- JDK 21 (el proyecto de IntelliJ usa `temurin-21`).
- Docker Desktop.
- IntelliJ IDEA.
- Maven 3.9 o el Maven integrado en IntelliJ.

## Ejecución local

1. Copia `.env.example` como `.env` si deseas cambiar los valores locales. La
   API y Docker Compose leen ese archivo desde la raiz del proyecto.
2. Inicia PostgreSQL:

   ```powershell
   docker compose up -d
   ```

3. Ejecuta `LabReserveApplication` desde IntelliJ.
4. Comprueba el estado en `http://localhost:8080/actuator/health`.

PostgreSQL se publica en el puerto local `5433` para no interferir con otras
instalaciones de PostgreSQL que utilicen el puerto predeterminado `5432`.

La respuesta esperada es:

```json
{"status":"UP"}
```

## Pruebas

Desde IntelliJ, ejecuta la carpeta `src/test`. Desde una terminal que use JDK
21 también puedes ejecutar:

```powershell
.\mvnw.cmd test
```

Las pruebas utilizan H2 en memoria y no modifican la base PostgreSQL local.

## Estructura inicial de datos

La primera migración crea la jerarquía:

```text
Campus -> Building -> Laboratory
```

Todos los cambios posteriores del esquema deben agregarse como una nueva
migración en `src/main/resources/db/migration`. No se deben modificar tablas
manualmente desde DBeaver.

## API del catálogo

Todos los endpoints usan el prefijo `/api/v1`.

| Recurso | Crear | Listar | Consultar | Actualizar | Desactivar |
|---|---|---|---|---|---|
| Sedes | `POST /campuses` | `GET /campuses` | `GET /campuses/{id}` | `PUT /campuses/{id}` | `DELETE /campuses/{id}` |
| Pabellones | `POST /buildings` | `GET /buildings` | `GET /buildings/{id}` | `PUT /buildings/{id}` | `DELETE /buildings/{id}` |
| Laboratorios | `POST /laboratories` | `GET /laboratories` | `GET /laboratories/{id}` | `PUT /laboratories/{id}` | `DELETE /laboratories/{id}` |

Los pabellones pueden filtrarse con `?campusId={id}` y los laboratorios con
`?buildingId={id}`. La operacion `DELETE` realiza una desactivacion logica y
conserva el historial del recurso.

Reglas principales del catálogo:

- El nombre de la sede no se puede repetir.
- El código del pabellón es único dentro de su sede.
- El código del laboratorio es único en todo el sistema.
- No se pueden crear recursos dentro de una sede o pabellón inactivos.
- Una sede o pabellón no puede desactivarse mientras tenga hijos activos.
- La capacidad del laboratorio debe ser mayor que cero.

Los errores utilizan el formato `Problem Details` e incluyen un código estable,
por ejemplo `VALIDATION_ERROR`, `DUPLICATE_RESOURCE` o
`BUSINESS_RULE_VIOLATION`.

## Próximos módulos

1. Usuarios, roles y autenticación.
2. Horarios y consulta de disponibilidad.
3. Solicitudes y aprobación de reservas.
4. Bloqueos de mantenimiento y auditoría.
5. Reportes, frontend y módulo opcional de recomendación.
