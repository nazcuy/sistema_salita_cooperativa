package com.salita.cooperativa.backend.relevamientos.application.dto;

import com.salita.cooperativa.backend.relevamientos.domain.ConsentimientoRevisita;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RelevamientoConsentimientoRevisitaRequest(
    @NotNull(message = "Debe indicar si el hogar acepta o no una revisita") ConsentimientoRevisita consentimiento,
    @Size(max = 2000, message = "Las observaciones no pueden superar los 2000 caracteres") String observaciones) {}
