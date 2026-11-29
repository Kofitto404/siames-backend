package com.eva3.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ItemCompraRequest {
    @Schema(description = "Id del producto", example = "1")
    private Long productoId;
    @Schema(description = "Unidades a comprar (mayor a 0)", example = "2")
    private Integer cantidad;
}