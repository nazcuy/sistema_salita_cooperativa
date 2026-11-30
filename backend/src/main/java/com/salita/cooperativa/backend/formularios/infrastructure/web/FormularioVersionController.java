package com.salita.cooperativa.backend.formularios.infrastructure.web;

import com.salita.cooperativa.backend.formularios.application.FormularioVersionService;
import com.salita.cooperativa.backend.formularios.application.dto.FormularioVersionDetalleResponse;
import com.salita.cooperativa.backend.formularios.application.dto.FormularioVersionResponse;
import com.salita.cooperativa.backend.formularios.application.dto.VersionFormularioRequest;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formularios/{formularioId}/versiones")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class FormularioVersionController {

    private final FormularioVersionService versionService;

    public FormularioVersionController(
            FormularioVersionService versionService
    ) {
        this.versionService = versionService;
    }

    @GetMapping
    public ResponseEntity<List<FormularioVersionResponse>> listar(
            @PathVariable Long formularioId
    ) {
        return ResponseEntity.ok(versionService.listar(formularioId));
    }

    @PostMapping
    public ResponseEntity<FormularioVersionResponse> crear(
            @PathVariable Long formularioId,
            @Valid @RequestBody VersionFormularioRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        FormularioVersionResponse creada = versionService.crear(
                formularioId,
                request.instrucciones(),
                usuario.getId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }

    @GetMapping("/{versionId}")
    public ResponseEntity<FormularioVersionDetalleResponse> obtenerDetalle(
            @PathVariable Long formularioId,
            @PathVariable Long versionId
    ) {
        return ResponseEntity.ok(
                versionService.obtenerDetalle(formularioId, versionId)
        );
    }

    @PutMapping("/{versionId}")
    public ResponseEntity<FormularioVersionResponse> actualizar(
            @PathVariable Long formularioId,
            @PathVariable Long versionId,
            @Valid @RequestBody VersionFormularioRequest request
    ) {
        return ResponseEntity.ok(
                versionService.actualizarInstrucciones(
                        formularioId,
                        versionId,
                        request.instrucciones()
                )
        );
    }

    @PostMapping("/{versionId}/publicar")
    public ResponseEntity<FormularioVersionResponse> publicar(
            @PathVariable Long formularioId,
            @PathVariable Long versionId
    ) {
        return ResponseEntity.ok(
                versionService.publicar(formularioId, versionId)
        );
    }

    @PostMapping("/{versionId}/retirar")
    public ResponseEntity<FormularioVersionResponse> retirar(
            @PathVariable Long formularioId,
            @PathVariable Long versionId
    ) {
        return ResponseEntity.ok(
                versionService.retirar(formularioId, versionId)
        );
    }
}