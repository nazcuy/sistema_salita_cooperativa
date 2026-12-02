package com.salita.cooperativa.backend.visitas.application.dto;

import com.salita.cooperativa.backend.cuadrillas.domain.RolIntegranteCuadrilla;
import com.salita.cooperativa.backend.visitas.domain.FuncionVisita;

public record VisitaParticipanteResponse(
        Long id,
        Long integranteCuadrillaId,
        Long integranteId,
        String nombreUsuario,
        String nombres,
        String apellidos,
        RolIntegranteCuadrilla rolEnCuadrilla,
        FuncionVisita funcionEnVisita
) {}
