package com.salita.cooperativa.backend.relevamientos.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record RelevamientoHogarRequest(
    @NotNull(message = "La cantidad de habitantes mayores es obligatoria")
        @PositiveOrZero(message = "La cantidad de habitantes mayores no puede ser negativa")
        Integer cantidadHabitantesMayores,
    @NotNull(message = "La cantidad de habitantes menores es obligatoria")
        @PositiveOrZero(message = "La cantidad de habitantes menores no puede ser negativa")
        Integer cantidadHabitantesMenores,
    @NotNull(message = "La versión del formulario inicial es obligatoria")
        @Positive(message = "El ID de la versión debe ser positivo")
        Long formularioVersionId,
    @Size(max = 2000, message = "Las observaciones no pueden superar los 2000 caracteres") String observaciones) {}
