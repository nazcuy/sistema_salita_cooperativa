package com.salita.cooperativa.backend.cuadrillas.infrastructure.web;

import com.salita.cooperativa.backend.cuadrillas.application.IntegranteCuadrillaService;
import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteCuadrillaRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteCuadrillaResponse;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuadrillas/{cuadrillaId}/integrantes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class IntegranteCuadrillaController {

    private final IntegranteCuadrillaService relacionService;

    public IntegranteCuadrillaController(
            IntegranteCuadrillaService relacionService
    ) {
        this.relacionService = relacionService;
    }

    @GetMapping
    public ResponseEntity<List<IntegranteCuadrillaResponse>> listar(
            @PathVariable Long cuadrillaId,
            @RequestParam(defaultValue = "false") boolean soloVigentes
    ) {
        return ResponseEntity.ok(
                relacionService.listar(cuadrillaId, soloVigentes)
        );
    }

    @PostMapping
    public ResponseEntity<IntegranteCuadrillaResponse> asignar(
            @PathVariable Long cuadrillaId,
            @Valid @RequestBody IntegranteCuadrillaRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario
    ) {
        IntegranteCuadrillaResponse creada = relacionService.asignar(
                cuadrillaId,
                request,
                usuario.getId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }

    @PatchMapping("/{relacionId}/finalizar")
    public ResponseEntity<IntegranteCuadrillaResponse> finalizar(
            @PathVariable Long cuadrillaId,
            @PathVariable Long relacionId
    ) {
        return ResponseEntity.ok(
                relacionService.finalizar(cuadrillaId, relacionId)
        );
    }
}