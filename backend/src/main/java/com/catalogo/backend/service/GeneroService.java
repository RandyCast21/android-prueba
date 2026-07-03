package com.catalogo.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.catalogo.backend.dto.GeneroResponse;
import com.catalogo.backend.repository.GeneroRepository;

@Service
@Transactional(readOnly = true)
public class GeneroService {

    private final GeneroRepository generoRepository;

    public GeneroService(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    public List<GeneroResponse> listar() {
        return generoRepository.findAll().stream()
                .map(GeneroResponse::desde)
                .toList();
    }
}
