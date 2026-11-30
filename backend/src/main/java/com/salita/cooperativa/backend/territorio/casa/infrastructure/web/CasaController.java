package com.salita.cooperativa.backend.territorio.casa.infrastructure.web;

import com.salita.cooperativa.backend.territorio.casa.application.CasaService;
import com.salita.cooperativa.backend.territorio.casa.application.dto.CasaRequest;
import com.salita.cooperativa.backend.territorio.casa.application.dto.CasaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorio/casas")
public class CasaController {

    private final CasaService casaService;

    public CasaController(CasaService casaService) {
        this.casaService = casaService;
    }

    @GetMapping
    public ResponseEntity<List<CasaResponse>> listar(
            @RequestParam(required = false) Long barrioId,
            @RequestParam(required = false) Long cuadriculaId,
            @RequestParam(required = false) Long manzanaId,
            @RequestParam(required = false) Long cuadraId,
            @RequestParam(required = false) Long frenteId
    ) {
        return ResponseEntity.ok(
                casaService.listarActivas(
                        barrioId,
                        cuadriculaId,
                        manzanaId,
                        cuadraId,
                        frenteId
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CasaResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(casaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<CasaResponse> crear(
            @Valid @RequestBody CasaRequest request
    ) {
        CasaResponse creada = casaService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<CasaResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(casaService.desactivar(id));
    }
}