package com.eva3.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.server.ResponseStatusException;

import com.eva3.backend.dto.AuthResponse;
import com.eva3.backend.model.Rol;
import com.eva3.backend.model.Usuario;
import com.eva3.backend.security.JwtUtil;
import com.eva3.backend.service.UsuarioService;

/** Pruebas de la renovación de token (POST /api/v1/auth/refresh). */
class AuthControllerTest {

    private static final String SECRET = "clave-de-prueba-de-al-menos-32-caracteres-123456";

    private UsuarioService usuarioService;
    private JwtUtil jwtUtil;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        jwtUtil = new JwtUtil(SECRET, 60_000);
        controller = new AuthController(mock(AuthenticationManager.class), usuarioService, jwtUtil);
    }

    private Usuario usuario(String email, Rol rol) {
        Usuario u = new Usuario();
        u.setEmail(email);
        u.setNombre("Test");
        u.setRol(rol);
        return u;
    }

    private int status(ResponseStatusException e) {
        return e.getStatusCode().value();
    }

    @Test
    void refresh_tokenValido_devuelveTokenNuevoValido() {
        when(usuarioService.obtenerPorEmail("a@siames.cl")).thenReturn(usuario("a@siames.cl", Rol.CLIENTE));
        String token = jwtUtil.generarToken("a@siames.cl", "CLIENTE");

        AuthResponse r = controller.refrescar("Bearer " + token);

        assertEquals("a@siames.cl", r.email());
        assertEquals("CLIENTE", r.rol());
        assertTrue(jwtUtil.esValido(r.token()));
    }

    @Test
    void refresh_reflejaElRolActualDeLaBaseDeDatos() {
        // el token dice CLIENTE, pero el usuario fue ascendido a VENDEDOR
        when(usuarioService.obtenerPorEmail("a@siames.cl")).thenReturn(usuario("a@siames.cl", Rol.VENDEDOR));
        String token = jwtUtil.generarToken("a@siames.cl", "CLIENTE");

        AuthResponse r = controller.refrescar("Bearer " + token);

        assertEquals("VENDEDOR", jwtUtil.extraerClaims(r.token()).get("rol", String.class));
    }

    @Test
    void refresh_sinHeader_lanza401() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> controller.refrescar(null));

        assertEquals(HttpStatus.UNAUTHORIZED.value(), status(e));
    }

    @Test
    void refresh_tokenInvalido_lanza401() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> controller.refrescar("Bearer token.invalido.abc"));

        assertEquals(401, status(e));
    }

    @Test
    void refresh_tokenExpirado_lanza401() {
        String vencido = new JwtUtil(SECRET, -1_000).generarToken("a@siames.cl", "CLIENTE");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> controller.refrescar("Bearer " + vencido));

        assertEquals(401, status(e));
    }

    @Test
    void refresh_usuarioEliminado_lanza401() {
        when(usuarioService.obtenerPorEmail("a@siames.cl"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        String token = jwtUtil.generarToken("a@siames.cl", "CLIENTE");

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> controller.refrescar("Bearer " + token));

        assertEquals(401, status(e));
    }
}
