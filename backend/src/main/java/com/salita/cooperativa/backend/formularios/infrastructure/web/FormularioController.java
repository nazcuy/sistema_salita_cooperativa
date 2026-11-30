package com.salita.cooperativa.backend.formularios.infrastructure.web;

import com.salita.cooperativa.backend.formularios.application.FormularioService;
import com.salita.cooperativa.backend.formularios.application.dto.FormularioRequest;
import com.salita.cooperativa.backend.formularios.application.dto.FormularioResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formularios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class FormularioController {

    private final FormularioService formularioService;

    public FormularioController(FormularioService formularioService) {
        this.formularioService = formularioService;
    }

    @GetMapping
    public ResponseEntity<List<FormularioResponse>> listar() {
        return ResponseEntity.ok(formularioService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormularioResponse> obtener(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(formularioService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<FormularioResponse> crear(
            @Valid @RequestBody FormularioRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(formularioService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FormularioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody FormularioRequest request
    ) {
        return ResponseEntity.ok(
                formularioService.actualizar(id, request)
        );
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<FormularioResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(formularioService.desactivar(id));
    }
}