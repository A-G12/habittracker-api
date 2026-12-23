# HabitTracker API

API REST para seguimiento de hábitos: crear hábitos, registrar su cumplimiento diario
y calcular rachas de días consecutivos.

## Stack
Java 17 · Spring Boot 4 · Spring Data JPA / Hibernate · PostgreSQL · Flyway · JUnit 5 
· Mockito · Docker · Swagger

## Funcionalidades
- CRUD de hábitos con validación y manejo global de errores
- Registro de cumplimiento
- Cálculo de racha actual y racha máxima
- Pruebas unitarias y de la capa web
- Migraciones de base de datos con Flyway

## Cómo correrlo
**Con Docker:**
    docker build -t habittracker-api .
    docker run --rm -p 8081:8081 habittracker-api

La documentación interactiva queda en `http://localhost:8081/swagger-ui/index.html`.

## En desarrollo
Despliegue en Azure (App Service + Azure Database for PostgreSQL).
