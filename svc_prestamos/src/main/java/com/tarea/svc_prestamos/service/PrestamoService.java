package com.tarea.svc_prestamos.service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tarea.svc_prestamos.dto.PrestamoRequest;
import com.tarea.svc_prestamos.model.Prestamo;
import com.tarea.svc_prestamos.repository.PrestamoRepository;

@Service
public class PrestamoService {

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> crearPrestamo(PrestamoRequest dto) {
        Prestamo prestamo = new Prestamo();
        prestamo.setLibroId(dto.getLibroId());
        prestamo.setMiembroId(dto.getMiembroId());
        prestamo.setFechaPrestamo(new Date().toString());
        prestamo.setEstado("ACTIVO");

        Prestamo guardado = prestamoRepository.save(prestamo);

        redis.delete("prestamos:all");

        return Map.of(
                "mensaje", "Préstamo creado exitosamente",
                "id", guardado.getId()
        );
    }

    public Map<String, Object> listarPrestamos() {
        String cacheKey = "prestamos:all";

        String cached = redis.opsForValue().get(cacheKey);

        if (cached != null) {
            try {
                List<Map<String, Object>> prestamosCache = objectMapper.readValue(
                        cached,
                        new TypeReference<List<Map<String, Object>>>() {}
                );

                return Map.of(
                        "fuente", "CACHE Redis (~2ms)",
                        "datos", prestamosCache
                );

            } catch (Exception e) {
                System.out.println(e.toString());
                redis.delete(cacheKey);
            }
        }

        List<Prestamo> prestamos = prestamoRepository.findAll();

        try {
            String jsonPrestamos = objectMapper.writeValueAsString(prestamos);
            redis.opsForValue().set(cacheKey, jsonPrestamos, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println(e.toString());
        }

        return Map.of(
                "fuente", "BASE DE DATOS POSTGRESQL (~80ms)",
                "datos", prestamos
        );
    }

    public Map<String, Object> obtenerPrestamo(Long id) {
        String cacheKey = "prestamo:" + id;

        String cached = redis.opsForValue().get(cacheKey);

        if (cached != null) {
            try {
                Map<String, Object> prestamoCache = objectMapper.readValue(
                        cached,
                        new TypeReference<Map<String, Object>>() {}
                );

                return Map.of(
                        "fuente", "CACHE Redis (~2ms)",
                        "datos", prestamoCache
                );

            } catch (Exception e) {
                System.out.println(e.toString());
                redis.delete(cacheKey);
            }
        }

        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(id);

        if (prestamoOpt.isEmpty()) {
            return Map.of("error", "Préstamo no encontrado: " + id);
        }

        Prestamo prestamo = prestamoOpt.get();

        try {
            String jsonPrestamo = objectMapper.writeValueAsString(prestamo);
            redis.opsForValue().set(cacheKey, jsonPrestamo, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println(e.toString());
        }

        return Map.of(
                "fuente", "BASE DE DATOS POSTGRESQL (~80ms)",
                "datos", prestamo
        );
    }
}