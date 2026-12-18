package com.salita.cooperativa.backend.formularios.application.dto;

import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FormularioRequest(
    @NotBlank(message = "El código es obligatorio") @Size(max = 80) String codigo,
    @NotBlank(message = "El nombre es obligatorio") @Size(max = 150) String nombre,
    String descripcion,
    TipoFormulario tipo) {}
