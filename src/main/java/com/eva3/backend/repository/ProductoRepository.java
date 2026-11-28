package com.eva3.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eva3.backend.model.Producto;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);

    List<Producto> findByTituloContainingIgnoreCase(String titulo);

    List<Producto> findByAutorContainingIgnoreCase(String autor);
}