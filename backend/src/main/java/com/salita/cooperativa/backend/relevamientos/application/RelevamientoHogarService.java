package com.salita.cooperativa.backend.relevamientos.application;

import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;
import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioVersionRepository;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.personas.integrantehogar.domain.IntegranteHogar;
import com.salita.cooperativa.backend.personas.integrantehogar.infrastructure.persistence.IntegranteHogarRepository;
import com.salita.cooperativa.backend.relevamientos.application.dto.IntegranteHogarRelevamientoResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoHogarRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoHogarResponse;
import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoHogar;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoHogarRepository;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoRepository;
import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;
import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;
import com.salita.cooperativa.backend.territorio.hogar.infrastructure.persistence.HogarRepository;
import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.ResultadoVisita;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import com.salita.cooperativa.backend.visitas.infrastructure.persistence.VisitaRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RelevamientoHogarService {

  private final RelevamientoHogarRepository relevamientoHogarRepository;
  private final RelevamientoRepository relevamientoRepository;
  private final IntegranteHogarRepository integranteHogarRepository;
  private final VisitaRepository visitaRepository;
  private final HogarRepository hogarRepository;
  private final FormularioVersionRepository formularioVersionRepository;
  private final UsuarioRepository usuarioRepository;
  private final AutorizacionService autorizacionService;

  public RelevamientoHogarService(
      RelevamientoHogarRepository relevamientoHogarRepository,
      RelevamientoRepository relevamientoRepository,
      IntegranteHogarRepository integranteHogarRepository,
      VisitaRepository visitaRepository,
      HogarRepository hogarRepository,
      FormularioVersionRepository formularioVersionRepository,
      UsuarioRepository usuarioRepository,
      AutorizacionService autorizacionService) {
    this.relevamientoHogarRepository = relevamientoHogarRepository;
    this.relevamientoRepository = relevamientoRepository;
    this.integranteHogarRepository = integranteHogarRepository;
    this.visitaRepository = visitaRepository;
    this.hogarRepository = hogarRepository;
    this.formularioVersionRepository = formularioVersionRepository;
    this.usuarioRepository = usuarioRepository;
    this.autorizacionService = autorizacionService;
  }

  @Transactional(readOnly = true)
  public List<IntegranteHogarRelevamientoResponse> listarIntegrantes(Long visitaId, Long hogarId, Long usuarioActorId) {
    Visita visita = buscarVisita(visitaId);
    autorizacionService.exigirLecturaRelevamiento(usuarioActorId, visita.getCuadrilla().getId());
    exigirVisitaPositivaFinalizada(visita);

    Hogar hogar =
        hogarRepository
            .buscarActivoPorId(hogarId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró un hogar activo con ese ID"));
    if (!hogar.getCasa().getId().equals(visita.getCasa().getId())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El hogar no pertenece a la casa de la visita");
    }

    return integranteHogarRepository.findVigentesPorHogar(hogarId).stream().map(this::convertirIntegrante).toList();
  }

  private IntegranteHogarRelevamientoResponse convertirIntegrante(IntegranteHogar integrante) {
    var persona = integrante.getPersona();
    return new IntegranteHogarRelevamientoResponse(
        integrante.getId(),
        persona.getId(),
        persona.getNombres(),
        persona.getApellidos(),
        persona.getAnioNacimiento(),
        integrante.getParentescoOVinculo(),
        integrante.getFechaDesde());
  }

  @Transactional(readOnly = true)
  public RelevamientoHogarResponse obtener(Long visitaId, Long hogarId, Long usuarioActorId) {
    Visita visita = buscarVisita(visitaId);
    autorizacionService.exigirLecturaRelevamiento(usuarioActorId, visita.getCuadrilla().getId());
    RelevamientoHogar contexto =
        relevamientoHogarRepository
            .findByVisita_IdAndHogar_Id(visitaId, hogarId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Todavía no se registraron los datos compartidos de ese hogar en la visita"));
    return convertir(contexto);
  }

  public RelevamientoHogarResponse registrar(
      Long visitaId, Long hogarId, RelevamientoHogarRequest request, Long usuarioActorId) {
    Visita visita = buscarVisita(visitaId);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, visita.getCuadrilla().getId());
    exigirVisitaPositivaFinalizada(visita);
    if (visita.getJornada() != null && visita.getJornada().getTipo() == TipoJornada.REVISITA) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Los datos compartidos de mayores y menores se registran durante el relevamiento inicial, no en una revisita");
    }

    Hogar hogar =
        hogarRepository
            .buscarActivoPorId(hogarId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró un hogar activo con ese ID"));
    if (!hogar.getCasa().getId().equals(visita.getCasa().getId())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El hogar no pertenece a la casa de la visita");
    }

    var version =
        formularioVersionRepository
            .findById(request.formularioVersionId())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la versión del formulario"));
    if (version.getEstado() != EstadoVersionFormulario.PUBLICADA
        || !version.getFormulario().isActivo()
        || version.getFormulario().getTipo() != TipoFormulario.INICIAL) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Los datos compartidos del hogar requieren una versión INICIAL publicada y activa");
    }

    RelevamientoHogar contexto =
        relevamientoHogarRepository.findByVisita_IdAndHogar_Id(visitaId, hogarId).orElseGet(RelevamientoHogar::new);

    if (contexto.getId() != null
        && relevamientoRepository.existsByRelevamientoHogar_IdAndEstadoNot(
            contexto.getId(), EstadoRelevamiento.BORRADOR)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "No se pueden modificar los datos compartidos cuando alguna ficha del hogar ya salió de BORRADOR");
    }

    if (contexto.getId() != null) {
      if (contexto.getFormularioVersion() != null && !contexto.getFormularioVersion().getId().equals(version.getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "Los datos compartidos del hogar ya están asociados a otra versión del formulario");
      }
      if (relevamientoRepository.existsByRelevamientoHogar_IdAndFormularioVersion_IdNot(
          contexto.getId(), version.getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "El hogar ya tiene fichas asociadas a otra versión del formulario en esta visita");
      }
    }

    Usuario actor =
        usuarioRepository
            .findById(usuarioActorId)
            .filter(Usuario::isActivo)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No se encontró el usuario autenticado"));

    contexto.setVisita(visita);
    contexto.setCasa(visita.getCasa());
    contexto.setHogar(hogar);
    contexto.setFormularioVersion(version);
    contexto.setCantidadHabitantesMayores(request.cantidadHabitantesMayores());
    contexto.setCantidadHabitantesMenores(request.cantidadHabitantesMenores());
    contexto.setObservaciones(normalizar(request.observaciones()));
    if (contexto.getRegistradoPor() == null) contexto.setRegistradoPor(actor);

    return convertir(relevamientoHogarRepository.saveAndFlush(contexto));
  }

  private void exigirVisitaPositivaFinalizada(Visita visita) {
    if (visita.getEstado() != EstadoVisita.FINALIZADA || visita.getResultado() != ResultadoVisita.CONTACTO) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Los datos compartidos del hogar requieren una visita finalizada con resultado CONTACTO");
    }
  }

  private Visita buscarVisita(Long id) {
    return visitaRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la visita"));
  }

  private String normalizar(String valor) {
    if (valor == null || valor.isBlank()) return null;
    return valor.trim();
  }

  private RelevamientoHogarResponse convertir(RelevamientoHogar contexto) {
    Usuario actor = contexto.getRegistradoPor();
    return new RelevamientoHogarResponse(
        contexto.getId(),
        contexto.getVisita().getId(),
        contexto.getCasa().getId(),
        contexto.getHogar().getId(),
        contexto.getHogar().getCodigo(),
        contexto.getFormularioVersion() != null ? contexto.getFormularioVersion().getId() : null,
        contexto.getCantidadHabitantesMayores(),
        contexto.getCantidadHabitantesMenores(),
        actor.getId(),
        actor.getNombreUsuario(),
        contexto.getObservaciones(),
        contexto.getCreatedAt(),
        contexto.getUpdatedAt());
  }
}
