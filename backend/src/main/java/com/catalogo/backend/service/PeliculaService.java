package com.catalogo.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.catalogo.backend.domain.Genero;
import com.catalogo.backend.domain.Pelicula;
import com.catalogo.backend.dto.PeliculaRequest;
import com.catalogo.backend.dto.PeliculaResponse;
import com.catalogo.backend.exception.RecursoNoEncontradoException;
import com.catalogo.backend.repository.GeneroRepository;
import com.catalogo.backend.repository.PeliculaRepository;

@Service
@Transactional(readOnly = true)
public class PeliculaService {

    private final PeliculaRepository peliculaRepository;
    private final GeneroRepository generoRepository;

    public PeliculaService(PeliculaRepository peliculaRepository, GeneroRepository generoRepository) {
        this.peliculaRepository = peliculaRepository;
        this.generoRepository = generoRepository;
    }

    public List<PeliculaResponse> listar(Long generoId, String buscar) {
        List<Pelicula> peliculas;
        if (generoId != null) {
            peliculas = peliculaRepository.findByGeneroId(generoId);
        } else if (StringUtils.hasText(buscar)) {
            peliculas = peliculaRepository.findByTituloContainingIgnoreCaseOrderByTituloAsc(buscar.trim());
        } else {
            peliculas = peliculaRepository.findAllByOrderByTituloAsc();
        }
        return peliculas.stream().map(PeliculaResponse::desde).toList();
    }

    public PeliculaResponse obtener(Long id) {
        return PeliculaResponse.desde(buscarPelicula(id));
    }

    @Transactional
    public PeliculaResponse crear(PeliculaRequest req) {
        Genero genero = buscarGenero(req.generoId());
        Pelicula pelicula = new Pelicula();
        aplicar(pelicula, req, genero);
        return PeliculaResponse.desde(peliculaRepository.save(pelicula));
    }

    @Transactional
    public PeliculaResponse actualizar(Long id, PeliculaRequest req) {
        Pelicula pelicula = buscarPelicula(id);
        Genero genero = buscarGenero(req.generoId());
        aplicar(pelicula, req, genero);
        return PeliculaResponse.desde(peliculaRepository.save(pelicula));
    }

    @Transactional
    public void eliminar(Long id) {
        Pelicula pelicula = buscarPelicula(id);
        peliculaRepository.delete(pelicula);
    }

    private void aplicar(Pelicula pelicula, PeliculaRequest req, Genero genero) {
        pelicula.setTitulo(req.titulo());
        pelicula.setDirector(req.director());
        pelicula.setAnio(req.anio());
        pelicula.setGenero(genero);
        pelicula.setSinopsis(req.sinopsis());
        pelicula.setRating(BigDecimal.valueOf(req.rating() != null ? req.rating() : 0.0));
        pelicula.setPosterUrl(req.posterUrl());
        pelicula.setDuracionMin(req.duracionMin());
    }

    private Pelicula buscarPelicula(Long id) {
        return peliculaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la pelicula con id " + id));
    }

    private Genero buscarGenero(Long id) {
        return generoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el genero con id " + id));
    }
}
