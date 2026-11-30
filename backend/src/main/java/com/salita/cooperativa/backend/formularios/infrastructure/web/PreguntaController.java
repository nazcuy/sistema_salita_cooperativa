package com.salita.cooperativa.backend.formularios.infrastructure.web;

import com.salita.cooperativa.backend.formularios.application.PreguntaService;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaOpcionRequest;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaOpcionResponse;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaRequest;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(
        "/api/formularios/{formularioId}/versiones/{versionId}/preguntas"
)
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class PreguntaController {

    private final PreguntaService preguntaService;

    public PreguntaController(PreguntaService preguntaService) {
        this.preguntaService = preguntaService;
    }

    @GetMapping
    public ResponseEntity<List<PreguntaResponse>> listar(
            @PathVariable Long formularioId,
            @PathVariable Long versionId
    ) {
        return ResponseEntity.ok(
                preguntaService.listar(formularioId, versionId)
        );
    }

    @PostMapping
    public ResponseEntity<PreguntaResponse> crear(
            @PathVariable Long formularioId,
            @PathVariable Long versionId,
            @Valid @RequestBody PreguntaRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(preguntaService.crear(
                        formularioId,
                        versionId,
                        request
                ));
    }

    @PutMapping("/{preguntaId}")
    public ResponseEntity<PreguntaResponse> actualizar(
            @PathVariable Long formularioId,
            @PathVariable Long versionId,
            @PathVariable Long preguntaId,
            @Valid @RequestBody PreguntaRequest request
    ) {
        return ResponseEntity.ok(
                preguntaService.actualizar(
                        formularioId,
                        versionId,
                        preguntaId,
                        request
                )
        );
    }

    @PostMapping("/{preguntaId}/opciones")
    public ResponseEntity<PreguntaOpcionResponse> agregarOpcion(
            @PathVariable Long formularioId,
            @PathVariable Long versionId,
            @PathVariable Long preguntaId,
            @Valid @RequestBody PreguntaOpcionRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(preguntaService.agregarOpcion(
                        formularioId,
                        versionId,
                        preguntaId,
                        request
                ));
    }

    @PutMapping("/{preguntaId}/opciones/{opcionId}")
    public ResponseEntity<PreguntaOpcionResponse> actualizarOpcion(
            @PathVariable Long formularioId,
            @PathVariable Long versionId,
            @PathVariable Long preguntaId,
            @PathVariable Long opcionId,
            @Valid @RequestBody PreguntaOpcionRequest request
    ) {
        return ResponseEntity.ok(
                preguntaService.actualizarOpcion(
                        formularioId,
                        versionId,
                        preguntaId,
                        opcionId,
                        request
                )
        );
    }
}