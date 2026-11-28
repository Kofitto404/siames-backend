package com.eva3.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.eva3.backend.model.Boleta;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    // Con open-in-view=false, 'detalles' (LAZY) debe cargarse aquí para poder
    // serializarse después; si no, Jackson lanza LazyInitializationException.
    @Override
    @EntityGraph(attributePaths = "detalles")
    List<Boleta> findAll();

    @Override
    @EntityGraph(attributePaths = "detalles")
    Optional<Boleta> findById(Long id);

    @EntityGraph(attributePaths = "detalles")
    List<Boleta> findByUsuarioId(Long usuarioId); // "mis compras" del cliente

    boolean existsByUsuarioId(Long usuarioId);
}
