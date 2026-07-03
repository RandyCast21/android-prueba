package com.catalogo.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.catalogo.backend.dto.EstadisticaGeneroDto;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;

/**
 * Servicio que consume la logica PL/SQL de la base Oracle:
 *  - funcion  fn_rating_promedio_genero
 *  - procedimiento sp_actualizar_rating
 *  - procedimiento sp_estadisticas_por_genero (cursor de referencia)
 *
 * Demuestra la integracion Spring <-> procedimientos almacenados.
 */
@Service
public class EstadisticaService {

    @PersistenceContext
    private EntityManager em;

    /** Llama a la FUNCION fn_rating_promedio_genero(p_genero_id). */
    public double ratingPromedioGenero(Long generoId) {
        Object valor = em.createNativeQuery("SELECT fn_rating_promedio_genero(:id) FROM dual")
                .setParameter("id", generoId)
                .getSingleResult();
        return ((Number) valor).doubleValue();
    }

    /** Llama al PROCEDIMIENTO sp_actualizar_rating(p_id, p_rating). */
    @Transactional
    public void actualizarRating(Long peliculaId, double nuevoRating) {
        StoredProcedureQuery q = em.createStoredProcedureQuery("sp_actualizar_rating");
        q.registerStoredProcedureParameter(1, Long.class, ParameterMode.IN);
        q.registerStoredProcedureParameter(2, Double.class, ParameterMode.IN);
        q.setParameter(1, peliculaId);
        q.setParameter(2, nuevoRating);
        q.execute();
    }

    /**
     * Llama al PROCEDIMIENTO sp_estadisticas_por_genero y mapea el cursor.
     * Requiere transaccion activa: el cursor de referencia debe leerse mientras
     * la sesion/conexion sigue abierta (open-in-view esta deshabilitado).
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<EstadisticaGeneroDto> estadisticasPorGenero() {
        StoredProcedureQuery q = em.createStoredProcedureQuery("sp_estadisticas_por_genero");
        q.registerStoredProcedureParameter(1, void.class, ParameterMode.REF_CURSOR);
        q.execute();

        List<Object[]> filas = q.getResultList();
        return filas.stream()
                .map(f -> new EstadisticaGeneroDto(
                        toLong(f[0]),
                        (String) f[1],
                        toLong(f[2]),
                        toDouble(f[3])))
                .toList();
    }

    private Long toLong(Object o) {
        return o == null ? null : ((Number) o).longValue();
    }

    private Double toDouble(Object o) {
        if (o == null) {
            return 0.0;
        }
        if (o instanceof BigDecimal bd) {
            return bd.doubleValue();
        }
        return ((Number) o).doubleValue();
    }
}
