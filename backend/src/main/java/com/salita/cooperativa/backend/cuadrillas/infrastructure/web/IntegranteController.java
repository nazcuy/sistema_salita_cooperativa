package com.salita.cooperativa.backend.cuadrillas.infrastructure.web;

import com.salita.cooperativa.backend.cuadrillas.application.IntegranteService;
import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/integrantes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class IntegranteController {

    private final IntegranteService integranteService;

    public IntegranteController(IntegranteService integranteService) {
        this.integranteService = integranteService;
    }

    @GetMapping
    public ResponseEntity<List<IntegranteResponse>> listar() {
        return ResponseEntity.ok(integranteService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IntegranteResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(integranteService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<IntegranteResponse> crear(
            @Valid @RequestBody IntegranteRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(integranteService.crear(request));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<IntegranteResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(integranteService.desactivar(id));
    }
}
