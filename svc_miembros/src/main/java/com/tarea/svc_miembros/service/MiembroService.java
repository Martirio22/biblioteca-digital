package com.tarea.svc_miembros.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tarea.svc_miembros.dto.MiembroRequest;
import com.tarea.svc_miembros.model.Miembro;
import com.tarea.svc_miembros.repository.MiembroRepository;

@Service
public class MiembroService {

    @Autowired
    private MiembroRepository miembroRepository;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private ObjectMapper objectMapper;

    public Map<String, Object> crearMiembro(MiembroRequest dto) {
        Miembro miembro = new Miembro();
        miembro.setNombre(dto.getNombre());
        miembro.setCorreo(dto.getCorreo());
        miembro.setTelefono(dto.getTelefono());

        Miembro guardado = miembroRepository.save(miembro);

        redis.delete("miembros:all");

        return Map.of(
                "mensaje", "Miembro creado exitosamente",
                "id", guardado.getId()
        );
    }

    public Map<String, Object> listarMiembros() {
        String cacheKey = "miembros:all";

        String cached = redis.opsForValue().get(cacheKey);

        if (cached != null) {
            try {
                List<Map<String, Object>> miembrosCache = objectMapper.readValue(
                        cached,
                        new TypeReference<List<Map<String, Object>>>() {}
                );

                return Map.of(
                        "fuente", "CACHE Redis (~2ms)",
                        "datos", miembrosCache
                );

            } catch (Exception e) {
                System.out.println(e.toString());
                redis.delete(cacheKey);
            }
        }

        List<Miembro> miembros = miembroRepository.findAll();

        try {
            String jsonMiembros = objectMapper.writeValueAsString(miembros);
            redis.opsForValue().set(cacheKey, jsonMiembros, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println(e.toString());
        }

        return Map.of(
                "fuente", "BASE DE DATOS POSTGRESQL (~80ms)",
                "datos", miembros
        );
    }

    public Map<String, Object> obtenerMiembro(Long id) {
        String cacheKey = "miembro:" + id;

        String cached = redis.opsForValue().get(cacheKey);

        if (cached != null) {
            try {
                Map<String, Object> miembroCache = objectMapper.readValue(
                        cached,
                        new TypeReference<Map<String, Object>>() {}
                );

                return Map.of(
                        "fuente", "CACHE Redis (~2ms)",
                        "datos", miembroCache
                );

            } catch (Exception e) {
                System.out.println(e.toString());
                redis.delete(cacheKey);
            }
        }

        Optional<Miembro> miembroOpt = miembroRepository.findById(id);

        if (miembroOpt.isEmpty()) {
            return Map.of("error", "Miembro no encontrado: " + id);
        }

        Miembro miembro = miembroOpt.get();

        try {
            String jsonMiembro = objectMapper.writeValueAsString(miembro);
            redis.opsForValue().set(cacheKey, jsonMiembro, 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.out.println(e.toString());
        }

        return Map.of(
                "fuente", "BASE DE DATOS POSTGRESQL (~80ms)",
                "datos", miembro
        );
    }
}