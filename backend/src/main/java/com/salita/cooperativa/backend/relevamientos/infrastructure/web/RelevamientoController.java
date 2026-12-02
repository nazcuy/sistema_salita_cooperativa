package com.salita.cooperativa.backend.relevamientos.infrastructure.web;

import com.salita.cooperativa.backend.relevamientos.application.RelevamientoService;

import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoAnularRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoCrearRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoHistorialResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoRevisionRequest;

import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;

import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RelevamientoController {

    private final RelevamientoService relevamientoService;

    public RelevamientoController(
            RelevamientoService relevamientoService
    ) {
        this.relevamientoService = relevamientoService;
    }

    // =========================================================
    // CONSULTAS
    // =========================================================

    @GetMapping("/relevamientos")
    public ResponseEntity<List<RelevamientoResponse>> listar(
            @RequestParam(required = false) Long visitaId,
            @RequestParam(required = false) Long hogarId,
            @RequestParam(required = false) EstadoRelevamiento estado,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.listar(
                        visitaId,
                        hogarId,
                        estado,
                        usuario.getId()
                )
        );
    }

    @GetMapping("/relevamientos/{id}")
    public ResponseEntity<RelevamientoResponse> obtenerPorId(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.obtenerPorId(id, usuario.getId())
        );
    }

    @GetMapping("/relevamientos/{id}/historial")
    public ResponseEntity<List<RelevamientoHistorialResponse>> listarHistorial(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.listarHistorial(id, usuario.getId())
        );
    }

    // =========================================================
    // CREAR
    // =========================================================

    @PostMapping("/visitas/{visitaId}/relevamientos")
    public ResponseEntity<RelevamientoResponse> crear(
            @PathVariable Long visitaId,
            @Valid @RequestBody RelevamientoCrearRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        RelevamientoResponse creado =
                relevamientoService.crear(
                        visitaId,
                        request,
                        usuario.getId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }

    // =========================================================
    // ENVIAR A REVISION
    // =========================================================

    @PostMapping("/relevamientos/{id}/enviar-a-revision")
    public ResponseEntity<RelevamientoResponse> enviarARevision(
            @PathVariable Long id,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.enviarARevision(
                        id,
                        usuario.getId()
                )
        );
    }

    // =========================================================
    // VALIDAR
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REVISOR')")
    @PatchMapping("/relevamientos/{id}/validar")
    public ResponseEntity<RelevamientoResponse> validar(
            @PathVariable Long id,
            @Valid @RequestBody RelevamientoRevisionRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.validar(
                        id,
                        request,
                        usuario.getId()
                )
        );
    }

    // =========================================================
    // RECHAZAR
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REVISOR')")
    @PatchMapping("/relevamientos/{id}/rechazar")
    public ResponseEntity<RelevamientoResponse> rechazar(
            @PathVariable Long id,
            @Valid @RequestBody RelevamientoRevisionRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.rechazar(
                        id,
                        request,
                        usuario.getId()
                )
        );
    }

    // =========================================================
    // REABRIR PARA CORRECCION
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REVISOR')")
    @PatchMapping("/relevamientos/{id}/reabrir")
    public ResponseEntity<RelevamientoResponse> reabrirParaCorreccion(
            @PathVariable Long id,
            @Valid @RequestBody RelevamientoRevisionRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.reabrirParaCorreccion(
                        id,
                        request,
                        usuario.getId()
                )
        );
    }

    // =========================================================
    // ANULAR
    // =========================================================

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PatchMapping("/relevamientos/{id}/anular")
    public ResponseEntity<RelevamientoResponse> anular(
            @PathVariable Long id,
            @Valid @RequestBody RelevamientoAnularRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        return ResponseEntity.ok(
                relevamientoService.anular(
                        id,
                        request,
                        usuario.getId()
                )
        );
    }
}
