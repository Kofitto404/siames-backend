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
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas", description = "Órdenes de compra. ADMIN y VENDEDOR las consultan; CLIENTE ve solo las suyas y puede comprar.")
public class BoletaController {

    private final BoletaService boletaService;
    private final UsuarioService usuarioService;

    @Operation(summary = "Listar todas las boletas",
            description = "Solo ADMIN y VENDEDOR. Incluye cliente, detalles y producto de cada línea.")
    @ApiResponse(responseCode = "200", description = "Lista de boletas")
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "El rol es CLIENTE", content = @Content)
    @GetMapping
    public List<Boleta> listar() {
        return boletaService.listar();
    }

    @Operation(summary = "Obtener el detalle de una boleta", description = "Solo ADMIN y VENDEDOR.")
    @ApiResponse(responseCode = "200", description = "Boleta con sus detalles")
    @ApiResponse(responseCode = "403", description = "El rol es CLIENTE", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe una boleta con ese id", content = @Content)
    @GetMapping("/{id}")
    public Boleta obtener(@Parameter(description = "Id de la boleta", example = "1") @PathVariable Long id) {
        return boletaService.obtener(id);
    }

    @Operation(summary = "Listar mis compras",
            description = "Solo CLIENTE. Devuelve únicamente las boletas del usuario dueño del token.")
    @ApiResponse(responseCode = "200", description = "Boletas del usuario autenticado")
    @ApiResponse(responseCode = "403", description = "El rol no es CLIENTE", content = @Content)
    @GetMapping("/mis-compras")
    public List<Boleta> misCompras(Authentication authentication) {
        Long usuarioId = usuarioService.obtenerPorEmail(authentication.getName()).getId();
        return boletaService.listarPorUsuario(usuarioId);
    }

    @Operation(summary = "Registrar una compra",
            description = "ADMIN y CLIENTE. Valida stock, descuenta el stock, guarda el precio vigente de cada producto y calcula el total. "
                    + "Todo ocurre en una sola transacción: si una línea falla no se descuenta nada.")
    @ApiResponse(responseCode = "201", description = "Boleta creada")
    @ApiResponse(responseCode = "400", description = "Sin productos, producto sin id o cantidad menor o igual a 0", content = @Content)
    @ApiResponse(responseCode = "403", description = "El rol es VENDEDOR", content = @Content)
    @ApiResponse(responseCode = "404", description = "Algún producto no existe", content = @Content)
    @ApiResponse(responseCode = "409", description = "Stock insuficiente", content = @Content)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Boleta crear(@RequestBody BoletaRequest request, Authentication authentication) {
        return boletaService.crear(request, authentication.getName());
    }
}