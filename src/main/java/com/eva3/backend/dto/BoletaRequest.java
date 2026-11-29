package com.eva3.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class BoletaRequest {
    @Schema(description = "Productos a comprar (al menos uno)")
    private List<ItemCompraRequest> items;
}