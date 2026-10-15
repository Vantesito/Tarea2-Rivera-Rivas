package com.tarea2.demo.dto;

public record CompraDetalleDTO(
    int id,
    String producto,
    double monto,
    String unidad,
    String fecha,
    double valor_unidad,
    long monto_pesos) {

}
