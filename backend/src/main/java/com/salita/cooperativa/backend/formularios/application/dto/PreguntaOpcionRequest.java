package com.salita.cooperativa.backend.formularios.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PreguntaOpcionRequest(

        @NotBlank(message = "El código de la opción es obligatorio")
        @Size(max = 80)
        String codigo,

        @NotBlank(message = "La etiqueta es obligatoria")
        @Size(max = 200)
        String etiqueta,

        @Positive(message = "El orden debe ser positivo")
        Integer orden

) {
}