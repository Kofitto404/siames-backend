package com.eva3.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "producto")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Schema(example = "El Hobbit")
    private String titulo;

    @Column(nullable = false)
    @Schema(example = "J. R. R. Tolkien")
    private String autor;

    @Column(nullable = false)
    @Schema(description = "Precio en pesos chilenos (mayor a 0)", example = "12990")
    private Integer precio;

    @Column(nullable = false)
    @Schema(description = "Unidades disponibles (no negativo)", example = "15")
    private Integer stock;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    @Schema(description = "Categoría del producto; al crear basta con enviar su id")
    private Categoria categoria;
}