package com.salita.cooperativa.backend.territorio.barrio.infrastructure.web;

import com.salita.cooperativa.backend.territorio.barrio.application.BarrioService;
import com.salita.cooperativa.backend.territorio.barrio.application.dto.BarrioRequest;
import com.salita.cooperativa.backend.territorio.barrio.application.dto.BarrioResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorio/barrios")
public class BarrioController {

    private final BarrioService barrioService;

    public BarrioController(BarrioService barrioService) {
        this.barrioService = barrioService;
    }

    @GetMapping
    public ResponseEntity<List<BarrioResponse>> listar() {
        return ResponseEntity.ok(barrioService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BarrioResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(barrioService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<BarrioResponse> crear(
            @Valid @RequestBody BarrioRequest request
    ) {
        BarrioResponse barrioCreado = barrioService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(barrioCreado);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<BarrioResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(barrioService.desactivar(id));
    }
}