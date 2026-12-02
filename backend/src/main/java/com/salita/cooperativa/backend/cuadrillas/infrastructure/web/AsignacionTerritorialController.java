package com.salita.cooperativa.backend.cuadrillas.infrastructure.web;

import com.salita.cooperativa.backend.cuadrillas.application.AsignacionTerritorialService;
import com.salita.cooperativa.backend.cuadrillas.application.dto.AsignacionTerritorialRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.AsignacionTerritorialResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuadrillas/{cuadrillaId}/asignaciones-territoriales")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class AsignacionTerritorialController {

    private final AsignacionTerritorialService asignacionService;

    public AsignacionTerritorialController(
            AsignacionTerritorialService asignacionService
    ) {
        this.asignacionService = asignacionService;
    }

    @GetMapping
    public ResponseEntity<List<AsignacionTerritorialResponse>> listar(
            @PathVariable Long cuadrillaId,
            @RequestParam(defaultValue = "false") boolean soloVigentes
    ) {
        return ResponseEntity.ok(
                asignacionService.listar(cuadrillaId, soloVigentes)
        );
    }

    @PostMapping
    public ResponseEntity<AsignacionTerritorialResponse> asignar(
            @PathVariable Long cuadrillaId,
            @Valid @RequestBody AsignacionTerritorialRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(asignacionService.asignar(cuadrillaId, request));
    }

    @PatchMapping("/{asignacionId}/finalizar")
    public ResponseEntity<AsignacionTerritorialResponse> finalizar(
            @PathVariable Long cuadrillaId,
            @PathVariable Long asignacionId
    ) {
        return ResponseEntity.ok(
                asignacionService.finalizar(cuadrillaId, asignacionId)
        );
    }
}