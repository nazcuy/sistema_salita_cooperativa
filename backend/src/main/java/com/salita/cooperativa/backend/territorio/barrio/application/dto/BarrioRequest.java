package com.salita.cooperativa.backend.territorio.barrio.application.dto;

import jakarta.validation.constraints.NotBlank;

public record BarrioRequest(
        @NotBlank(message = "El código es obligatorio")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        String descripcion
) {
}