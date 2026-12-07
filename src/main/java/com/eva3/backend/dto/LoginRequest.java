package com.eva3.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
                @Schema(description = "Correo con el que se registró el usuario", example = "admin@siames.cl") @NotBlank(message = "El correo es obligatorio") @Email @Size(max = 100, message = "El correo no puede superar los 100 caracteres") String email,

                @Schema(description = "Contraseña en texto plano (entre 4 y 10 caracteres)", example = "admin123") @NotBlank(message = "La contraseña es obligatoria") @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password) {
}