package com.salita.cooperativa.backend.seguridad.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 80)
        String nombreUsuario,

        @NotBlank(message = "La contraseña es obligatoria")
        String password

) {
}