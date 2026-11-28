package com.eva3.backend.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtUtilTest {

    private static final String SECRET = "clave-de-prueba-de-al-menos-32-caracteres-123456";

    private final JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000);

    @Test
    void tokenGenerado_esValido_yContieneEmailYRol() {
        String token = jwtUtil.generarToken("admin@siames.cl", "ADMIN");

        assertTrue(jwtUtil.esValido(token));
        assertEquals("admin@siames.cl", jwtUtil.extraerClaims(token).getSubject());
        assertEquals("ADMIN", jwtUtil.extraerClaims(token).get("rol", String.class));
    }

    @Test
    void tokenAlterado_noEsValido() {
        String token = jwtUtil.generarToken("admin@siames.cl", "ADMIN");
        String alterado = token.substring(0, token.length() - 2) + "xx";

        assertFalse(jwtUtil.esValido(alterado));
    }

    @Test
    void tokenFirmadoConOtraClave_noEsValido() {
        JwtUtil otro = new JwtUtil("otra-clave-distinta-de-al-menos-32-caracteres-99", 60_000);
        String token = otro.generarToken("admin@siames.cl", "ADMIN");

        assertFalse(jwtUtil.esValido(token));
    }

    @Test
    void tokenExpirado_noEsValido() {
        JwtUtil expirado = new JwtUtil(SECRET, -1_000);
        String token = expirado.generarToken("admin@siames.cl", "ADMIN");

        assertFalse(jwtUtil.esValido(token));
    }

    @Test
    void textoBasura_noEsValido() {
        assertFalse(jwtUtil.esValido("esto.no.es.un.jwt"));
        assertFalse(jwtUtil.esValido(""));
    }
}
