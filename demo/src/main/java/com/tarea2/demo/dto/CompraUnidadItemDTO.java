package com.tarea2.demo.dto;

public record CompraUnidadItemDTO(
    int id,
    String producto,
    double monto,
    String fecha,
    double valor_unidad,
    long monto_pesos){

    }
