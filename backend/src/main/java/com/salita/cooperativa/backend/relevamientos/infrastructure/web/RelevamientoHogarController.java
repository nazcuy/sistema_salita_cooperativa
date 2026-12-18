package com.salita.cooperativa.backend.relevamientos.infrastructure.web;

import com.salita.cooperativa.backend.relevamientos.application.RelevamientoHogarService;
import com.salita.cooperativa.backend.relevamientos.application.dto.IntegranteHogarRelevamientoResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoHogarRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoHogarResponse;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/visitas/{visitaId}/hogares/{hogarId}")
public class RelevamientoHogarController {

  private final RelevamientoHogarService service;

  public RelevamientoHogarController(RelevamientoHogarService service) {
    this.service = service;
  }

  @GetMapping("/integrantes")
  public ResponseEntity<List<IntegranteHogarRelevamientoResponse>> listarIntegrantes(
      @PathVariable Long visitaId, @PathVariable Long hogarId, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(service.listarIntegrantes(visitaId, hogarId, usuario.getId()));
  }

  @GetMapping("/datos-relevamiento")
  public ResponseEntity<RelevamientoHogarResponse> obtener(
      @PathVariable Long visitaId, @PathVariable Long hogarId, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(service.obtener(visitaId, hogarId, usuario.getId()));
  }

  @PutMapping("/datos-relevamiento")
  public ResponseEntity<RelevamientoHogarResponse> registrar(
      @PathVariable Long visitaId,
      @PathVariable Long hogarId,
      @Valid @RequestBody RelevamientoHogarRequest request,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(service.registrar(visitaId, hogarId, request, usuario.getId()));
  }
}
