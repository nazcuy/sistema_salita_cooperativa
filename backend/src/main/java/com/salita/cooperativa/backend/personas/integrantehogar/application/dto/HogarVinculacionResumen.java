package com.salita.cooperativa.backend.personas.integrantehogar.application.dto;

public record HogarVinculacionResumen(

        Long hogarId,
        String codigo,

        Long casaId,
        Integer casaNumeroEnFrente,
        String alturaDomiciliaria,

        Integer frenteNumero,
        String cuadraLado,
        Integer manzanaNumero,
        String barrioNombre

) {
}