package com.salita.cooperativa.backend.formularios.application.dto;

import com.salita.cooperativa.backend.formularios.domain.AlcancePregunta;
import com.salita.cooperativa.backend.formularios.domain.TipoRespuesta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PreguntaRequest(

        @NotBlank(message = "El código es obligatorio")
        @Size(max = 80)
        String codigo,

        @NotBlank(message = "El enunciado es obligatorio")
        String enunciado,

        String textoAyuda,

        @NotNull(message = "El tipo de respuesta es obligatorio")
        TipoRespuesta tipoRespuesta,

        @NotNull(message = "El alcance es obligatorio")
        AlcancePregunta alcance,

        @NotNull(message = "El orden es obligatorio")
        @Positive(message = "El orden debe ser positivo")
        Integer orden,

        boolean obligatoria

) {
}