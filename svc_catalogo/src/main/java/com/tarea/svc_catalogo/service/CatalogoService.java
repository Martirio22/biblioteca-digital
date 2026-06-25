package com.tarea.svc_catalogo.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tarea.svc_catalogo.dto.LibroRequest;
import com.tarea.svc_catalogo.model.Libro;
import com.tarea.svc_catalogo.repository.LibroRepository;

@Service
public class CatalogoService {

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> crearLibro(LibroRequest dto) {
        Libro libro = new Libro();
        libro.setTitulo(dto.getTitulo());
        libro.setAutor(dto.getAutor());
        libro.setIsbn(dto.getIsbn());
        libro.setStock(dto.getStock());

        Libro guardado = libroRepository.save(libro);

        redis.delete("catalogo:all");

        return Map.of(
                "mensaje", "Libro creado exitosamente",
                "id", guardado.getId()
        );
    }

    public Map<String, Object> listarLibros() {
        String cacheKey = "catalogo:all";

        String cached = redis.opsForValue().get(cacheKey);

        if (cached != null) {
            try {
                List<Map<String, Object>> librosCache = objectMapper.readValue(
                        cached,
                        new TypeReference<List<Map<String, Object>>>() {}
                );

                return Map.of(
                        "fuente", "CACHE Redis (~2ms)",
                        "datos", librosCache
                );

            } catch (Exception e) {
                System.out.println(e.toString());
                redis.delete(cacheKey);
            }
        }

        List<Libro> libros = libroRepository.findAll();

        try {
            String jsonLibros = objectMapper.writeValueAsString(libros);
            redis.opsForValue().set(cacheKey, jsonLibros, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println(e.toString());
        }

        return Map.of(
                "fuente", "BASE DE DATOS POSTGRESQL (~80ms)",
                "datos", libros
        );
    }

    public Map<String, Object> obtenerLibro(Long id) {
        String cacheKey = "catalogo:" + id;

        String cached = redis.opsForValue().get(cacheKey);

        if (cached != null) {
            try {
                Map<String, Object> libroCache = objectMapper.readValue(
                        cached,
                        new TypeReference<Map<String, Object>>() {}
                );

                return Map.of(
                        "fuente", "CACHE Redis (~2ms)",
                        "datos", libroCache
                );

            } catch (Exception e) {
                System.out.println(e.toString());
                redis.delete(cacheKey);
            }
        }

        Optional<Libro> libroOpt = libroRepository.findById(id);

        if (libroOpt.isEmpty()) {
            return Map.of("error", "Libro no encontrado: " + id);
        }

        Libro libro = libroOpt.get();

        try {
            String jsonLibro = objectMapper.writeValueAsString(libro);
            redis.opsForValue().set(cacheKey, jsonLibro, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println(e.toString());
        }

        return Map.of(
                "fuente", "BASE DE DATOS POSTGRESQL (~80ms)",
                "datos", libro
        );
    }
}