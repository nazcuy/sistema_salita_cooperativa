package com.salita.cooperativa.backend.personas.persona.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PersonaRequest(

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 150, message = "Los nombres no pueden superar los 150 caracteres")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 150, message = "Los apellidos no pueden superar los 150 caracteres")
        String apellidos,

        @Positive(message = "El año de nacimiento debe ser positivo")
        Integer anioNacimiento,

        String observacionesIdentidad

) {
}