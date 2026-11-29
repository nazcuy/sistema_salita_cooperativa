package com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.web;

import com.salita.cooperativa.backend.territorio.cuadricula.application.CuadriculaService;
import com.salita.cooperativa.backend.territorio.cuadricula.application.dto.CuadriculaRequest;
import com.salita.cooperativa.backend.territorio.cuadricula.application.dto.CuadriculaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorio/cuadriculas")
public class CuadriculaController {

    private final CuadriculaService cuadriculaService;

    public CuadriculaController(CuadriculaService cuadriculaService) {
        this.cuadriculaService = cuadriculaService;
    }

    @GetMapping
    public ResponseEntity<List<CuadriculaResponse>> listar(
            @RequestParam(required = false) Long barrioId
    ) {
        return ResponseEntity.ok(cuadriculaService.listarActivas(barrioId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuadriculaResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cuadriculaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<CuadriculaResponse> crear(
            @Valid @RequestBody CuadriculaRequest request
    ) {
        CuadriculaResponse creada = cuadriculaService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<CuadriculaResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cuadriculaService.desactivar(id));
    }
}