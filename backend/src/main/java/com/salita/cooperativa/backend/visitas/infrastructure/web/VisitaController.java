package com.salita.cooperativa.backend.visitas.infrastructure.web;

import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;
import com.salita.cooperativa.backend.visitas.application.VisitaService;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaCancelarRequest;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaCrearRequest;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaFinalizarRequest;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaResponse;
import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class VisitaController {

  private final VisitaService visitaService;

  public VisitaController(VisitaService visitaService) {
    this.visitaService = visitaService;
  }

  @GetMapping("/visitas")
  public ResponseEntity<List<VisitaResponse>> listar(
      @RequestParam(required = false) Long cuadrillaId,
      @RequestParam(required = false) Long casaId,
      @RequestParam(required = false) EstadoVisita estado,
      @RequestParam(required = false) Long jornadaId,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(visitaService.listar(cuadrillaId, casaId, estado, jornadaId, usuario.getId()));
  }

  @GetMapping("/visitas/{id}")
  public ResponseEntity<VisitaResponse> obtenerPorId(
      @PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(visitaService.obtenerPorId(id, usuario.getId()));
  }

  @PostMapping("/cuadrillas/{cuadrillaId}/visitas")
  public ResponseEntity<VisitaResponse> crear(
      @PathVariable Long cuadrillaId,
      @Valid @RequestBody VisitaCrearRequest request,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    VisitaResponse creada = visitaService.crear(cuadrillaId, request, usuario.getId());
    return ResponseEntity.status(HttpStatus.CREATED).body(creada);
  }

  @PostMapping("/jornadas/{jornadaId}/visitas")
  public ResponseEntity<VisitaResponse> crearEnJornada(
      @PathVariable Long jornadaId,
      @Valid @RequestBody VisitaCrearRequest request,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    VisitaResponse creada = visitaService.crearEnJornada(jornadaId, request, usuario.getId());
    return ResponseEntity.status(HttpStatus.CREATED).body(creada);
  }

  @PatchMapping("/visitas/{id}/finalizar")
  public ResponseEntity<VisitaResponse> finalizar(
      @PathVariable Long id,
      @Valid @RequestBody VisitaFinalizarRequest request,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(visitaService.finalizar(id, request, usuario.getId()));
  }

  @PatchMapping("/visitas/{id}/cancelar")
  public ResponseEntity<VisitaResponse> cancelar(
      @PathVariable Long id,
      @Valid @RequestBody VisitaCancelarRequest request,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(visitaService.cancelar(id, request, usuario.getId()));
  }
}
