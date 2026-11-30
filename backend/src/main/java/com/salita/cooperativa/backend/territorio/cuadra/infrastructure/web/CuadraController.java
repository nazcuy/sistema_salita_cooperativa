package com.salita.cooperativa.backend.territorio.cuadra.infrastructure.web;

import com.salita.cooperativa.backend.territorio.cuadra.application.CuadraService;
import com.salita.cooperativa.backend.territorio.cuadra.application.dto.CuadraRequest;
import com.salita.cooperativa.backend.territorio.cuadra.application.dto.CuadraResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorio/cuadras")
public class CuadraController {

    private final CuadraService cuadraService;

    public CuadraController(CuadraService cuadraService) {
        this.cuadraService = cuadraService;
    }

    @GetMapping
    public ResponseEntity<List<CuadraResponse>> listar(
            @RequestParam(required = false) Long barrioId,
            @RequestParam(required = false) Long cuadriculaId,
            @RequestParam(required = false) Long manzanaId
    ) {
        return ResponseEntity.ok(
                cuadraService.listarActivas(barrioId, cuadriculaId, manzanaId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuadraResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cuadraService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<CuadraResponse> crear(
            @Valid @RequestBody CuadraRequest request
    ) {
        CuadraResponse creada = cuadraService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<CuadraResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cuadraService.desactivar(id));
    }
}