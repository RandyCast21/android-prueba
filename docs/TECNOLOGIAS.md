# Tecnologías

## Backend

| Tecnología | Versión | Para qué |
|-----------|---------|----------|
| Java | 21 | Lenguaje del backend (LTS) |
| Spring Boot | 3.5.16 | Framework de aplicación (web, DI, autoconfiguración) |
| Spring Web (MVC) | — | Endpoints REST |
| Spring Data JPA | — | Persistencia y repositorios |
| Hibernate | 6.x | Implementación JPA / ORM |
| Flyway | — | Migraciones versionadas de base de datos |
| Bean Validation | — | Validación declarativa de DTOs (`@NotBlank`, etc.) |
| springdoc-openapi | 2.8.6 | Documentación OpenAPI + Swagger UI |
| ojdbc11 | — | Driver JDBC de Oracle |
| Maven | (wrapper) | Build tool; se usa `./mvnw`, no requiere Maven instalado |

## Base de datos

| Tecnología | Versión | Para qué |
|-----------|---------|----------|
| Oracle Database XE | 21c | Motor de base de datos |
| PL/SQL | — | Funciones y procedimientos almacenados |
| Docker / docker-compose | — | Levantar Oracle localmente sin instalación manual |

## Cliente moderno (`android-compose`)

| Tecnología | Para qué |
|-----------|----------|
| Kotlin | Lenguaje |
| Jetpack Compose | UI declarativa |
| Material 3 | Sistema de diseño |
| ViewModel + StateFlow | Estado de UI (MVVM) |
| Navigation Compose | Navegación entre pantallas |
| Hilt | Inyección de dependencias |
| Retrofit + Moshi/Gson | Cliente HTTP y serialización |
| Coil | Carga de imágenes (pósters) |
| Coroutines | Concurrencia asíncrona |

## Cliente legacy (`android-legacy`)

| Tecnología | Para qué |
|-----------|----------|
| Java | Lenguaje |
| XML Layouts + Views | UI imperativa |
| RecyclerView | Listas |
| ViewModel + LiveData | Estado de UI (MVVM) |
| ViewBinding | Acceso a vistas sin `findViewById` |
| Retrofit + Gson | Cliente HTTP y serialización |
| Glide | Carga de imágenes (pósters) |

## Por qué estas elecciones

- **Spring Boot + JPA + Flyway** es el stack estándar de facto para servicios Java empresariales; Flyway aporta control de versiones del esquema como en producción.
- **Oracle en Docker** replica el motor real del puesto sin fricción de instalación.
- **Ambos clientes comparten la misma arquitectura (MVVM + repositorio)** para que la diferencia sea puramente la capa de UI: así se aprecia el valor de la migración a Compose (menos código, menos boilerplate, estado reactivo).
