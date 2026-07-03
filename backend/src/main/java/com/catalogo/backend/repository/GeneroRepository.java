package com.catalogo.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.catalogo.backend.domain.Genero;

public interface GeneroRepository extends JpaRepository<Genero, Long> {
}
