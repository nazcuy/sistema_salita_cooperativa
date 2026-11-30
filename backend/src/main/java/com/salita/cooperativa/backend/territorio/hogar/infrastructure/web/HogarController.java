package com.salita.cooperativa.backend.territorio.hogar.infrastructure.web;

import com.salita.cooperativa.backend.territorio.hogar.application.HogarService;
import com.salita.cooperativa.backend.territorio.hogar.application.dto.HogarRequest;
import com.salita.cooperativa.backend.territorio.hogar.application.dto.HogarResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/territorio/hogares")
public class HogarController {

    private final HogarService hogarService;

    public HogarController(HogarService hogarService) {
        this.hogarService = hogarService;
    }

    @GetMapping
    public ResponseEntity<List<HogarResponse>> listar(
            @RequestParam(required = false) Long casaId
    ) {
        return ResponseEntity.ok(hogarService.listarActivos(casaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HogarResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(hogarService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<HogarResponse> crear(
            @Valid @RequestBody HogarRequest request
    ) {
        HogarResponse creado = hogarService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<HogarResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(hogarService.desactivar(id));
    }
}