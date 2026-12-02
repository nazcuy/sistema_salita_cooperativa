package com.salita.cooperativa.backend.cuadrillas.infrastructure.web;

import com.salita.cooperativa.backend.cuadrillas.application.CuadrillaService;
import com.salita.cooperativa.backend.cuadrillas.application.dto.CuadrillaRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.CuadrillaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuadrillas")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class CuadrillaController {

    private final CuadrillaService cuadrillaService;

    public CuadrillaController(CuadrillaService cuadrillaService) {
        this.cuadrillaService = cuadrillaService;
    }

    @GetMapping
    public ResponseEntity<List<CuadrillaResponse>> listar() {
        return ResponseEntity.ok(cuadrillaService.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuadrillaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(cuadrillaService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<CuadrillaResponse> crear(
            @Valid @RequestBody CuadrillaRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cuadrillaService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuadrillaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CuadrillaRequest request
    ) {
        return ResponseEntity.ok(
                cuadrillaService.actualizar(id, request)
        );
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<CuadrillaResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cuadrillaService.desactivar(id));
    }
}