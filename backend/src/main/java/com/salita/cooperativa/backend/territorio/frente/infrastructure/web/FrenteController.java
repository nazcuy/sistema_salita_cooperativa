package com.salita.cooperativa.backend.territorio.frente.infrastructure.web;

import com.salita.cooperativa.backend.territorio.frente.application.FrenteService;
import com.salita.cooperativa.backend.territorio.frente.application.dto.FrenteRequest;
import com.salita.cooperativa.backend.territorio.frente.application.dto.FrenteResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorio/frentes")
public class FrenteController {

    private final FrenteService frenteService;

    public FrenteController(FrenteService frenteService) {
        this.frenteService = frenteService;
    }

    @GetMapping
    public ResponseEntity<List<FrenteResponse>> listar(
            @RequestParam(required = false) Long barrioId,
            @RequestParam(required = false) Long cuadriculaId,
            @RequestParam(required = false) Long manzanaId,
            @RequestParam(required = false) Long cuadraId
    ) {
        return ResponseEntity.ok(
                frenteService.listarActivos(
                        barrioId,
                        cuadriculaId,
                        manzanaId,
                        cuadraId
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<FrenteResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(frenteService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<FrenteResponse> crear(
            @Valid @RequestBody FrenteRequest request
    ) {
        FrenteResponse creado = frenteService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<FrenteResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(frenteService.desactivar(id));
    }
}