package com.eva3.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.eva3.backend.dto.AuthResponse;
import com.eva3.backend.dto.LoginRequest;
import com.eva3.backend.dto.RegistroRequest;
import com.eva3.backend.model.Usuario;
import com.eva3.backend.security.JwtUtil;
import com.eva3.backend.service.UsuarioService;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Inicio de sesión, registro de clientes y renovación del token JWT. Endpoints públicos.")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "Iniciar sesión", description = "Valida email y contraseña y devuelve un token JWT junto con el rol del usuario. "
            + "El token se envía luego en el header `Authorization: Bearer <token>`.")
    @ApiResponse(responseCode = "200", description = "Sesión iniciada: token, email, nombre y rol")
    @ApiResponse(responseCode = "400", description = "Email con formato inválido o campos vacíos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Credenciales inválidas", content = @Content)
    @SecurityRequirements
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
        Usuario u = usuarioService.obtenerPorEmail(request.email());
        return respuesta(u);
    }

    @Operation(summary = "Registrar un cliente", description = "Crea una cuenta nueva. El rol asignado es siempre CLIENTE, sin importar lo enviado. "
            + "Devuelve un token para iniciar sesión de inmediato.")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos (email mal formado, contraseña de menos de 6 caracteres)", content = @Content)
    @ApiResponse(responseCode = "409", description = "El email ya está registrado", content = @Content)
    @SecurityRequirements
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario nuevo = new Usuario();
        nuevo.setRun(request.run().trim().toUpperCase());
        nuevo.setNombre(request.nombre().trim());
        nuevo.setApellidos(request.apellidos().trim());
        nuevo.setEmail(request.email().trim());
        nuevo.setPassword(request.password());
        nuevo.setFechaNacimiento(request.fechaNacimiento());
        nuevo.setTelefono(request.telefono());
        nuevo.setRegion(request.region());
        nuevo.setComuna(request.comuna());
        nuevo.setDireccion(request.direccion().trim());
        Usuario guardado = usuarioService.registrar(nuevo); // siempre rol CLIENTE
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta(guardado));
    }

    /**
     * Renovación de token: recibe un token AÚN VÁLIDO en el header Authorization
     * y devuelve uno nuevo. Se vuelve a leer el usuario desde la BD, así que si
     * fue eliminado o cambió de rol, el token nuevo refleja el estado actual.
     * Un token vencido o alterado se rechaza con 401 (hay que volver a iniciar
     * sesión).
     */

    @Operation(summary = "Renovar el token JWT", description = "Recibe un token aún válido en el header Authorization y devuelve uno nuevo con el rol actual del usuario.")
    @ApiResponse(responseCode = "200", description = "Token renovado")
    @ApiResponse(responseCode = "401", description = "Token ausente, vencido, alterado o usuario eliminado", content = @Content)
    @SecurityRequirements
    @PostMapping("/refresh")
    public AuthResponse refrescar(
            @RequestHeader(value = "Authorization", required = false) String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token requerido");
        }
        String token = header.substring(7);
        if (!jwtUtil.esValido(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido o expirado");
        }
        String email = jwtUtil.extraerClaims(token).getSubject();
        Usuario u;
        try {
            u = usuarioService.obtenerPorEmail(email);
        } catch (ResponseStatusException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario ya no existe");
        }
        return respuesta(u);
    }

    private AuthResponse respuesta(Usuario u) {
        String token = jwtUtil.generarToken(u.getEmail(), u.getRol().name());
        return new AuthResponse(token, u.getEmail(), u.getNombre(), u.getRol().name());
    }
}