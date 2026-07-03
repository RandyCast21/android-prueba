# Tests

## Backend

El backend incluye pruebas automatizadas en dos niveles, ejecutadas sobre una base **H2 en memoria** (modo Oracle) para que corran rápido y **sin depender de un Oracle levantado**.

### Ejecutar
```bash
cd backend
./mvnw test
```

Resultado esperado: **10 pruebas, 0 fallos**.

```
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Qué se prueba

| Clase | Tipo | Cubre |
|-------|------|-------|
| `PeliculaServiceTest` | Integración (servicio + JPA + H2) | Crear, obtener, listar, filtrar por género, actualizar, eliminar y el caso "no encontrado" |
| `PeliculaControllerTest` | Capa web (`@WebMvcTest` + Mockito) | Mapeo HTTP, serialización JSON, validación (`400`), recurso inexistente (`404`), creación (`201`) |
| `BackendApplicationTests` | Smoke | El contexto de Spring levanta correctamente |

### Detalles de la estrategia

- **`PeliculaServiceTest`** usa `@SpringBootTest` + `@Transactional` (rollback por test). Verifica el CRUD real contra H2, incluyendo que `obtener` sobre un id inexistente lance `RecursoNoEncontradoException`.
- **`PeliculaControllerTest`** usa `@WebMvcTest` con `@MockitoBean` para simular la capa de servicio y `MockMvc` para ejercitar los endpoints. Comprueba que la validación de Bean Validation devuelve `400` con el detalle del campo, y que las excepciones se traducen al formato de error estándar.
- **Configuración de test**: `src/test/resources/application.properties` desactiva Flyway y usa `ddl-auto=create-drop`, de modo que Hibernate crea el esquema desde las entidades.

### Nota sobre los procedimientos PL/SQL

La lógica PL/SQL (`fn_rating_promedio_genero`, `sp_actualizar_rating`, `sp_estadisticas_por_genero`) es específica de Oracle y **no** se ejercita con H2. Su verificación se hace de forma **manual/integrada contra el Oracle real** (ver más abajo), que es donde tiene sentido probarla.

### Verificación manual de la API + PL/SQL (contra Oracle)

Con Oracle y el backend levantados (ver [EJECUTAR.md](EJECUTAR.md)):
```bash
# CRUD
curl http://localhost:8080/api/peliculas
curl -X POST http://localhost:8080/api/peliculas -H "Content-Type: application/json" \
  -d '{"titulo":"Dune","generoId":1,"anio":2021,"rating":8.0}'

# PL/SQL
curl http://localhost:8080/api/generos/1/rating-promedio      # función
curl http://localhost:8080/api/estadisticas/por-genero        # procedimiento + REF CURSOR
curl -X PATCH http://localhost:8080/api/peliculas/1/rating \
  -H "Content-Type: application/json" -d '{"rating":9.1}'      # procedimiento
```

---

## Clientes Android

Para la demo, la verificación de los clientes es **manual** (recorrido de las pantallas Lista → Detalle → Formulario en el emulador). Compilan y empaquetan con:

```bash
cd android-compose   # o android-legacy
./gradlew assembleDebug
```

### Extensiones naturales (no incluidas para acotar el alcance)
- **Compose**: tests de UI con `androidx.compose.ui:ui-test-junit4` (semántica) y tests de `ViewModel` con `kotlinx-coroutines-test` + fake repository.
- **Legacy**: tests de `ViewModel` con `androidx.arch.core:core-testing` (para `LiveData`) + fake repository; UI con Espresso.

Ambos casos se apoyarían en inyectar un repositorio falso (la arquitectura ya lo permite: el `ViewModel` depende de una abstracción de datos, no de Retrofit directamente).
