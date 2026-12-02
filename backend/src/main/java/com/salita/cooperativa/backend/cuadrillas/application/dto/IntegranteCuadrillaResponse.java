package com.salita.cooperativa.backend.cuadrillas.application.dto;

import com.salita.cooperativa.backend.cuadrillas.domain.RolIntegranteCuadrilla;

import java.time.LocalDate;

public record IntegranteCuadrillaResponse(

        Long id,

        Long cuadrillaId,
        String cuadrillaCodigo,
        String cuadrillaNombre,

        Long integranteId,
        Long usuarioId,
        String nombreUsuario,
        String nombres,
        String apellidos,

        RolIntegranteCuadrilla rol,
        Short posicion,

        LocalDate fechaDesde,
        LocalDate fechaHasta,

        Long asignadoPorUsuarioId,
        String asignadoPorNombreUsuario,

        boolean vigente

) {
}