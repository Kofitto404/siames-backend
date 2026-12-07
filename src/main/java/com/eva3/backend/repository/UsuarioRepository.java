package com.eva3.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eva3.backend.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email); // login con JWT

    boolean existsByEmail(String email); // evitar emails duplicados al registrar

    boolean existsByRun(String run);
}