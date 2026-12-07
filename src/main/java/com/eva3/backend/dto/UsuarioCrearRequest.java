package com.eva3.backend.dto;

import java.time.LocalDate;

import com.eva3.backend.model.Rol;
import com.eva3.backend.validation.RunValido;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioCrearRequest(
        @Schema(description = "RUN sin puntos ni guion", example = "19011022K")
        @NotBlank(message = "El RUN es obligatorio") @RunValido String run,

        @Schema(description = "Nombre (máx. 50)", example = "Ana")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres") String nombre,

        @Schema(description = "Apellidos (máx. 100)", example = "Pérez Soto")
        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres") String apellidos,

        @Schema(description = "Correo @duoc.cl, @profesor.duoc.cl o @gmail.com (máx. 100)", example = "ana@duoc.cl")
        @NotBlank(message = "El correo es obligatorio") @Email
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
        @Pattern(regexp = "(?i)^[^@\\s]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$",
                message = "Solo se permiten correos @duoc.cl, @profesor.duoc.cl o @gmail.com") String email,

        @Schema(description = "Entre 4 y 10 caracteres", example = "clave123")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password,

        @Schema(description = "ADMIN, VENDEDOR o CLIENTE", example = "VENDEDOR")
        @NotNull(message = "El tipo de usuario es obligatorio") Rol rol,

        @Schema(description = "Opcional", example = "1998-05-20")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy") LocalDate fechaNacimiento,

        @Schema(description = "Opcional", example = "+56912345678")
        @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres") String telefono,

        @Schema(example = "Región Metropolitana de Santiago")
        @NotBlank(message = "La región es obligatoria") String region,

        @Schema(example = "Peñalolén")
        @NotBlank(message = "La comuna es obligatoria") String comuna,

        @Schema(description = "Máx. 300 caracteres", example = "Av. Grecia 1234, Depto 603")
        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 300, message = "La dirección no puede superar los 300 caracteres") String direccion) {
}