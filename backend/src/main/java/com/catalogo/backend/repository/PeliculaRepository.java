package com.catalogo.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.catalogo.backend.domain.Pelicula;

public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    List<Pelicula> findByGeneroId(Long generoId);

    List<Pelicula> findByTituloContainingIgnoreCaseOrderByTituloAsc(String titulo);

    List<Pelicula> findAllByOrderByTituloAsc();
}
