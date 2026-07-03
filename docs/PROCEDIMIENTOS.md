# Procedimientos y funciones PL/SQL

La base no es solo un almacén: contiene **lógica de negocio en PL/SQL** que el backend consume. Esto demuestra la integración Spring ↔ Oracle mediante `CallableStatement` (vía JPA `StoredProcedureQuery`) y consultas nativas.

Definición: [`backend/src/main/resources/db/migration/V2__procedimientos.sql`](../backend/src/main/resources/db/migration/V2__procedimientos.sql).
Consumo: [`EstadisticaService.java`](../backend/src/main/java/com/catalogo/backend/service/EstadisticaService.java).

---

## 1. Función `fn_rating_promedio_genero`

Devuelve el rating promedio (redondeado a 2 decimales) de las películas de un género; `0` si no tiene.

```sql
CREATE OR REPLACE FUNCTION fn_rating_promedio_genero(
    p_genero_id IN NUMBER
) RETURN NUMBER IS
    v_promedio NUMBER;
BEGIN
    SELECT NVL(AVG(rating), 0)
      INTO v_promedio
      FROM peliculas
     WHERE genero_id = p_genero_id;
    RETURN ROUND(v_promedio, 2);
END;
/
```

**Consumo desde Spring** (consulta nativa):
```java
Object valor = em.createNativeQuery("SELECT fn_rating_promedio_genero(:id) FROM dual")
        .setParameter("id", generoId)
        .getSingleResult();
return ((Number) valor).doubleValue();
```
Expuesto en `GET /api/generos/{id}/rating-promedio`.

---

## 2. Procedimiento `sp_actualizar_rating`

Actualiza el rating de una película **con validaciones en la base** (rango y existencia). Lanza errores de aplicación que Oracle propaga como excepción.

```sql
CREATE OR REPLACE PROCEDURE sp_actualizar_rating(
    p_pelicula_id  IN NUMBER,
    p_nuevo_rating IN NUMBER
) IS
    v_existe NUMBER;
BEGIN
    IF p_nuevo_rating < 0 OR p_nuevo_rating > 10 THEN
        RAISE_APPLICATION_ERROR(-20001, 'El rating debe estar entre 0 y 10');
    END IF;

    SELECT COUNT(*) INTO v_existe FROM peliculas WHERE id = p_pelicula_id;
    IF v_existe = 0 THEN
        RAISE_APPLICATION_ERROR(-20002, 'La pelicula no existe');
    END IF;

    UPDATE peliculas SET rating = p_nuevo_rating WHERE id = p_pelicula_id;
    COMMIT;
END;
/
```

**Consumo desde Spring** (`StoredProcedureQuery` con parámetros `IN`):
```java
StoredProcedureQuery q = em.createStoredProcedureQuery("sp_actualizar_rating");
q.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
q.registerStoredProcedureParameter(2, Double.class, ParameterMode.IN);
q.setParameter(1, peliculaId);
q.setParameter(2, nuevoRating);
q.execute();
```
Expuesto en `PATCH /api/peliculas/{id}/rating`.

---

## 3. Procedimiento `sp_estadisticas_por_genero` (cursor de referencia)

Devuelve, por cada género, el total de películas y su rating promedio, usando un **`SYS_REFCURSOR`** de salida.

```sql
CREATE OR REPLACE PROCEDURE sp_estadisticas_por_genero(
    p_cursor OUT SYS_REFCURSOR
) IS
BEGIN
    OPEN p_cursor FOR
        SELECT g.id                              AS genero_id,
               g.nombre                          AS genero,
               COUNT(p.id)                       AS total_peliculas,
               NVL(ROUND(AVG(p.rating), 2), 0)   AS rating_promedio
          FROM generos g
          LEFT JOIN peliculas p ON p.genero_id = g.id
         GROUP BY g.id, g.nombre
         ORDER BY g.nombre;
END;
/
```

**Consumo desde Spring** (parámetro `REF_CURSOR`; requiere transacción activa para leer el cursor):
```java
@Transactional(readOnly = true)
public List<EstadisticaGeneroDto> estadisticasPorGenero() {
    StoredProcedureQuery q = em.createStoredProcedureQuery("sp_estadisticas_por_genero");
    q.registerStoredProcedureParameter(1, void.class, ParameterMode.REF_CURSOR);
    q.execute();
    List<Object[]> filas = q.getResultList();
    // ... mapeo a EstadisticaGeneroDto
}
```
Expuesto en `GET /api/estadisticas/por-genero`.

> ⚠️ Detalle técnico real: como `spring.jpa.open-in-view=false`, este método **debe** ser `@Transactional`; de lo contrario la sesión se cierra antes de leer el cursor y falla con *"Session/EntityManager is closed"*.

---

## Notas sobre Flyway y PL/SQL

- Cada bloque PL/SQL termina con `/` en su propia línea; así el parser de Flyway para Oracle lo reconoce como una unidad completa (los `;` internos no cortan el bloque).
- Se usa `CREATE OR REPLACE`, de modo que la migración es idempotente a nivel de objeto.
