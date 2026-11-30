package com.salita.cooperativa.backend.personas.integrantehogar.application.dto;

import java.util.List;

public record IntegranteHogarResultado(

        boolean requiereConfirmacion,
        String mensaje,

        IntegranteHogarResponse vinculacion,

        List<HogarVinculacionResumen> otrosHogares

) {
}