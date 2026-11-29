package com.eva3.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthResponse(
        @Schema(description = "JWT para el header Authorization: Bearer") String token,
        @Schema(example = "ana@correo.cl") String email,
        @Schema(example = "Ana Pérez") String nombre,
        @Schema(description = "Rol del usuario", allowableValues = { "ADMIN", "VENDEDOR", "CLIENTE" }) String rol) {
}