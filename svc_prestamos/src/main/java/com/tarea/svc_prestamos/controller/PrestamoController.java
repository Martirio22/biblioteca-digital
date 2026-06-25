package com.tarea.svc_prestamos.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.tarea.svc_prestamos.dto.PrestamoRequest;
import com.tarea.svc_prestamos.service.PrestamoService;

import jakarta.validation.Valid;

@RestController
public class PrestamoController {

    @Autowired
    private PrestamoService prestamoService;

    @PostMapping
    public Map<String, Object> crearPrestamo(@Valid @RequestBody PrestamoRequest dto) {
        return prestamoService.crearPrestamo(dto);
    }

    @GetMapping
    public Map<String, Object> listarPrestamos() {
        return prestamoService.listarPrestamos();
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerPrestamo(@PathVariable Long id) {
        return prestamoService.obtenerPrestamo(id);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-prestamos", "estado", "ok");
    }
}