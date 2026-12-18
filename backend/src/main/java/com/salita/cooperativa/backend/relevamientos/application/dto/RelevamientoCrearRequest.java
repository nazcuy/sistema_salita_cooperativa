package com.salita.cooperativa.backend.relevamientos.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RelevamientoCrearRequest(
    @NotNull(message = "El hogar es obligatorio") @Positive(message = "El ID del hogar debe ser positivo") Long hogarId,
    @NotNull(message = "La versión del formulario es obligatoria")
        @Positive(message = "El ID de la versión del formulario debe ser positivo")
        Long formularioVersionId,
    @Size(max = 2000, message = "Las observaciones no pueden superar los 2000 caracteres") String observaciones,
    @Positive(message = "El ID del relevamiento inicial debe ser positivo") Long relevamientoInicialId,
    @NotNull(message = "La persona entrevistada es obligatoria")
        @Positive(message = "El ID de la pertenencia al hogar debe ser positivo")
        Long integranteHogarId) {}
