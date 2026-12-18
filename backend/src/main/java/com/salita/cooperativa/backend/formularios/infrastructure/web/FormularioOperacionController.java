package com.salita.cooperativa.backend.formularios.infrastructure.web;

import com.salita.cooperativa.backend.formularios.application.FormularioVersionService;
import com.salita.cooperativa.backend.formularios.application.dto.FormularioVersionDisponibleResponse;
import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operacion")
public class FormularioOperacionController {

  private final FormularioVersionService formularioVersionService;
  private final AutorizacionService autorizacionService;

  public FormularioOperacionController(
      FormularioVersionService formularioVersionService, AutorizacionService autorizacionService) {
    this.formularioVersionService = formularioVersionService;
    this.autorizacionService = autorizacionService;
  }

  @GetMapping("/formularios-publicados")
  public ResponseEntity<List<FormularioVersionDisponibleResponse>> listarFormulariosPublicados(
      @RequestParam(defaultValue = "INICIAL") TipoFormulario tipo, @AuthenticationPrincipal UsuarioPrincipal usuario) {
    if (!autorizacionService.esAdministrador(usuario.getId())) {
      autorizacionService.exigirCuadrillaOperativa(usuario.getId());
    }

    return ResponseEntity.ok(formularioVersionService.listarPublicadasParaOperacion(tipo));
  }
}
