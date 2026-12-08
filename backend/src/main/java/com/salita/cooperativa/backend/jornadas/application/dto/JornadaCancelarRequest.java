package com.salita.cooperativa.backend.jornadas.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JornadaCancelarRequest(
    @NotBlank(message = "El motivo de cancelación es obligatorio")
        @Size(min = 5, max = 2000, message = "El motivo debe tener entre 5 y 2000 caracteres")
        String motivo) {}
