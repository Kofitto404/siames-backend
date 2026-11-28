package com.eva3.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.eva3.backend.dto.BoletaRequest;
import com.eva3.backend.model.Boleta;
import com.eva3.backend.service.BoletaService;
import com.eva3.backend.service.UsuarioService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas")
public class BoletaController {

    private final BoletaService boletaService;
    private final UsuarioService usuarioService;

    // ADMIN y VENDEDOR
    @GetMapping
    public List<Boleta> listar() {
        return boletaService.listar();
    }

    // ADMIN y VENDEDOR
    @GetMapping("/{id}")
    public Boleta obtener(@PathVariable Long id) {
        return boletaService.obtener(id);
    }

    // CLIENTE: sus propias compras
    @GetMapping("/mis-compras")
    public List<Boleta> misCompras(Authentication authentication) {
        Long usuarioId = usuarioService.obtenerPorEmail(authentication.getName()).getId();
        return boletaService.listarPorUsuario(usuarioId);
    }

    // ADMIN y CLIENTE: crear una compra
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Boleta crear(@RequestBody BoletaRequest request, Authentication authentication) {
        return boletaService.crear(request, authentication.getName());
    }
}