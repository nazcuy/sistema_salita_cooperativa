package com.salita.cooperativa.backend.respuestas.application.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RespuestaGuardarRequest(
    @Positive(message = "El ID del integrante del hogar debe ser positivo") Long integranteHogarId,
    @Size(max = 20000, message = "La respuesta de texto no puede superar los 20000 caracteres") String valorTexto,
    @Digits(integer = 14, fraction = 4, message = "El número admite hasta 14 enteros y 4 decimales")
        BigDecimal valorNumero,
    LocalDate valorFecha,
    Boolean valorBooleano,
    @Positive(message = "El ID de la opción debe ser positivo") Long opcionUnicaId,
    @Size(max = 100, message = "No se pueden seleccionar más de 100 opciones")
        List<@Positive(message = "Cada ID de opción debe ser positivo") Long> opcionesIds,
    @Size(max = 4000, message = "Las observaciones de la respuesta no pueden superar los 4000 caracteres")
        String observaciones) {}
