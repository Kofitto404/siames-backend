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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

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

    @Column(nullable = false, unique = true, length = 50)
    @NotBlank(message = "El código del producto es obligatorio")
    @Size(min = 3, max = 50, message = "El código debe tener entre 3 y 50 caracteres")
    @Schema(description = "Código único del producto (mínimo 3 caracteres)", example = "LIB-001")
    private String codigo;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Schema(example = "El Hobbit")
    private String titulo;

    @Column(nullable = false)
    @NotBlank(message = "El autor es obligatorio")
    @Size(max = 100, message = "El autor no puede superar los 100 caracteres")
    @Schema(example = "J. R. R. Tolkien")
    private String autor;

    @Column(length = 500)
    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
    @Schema(description = "Descripción opcional del producto (máximo 500 caracteres)")
    private String descripcion;

    @Column(nullable = false)
    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo (0 = producto gratuito)")
    @Schema(description = "Precio en pesos chilenos (0 o mayor)", example = "12990")
    private Integer precio;

    @Column(nullable = false)
    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Schema(description = "Unidades disponibles en inventario", example = "15")
    private Integer stock;

    @Column(name = "stock_critico")
    @Min(value = 0, message = "El stock crítico no puede ser negativo")
    @Schema(description = "Umbral opcional: se muestra alerta cuando el stock es igual o inferior", example = "5")
    private Integer stockCritico;

    @Column(length = 255)
    @Size(max = 255, message = "La ruta de la imagen no puede superar los 255 caracteres")
    @Schema(description = "Ruta o URL de la imagen (opcional)", example = "/images/el-hobbit.png")
    private String imagen;

    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    @NotNull(message = "La categoría es obligatoria")
    @Schema(description = "Categoría del producto; al crear basta con enviar su id")
    private Categoria categoria;
}