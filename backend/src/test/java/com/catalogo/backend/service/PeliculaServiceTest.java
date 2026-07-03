package com.catalogo.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.catalogo.backend.domain.Genero;
import com.catalogo.backend.dto.PeliculaRequest;
import com.catalogo.backend.dto.PeliculaResponse;
import com.catalogo.backend.exception.RecursoNoEncontradoException;
import com.catalogo.backend.repository.GeneroRepository;

/**
 * Test de integracion del servicio sobre H2 (perfil de test).
 * Cubre el CRUD sin depender de Oracle ni de los procedimientos PL/SQL.
 */
@SpringBootTest
@Transactional
class PeliculaServiceTest {

    @Autowired
    private PeliculaService peliculaService;

    @Autowired
    private GeneroRepository generoRepository;

    private Long generoId;

    @BeforeEach
    void preparar() {
        generoId = generoRepository.save(new Genero("Ciencia Ficcion")).getId();
    }

    private PeliculaRequest ejemplo(String titulo) {
        return new PeliculaRequest(titulo, "Un Director", 2020, generoId,
                "Sinopsis de prueba", 7.5, null, 120);
    }

    @Test
    void crear_y_obtener_devuelve_la_pelicula() {
        PeliculaResponse creada = peliculaService.crear(ejemplo("Interestelar"));

        assertThat(creada.id()).isNotNull();
        assertThat(creada.titulo()).isEqualTo("Interestelar");
        assertThat(creada.genero()).isEqualTo("Ciencia Ficcion");

        PeliculaResponse obtenida = peliculaService.obtener(creada.id());
        assertThat(obtenida.titulo()).isEqualTo("Interestelar");
    }

    @Test
    void listar_filtra_por_genero() {
        peliculaService.crear(ejemplo("Pelicula A"));
        peliculaService.crear(ejemplo("Pelicula B"));

        List<PeliculaResponse> resultado = peliculaService.listar(generoId, null);

        assertThat(resultado).hasSize(2);
    }

    @Test
    void actualizar_modifica_los_campos() {
        PeliculaResponse creada = peliculaService.crear(ejemplo("Titulo Viejo"));

        PeliculaRequest cambio = new PeliculaRequest("Titulo Nuevo", "Otro Director",
                2021, generoId, "Nueva sinopsis", 9.0, null, 130);
        PeliculaResponse actualizada = peliculaService.actualizar(creada.id(), cambio);

        assertThat(actualizada.titulo()).isEqualTo("Titulo Nuevo");
        assertThat(actualizada.rating()).isEqualTo(9.0);
    }

    @Test
    void eliminar_borra_la_pelicula() {
        PeliculaResponse creada = peliculaService.crear(ejemplo("Para Borrar"));

        peliculaService.eliminar(creada.id());

        assertThatThrownBy(() -> peliculaService.obtener(creada.id()))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void obtener_inexistente_lanza_excepcion() {
        assertThatThrownBy(() -> peliculaService.obtener(99999L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }
}
