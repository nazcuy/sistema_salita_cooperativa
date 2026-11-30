package com.salita.cooperativa.backend.seguridad.application.dto;

import java.util.List;

public record LoginResponse(

        String accessToken,
        String tokenType,
        long expiresIn,

        Long usuarioId,
        String nombreUsuario,
        List<String> roles

) {
}