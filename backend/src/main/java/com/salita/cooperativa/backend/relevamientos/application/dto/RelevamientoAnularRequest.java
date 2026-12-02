package com.salita.cooperativa.backend.relevamientos.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RelevamientoAnularRequest(

        @NotBlank(message = "Debe indicar el motivo de anulación")
        @Size(max = 2000, message = "El motivo no puede superar los 2000 caracteres")
        String motivo

) {
}
