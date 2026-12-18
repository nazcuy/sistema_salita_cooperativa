package com.salita.cooperativa.backend.jornadas.infrastructure.web;

import com.salita.cooperativa.backend.jornadas.application.JornadaService;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaCambiarCuadrillaRequest;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaCancelarRequest;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaCrearRequest;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaResponse;
import com.salita.cooperativa.backend.jornadas.domain.EstadoJornada;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.revisitas.application.dto.HogarHabilitadoRevisitaResponse;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jornadas")
public class JornadaController {

  private final JornadaService jornadaService;

  public JornadaController(JornadaService jornadaService) {
    this.jornadaService = jornadaService;
  }

  @GetMapping
  public ResponseEntity<List<JornadaResponse>> listar(
      @RequestParam(required = false) Long cuadrillaId,
      @RequestParam(required = false) TipoJornada tipo,
      @RequestParam(required = false) LocalDate fecha,
      @RequestParam(required = false) EstadoJornada estado,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(jornadaService.listar(cuadrillaId, tipo, fecha, estado, usuario.getId()));
  }

  @GetMapping("/{id}")
  public ResponseEntity<JornadaResponse> obtenerPorId(
      @PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(jornadaService.obtenerPorId(id, usuario.getId()));
  }

  @GetMapping("/{id}/hogares-habilitados")
  public ResponseEntity<List<HogarHabilitadoRevisitaResponse>> listarHogaresHabilitados(
      @PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(jornadaService.listarHogaresHabilitados(id, usuario.getId()));
  }

  @PostMapping
  public ResponseEntity<JornadaResponse> crear(
      @Valid @RequestBody JornadaCrearRequest request, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.status(HttpStatus.CREATED).body(jornadaService.crear(request, usuario.getId()));
  }

  @PatchMapping("/{id}/iniciar")
  public ResponseEntity<JornadaResponse> iniciar(
      @PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(jornadaService.iniciar(id, usuario.getId()));
  }

  @PatchMapping("/{id}/finalizar")
  public ResponseEntity<JornadaResponse> finalizar(
      @PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(jornadaService.finalizar(id, usuario.getId()));
  }

  @PatchMapping("/{id}/cancelar")
  public ResponseEntity<JornadaResponse> cancelar(
      @PathVariable Long id,
      @Valid @RequestBody JornadaCancelarRequest request,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(jornadaService.cancelar(id, request, usuario.getId()));
  }

  @PatchMapping("/{id}/cambiar-cuadrilla")
  public ResponseEntity<JornadaResponse> cambiarCuadrilla(
      @PathVariable Long id,
      @Valid @RequestBody JornadaCambiarCuadrillaRequest request,
      @AuthenticationPrincipal UsuarioPrincipal usuario) {
    return ResponseEntity.ok(jornadaService.cambiarCuadrilla(id, request, usuario.getId()));
  }
}
