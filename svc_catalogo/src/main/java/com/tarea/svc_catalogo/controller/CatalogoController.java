package com.tarea.svc_catalogo.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.tarea.svc_catalogo.dto.LibroRequest;
import com.tarea.svc_catalogo.service.CatalogoService;

import jakarta.validation.Valid;

@RestController
public class CatalogoController {

    @Autowired
    private CatalogoService catalogoService;

    @PostMapping
    public Map<String, Object> crearLibro(@Valid @RequestBody LibroRequest dto) {
        System.out.println("ENTRO AL POST CREAR LIBRO");
        return catalogoService.crearLibro(dto);
    }

    @GetMapping
    public Map<String, Object> listarLibros() {
        System.out.println("ENTRO AL GET LISTAR LIBROS");
        return catalogoService.listarLibros();
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtenerLibro(@PathVariable Long id) {
        return catalogoService.obtenerLibro(id);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("servicio", "svc-catalogo", "estado", "ok");
    }
}