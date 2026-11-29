package com.eva3.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(description = "Correo con el que se registró el usuario", example = "admin@siames.cl") @NotBlank @Email String email,
        @Schema(description = "Contraseña en texto plano (viaja por HTTPS)", example = "admin123") @NotBlank String password) {
}