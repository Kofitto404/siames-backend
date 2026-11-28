package com.eva3.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.eva3.backend.model.Rol;
import com.eva3.backend.model.Usuario;
import com.eva3.backend.service.UsuarioService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioService usuarioService;

    // En producción define ADMIN_PASSWORD; el valor por defecto es solo para desarrollo.
    @Value("${app.admin-password:admin123}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (usuarioService.listar().isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setEmail("admin@siames.cl");
            admin.setPassword(adminPassword);
            admin.setRol(Rol.ADMIN);
            usuarioService.crear(admin);
        }
    }
}