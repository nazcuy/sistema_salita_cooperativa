package com.salita.cooperativa.backend.personas.persona.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PersonaContactoRequest(

        @NotBlank(message = "El tipo de contacto es obligatorio")
        @Pattern(
                regexp = "(?i)TELEFONO|EMAIL|OTRO",
                message = "El tipo debe ser TELEFONO, EMAIL u OTRO"
        )
        String tipo,

        @NotBlank(message = "El valor del contacto es obligatorio")
        @Size(max = 1000, message = "El contacto no puede superar los 1000 caracteres")
        String valor,

        boolean principal

) {
}