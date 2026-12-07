package com.eva3.backend.model;

import java.time.LocalDate;

import com.eva3.backend.validation.RunValido;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuario")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Opcional a nivel de BD para no romper usuarios existentes; el registro
    // público lo exige en RegistroRequest.
    @Column(unique = true, length = 9)
    @RunValido
    @Schema(description = "RUN sin puntos ni guion, con dígito verificador", example = "19011022K")
    private String run;

    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    @Schema(example = "Ana")
    private String nombre;

    @Column(length = 100)
    @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
    @Schema(example = "Pérez Soto")
    private String apellidos;

    @Column(nullable = false, unique = true, length = 100)
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @Column(name = "fecha_nacimiento")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    @Schema(description = "Opcional", example = "1998-05-20")
    private LocalDate fechaNacimiento;

    @Column(length = 20)
    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    @Schema(description = "Opcional", example = "+56912345678")
    private String telefono;

    @Column(length = 100)
    @Schema(example = "Región Metropolitana de Santiago")
    private String region;

    @Column(length = 100)
    @Schema(example = "Peñalolén")
    private String comuna;

    @Column(length = 300)
    @Size(max = 300, message = "La dirección no puede superar los 300 caracteres")
    @Schema(example = "Av. Grecia 1234, Depto 603")
    private String direccion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Schema(description = "ADMIN: acceso total. VENDEDOR: ve productos y órdenes. CLIENTE: solo la tienda.")
    private Rol rol;
}