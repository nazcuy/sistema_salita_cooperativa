package com.salita.cooperativa.backend.visitas.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VisitaCancelarRequest(
        @NotBlank(message = "Debe indicar el motivo de cancelación")
        @Size(max = 2000, message = "El motivo de cancelación no puede superar los 2000 caracteres")
        String motivo
) {}
