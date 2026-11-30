package com.salita.cooperativa.backend.personas.persona.infrastructure.web;

import com.salita.cooperativa.backend.personas.persona.application.PersonaService;
import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaRequest;
import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {

    private final PersonaService personaService;

    public PersonaController(PersonaService personaService) {
        this.personaService = personaService;
    }

    @GetMapping
    public ResponseEntity<List<PersonaResponse>> listar(
            @RequestParam(required = false) String busqueda
    ) {
        return ResponseEntity.ok(personaService.listarActivas(busqueda));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonaResponse> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(personaService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<PersonaResponse> crear(
            @Valid @RequestBody PersonaRequest request
    ) {
        PersonaResponse creada = personaService.crear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonaResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PersonaRequest request
    ) {
        return ResponseEntity.ok(personaService.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<PersonaResponse> desactivar(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(personaService.desactivar(id));
    }
}