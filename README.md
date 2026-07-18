# LabReserve

Sistema web para gestionar la disponibilidad y la reserva de laboratorios
universitarios. El proyecto se desarrolla como portafolio profesional y como
base técnica para un plan de tesis.

## Estado actual

La primera base técnica incluye:

- Java 21 y Spring Boot.
- Maven.
- PostgreSQL 17 mediante Docker Compose.
- Migraciones de base de datos con Flyway.
- Persistencia con Spring Data JPA.
- Validación y API REST con Spring MVC.
- Endpoint de salud con Spring Boot Actuator.
- Prueba de arranque con una base H2 aislada.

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
mvn test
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

## Próximos módulos

1. Catálogo de sedes, pabellones y laboratorios.
2. Usuarios, roles y autenticación.
3. Horarios y consulta de disponibilidad.
4. Solicitudes y aprobación de reservas.
5. Bloqueos de mantenimiento y auditoría.
6. Reportes, frontend y módulo opcional de recomendación.
