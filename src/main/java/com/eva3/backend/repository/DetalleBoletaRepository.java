package com.eva3.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eva3.backend.model.DetalleBoleta;

import java.util.List;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    List<DetalleBoleta> findByBoletaId(Long boletaId);

    boolean existsByProductoId(Long productoId);
}