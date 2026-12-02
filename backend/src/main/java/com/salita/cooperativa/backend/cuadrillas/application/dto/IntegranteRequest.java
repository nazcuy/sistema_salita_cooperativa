package com.salita.cooperativa.backend.cuadrillas.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IntegranteRequest(

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 80)
        String nombreUsuario,

        @Email(message = "El correo electrónico no es válido")
        @Size(max = 254)
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 12, max = 72)
        String password,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 150)
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 150)
        String apellidos

) {
}