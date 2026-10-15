package com.tarea2.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tarea2.demo.dto.CompraDetalleDTO;
import com.tarea2.demo.service.CompraDetalleService;

@RestController
@RequestMapping("/compras/detalle")
public class CompraDetalleController {

    private final CompraDetalleService compraDetalleService;

    public CompraDetalleController(CompraDetalleService compraDetalleService) {
        this.compraDetalleService = compraDetalleService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompraDetalleDTO> obtenerDetalle(@PathVariable int id) {
        return ResponseEntity.ok(compraDetalleService.obtenerDetalle(id));
    }
}
