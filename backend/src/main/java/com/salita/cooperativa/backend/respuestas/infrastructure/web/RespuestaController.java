package com.salita.cooperativa.backend.respuestas.infrastructure.web;

import com.salita.cooperativa.backend.respuestas.application.RespuestaService;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;
import com.salita.cooperativa.backend.respuestas.application.dto.RespuestaGuardarRequest;
import com.salita.cooperativa.backend.respuestas.application.dto.RespuestaResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/relevamientos/{relevamientoId}/respuestas")
public class RespuestaController {
    private final RespuestaService respuestaService;

    public RespuestaController(RespuestaService respuestaService) {
        this.respuestaService = respuestaService;
    }

    @GetMapping
    public ResponseEntity<List<RespuestaResponse>> listar(
            @PathVariable Long relevamientoId,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return ResponseEntity.ok(
                respuestaService.listar(relevamientoId, usuario.getId())
        );
    }

    @PutMapping("/{preguntaId}")
    public ResponseEntity<RespuestaResponse> guardar(
            @PathVariable Long relevamientoId,
            @PathVariable Long preguntaId,
            @Valid @RequestBody RespuestaGuardarRequest request,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        return ResponseEntity.ok(
            respuestaService.guardar(relevamientoId, preguntaId, request, usuario.getId())
        );
    }

    @DeleteMapping("/{preguntaId}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long relevamientoId,
            @PathVariable Long preguntaId,
            @RequestParam(required = false) Long integranteHogarId,
            @AuthenticationPrincipal UsuarioPrincipal usuario) {
        respuestaService.eliminar(
                relevamientoId, preguntaId, integranteHogarId, usuario.getId()
        );
        return ResponseEntity.noContent().build();
    }
}
