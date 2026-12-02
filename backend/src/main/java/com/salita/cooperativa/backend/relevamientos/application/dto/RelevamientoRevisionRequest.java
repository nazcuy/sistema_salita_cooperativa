package com.salita.cooperativa.backend.relevamientos.application.dto;

import jakarta.validation.constraints.Size;

public record RelevamientoRevisionRequest(

        @Size(
                max = 4000,
                message = "Las observaciones no pueden superar los 4000 caracteres"
        )
        String observaciones

) {
}