# Arquitectura

## Visión general

Sistema de 3 capas físicas: dos clientes Android que hablan por HTTP/REST con un backend Spring Boot, que a su vez persiste en Oracle. Los clientes son **intercambiables** — implementan la misma funcionalidad con tecnologías distintas.

```
┌───────────────────────┐     ┌───────────────────────┐
│  Android LEGACY        │     │  Android MODERNO       │
│  Java + XML            │     │  Kotlin + Compose      │
│  ViewModel + LiveData  │     │  ViewModel + StateFlow │
│  Retrofit ─────────────┼──┐  │  Retrofit ─────────────┼──┐
└───────────────────────┘  │  └───────────────────────┘  │
                           │                              │
                     HTTP / JSON (REST)                   │
                           │                              │
                           ▼                              ▼
                 ┌──────────────────────────────────────────┐
                 │            BACKEND (Spring Boot)           │
                 │                                            │
                 │  Controller  →  Service  →  Repository     │
                 │      │             │            │          │
                 │   (Web/DTO)   (reglas de     (Spring Data  │
                 │               negocio)         JPA)        │
                 │                     │                      │
                 │              EstadisticaService            │
                 │              (CallableStatement → PL/SQL)  │
                 └───────────────────────┬────────────────────┘
                                         │ JDBC (ojdbc11)
                                         ▼
                          ┌───────────────────────────┐
                          │      Oracle XE 21c         │
                          │  Tablas + Índices          │
                          │  Funciones y Procedimientos│
                          │  PL/SQL                    │
                          └───────────────────────────┘
```

## Capas del backend

| Capa | Responsabilidad | Clases |
|------|-----------------|--------|
| **Web** (`web/`) | Exponer endpoints REST, mapear HTTP, validar entrada | `PeliculaController`, `GeneroController`, `EstadisticaController`, `ManejadorGlobalErrores` |
| **DTO** (`dto/`) | Contratos de entrada/salida (desacoplan la API de las entidades) | `PeliculaRequest`, `PeliculaResponse`, `GeneroResponse`, `EstadisticaGeneroDto` |
| **Service** (`service/`) | Reglas de negocio, transacciones, orquestación | `PeliculaService`, `GeneroService`, `EstadisticaService` |
| **Repository** (`repository/`) | Acceso a datos con Spring Data JPA | `PeliculaRepository`, `GeneroRepository` |
| **Domain** (`domain/`) | Entidades JPA (mapean tablas) | `Pelicula`, `Genero` |
| **Config** (`config/`) | CORS, OpenAPI | `ConfiguracionWeb` |

## Flujo de una petición (ejemplo: crear película)

1. El cliente Android envía `POST /api/peliculas` con un JSON.
2. `PeliculaController` recibe el `PeliculaRequest` y lo valida (`@Valid`).
3. `PeliculaService` busca el `Genero`, construye la entidad `Pelicula` y la guarda vía `PeliculaRepository`.
4. Spring Data JPA genera el `INSERT`; Oracle asigna el `id` (columna IDENTITY).
5. El servicio devuelve un `PeliculaResponse`; el controller responde `201 Created`.

## Integración con PL/SQL

`EstadisticaService` no usa JPA para leer/escribir tablas, sino que **invoca lógica que vive en Oracle**:

- La **función** `fn_rating_promedio_genero` se llama con una consulta nativa.
- Los **procedimientos** `sp_actualizar_rating` y `sp_estadisticas_por_genero` se llaman con `StoredProcedureQuery` (JPA/JDBC `CallableStatement`), incluyendo el manejo de un **cursor de referencia** (`SYS_REFCURSOR`).

Ver detalle en [PROCEDIMIENTOS.md](PROCEDIMIENTOS.md).

## Decisiones de diseño

- **Flyway como fuente de verdad del esquema.** Hibernate se configura con `ddl-auto=validate`: no crea ni altera tablas, solo verifica que las entidades concuerden con lo que crean las migraciones SQL. Esto refleja un entorno real donde la DBA controla el DDL.
- **DTOs en vez de exponer entidades.** Evita filtrar el modelo interno y problemas de serialización lazy.
- **Manejo de errores centralizado** con `@RestControllerAdvice` para respuestas consistentes.
- **Mismo contrato REST para ambos clientes**, lo que hace la comparación XML vs Compose 100% justa: solo cambia la capa de presentación.
