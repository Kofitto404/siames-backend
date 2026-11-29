package com.eva3.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @Schema(description = "Nombre del cliente", example = "Ana Pérez") @NotBlank String nombre,
        @Schema(description = "Correo único; será el usuario de acceso", example = "ana@correo.cl") @NotBlank @Email String email,
        @Schema(description = "Mínimo 6 caracteres", example = "secreto123") @NotBlank @Size(min = 6, message = "Mínimo 6 caracteres") String password) {
}