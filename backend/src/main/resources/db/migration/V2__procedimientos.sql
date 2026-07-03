-- =====================================================================
-- V2: Procedimientos y funciones PL/SQL
-- Demuestran logica en la base y su consumo desde Spring (CallableStatement).
-- Nota: los bloques PL/SQL terminan con '/' en su propia linea (Flyway).
-- =====================================================================

-- Funcion: rating promedio de un genero (0 si no tiene peliculas)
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

-- Procedimiento: actualizar el rating de una pelicula con validaciones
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

-- Procedimiento: estadisticas por genero devueltas en un cursor de referencia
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
