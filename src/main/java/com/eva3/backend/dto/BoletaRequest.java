package com.eva3.backend.dto;

import com.eva3.backend.model.TipoEntrega;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
public class BoletaRequest {
    @Schema(description = "Productos a comprar (al menos uno)")
    private List<ItemCompraRequest> items;

    @Schema(description = "RETIRO (en tienda, sin costo) o ENVIO (a domicilio). Si se omite se asume RETIRO", example = "ENVIO")
    private TipoEntrega tipoEntrega;

    @Schema(description = "Dirección de despacho: obligatoria si tipoEntrega es ENVIO (máx. 300 caracteres). Se ignora en un retiro", example = "Av. Siempre Viva 742, Santiago")
    private String direccionEnvio;
}