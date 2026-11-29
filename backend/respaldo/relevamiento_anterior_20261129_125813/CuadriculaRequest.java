package com.salita.cooperativa.backend.relevamiento;

import jakarta.validation.constraints.NotBlank;

public record CuadriculaRequest(
        @NotBlank String barrio,
        @NotBlank String cuadricula
) {
}
