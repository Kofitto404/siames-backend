package com.eva3.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.eva3.backend.model.Boleta;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    // Con open-in-view=false no hay sesión de Hibernate al serializar el JSON.
    // Un @EntityGraph (tipo FETCH) deja como LAZY todo lo que no se nombre, así que
    // hay que listar TODAS las relaciones que viajan en la respuesta: el usuario,
    // los detalles, el producto de cada detalle y la categoría del producto.
    @Override
    @EntityGraph(attributePaths = { "usuario", "detalles", "detalles.producto", "detalles.producto.categoria" })
    List<Boleta> findAll();

    @Override
    @EntityGraph(attributePaths = { "usuario", "detalles", "detalles.producto", "detalles.producto.categoria" })
    Optional<Boleta> findById(Long id);

    @EntityGraph(attributePaths = { "usuario", "detalles", "detalles.producto", "detalles.producto.categoria" })
    List<Boleta> findByUsuarioId(Long usuarioId); // "mis compras" del cliente

    boolean existsByUsuarioId(Long usuarioId);
}