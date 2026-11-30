package com.salita.cooperativa.backend.personas.integrantehogar.application.dto;

import java.time.LocalDate;

public record IntegranteHogarResponse(

        Long id,

        Long personaId,
        String nombres,
        String apellidos,

        HogarVinculacionResumen hogar,

        String parentescoOVinculo,

        LocalDate fechaDesde,
        LocalDate fechaHasta,

        boolean vigente

) {
}