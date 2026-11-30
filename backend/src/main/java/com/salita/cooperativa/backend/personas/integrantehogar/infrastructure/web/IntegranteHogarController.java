package com.salita.cooperativa.backend.personas.integrantehogar.infrastructure.web;

import com.salita.cooperativa.backend.personas.integrantehogar.application.IntegranteHogarService;
import com.salita.cooperativa.backend.personas.integrantehogar.application.dto.IntegranteHogarRequest;
import com.salita.cooperativa.backend.personas.integrantehogar.application.dto.IntegranteHogarResponse;
import com.salita.cooperativa.backend.personas.integrantehogar.application.dto.IntegranteHogarResultado;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personas/{personaId}/hogares")
public class IntegranteHogarController {

    private final IntegranteHogarService integranteHogarService;

    public IntegranteHogarController(
            IntegranteHogarService integranteHogarService
    ) {
        this.integranteHogarService = integranteHogarService;
    }

    @GetMapping
    public ResponseEntity<List<IntegranteHogarResponse>> listar(
            @PathVariable Long personaId,
            @RequestParam(defaultValue = "false") boolean soloVigentes
    ) {
        return ResponseEntity.ok(
                integranteHogarService.listar(personaId, soloVigentes)
        );
    }

    @PostMapping
    public ResponseEntity<IntegranteHogarResultado> vincular(
            @PathVariable Long personaId,
            @Valid @RequestBody IntegranteHogarRequest request
    ) {
        IntegranteHogarResultado resultado =
                integranteHogarService.vincular(personaId, request);

        // Si necesita confirmación, todavía no se creó la vinculación.
        if (resultado.requiereConfirmacion()) {
            return ResponseEntity.ok(resultado);
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resultado);
    }

    @PatchMapping("/{vinculacionId}/finalizar")
    public ResponseEntity<IntegranteHogarResponse> finalizar(
            @PathVariable Long personaId,
            @PathVariable Long vinculacionId
    ) {
        return ResponseEntity.ok(
                integranteHogarService.finalizar(
                        personaId,
                        vinculacionId
                )
        );
    }
}