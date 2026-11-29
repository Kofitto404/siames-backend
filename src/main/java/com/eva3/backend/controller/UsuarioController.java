package com.eva3.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.eva3.backend.model.Usuario;
import com.eva3.backend.service.UsuarioService;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios (solo ADMIN)", description = "Administración de cuentas y asignación de roles. Todos los endpoints requieren rol ADMIN. La contraseña nunca se devuelve.")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Listar usuarios")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios (sin contraseña)")
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @GetMapping
    public List<Usuario> listar() {
        return usuarioService.listar();
    }

    @Operation(summary = "Obtener un usuario por id")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id", content = @Content)
    @GetMapping("/{id}")
    public Usuario obtener(@Parameter(description = "Id del usuario", example = "1") @PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @Operation(summary = "Crear un usuario con cualquier rol",
            description = "A diferencia de `/auth/register`, permite elegir el rol (ADMIN, VENDEDOR o CLIENTE). La contraseña se guarda cifrada con BCrypt.")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "409", description = "El email ya está registrado", content = @Content)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@RequestBody Usuario usuario) {
        return usuarioService.crear(usuario);
    }

    @Operation(summary = "Actualizar un usuario",
            description = "Permite cambiar nombre y rol. Si se envía `password` (no vacía) se reemplaza; si se omite, se conserva. El email no se modifica.")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id", content = @Content)
    @PutMapping("/{id}")
    public Usuario actualizar(@Parameter(description = "Id del usuario", example = "1") @PathVariable Long id, @RequestBody Usuario usuario) {
        return usuarioService.actualizar(id, usuario);
    }

    @Operation(summary = "Eliminar un usuario", description = "No se puede eliminar un usuario que tiene boletas asociadas.")
    @ApiResponse(responseCode = "204", description = "Usuario eliminado")
    @ApiResponse(responseCode = "403", description = "El rol no es ADMIN", content = @Content)
    @ApiResponse(responseCode = "404", description = "No existe un usuario con ese id", content = @Content)
    @ApiResponse(responseCode = "409", description = "El usuario tiene boletas asociadas", content = @Content)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@Parameter(description = "Id del usuario", example = "1") @PathVariable Long id) {
        usuarioService.eliminar(id);
    }
}