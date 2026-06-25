package com.tarea.svc_miembros.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.tarea.svc_miembros.dto.MiembroRequest;
import com.tarea.svc_miembros.service.MiembroService;

import jakarta.validation.Valid;

@RestController
public class MiembroController {

    @Autowired
    private MiembroService miembroService;

    @PostMapping
    public Map<String, Object> crearMiembro(@Valid @RequestBody MiembroRequest dto) {
        return miembroService.crearMiembro(dto);
    }

    @GetMapping
    public Map<String, Object> listarMiembros() {
        return miembroService.listarMiembros();
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerMiembro(@PathVariable Long id) {
        return miembroService.obtenerMiembro(id);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-miembros", "estado", "ok");
    }
}