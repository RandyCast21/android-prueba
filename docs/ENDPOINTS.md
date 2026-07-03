# Endpoints (API REST)

Base URL local: `http://localhost:8080`
Documentación interactiva: `http://localhost:8080/swagger-ui.html`

> Nota para el emulador de Android: `localhost` del backend se accede desde el emulador como **`http://10.0.2.2:8080`** (ver [EJECUTAR.md](EJECUTAR.md)).

## Resumen

| Método | Ruta | Descripción | Usa PL/SQL |
|--------|------|-------------|:---:|
| GET | `/api/peliculas` | Lista películas (filtros opcionales) | |
| GET | `/api/peliculas/{id}` | Detalle de una película | |
| POST | `/api/peliculas` | Crea una película | |
| PUT | `/api/peliculas/{id}` | Actualiza una película | |
| PATCH | `/api/peliculas/{id}/rating` | Actualiza solo el rating | ✅ `sp_actualizar_rating` |
| DELETE | `/api/peliculas/{id}` | Elimina una película | |
| GET | `/api/generos` | Lista géneros | |
| GET | `/api/generos/{id}/rating-promedio` | Rating promedio del género | ✅ `fn_rating_promedio_genero` |
| GET | `/api/estadisticas/por-genero` | Total y promedio por género | ✅ `sp_estadisticas_por_genero` |

---

## Películas

### `GET /api/peliculas`
Parámetros de query opcionales:
- `generoId` (Long): filtra por género.
- `buscar` (String): filtra por título (contiene, sin distinción de mayúsculas).

```bash
curl http://localhost:8080/api/peliculas
curl "http://localhost:8080/api/peliculas?generoId=1"
curl "http://localhost:8080/api/peliculas?buscar=inter"
```

Respuesta `200 OK`:
```json
[
  {
    "id": 1,
    "titulo": "Interestelar",
    "director": "Christopher Nolan",
    "anio": 2014,
    "generoId": 1,
    "genero": "Ciencia Ficcion",
    "sinopsis": "Un grupo de exploradores...",
    "rating": 8.7,
    "posterUrl": "https://image.tmdb.org/t/p/w500/...jpg",
    "duracionMin": 169
  }
]
```

### `GET /api/peliculas/{id}`
```bash
curl http://localhost:8080/api/peliculas/1
```
`200 OK` con el objeto, o `404 Not Found` si no existe.

### `POST /api/peliculas`
```bash
curl -X POST http://localhost:8080/api/peliculas \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Dune",
    "director": "Denis Villeneuve",
    "anio": 2021,
    "generoId": 1,
    "sinopsis": "Paul Atreides en Arrakis",
    "rating": 8.0,
    "duracionMin": 155
  }'
```
`201 Created` con la película creada (incluye `id`). Header `Location: /api/peliculas/{id}`.

Validaciones (`400 Bad Request` si fallan):
- `titulo`: obligatorio, máx. 150.
- `generoId`: obligatorio y debe existir (si no, `404`).
- `anio`: entre 1888 y 2100.
- `rating`: entre 0 y 10.
- `duracionMin`: positivo.

### `PUT /api/peliculas/{id}`
Mismo cuerpo que `POST`. `200 OK` con la película actualizada.

### `PATCH /api/peliculas/{id}/rating`
Actualiza únicamente el rating **a través del procedimiento PL/SQL** `sp_actualizar_rating`.
```bash
curl -X PATCH http://localhost:8080/api/peliculas/1/rating \
  -H "Content-Type: application/json" \
  -d '{"rating": 9.1}'
```
`204 No Content`.

### `DELETE /api/peliculas/{id}`
```bash
curl -X DELETE http://localhost:8080/api/peliculas/1
```
`204 No Content`.

---

## Géneros

### `GET /api/generos`
```bash
curl http://localhost:8080/api/generos
```
```json
[{"id":1,"nombre":"Ciencia Ficcion"}, {"id":2,"nombre":"Drama"}]
```

### `GET /api/generos/{id}/rating-promedio`
Usa la **función PL/SQL** `fn_rating_promedio_genero`.
```bash
curl http://localhost:8080/api/generos/1/rating-promedio
```
```json
{"generoId": 1, "ratingPromedio": 8.6}
```

---

## Estadísticas

### `GET /api/estadisticas/por-genero`
Usa el **procedimiento PL/SQL** `sp_estadisticas_por_genero` (devuelve un `SYS_REFCURSOR`).
```bash
curl http://localhost:8080/api/estadisticas/por-genero
```
```json
[
  {"generoId":3,"genero":"Accion","totalPeliculas":1,"ratingPromedio":8.1},
  {"generoId":1,"genero":"Ciencia Ficcion","totalPeliculas":3,"ratingPromedio":8.6}
]
```

---

## Formato de errores

Todos los errores siguen la misma estructura (generada por `ManejadorGlobalErrores`):

```json
{
  "timestamp": "2026-07-03T09:31:43.95",
  "status": 404,
  "error": "Not Found",
  "mensaje": "No existe la pelicula con id 99999"
}
```

En errores de validación se agrega el mapa `errores` campo→mensaje:
```json
{
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Datos invalidos",
  "errores": {"titulo": "El titulo es obligatorio"}
}
```

| Código | Cuándo |
|--------|--------|
| `200` | Operación correcta |
| `201` | Recurso creado |
| `204` | Operación correcta sin cuerpo (update parcial / delete) |
| `400` | Datos de entrada inválidos |
| `404` | Recurso no encontrado |
| `409` | Violación de integridad (p. ej. género duplicado) |
| `500` | Error interno |
