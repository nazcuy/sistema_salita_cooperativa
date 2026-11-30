package com.salita.cooperativa.backend.personas.persona.infrastructure.web;

import com.salita.cooperativa.backend.personas.persona.application.PersonaContactoService;
import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaContactoRequest;
import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaContactoResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas/{personaId}/contactos")
public class PersonaContactoController {

    private final PersonaContactoService contactoService;

    public PersonaContactoController(
            PersonaContactoService contactoService
    ) {
        this.contactoService = contactoService;
    }

    @GetMapping
    public ResponseEntity<List<PersonaContactoResponse>> listar(
            @PathVariable Long personaId,
            @RequestParam(defaultValue = "false") boolean soloVigentes
    ) {
        return ResponseEntity.ok(
                contactoService.listar(personaId, soloVigentes)
        );
    }

    @PostMapping
    public ResponseEntity<PersonaContactoResponse> crear(
            @PathVariable Long personaId,
            @Valid @RequestBody PersonaContactoRequest request
    ) {
        PersonaContactoResponse creado =
                contactoService.crear(personaId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }

    @PutMapping("/{contactoId}")
    public ResponseEntity<PersonaContactoResponse> reemplazar(
            @PathVariable Long personaId,
            @PathVariable Long contactoId,
            @Valid @RequestBody PersonaContactoRequest request
    ) {
        return ResponseEntity.ok(
                contactoService.reemplazar(
                        personaId,
                        contactoId,
                        request
                )
        );
    }

    @PatchMapping("/{contactoId}/finalizar")
    public ResponseEntity<PersonaContactoResponse> finalizar(
            @PathVariable Long personaId,
            @PathVariable Long contactoId
    ) {
        return ResponseEntity.ok(
                contactoService.finalizar(personaId, contactoId)
        );
    }
}