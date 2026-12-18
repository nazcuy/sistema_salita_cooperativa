package com.salita.cooperativa.backend.respuestas.application;

import com.salita.cooperativa.backend.formularios.domain.*;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.*;
import com.salita.cooperativa.backend.personas.integrantehogar.domain.IntegranteHogar;
import com.salita.cooperativa.backend.personas.integrantehogar.infrastructure.persistence.IntegranteHogarRepository;
import com.salita.cooperativa.backend.relevamientos.domain.*;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoRepository;
import com.salita.cooperativa.backend.respuestas.application.dto.*;
import com.salita.cooperativa.backend.respuestas.domain.*;
import com.salita.cooperativa.backend.respuestas.infrastructure.persistence.*;
import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import java.time.OffsetDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RespuestaService {
  private final RespuestaRepository respuestaRepository;
  private final RespuestaOpcionRepository respuestaOpcionRepository;
  private final RelevamientoRepository relevamientoRepository;
  private final PreguntaRepository preguntaRepository;
  private final PreguntaOpcionRepository preguntaOpcionRepository;
  private final IntegranteHogarRepository integranteHogarRepository;
  private final AutorizacionService autorizacionService;

  public RespuestaService(
      RespuestaRepository respuestaRepository,
      RespuestaOpcionRepository respuestaOpcionRepository,
      RelevamientoRepository relevamientoRepository,
      PreguntaRepository preguntaRepository,
      PreguntaOpcionRepository preguntaOpcionRepository,
      IntegranteHogarRepository integranteHogarRepository,
      AutorizacionService autorizacionService) {
    this.respuestaRepository = respuestaRepository;
    this.respuestaOpcionRepository = respuestaOpcionRepository;
    this.relevamientoRepository = relevamientoRepository;
    this.preguntaRepository = preguntaRepository;
    this.preguntaOpcionRepository = preguntaOpcionRepository;
    this.integranteHogarRepository = integranteHogarRepository;
    this.autorizacionService = autorizacionService;
  }

  @Transactional(readOnly = true)
  public List<RespuestaResponse> listar(Long relevamientoId, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(relevamientoId);
    autorizacionService.exigirLecturaRelevamiento(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());
    List<Respuesta> respuestas = new ArrayList<>(respuestaRepository.findByRelevamientoIdOrderByIdAsc(relevamientoId));
    if (relevamiento.getRelevamientoHogar() != null) {
      respuestas.addAll(
          respuestaRepository.findByRelevamientoHogarIdAndFormularioVersionIdOrderByIdAsc(
              relevamiento.getRelevamientoHogar().getId(), relevamiento.getFormularioVersion().getId()));
    }
    return respuestas.stream()
        .distinct()
        .sorted(Comparator.comparing(Respuesta::getPreguntaId).thenComparing(Respuesta::getId))
        .map(respuesta -> convertirAResponse(respuesta, relevamientoId))
        .toList();
  }

  public RespuestaResponse guardar(
      Long relevamientoId, Long preguntaId, RespuestaGuardarRequest request, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(relevamientoId);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());
    validarBorrador(relevamiento);
    Pregunta pregunta = buscarPreguntaDeVersion(relevamiento, preguntaId);
    Long integranteHogarId = validarAlcance(relevamiento, pregunta, request.integranteHogarId());
    validarValorSegunTipo(pregunta, request);

    Respuesta respuesta;
    if (pregunta.getAlcance() == AlcancePregunta.HOGAR && relevamiento.getRelevamientoHogar() != null) {
      if (relevamientoRepository.existsByRelevamientoHogar_IdAndEstadoNot(
          relevamiento.getRelevamientoHogar().getId(), EstadoRelevamiento.BORRADOR)) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Los datos compartidos del hogar están bloqueados porque una ficha vinculada ya salió de BORRADOR");
      }
      respuesta =
          respuestaRepository
              .findByRelevamientoHogarIdAndFormularioVersionIdAndPreguntaId(
                  relevamiento.getRelevamientoHogar().getId(), relevamiento.getFormularioVersion().getId(), preguntaId)
              .orElseGet(Respuesta::new);
      respuesta.setRelevamientoId(null);
      respuesta.setRelevamientoHogarId(relevamiento.getRelevamientoHogar().getId());
    } else {
      respuesta = buscarExistente(relevamientoId, preguntaId, integranteHogarId).orElseGet(Respuesta::new);
      respuesta.setRelevamientoId(relevamiento.getId());
      respuesta.setRelevamientoHogarId(null);
    }

    respuesta.setHogarId(relevamiento.getHogar().getId());
    respuesta.setFormularioVersionId(relevamiento.getFormularioVersion().getId());
    respuesta.setPreguntaId(pregunta.getId());
    respuesta.setIntegranteHogarId(integranteHogarId);
    respuesta.limpiarValores();
    respuesta.setObservaciones(normalizar(request.observaciones()));
    aplicarValor(respuesta, pregunta, request);

    Respuesta guardada = respuestaRepository.saveAndFlush(respuesta);
    respuestaOpcionRepository.deleteByRespuestaId(guardada.getId());
    respuestaOpcionRepository.flush();

    if (pregunta.getTipoRespuesta() == TipoRespuesta.SELECCION_MULTIPLE) {
      List<RespuestaOpcion> selecciones = new ArrayList<>();
      for (Long opcionId : request.opcionesIds()) {
        RespuestaOpcion seleccion = new RespuestaOpcion();
        seleccion.setRespuestaId(guardada.getId());
        seleccion.setPreguntaId(pregunta.getId());
        seleccion.setPreguntaOpcionId(opcionId);
        selecciones.add(seleccion);
      }
      respuestaOpcionRepository.saveAll(selecciones);
      respuestaOpcionRepository.flush();
    }
    return convertirAResponse(guardada, relevamientoId);
  }

  public void eliminar(Long relevamientoId, Long preguntaId, Long integranteHogarId, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(relevamientoId);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());
    validarBorrador(relevamiento);
    Pregunta pregunta = buscarPreguntaDeVersion(relevamiento, preguntaId);
    Long destino = validarAlcance(relevamiento, pregunta, integranteHogarId);
    Optional<Respuesta> existente;
    if (pregunta.getAlcance() == AlcancePregunta.HOGAR && relevamiento.getRelevamientoHogar() != null) {
      if (relevamientoRepository.existsByRelevamientoHogar_IdAndEstadoNot(
          relevamiento.getRelevamientoHogar().getId(), EstadoRelevamiento.BORRADOR)) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Los datos compartidos del hogar están bloqueados porque una ficha vinculada ya salió de BORRADOR");
      }
      existente = respuestaRepository.findByRelevamientoHogarIdAndFormularioVersionIdAndPreguntaId(
          relevamiento.getRelevamientoHogar().getId(), relevamiento.getFormularioVersion().getId(), preguntaId);
    } else {
      existente = buscarExistente(relevamientoId, preguntaId, destino);
    }
    Respuesta respuesta =
        existente.orElseThrow(() ->
            new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No existe una respuesta para esa pregunta y destinatario"));
    respuestaOpcionRepository.deleteByRespuestaId(respuesta.getId());
    respuestaOpcionRepository.flush();
    respuestaRepository.delete(respuesta);
    respuestaRepository.flush();
  }

  public void enviarARevision(Long relevamientoId, Long usuarioActorId) {
    Relevamiento relevamiento = buscarRelevamiento(relevamientoId);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, relevamiento.getVisita().getCuadrilla().getId());
    validarBorrador(relevamiento);
    List<Pregunta> preguntas =
        preguntaRepository.findByFormularioVersion_IdOrderByOrdenAsc(relevamiento.getFormularioVersion().getId());
    List<Respuesta> respuestasPersona = respuestaRepository.findByRelevamientoIdOrderByIdAsc(relevamientoId);
    List<Respuesta> respuestasHogar =
        relevamiento.getRelevamientoHogar() == null
            ? List.of()
            : respuestaRepository.findByRelevamientoHogarIdAndFormularioVersionIdOrderByIdAsc(
                relevamiento.getRelevamientoHogar().getId(), relevamiento.getFormularioVersion().getId());
    List<IntegranteHogar> integrantes =
        relevamiento.getIntegranteHogar() != null
            ? List.of(relevamiento.getIntegranteHogar())
            : integranteHogarRepository.findByHogar_IdAndFechaHastaIsNullOrderByIdAsc(relevamiento.getHogar().getId());
    List<String> faltantes = new ArrayList<>();

    for (Pregunta pregunta : preguntas) {
      if (!pregunta.isObligatoria()) continue;
      if (pregunta.getAlcance() == AlcancePregunta.HOGAR) {
        Respuesta compartida = buscarEnLista(respuestasHogar, pregunta.getId(), null);
        if (compartida == null) {
          // Compatibilidad con fichas históricas cuyo contexto compartido
          // todavía no fue completado o con respuestas migradas desde V13.
          compartida = buscarEnLista(respuestasPersona, pregunta.getId(), null);
        }
        if (!estaRespondida(compartida)) {
          faltantes.add(pregunta.getCodigo() + " (hogar compartido)");
        }
      } else {
        if (integrantes.isEmpty()) {
          faltantes.add(pregunta.getCodigo() + " (el hogar no tiene integrantes vigentes)");
          continue;
        }
        for (IntegranteHogar integrante : integrantes) {
          if (!estaRespondida(buscarEnLista(respuestasPersona, pregunta.getId(), integrante.getId()))) {
            faltantes.add(pregunta.getCodigo() + " (integrante_hogar " + integrante.getId() + ")");
          }
        }
      }
    }

    if (!faltantes.isEmpty()) {
      String detalle = String.join(", ", faltantes);
      if (detalle.length() > 1500) detalle = detalle.substring(0, 1500) + "...";
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "No se puede enviar a revisión. Faltan respuestas obligatorias: " + detalle);
    }
    relevamiento.setEstado(EstadoRelevamiento.EN_REVISION);
    relevamiento.setFechaHoraFin(OffsetDateTime.now());
    relevamientoRepository.saveAndFlush(relevamiento);
  }

  private Pregunta buscarPreguntaDeVersion(Relevamiento relevamiento, Long preguntaId) {
    return preguntaRepository
        .findByIdAndFormularioVersion_Id(preguntaId, relevamiento.getFormularioVersion().getId())
        .orElseThrow(() ->
            new ResponseStatusException(
                HttpStatus.NOT_FOUND, "La pregunta no pertenece a la versión del formulario de este relevamiento"));
  }

  private Long validarAlcance(Relevamiento relevamiento, Pregunta pregunta, Long integranteHogarId) {
    if (pregunta.getAlcance() == AlcancePregunta.HOGAR) {
      if (integranteHogarId != null) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "La pregunta corresponde al hogar y no debe indicar un integrante");
      }
      return null;
    }
    if (integranteHogarId == null && relevamiento.getIntegranteHogar() != null) {
      integranteHogarId = relevamiento.getIntegranteHogar().getId();
    }
    if (integranteHogarId == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "La pregunta corresponde a una persona. Debe indicar integranteHogarId");
    }
    IntegranteHogar integrante =
        integranteHogarRepository
            .findById(integranteHogarId)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No se encontró la vinculación de la persona con el hogar indicada"));
    if (!integrante.getHogar().getId().equals(relevamiento.getHogar().getId())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "El integrante seleccionado no pertenece al hogar del relevamiento");
    }
    if (relevamiento.getIntegranteHogar() != null
        && !relevamiento.getIntegranteHogar().getId().equals(integranteHogarId)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La ficha individual solo admite respuestas de la persona entrevistada en esa ficha");
    }
    return integranteHogarId;
  }

  private void validarValorSegunTipo(Pregunta pregunta, RespuestaGuardarRequest request) {
    int valores = 0;
    if (request.valorTexto() != null) valores++;
    if (request.valorNumero() != null) valores++;
    if (request.valorFecha() != null) valores++;
    if (request.valorBooleano() != null) valores++;
    if (request.opcionUnicaId() != null) valores++;
    if (request.opcionesIds() != null) valores++;
    if (valores != 1) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Debe enviar exactamente un tipo de valor de respuesta");
    }

    switch (pregunta.getTipoRespuesta()) {
      case TEXTO -> {
        if (request.valorTexto() == null || request.valorTexto().isBlank()) {
          throw valorIncompatible();
        }
      }
      case NUMERO -> {
        if (request.valorNumero() == null) throw valorIncompatible();
      }
      case FECHA -> {
        if (request.valorFecha() == null) throw valorIncompatible();
      }
      case BOOLEANO -> {
        if (request.valorBooleano() == null) throw valorIncompatible();
      }
      case SELECCION_UNICA -> {
        if (request.opcionUnicaId() == null) throw valorIncompatible();
        buscarOpcion(request.opcionUnicaId(), pregunta.getId());
      }
      case SELECCION_MULTIPLE -> {
        List<Long> ids = request.opcionesIds();
        if (ids == null || ids.isEmpty()) throw valorIncompatible();
        if (new HashSet<>(ids).size() != ids.size()) {
          throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST, "No se puede seleccionar dos veces la misma opción");
        }
        boolean incluyeRespuestaEspecial = false;
        for (Long id : ids) {
          if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los IDs de las opciones deben ser positivos");
          }
          PreguntaOpcion opcion = buscarOpcion(id, pregunta.getId());
          if ("NO_QUIERE_RESPONDER".equals(opcion.getCodigo())
              || "NO_SE_LE_PREGUNTO".equals(opcion.getCodigo())) {
            incluyeRespuestaEspecial = true;
          }
        }
        if (incluyeRespuestaEspecial && ids.size() > 1) {
          throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST,
              "Las opciones 'No quiere responder' y 'No se le preguntó' deben seleccionarse solas");
        }
      }
    }
  }

  private PreguntaOpcion buscarOpcion(Long opcionId, Long preguntaId) {
    return preguntaOpcionRepository
        .findByIdAndPregunta_Id(opcionId, preguntaId)
        .orElseThrow(() ->
            new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "La opción seleccionada no pertenece a la pregunta indicada"));
  }

  private void aplicarValor(Respuesta respuesta, Pregunta pregunta, RespuestaGuardarRequest request) {
    switch (pregunta.getTipoRespuesta()) {
      case TEXTO -> respuesta.setValorTexto(request.valorTexto().trim());
      case NUMERO -> respuesta.setValorNumero(request.valorNumero());
      case FECHA -> respuesta.setValorFecha(request.valorFecha());
      case BOOLEANO -> respuesta.setValorBooleano(request.valorBooleano());
      case SELECCION_UNICA -> respuesta.setOpcionUnicaId(request.opcionUnicaId());
      case SELECCION_MULTIPLE -> {
        /* Se persiste en respuesta_opcion. */
      }
    }
  }

  private Optional<Respuesta> buscarExistente(Long relevamientoId, Long preguntaId, Long integranteHogarId) {
    if (integranteHogarId == null) {
      return respuestaRepository.findByRelevamientoIdAndPreguntaIdAndIntegranteHogarIdIsNull(
          relevamientoId, preguntaId);
    }
    return respuestaRepository.findByRelevamientoIdAndPreguntaIdAndIntegranteHogarId(
        relevamientoId, preguntaId, integranteHogarId);
  }

  private Respuesta buscarEnLista(List<Respuesta> respuestas, Long preguntaId, Long integranteHogarId) {
    return respuestas.stream()
        .filter(r -> r.getPreguntaId().equals(preguntaId))
        .filter(r -> Objects.equals(r.getIntegranteHogarId(), integranteHogarId))
        .findFirst()
        .orElse(null);
  }

  private boolean estaRespondida(Respuesta respuesta) {
    if (respuesta == null) return false;
    if (respuesta.getValorTexto() != null && !respuesta.getValorTexto().isBlank()) return true;
    if (respuesta.getValorNumero() != null) return true;
    if (respuesta.getValorFecha() != null) return true;
    if (respuesta.getValorBooleano() != null) return true;
    if (respuesta.getOpcionUnicaId() != null) return true;
    return respuestaOpcionRepository.countByRespuestaId(respuesta.getId()) > 0;
  }

  private ResponseStatusException valorIncompatible() {
    return new ResponseStatusException(
        HttpStatus.BAD_REQUEST, "El valor enviado no coincide con el tipo de respuesta de la pregunta");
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

  private void validarBorrador(Relevamiento relevamiento) {
    if (relevamiento.getEstado() != EstadoRelevamiento.BORRADOR) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solo se pueden modificar respuestas de relevamientos en estado BORRADOR");
    }
  }

  private RespuestaResponse convertirAResponse(Respuesta respuesta, Long relevamientoIdContexto) {
    Pregunta pregunta =
        preguntaRepository
            .findById(respuesta.getPreguntaId())
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la pregunta"));
    List<Long> opciones =
        respuestaOpcionRepository.findByRespuestaIdOrderByPreguntaOpcionIdAsc(respuesta.getId()).stream()
            .map(RespuestaOpcion::getPreguntaOpcionId)
            .toList();
    return new RespuestaResponse(
        respuesta.getId(),
        relevamientoIdContexto != null ? relevamientoIdContexto : respuesta.getRelevamientoId(),
        respuesta.getRelevamientoHogarId(),
        pregunta.getId(),
        pregunta.getCodigo(),
        pregunta.getEnunciado(),
        pregunta.getTipoRespuesta(),
        pregunta.getAlcance(),
        respuesta.getIntegranteHogarId(),
        respuesta.getValorTexto(),
        respuesta.getValorNumero(),
        respuesta.getValorFecha(),
        respuesta.getValorBooleano(),
        respuesta.getOpcionUnicaId(),
        opciones,
        respuesta.getObservaciones());
  }

  private String normalizar(String valor) {
    if (valor == null || valor.isBlank()) return null;
    return valor.trim();
  }

}
