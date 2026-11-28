package com.eva3.backend.dto;

import lombok.Data;

@Data
public class ItemCompraRequest {
    private Long productoId;
    private Integer cantidad;
}