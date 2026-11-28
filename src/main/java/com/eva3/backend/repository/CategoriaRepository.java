package com.eva3.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eva3.backend.model.Categoria;

import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}