package com.catalogo.backend.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.catalogo.backend.dto.PeliculaResponse;
import com.catalogo.backend.exception.RecursoNoEncontradoException;
import com.catalogo.backend.service.EstadisticaService;
import com.catalogo.backend.service.PeliculaService;

/**
 * Test de la capa web con servicios simulados (Mockito).
 * Verifica el mapeo HTTP, la validacion y el manejo de errores.
 */
@WebMvcTest(PeliculaController.class)
class PeliculaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PeliculaService peliculaService;

    @MockitoBean
    private EstadisticaService estadisticaService;

    @Test
    void listar_devuelve_200_con_json() throws Exception {
        when(peliculaService.listar(null, null)).thenReturn(List.of(
                new PeliculaResponse(1L, "Interestelar", "Nolan", 2014, 1L,
                        "Ciencia Ficcion", "Sinopsis", 8.7, null, 169)));

        mockMvc.perform(get("/api/peliculas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Interestelar"));
    }

    @Test
    void obtener_inexistente_devuelve_404() throws Exception {
        when(peliculaService.obtener(eq(99L)))
                .thenThrow(new RecursoNoEncontradoException("No existe"));

        mockMvc.perform(get("/api/peliculas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void crear_sin_titulo_devuelve_400() throws Exception {
        String jsonInvalido = "{\"director\":\"X\",\"generoId\":1}";

        mockMvc.perform(post("/api/peliculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.titulo").exists());
    }

    @Test
    void crear_valido_devuelve_201() throws Exception {
        when(peliculaService.crear(any())).thenReturn(
                new PeliculaResponse(5L, "Nueva", "Dir", 2020, 1L,
                        "Drama", "Sinopsis", 7.0, null, 100));

        String json = "{\"titulo\":\"Nueva\",\"generoId\":1,\"anio\":2020,\"rating\":7.0}";

        mockMvc.perform(post("/api/peliculas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }
}
