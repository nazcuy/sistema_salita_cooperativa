package com.salita.cooperativa.backend.personas.persona.application.dto;

import java.time.LocalDate;

public record PersonaContactoResponse(

        Long id,
        Long personaId,

        String tipo,
        String valor,

        boolean principal,

        LocalDate fechaDesde,
        LocalDate fechaHasta,

        boolean vigente

) {
}