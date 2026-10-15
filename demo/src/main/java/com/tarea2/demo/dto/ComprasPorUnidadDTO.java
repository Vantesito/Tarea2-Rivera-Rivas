package com.tarea2.demo.dto;

import java.util.List;

public record ComprasPorUnidadDTO(
    String unidad,
    List <CompraUnidadItemDTO> compras,
    long total_pesos
) {
    
}
