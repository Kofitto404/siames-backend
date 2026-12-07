package com.eva3.backend.dto;

import java.time.LocalDate;

import com.eva3.backend.model.Rol;
import com.eva3.backend.validation.RunValido;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioActualizarRequest(
        @Schema(description = "Opcional. RUN sin puntos ni guion", example = "19011022K") @RunValido String run,

        @Schema(description = "Nombre (máx. 50)", example = "Ana") @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "El nombre no puede superar los 50 caracteres") String nombre,

        @Schema(description = "Opcional (máx. 100)", example = "Pérez Soto") @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres") String apellidos,

        @Schema(description = "Opcional. Si se envía vacía o se omite, se conserva la actual. Entre 4 y 10 caracteres", example = "nueva123") @Pattern(regexp = "^(.{4,10})?$", message = "La contraseña debe tener entre 4 y 10 caracteres") String password,

        @Schema(description = "ADMIN, VENDEDOR o CLIENTE", example = "VENDEDOR") @NotNull(message = "El tipo de usuario es obligatorio") Rol rol,

        @Schema(description = "Opcional", example = "1998-05-20") @Past(message = "La fecha de nacimiento debe ser anterior a hoy") LocalDate fechaNacimiento,

        @Schema(description = "Opcional", example = "+56912345678") @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres") String telefono,

        @Schema(description = "Opcional", example = "Región Metropolitana de Santiago") String region,

        @Schema(description = "Opcional", example = "Peñalolén") String comuna,

        @Schema(description = "Opcional (máx. 300)", example = "Av. Grecia 1234, Depto 603") @Size(max = 300, message = "La dirección no puede superar los 300 caracteres") String direccion) {
}