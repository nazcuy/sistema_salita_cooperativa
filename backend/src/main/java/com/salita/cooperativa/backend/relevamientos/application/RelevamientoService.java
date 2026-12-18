package com.salita.cooperativa.backend.relevamientos.application;

import com.salita.cooperativa.backend.formularios.application.FormularioVersionService;
import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;
import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;
import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioVersionRepository;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.personas.integrantehogar.domain.IntegranteHogar;
import com.salita.cooperativa.backend.personas.integrantehogar.infrastructure.persistence.IntegranteHogarRepository;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoAnularRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoConsentimientoHistorialResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoConsentimientoRevisitaRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoCrearRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoHistorialResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoRevisionRequest;
import com.salita.cooperativa.backend.relevamientos.domain.ConsentimientoRevisita;
import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.Relevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoConsentimientoHistorial;
import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoHistorialEstado;
import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoHogar;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoConsentimientoHistorialRepository;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoHistorialRepository;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoHogarRepository;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoRepository;
import com.salita.cooperativa.backend.respuestas.application.RespuestaService;
import com.salita.cooperativa.backend.revisitas.application.RevisitaService;
import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;
import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;
import com.salita.cooperativa.backend.territorio.hogar.infrastructure.persistence.HogarRepository;
import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.ResultadoVisita;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import com.salita.cooperativa.backend.visitas.infrastructure.persistence.VisitaRepository;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RelevamientoService {

  private final RelevamientoRepository relevamientoRepository;
  private final RelevamientoHistorialRepository historialRepository;
  private final RelevamientoConsentimientoHistorialRepository consentimientoHistorialRepository;

  private final VisitaRepository visitaRepository;
  private final HogarRepository hogarRepository;
  private final IntegranteHogarRepository integranteHogarRepository;
  private final RelevamientoHogarRepository relevamientoHogarRepository;

  private final FormularioVersionRepository formularioVersionRepository;
  private final FormularioVersionService formularioVersionService;

  private final UsuarioRepository usuarioRepository;

  private final RespuestaService respuestaService;
  private final AutorizacionService autorizacionService;
  private final RevisitaService revisitaService;

  public RelevamientoService(
      RelevamientoRepository relevamientoRepository,
      RelevamientoHistorialRepository historialRepository,
      RelevamientoConsentimientoHistorialRepository consentimientoHistorialRepository,
      VisitaRepository visitaRepository,
      HogarRepository hogarRepository,
      IntegranteHogarRepository integranteHogarRepository,
      RelevamientoHogarRepository relevamientoHogarRepository,
      FormularioVersionRepository formularioVersionRepository,
      FormularioVersionService formularioVersionService,
      UsuarioRepository usuarioRepository,
      RespuestaService respuestaService,
      AutorizacionService autorizacionService,
      RevisitaService revisitaService) {
    this.relevamientoRepository = relevamientoRepository;
    this.historialRepository = historialRepository;
    this.consentimientoHistorialRepository = consentimientoHistorialRepository;
    this.visitaRepository = visitaRepository;
    this.hogarRepository = hogarRepository;
    this.integranteHogarRepository = integranteHogarRepository;
    this.relevamientoHogarRepository = relevamientoHogarRepository;
    this.formularioVersionRepository = formularioVersionRepository;
    this.formularioVersionService = formularioVersionService;
    this.usuarioRepository = usuarioRepository;
    this.respuestaService = respuestaService;
    this.autorizacionService = autorizacionService;
    this.revisitaService = revisitaService;
  }

  // =========================================================
  // CONSULTAS
  // =========================================================

  @Transactional(readOnly = true)
  public List<RelevamientoResponse> listar(
      Long visitaId, Long hogarId, EstadoRelevamiento estado, Long usuarioActorId) {
    validarFiltroPositivo(visitaId, "El ID de la visita");
    validarFiltroPositivo(hogarId, "El ID del hogar");

    Long cuadrillaPermitida = autorizacionService.cuadrillaParaListarRelevamientos(usuarioActorId);

    return relevamientoRepository.buscar(visitaId, hogarId, estado).stream()
        .filter(r -> cuadrillaPermitida == null || cuadrillaPermitida.equals(r.getVisita().getCuadrilla().getId()))
        .map(this::convertirAResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public RelevamientoResponse obtenerPorId(Long id, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(id);
    autorizacionService.exigirLecturaRelevamiento(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());
    return convertirAResponse(relevamiento);
  }

  @Transactional(readOnly = true)
  public List<RelevamientoHistorialResponse> listarHistorial(Long relevamientoId, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(relevamientoId);
    autorizacionService.exigirLecturaRelevamiento(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());

    return historialRepository.findByRelevamiento_IdOrderByFechaHoraAscIdAsc(relevamientoId).stream()
        .map(this::convertirHistorial)
        .toList();
  }

  // =========================================================
  // CREAR RELEVAMIENTO
  // =========================================================

  public RelevamientoResponse crear(Long visitaId, RelevamientoCrearRequest request, Long usuarioActorId) {
    Visita visita =
        visitaRepository
            .findById(visitaId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una visita con ese ID"));

    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, visita.getCuadrilla().getId());

    if (visita.getEstado() != EstadoVisita.FINALIZADA) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Primero debe finalizar la visita y registrar su resultado");
    }

    if (visita.getResultado() != ResultadoVisita.CONTACTO) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Solo se puede crear el relevamiento inicial cuando el resultado de la visita es CONTACTO (positiva)");
    }

    boolean esRevisita = visita.getJornada() != null && visita.getJornada().getTipo() == TipoJornada.REVISITA;

    if (!esRevisita && request.relevamientoInicialId() != null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El relevamiento inicial no debe indicar un relevamiento de origen");
    }

    Hogar hogar =
        hogarRepository
            .buscarActivoPorId(request.hogarId())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró un hogar activo con ese ID"));

    if (!hogar.getCasa().getId().equals(visita.getCasa().getId())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "El hogar seleccionado no pertenece a la casa registrada en la visita");
    }

    IntegranteHogar entrevistado =
        integranteHogarRepository
            .findByIdAndHogar_IdAndFechaHastaIsNull(request.integranteHogarId(), hogar.getId())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La persona entrevistada debe tener una vinculación vigente con el hogar seleccionado"));

    FormularioVersion version =
        formularioVersionRepository
            .findById(request.formularioVersionId())
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No se encontró una versión de formulario con ese ID"));

    if (version.getEstado() != EstadoVersionFormulario.PUBLICADA) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "El relevamiento requiere una versión de formulario PUBLICADA");
    }

    if (!version.getFormulario().isActivo()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El formulario asociado a esa versión está inactivo");
    }

    Relevamiento relevamientoInicial = null;
    if (esRevisita) {
      if (request.relevamientoInicialId() == null) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "La ficha ampliada debe indicar el relevamiento inicial que le da origen");
      }
      if (version.getFormulario().getTipo() != TipoFormulario.AMPLIADO) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "Una jornada de REVISITA requiere un formulario de tipo AMPLIADO");
      }
      relevamientoInicial = buscarRelevamiento(request.relevamientoInicialId());
      if (relevamientoInicial.getRelevamientoInicial() != null
          || relevamientoInicial.getFormularioVersion().getFormulario().getTipo() != TipoFormulario.INICIAL) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "El relevamiento de origen debe ser una ficha INICIAL, no una ficha ampliada");
      }
      if (relevamientoInicial.getEstado() != EstadoRelevamiento.VALIDADO) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "Solo se puede revisitar un hogar cuyo relevamiento inicial esté VALIDADO");
      }
      if (relevamientoInicial.getConsentimientoRevisita() != ConsentimientoRevisita.ACEPTA) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "El hogar no tiene consentimiento ACEPTA para una revisita");
      }
      if (relevamientoInicial.getIntegranteHogar() == null
          || !relevamientoInicial.getIntegranteHogar().getId().equals(entrevistado.getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "La ficha de revisita debe corresponder a la misma persona de la ficha inicial de origen");
      }
      if (!relevamientoInicial.getHogar().getId().equals(hogar.getId())
          || !relevamientoInicial.getCasa().getId().equals(visita.getCasa().getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "El relevamiento inicial de origen no corresponde al hogar y la casa de la visita");
      }
      if (relevamientoInicial.getVisita().getEstado() != EstadoVisita.FINALIZADA
          || relevamientoInicial.getVisita().getResultado() != ResultadoVisita.CONTACTO) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "El relevamiento de origen no corresponde a una visita positiva finalizada");
      }
      if (relevamientoRepository.existeRelevamientoInicialMasReciente(
          entrevistado.getId(),
          relevamientoInicial.getFechaHoraInicio(),
          relevamientoInicial.getId(),
          TipoFormulario.INICIAL)) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Existe un relevamiento inicial posterior para esta persona; la revisita debe vincularse a su ficha inicial más reciente");
      }
      revisitaService.exigirRelevamientoInicialHabilitado(visita.getJornada(), relevamientoInicial);
    } else if (version.getFormulario().getTipo() != TipoFormulario.INICIAL) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "El relevamiento inicial requiere un formulario de tipo INICIAL");
    }

    if (relevamientoRepository.existsByVisita_IdAndIntegranteHogar_IdAndFormularioVersion_Id(
        visitaId, entrevistado.getId(), version.getId())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La persona entrevistada ya tiene una ficha para este formulario en la misma visita");
    }

    Usuario usuario = buscarUsuarioActor(usuarioActorId);

    RelevamientoHogar contextoHogar = null;
    if (!esRevisita) {
      contextoHogar =
          relevamientoHogarRepository
              .findByVisita_IdAndHogar_Id(visitaId, hogar.getId())
              .orElseThrow(() ->
                  new ResponseStatusException(
                      HttpStatus.CONFLICT,
                      "Primero registre una sola vez los datos compartidos del hogar: cantidad de mayores y menores"));
      if (contextoHogar.getFormularioVersion() == null
          || !contextoHogar.getFormularioVersion().getId().equals(version.getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Los datos compartidos del hogar deben corresponder a la misma versión del formulario individual");
      }
      if (contextoHogar.getCantidadHabitantesMayores() == null
          || contextoHogar.getCantidadHabitantesMenores() == null) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Complete primero las cantidades de habitantes mayores y menores para este hogar y visita");
      }
      if (relevamientoRepository.existsByRelevamientoHogar_IdAndFormularioVersion_IdNot(
          contextoHogar.getId(), version.getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "El hogar ya tiene fichas de esta visita asociadas a otra versión del formulario");
      }
    } else {
      contextoHogar = relevamientoHogarRepository.findByVisita_IdAndHogar_Id(visitaId, hogar.getId()).orElse(null);
      if (contextoHogar == null) {
        contextoHogar = new RelevamientoHogar();
        contextoHogar.setVisita(visita);
        contextoHogar.setCasa(visita.getCasa());
        contextoHogar.setHogar(hogar);
        contextoHogar.setFormularioVersion(version);
        contextoHogar.setRegistradoPor(usuario);
        contextoHogar = relevamientoHogarRepository.saveAndFlush(contextoHogar);
      } else if (contextoHogar.getFormularioVersion() != null
          && !contextoHogar.getFormularioVersion().getId().equals(version.getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "La jornada de revisita ya tiene fichas de esta casa asociadas a otra versión del formulario ampliado");
      } else if (relevamientoRepository.existsByRelevamientoHogar_IdAndFormularioVersion_IdNot(
          contextoHogar.getId(), version.getId())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "La jornada de revisita ya tiene fichas vinculadas a otra versión del formulario ampliado");
      }
    }

    Relevamiento relevamiento = new Relevamiento();

    relevamiento.setVisita(visita);
    relevamiento.setCasa(visita.getCasa());
    relevamiento.setHogar(hogar);
    relevamiento.setIntegranteHogar(entrevistado);
    relevamiento.setRelevamientoHogar(contextoHogar);
    relevamiento.setFormularioVersion(version);
    relevamiento.setRelevamientoInicial(relevamientoInicial);
    relevamiento.setEstado(EstadoRelevamiento.BORRADOR);
    relevamiento.setFechaHoraInicio(OffsetDateTime.now());
    relevamiento.setRegistradoPor(usuario);
    relevamiento.setObservaciones(normalizar(request.observaciones()));

    try {
      Relevamiento guardado = relevamientoRepository.saveAndFlush(relevamiento);

      registrarCambio(guardado, null, EstadoRelevamiento.BORRADOR, usuario, "Creación del relevamiento");

      return convertirAResponse(guardado);

    } catch (DataIntegrityViolationException ex) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "No se pudo crear el relevamiento porque ya existe una relación incompatible o duplicada");
    }
  }

  // =========================================================
  // CONSENTIMIENTO PARA UNA FUTURA REVISITA
  // =========================================================

  public RelevamientoResponse registrarConsentimientoRevisita(
      Long id, RelevamientoConsentimientoRevisitaRequest request, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());

    if (relevamiento.getRelevamientoInicial() != null
        || relevamiento.getFormularioVersion().getFormulario().getTipo() != TipoFormulario.INICIAL) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "El consentimiento de revisita solamente se registra sobre una ficha INICIAL");
    }

    if (relevamiento.getEstado() == EstadoRelevamiento.ANULADO) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "No se puede registrar consentimiento en un relevamiento ANULADO");
    }

    if (relevamiento.getVisita().getEstado() != EstadoVisita.FINALIZADA
        || relevamiento.getVisita().getResultado() != ResultadoVisita.CONTACTO) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "El consentimiento solo se registra para hogares vinculados a una visita positiva finalizada");
    }

    ConsentimientoRevisita nuevoConsentimiento = request.consentimiento();
    if (nuevoConsentimiento == ConsentimientoRevisita.PENDIENTE) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Debe indicar ACEPTA o NO_ACEPTA; PENDIENTE es el estado inicial automático");
    }

    if (nuevoConsentimiento == relevamiento.getConsentimientoRevisita()) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "El consentimiento ya tiene ese estado; no se registró ningún cambio");
    }

    Usuario actor = buscarUsuarioActor(usuarioActorId);
    OffsetDateTime ahora = OffsetDateTime.now();
    String observaciones = normalizar(request.observaciones());

    relevamiento.setConsentimientoRevisita(nuevoConsentimiento);
    relevamiento.setFechaHoraConsentimientoRevisita(ahora);
    relevamiento.setConsentimientoRevisitaRegistradoPor(actor);
    relevamiento.setObservacionesConsentimientoRevisita(observaciones);
    relevamientoRepository.saveAndFlush(relevamiento);

    RelevamientoConsentimientoHistorial evento = new RelevamientoConsentimientoHistorial();
    evento.setRelevamiento(relevamiento);
    evento.setConsentimiento(nuevoConsentimiento);
    evento.setUsuario(actor);
    evento.setFechaHora(ahora);
    evento.setObservaciones(observaciones);
    consentimientoHistorialRepository.saveAndFlush(evento);

    return convertirAResponse(relevamiento);
  }

  @Transactional(readOnly = true)
  public List<RelevamientoConsentimientoHistorialResponse> listarHistorialConsentimientoRevisita(
      Long relevamientoId, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(relevamientoId);
    autorizacionService.exigirLecturaRelevamiento(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());
    if (relevamiento.getRelevamientoInicial() != null
        || relevamiento.getFormularioVersion().getFormulario().getTipo() != TipoFormulario.INICIAL) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "El historial de consentimiento solamente corresponde a una ficha INICIAL");
    }

    return consentimientoHistorialRepository.findByRelevamiento_IdOrderByFechaHoraAscIdAsc(relevamientoId).stream()
        .map(this::convertirHistorialConsentimiento)
        .toList();
  }

  // =========================================================
  // ENVIAR A REVISION
  // =========================================================

  public RelevamientoResponse enviarARevision(Long id, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(id);
    Usuario actor = buscarUsuarioActor(usuarioActorId);

    EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

    // Este método ya verifica las respuestas obligatorias
    // y cambia el estado a EN_REVISION.
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());
    respuestaService.enviarARevision(id, usuarioActorId);

    Relevamiento actualizado = buscarRelevamiento(id);

    registrarCambio(actualizado, estadoAnterior, actualizado.getEstado(), actor, null);

    return convertirAResponse(actualizado);
  }

  // =========================================================
  // VALIDAR RELEVAMIENTO
  // =========================================================

  public RelevamientoResponse validar(Long id, RelevamientoRevisionRequest request, Long usuarioActorId) {
    autorizacionService.exigirPermisoRevision(usuarioActorId);

    Relevamiento relevamiento = buscarRelevamiento(id);

    exigirEstado(
        relevamiento, EstadoRelevamiento.EN_REVISION, "Solo se pueden validar relevamientos en estado EN_REVISION");

    Usuario revisor = buscarUsuarioActor(usuarioActorId);

    EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

    relevamiento.setEstado(EstadoRelevamiento.VALIDADO);
    relevamiento.setRevisadoPor(revisor);
    relevamiento.setFechaRevision(OffsetDateTime.now());

    relevamientoRepository.saveAndFlush(relevamiento);

    registrarCambio(
        relevamiento, estadoAnterior, EstadoRelevamiento.VALIDADO, revisor, normalizar(request.observaciones()));

    return convertirAResponse(relevamiento);
  }

  // =========================================================
  // RECHAZAR RELEVAMIENTO
  // =========================================================

  public RelevamientoResponse rechazar(Long id, RelevamientoRevisionRequest request, Long usuarioActorId) {
    autorizacionService.exigirPermisoRevision(usuarioActorId);

    Relevamiento relevamiento = buscarRelevamiento(id);

    exigirEstado(
        relevamiento, EstadoRelevamiento.EN_REVISION, "Solo se pueden rechazar relevamientos en estado EN_REVISION");

    String observaciones = normalizar(request.observaciones());

    if (observaciones == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Debe indicar las observaciones o el motivo del rechazo");
    }

    Usuario revisor = buscarUsuarioActor(usuarioActorId);

    EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

    relevamiento.setEstado(EstadoRelevamiento.RECHAZADO);
    relevamiento.setRevisadoPor(revisor);
    relevamiento.setFechaRevision(OffsetDateTime.now());

    relevamientoRepository.saveAndFlush(relevamiento);

    registrarCambio(relevamiento, estadoAnterior, EstadoRelevamiento.RECHAZADO, revisor, observaciones);

    return convertirAResponse(relevamiento);
  }

  // =========================================================
  // REABRIR PARA CORRECCION
  // =========================================================

  public RelevamientoResponse reabrirParaCorreccion(Long id, RelevamientoRevisionRequest request, Long usuarioActorId) {
    autorizacionService.exigirPermisoRevision(usuarioActorId);

    Relevamiento relevamiento = buscarRelevamiento(id);

    exigirEstado(
        relevamiento, EstadoRelevamiento.RECHAZADO, "Solo se pueden reabrir relevamientos en estado RECHAZADO");

    Usuario actor = buscarUsuarioActor(usuarioActorId);

    EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

    String observaciones = normalizar(request.observaciones());

    relevamiento.setEstado(EstadoRelevamiento.BORRADOR);
    relevamiento.setFechaHoraFin(null);
    relevamiento.setRevisadoPor(null);
    relevamiento.setFechaRevision(null);

    relevamientoRepository.saveAndFlush(relevamiento);

    registrarCambio(
        relevamiento,
        estadoAnterior,
        EstadoRelevamiento.BORRADOR,
        actor,
        observaciones != null ? "Reapertura para corrección: " + observaciones : "Reapertura para corrección");

    return convertirAResponse(relevamiento);
  }

  // =========================================================
  // ANULAR RELEVAMIENTO
  // =========================================================

  public RelevamientoResponse anular(Long id, RelevamientoAnularRequest request, Long usuarioActorId) {
    autorizacionService.exigirAdministrador(usuarioActorId);

    Relevamiento relevamiento = buscarRelevamiento(id);

    if (relevamiento.getEstado() != EstadoRelevamiento.BORRADOR
        && relevamiento.getEstado() != EstadoRelevamiento.EN_REVISION) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solo se pueden anular relevamientos en estado BORRADOR o EN_REVISION");
    }

    Usuario actor = buscarUsuarioActor(usuarioActorId);

    EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

    String motivo = request.motivo().trim();
    String observacionesActuales = relevamiento.getObservaciones();

    relevamiento.setObservaciones(
        observacionesActuales == null || observacionesActuales.isBlank()
            ? "Anulación: " + motivo
            : observacionesActuales.trim() + System.lineSeparator() + "Anulación: " + motivo);

    relevamiento.setEstado(EstadoRelevamiento.ANULADO);
    relevamiento.setFechaHoraFin(OffsetDateTime.now());

    relevamientoRepository.saveAndFlush(relevamiento);

    registrarCambio(relevamiento, estadoAnterior, EstadoRelevamiento.ANULADO, actor, motivo);

    return convertirAResponse(relevamiento);
  }

  // =========================================================
  // VALIDACIONES Y UTILIDADES
  // =========================================================

  private void exigirEstado(Relevamiento relevamiento, EstadoRelevamiento esperado, String mensaje) {
    if (relevamiento.getEstado() != esperado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, mensaje);
    }
  }

  private Usuario buscarUsuarioActor(Long usuarioActorId) {
    if (usuarioActorId == null || usuarioActorId <= 0) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No se pudo identificar al usuario autenticado");
    }

    return usuarioRepository
        .findById(usuarioActorId)
        .filter(Usuario::isActivo)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El usuario autenticado no está disponible"));
  }

  private void registrarCambio(
      Relevamiento relevamiento,
      EstadoRelevamiento estadoAnterior,
      EstadoRelevamiento estadoNuevo,
      Usuario actor,
      String observaciones) {
    RelevamientoHistorialEstado evento = new RelevamientoHistorialEstado();

    evento.setRelevamiento(relevamiento);
    evento.setEstadoAnterior(estadoAnterior);
    evento.setEstadoNuevo(estadoNuevo);
    evento.setUsuario(actor);
    evento.setObservaciones(normalizar(observaciones));

    historialRepository.saveAndFlush(evento);
  }

  private Relevamiento buscarRelevamiento(Long id) {
    if (id == null || id <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID del relevamiento debe ser positivo");
    }

    return relevamientoRepository
        .findById(id)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró un relevamiento con ese ID"));
  }

  private RelevamientoResponse convertirAResponse(Relevamiento relevamiento) {
    FormularioVersion version = relevamiento.getFormularioVersion();

    var formulario = version.getFormulario();

    Usuario registradoPor = relevamiento.getRegistradoPor();

    Usuario revisadoPor = relevamiento.getRevisadoPor();
    Usuario consentimientoRegistradoPor = relevamiento.getConsentimientoRevisitaRegistradoPor();

    var detalleFormulario = formularioVersionService.obtenerDetalle(formulario.getId(), version.getId());

    return new RelevamientoResponse(
        relevamiento.getId(),
        relevamiento.getVisita().getId(),
        relevamiento.getCasa().getId(),
        relevamiento.getHogar().getId(),
        relevamiento.getHogar().getCodigo(),
        relevamiento.getIntegranteHogar() != null ? relevamiento.getIntegranteHogar().getId() : null,
        relevamiento.getIntegranteHogar() != null ? relevamiento.getIntegranteHogar().getPersona().getId() : null,
        relevamiento.getIntegranteHogar() != null ? relevamiento.getIntegranteHogar().getPersona().getNombres() : null,
        relevamiento.getIntegranteHogar() != null
            ? relevamiento.getIntegranteHogar().getPersona().getApellidos()
            : null,
        relevamiento.getRelevamientoHogar() != null ? relevamiento.getRelevamientoHogar().getId() : null,
        relevamiento.getRelevamientoHogar() != null
            ? relevamiento.getRelevamientoHogar().getCantidadHabitantesMayores()
            : null,
        relevamiento.getRelevamientoHogar() != null
            ? relevamiento.getRelevamientoHogar().getCantidadHabitantesMenores()
            : null,
        formulario.getId(),
        formulario.getCodigo(),
        formulario.getNombre(),
        version.getId(),
        version.getNumeroVersion(),
        formulario.getTipo(),
        relevamiento.getRelevamientoInicial() != null ? relevamiento.getRelevamientoInicial().getId() : null,
        relevamiento.getFechaHoraInicio(),
        relevamiento.getFechaHoraFin(),
        relevamiento.getEstado(),
        registradoPor.getId(),
        registradoPor.getNombreUsuario(),
        revisadoPor != null ? revisadoPor.getId() : null,
        revisadoPor != null ? revisadoPor.getNombreUsuario() : null,
        relevamiento.getFechaRevision(),
        relevamiento.getObservaciones(),
        relevamiento.getConsentimientoRevisita(),
        relevamiento.getFechaHoraConsentimientoRevisita(),
        consentimientoRegistradoPor != null ? consentimientoRegistradoPor.getId() : null,
        consentimientoRegistradoPor != null ? consentimientoRegistradoPor.getNombreUsuario() : null,
        relevamiento.getObservacionesConsentimientoRevisita(),
        detalleFormulario);
  }

  private RelevamientoConsentimientoHistorialResponse convertirHistorialConsentimiento(
      RelevamientoConsentimientoHistorial evento) {
    Usuario usuario = evento.getUsuario();

    return new RelevamientoConsentimientoHistorialResponse(
        evento.getId(),
        evento.getConsentimiento(),
        usuario.getId(),
        usuario.getNombreUsuario(),
        evento.getFechaHora(),
        evento.getObservaciones());
  }

  private RelevamientoHistorialResponse convertirHistorial(RelevamientoHistorialEstado evento) {
    Usuario actor = evento.getUsuario();

    return new RelevamientoHistorialResponse(
        evento.getId(),
        evento.getEstadoAnterior(),
        evento.getEstadoNuevo(),
        actor.getId(),
        actor.getNombreUsuario(),
        evento.getFechaHora(),
        evento.getObservaciones());
  }

  private void validarFiltroPositivo(Long id, String nombre) {
    if (id != null && id <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, nombre + " debe ser positivo");
    }
  }

  private String normalizar(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }

    return valor.trim();
  }
}
