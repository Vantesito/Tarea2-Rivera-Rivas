package com.tarea2.demo.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tarea2.demo.dto.ComprasPorUnidadDTO;
import com.tarea2.demo.service.CompraService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping ("/compras")
public class CompraController {
    private final CompraService compraService;

    public CompraController(CompraService compraService){
        this.compraService = compraService;
    }

    @GetMapping("/{unidad}")
    public ResponseEntity<ComprasPorUnidadDTO> obtenerComprasPorUnidad(@PathVariable String unidad) {
        return ResponseEntity.ok(compraService.obtenerComprasPorUnidad(unidad));
    }
    
}
