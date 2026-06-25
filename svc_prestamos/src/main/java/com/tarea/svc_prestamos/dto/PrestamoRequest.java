package com.tarea.svc_prestamos.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PrestamoRequest {

    @NotNull(message = "El id del libro es obligatorio")
    private Long libroId;

    @NotNull(message = "El id del miembro es obligatorio")
    private Long miembroId;
}