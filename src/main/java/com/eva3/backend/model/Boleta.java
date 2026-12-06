package com.eva3.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "boleta")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;
    @Schema(description = "Total pagado: suma de precio unitario por cantidad de las líneas más el costo de envío", example = "27980")
    private Integer total;

    @Schema(description = "Costo de envío en pesos. 0 si se retira en tienda o si el subtotal alcanza el mínimo de envío gratis", example = "2000")
    private Integer costoEnvio;

    @Enumerated(EnumType.STRING)
    @Schema(description = "RETIRO (en tienda) o ENVIO (a domicilio). Vacío en boletas anteriores a este dato", example = "ENVIO")
    private TipoEntrega tipoEntrega;

    @Column(length = 300)
    @Schema(description = "Dirección de despacho; solo si tipoEntrega es ENVIO", example = "Av. Siempre Viva 742, Santiago")
    private String direccionEnvio;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<DetalleBoleta> detalles = new ArrayList<>();
}