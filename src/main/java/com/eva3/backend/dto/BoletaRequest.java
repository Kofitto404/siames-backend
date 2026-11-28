package com.eva3.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class BoletaRequest {
    private List<ItemCompraRequest> items;
}