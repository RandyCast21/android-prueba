# 🎬 Catálogo de Películas — Demo de Migración Android (XML → Jetpack Compose)

Proyecto de referencia que demuestra una **migración de una app Android de Java + XML (legacy) a Kotlin + Jetpack Compose (moderno)**, ambos clientes consumiendo el **mismo backend Spring Boot + Oracle**.

> Construido como muestra técnica para un proceso de migración. La gracia está en ver **la misma app, dos veces**: el "antes" (XML imperativo) y el "después" (Compose declarativo), sobre una API y una base de datos reales con procedimientos PL/SQL.

---

## 🧩 Componentes del stack

| Componente | Tecnología | Carpeta |
|-----------|-----------|---------|
| 🟦 Cliente **legacy** | Java + XML + MVVM (ViewModel/LiveData) + Retrofit | [`android-legacy/`](android-legacy/) |
| 🟩 Cliente **moderno** | Kotlin + Jetpack Compose + MVVM (StateFlow) + Hilt | [`android-compose/`](android-compose/) |
| ⚙️ **Backend** | Spring Boot 3.5 + Spring Data JPA + Flyway | [`backend/`](backend/) |
| 🗄️ **Base de datos** | Oracle XE 21c (Docker) + PL/SQL | [`docker-compose.yml`](docker-compose.yml) |

---

## 🚀 Arranque rápido (TL;DR)

```bash
# 1. Levantar Oracle
docker compose up -d

# 2. Levantar el backend (espera a que Oracle esté "healthy")
cd backend && ./mvnw spring-boot:run

# 3. API en http://localhost:8080/api/peliculas
#    Swagger UI en http://localhost:8080/swagger-ui.html

# 4. Abrir android-compose/ o android-legacy/ en Android Studio y ejecutar
```

Guía detallada (variables de entorno, emulador, IP del backend, deploy a Oracle Cloud): **[docs/EJECUTAR.md](docs/EJECUTAR.md)**.

---

## 📚 Documentación

| Documento | Contenido |
|-----------|-----------|
| [Arquitectura](docs/ARQUITECTURA.md) | Diagrama de capas, flujo de datos, decisiones de diseño |
| [Tecnologías](docs/TECNOLOGIAS.md) | Stack completo y por qué cada pieza |
| [MVVM](docs/MVVM.md) | Cómo se aplica el patrón en ambos clientes (comparativa) |
| [Endpoints](docs/ENDPOINTS.md) | Contrato REST completo con ejemplos `curl` |
| [Base Oracle](docs/BASE_ORACLE.md) | Modelo de datos, DDL, diagrama entidad-relación |
| [Procedimientos](docs/PROCEDIMIENTOS.md) | PL/SQL (funciones/procedimientos) y su consumo desde Spring |
| [Ejecutar](docs/EJECUTAR.md) | Puesta en marcha local + despliegue gratis |
| [Tests](docs/TESTS.md) | Estrategia y ejecución de pruebas |

---

## 🎯 ¿Qué demuestra este proyecto?

- **Dominio de ambos mundos Android**: UI imperativa (XML/Views) y declarativa (Compose).
- **Arquitectura limpia y en capas** replicada en los dos clientes (MVVM + repositorio).
- **Integración real con Oracle**, incluyendo **procedimientos y funciones PL/SQL** consumidos desde Spring.
- **Buenas prácticas de backend**: validación, manejo global de errores, migraciones versionadas (Flyway), documentación OpenAPI.
- **Pruebas automatizadas** en el backend (capa de servicio y capa web).

---

## 📂 Estructura del repositorio

```
android-prueba/
├── README.md                 ← estás aquí
├── docker-compose.yml        ← Oracle XE para desarrollo
├── docs/                     ← documentación del proyecto
├── backend/                  ← API Spring Boot + Oracle
├── android-compose/          ← cliente Kotlin + Jetpack Compose
└── android-legacy/           ← cliente Java + XML
```
