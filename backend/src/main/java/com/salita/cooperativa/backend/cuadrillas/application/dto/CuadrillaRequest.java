package com.salita.cooperativa.backend.cuadrillas.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CuadrillaRequest(

        @NotBlank(message = "El código es obligatorio")
        @Size(max = 30)
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120)
        String nombre

) {
}