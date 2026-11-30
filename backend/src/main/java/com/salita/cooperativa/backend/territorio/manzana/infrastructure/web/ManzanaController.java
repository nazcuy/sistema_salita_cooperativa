package com.salita.cooperativa.backend.territorio.manzana.infrastructure.web;

import com.salita.cooperativa.backend.territorio.manzana.application.ManzanaService;
import com.salita.cooperativa.backend.territorio.manzana.application.dto.ManzanaRequest;
import com.salita.cooperativa.backend.territorio.manzana.application.dto.ManzanaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorio/manzanas")
public class ManzanaController {

    private final ManzanaService manzanaService;

    public ManzanaController(ManzanaService manzanaService) {
        this.manzanaService = manzanaService;
    }

    @GetMapping
    public ResponseEntity<List<ManzanaResponse>> listar(
            @RequestParam(required = false) Long barrioId,
            @RequestParam(required = false) Long cuadriculaId
    ) {
        return ResponseEntity.ok(
                manzanaService.listarActivas(barrioId, cuadriculaId)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ManzanaResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(manzanaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ManzanaResponse> crear(
            @Valid @RequestBody ManzanaRequest request
    ) {
        ManzanaResponse creada = manzanaService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ManzanaResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(manzanaService.desactivar(id));
    }
}