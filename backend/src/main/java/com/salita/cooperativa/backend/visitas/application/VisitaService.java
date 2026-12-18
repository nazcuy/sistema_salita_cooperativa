package com.salita.cooperativa.backend.visitas.application;

import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorial;
import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.cuadrillas.domain.Integrante;
import com.salita.cooperativa.backend.cuadrillas.domain.IntegranteCuadrilla;
import com.salita.cooperativa.backend.cuadrillas.domain.RolIntegranteCuadrilla;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.AsignacionTerritorialRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.CuadrillaRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.IntegranteCuadrillaRepository;
import com.salita.cooperativa.backend.jornadas.domain.EstadoJornada;
import com.salita.cooperativa.backend.jornadas.domain.Jornada;
import com.salita.cooperativa.backend.jornadas.domain.JornadaSector;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.jornadas.infrastructure.persistence.JornadaRepository;
import com.salita.cooperativa.backend.jornadas.infrastructure.persistence.JornadaSectorRepository;
import com.salita.cooperativa.backend.revisitas.application.RevisitaService;
import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;
import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.casa.domain.Casa;
import com.salita.cooperativa.backend.territorio.casa.infrastructure.persistence.CasaRepository;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaCancelarRequest;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaCrearRequest;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaFinalizarRequest;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaParticipanteResponse;
import com.salita.cooperativa.backend.visitas.application.dto.VisitaResponse;
import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.FuncionVisita;
import com.salita.cooperativa.backend.visitas.domain.ResultadoVisita;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import com.salita.cooperativa.backend.visitas.domain.VisitaParticipante;
import com.salita.cooperativa.backend.visitas.infrastructure.persistence.VisitaParticipanteRepository;
import com.salita.cooperativa.backend.visitas.infrastructure.persistence.VisitaRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class VisitaService {

  private final VisitaRepository visitaRepository;
  private final VisitaParticipanteRepository participanteRepository;
  private final CuadrillaRepository cuadrillaRepository;
  private final IntegranteCuadrillaRepository integranteCuadrillaRepository;
  private final AsignacionTerritorialRepository asignacionTerritorialRepository;
  private final CasaRepository casaRepository;
  private final UsuarioRepository usuarioRepository;
  private final JornadaRepository jornadaRepository;
  private final JornadaSectorRepository jornadaSectorRepository;
  private final AutorizacionService autorizacionService;
  private final RevisitaService revisitaService;

  public VisitaService(
      VisitaRepository visitaRepository,
      VisitaParticipanteRepository participanteRepository,
      CuadrillaRepository cuadrillaRepository,
      IntegranteCuadrillaRepository integranteCuadrillaRepository,
      AsignacionTerritorialRepository asignacionTerritorialRepository,
      CasaRepository casaRepository,
      UsuarioRepository usuarioRepository,
      JornadaRepository jornadaRepository,
      JornadaSectorRepository jornadaSectorRepository,
      AutorizacionService autorizacionService,
      RevisitaService revisitaService) {
    this.visitaRepository = visitaRepository;
    this.participanteRepository = participanteRepository;
    this.cuadrillaRepository = cuadrillaRepository;
    this.integranteCuadrillaRepository = integranteCuadrillaRepository;
    this.asignacionTerritorialRepository = asignacionTerritorialRepository;
    this.casaRepository = casaRepository;
    this.usuarioRepository = usuarioRepository;
    this.jornadaRepository = jornadaRepository;
    this.jornadaSectorRepository = jornadaSectorRepository;
    this.autorizacionService = autorizacionService;
    this.revisitaService = revisitaService;
  }

  @Transactional(readOnly = true)
  public List<VisitaResponse> listar(
      Long cuadrillaId, Long casaId, EstadoVisita estado, Long jornadaId, Long usuarioActorId) {
    validarFiltroPositivo(cuadrillaId, "El ID de la cuadrilla");
    validarFiltroPositivo(casaId, "El ID de la casa");
    validarFiltroPositivo(jornadaId, "El ID de la jornada");

    Long cuadrillaFiltro = cuadrillaId;
    if (!autorizacionService.esAdministrador(usuarioActorId)) {
      Long cuadrillaPropia = autorizacionService.exigirCuadrillaOperativa(usuarioActorId);
      if (cuadrillaId != null && !cuadrillaId.equals(cuadrillaPropia)) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede consultar visitas de otra cuadrilla");
      }
      cuadrillaFiltro = cuadrillaPropia;
    }

    List<Visita> visitas = visitaRepository.buscar(cuadrillaFiltro, casaId, estado, jornadaId);
    if (visitas.isEmpty()) return List.of();

    List<Long> visitaIds = visitas.stream().map(Visita::getId).toList();
    List<VisitaParticipante> registros = participanteRepository.findByVisitaIdInOrderByVisitaIdAscIdAsc(visitaIds);

    Map<Long, List<VisitaParticipante>> porVisita =
        registros.stream()
            .collect(
                Collectors.groupingBy(
                    VisitaParticipante::getVisitaId, java.util.LinkedHashMap::new, Collectors.toList()));

    Map<Long, IntegranteCuadrilla> membresias = cargarMembresias(registros, visitas);

    return visitas.stream()
        .map(v -> convertirAResponse(v, porVisita.getOrDefault(v.getId(), List.of()), membresias))
        .toList();
  }

  @Transactional(readOnly = true)
  public VisitaResponse obtenerPorId(Long id, Long usuarioActorId) {
    Visita visita = buscarVisita(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, visita.getCuadrilla().getId());
    List<VisitaParticipante> registros = participanteRepository.findByVisitaIdOrderByIdAsc(id);
    Map<Long, IntegranteCuadrilla> membresias = cargarMembresias(registros, List.of(visita));
    return convertirAResponse(visita, registros, membresias);
  }

  public VisitaResponse crear(Long cuadrillaId, VisitaCrearRequest request, Long usuarioActorId) {
    return crearInterno(cuadrillaId, request, null, usuarioActorId);
  }

  public VisitaResponse crearEnJornada(Long jornadaId, VisitaCrearRequest request, Long usuarioActorId) {
    Jornada jornada =
        jornadaRepository
            .findById(jornadaId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una jornada con ese ID"));

    if (jornada.getEstado() != EstadoJornada.EN_CURSO) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solamente se pueden registrar visitas en una jornada que esté en curso");
    }

    Long cuadrillaId = jornada.getCuadrillaAsignada().getId();
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, cuadrillaId);
    return crearInterno(cuadrillaId, request, jornada, usuarioActorId);
  }

  private VisitaResponse crearInterno(
      Long cuadrillaId, VisitaCrearRequest request, Jornada jornada, Long usuarioActorId) {
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, cuadrillaId);

    Cuadrilla cuadrilla =
        cuadrillaRepository
            .findByIdAndActivaTrue(cuadrillaId)
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una cuadrilla activa con ese ID"));

    Casa casa =
        casaRepository
            .buscarActivaPorId(request.casaId())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una casa activa con ese ID"));

    Barrio barrioCasa = casa.getFrente().getCuadra().getManzana().getBarrio();

    if (jornada == null) {
      AsignacionTerritorial asignacion =
          asignacionTerritorialRepository
              .findByCuadrilla_IdAndBarrio_IdAndFechaHastaIsNull(cuadrillaId, barrioCasa.getId())
              .orElseThrow(() ->
                  new ResponseStatusException(
                      HttpStatus.CONFLICT,
                      "La cuadrilla no tiene una asignación territorial vigente en el barrio de la casa"));

      if (asignacion.getFechaDesde().isAfter(LocalDate.now())) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "La asignación territorial de la cuadrilla todavía no comenzó");
      }
    } else {
      if (!jornada.getCuadrillaAsignada().getId().equals(cuadrillaId)) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT, "La cuadrilla ejecutora no coincide con la asignada a la jornada");
      }
      validarCasaEnJornada(jornada, casa, barrioCasa);
    }

    if (visitaRepository.existsByCasa_IdAndEstado(casa.getId(), EstadoVisita.ABIERTA)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La casa ya tiene una visita abierta que debe finalizarse antes de otro intento");
    }

    if (jornada != null && jornada.getTipo() == TipoJornada.REVISITA) {
      revisitaService.exigirCasaHabilitada(jornada, casa.getId());
    } else {
      boolean yaContactadaORechazada =
          visitaRepository.existsByCasa_IdAndResultadoIn(
              casa.getId(), List.of(ResultadoVisita.CONTACTO, ResultadoVisita.RECHAZADA));
      if (yaContactadaORechazada) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "La casa ya tuvo un contacto positivo o un rechazo y no corresponde incluirla en otro relevamiento inicial");
      }
    }

    Usuario usuarioActor =
        usuarioRepository
            .findById(usuarioActorId)
            .filter(Usuario::isActivo)
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El usuario autenticado no está disponible"));

    List<IntegranteCuadrilla> vigentes =
        integranteCuadrillaRepository.findByCuadrilla_IdAndFechaHastaIsNullOrderByPosicionAsc(cuadrillaId);

    if (vigentes.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuadrilla no tiene integrantes asignados actualmente");
    }

    Map<Long, IntegranteCuadrilla> porId =
        vigentes.stream().collect(Collectors.toMap(IntegranteCuadrilla::getId, Function.identity()));

    List<IntegranteCuadrilla> responsables =
        vigentes.stream().filter(m -> m.getRol() == RolIntegranteCuadrilla.RESPONSABLE).toList();

    if (responsables.size() != 1) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La cuadrilla debe tener exactamente un responsable vigente para registrar visitas");
    }

    IntegranteCuadrilla responsableHabitual = responsables.get(0);
    validarIntegranteVigente(responsableHabitual);

    List<Long> ids = request.integrantesCuadrillaIds();
    if (new HashSet<>(ids).size() != ids.size()) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "No se puede repetir un integrante en la lista de participantes");
    }

    List<IntegranteCuadrilla> participantes = new ArrayList<>();
    for (Long id : ids) {
      IntegranteCuadrilla membresia = porId.get(id);
      if (membresia == null) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "El integrante de cuadrilla " + id + " no pertenece actualmente a esta cuadrilla");
      }
      validarIntegranteVigente(membresia);
      participantes.add(membresia);
    }

    Long responsableId =
        request.responsableOperativoIntegranteCuadrillaId() != null
            ? request.responsableOperativoIntegranteCuadrillaId()
            : responsableHabitual.getId();

    IntegranteCuadrilla responsableOperativo = porId.get(responsableId);
    if (responsableOperativo == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El responsable operativo debe ser integrante vigente de la cuadrilla");
    }
    validarIntegranteVigente(responsableOperativo);

    if (!ids.contains(responsableId)) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El responsable operativo debe figurar entre los participantes presentes");
    }

    boolean delegacion = !responsableId.equals(responsableHabitual.getId());
    String motivo = normalizar(request.motivoDelegacion());

    if (delegacion && motivo == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Debe indicar el motivo cuando el responsable habitual es reemplazado");
    }
    if (!delegacion && motivo != null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "No corresponde informar un motivo de delegación cuando está presente el responsable habitual");
    }

    Visita visita = new Visita();
    visita.setCuadrilla(cuadrilla);
    visita.setCasa(casa);
    visita.setJornada(jornada);
    visita.setFechaHoraInicio(OffsetDateTime.now());
    visita.setEstado(EstadoVisita.ABIERTA);
    visita.setRegistradaPor(usuarioActor);
    visita.setResponsableOperativoIntegranteCuadrillaId(responsableId);
    visita.setMotivoDelegacion(motivo);
    visita.setObservaciones(normalizar(request.observaciones()));

    Visita guardada = visitaRepository.saveAndFlush(visita);

    List<VisitaParticipante> filas = new ArrayList<>();
    for (IntegranteCuadrilla participante : participantes) {
      VisitaParticipante fila = new VisitaParticipante();
      fila.setVisitaId(guardada.getId());
      fila.setCuadrillaId(cuadrillaId);
      fila.setIntegranteCuadrillaId(participante.getId());
      fila.setFuncionEnVisita(
          participante.getId().equals(responsableId) ? FuncionVisita.RESPONSABLE : FuncionVisita.ACOMPANANTE);
      filas.add(fila);
    }

    participanteRepository.saveAll(filas);
    participanteRepository.flush();

    return obtenerPorId(guardada.getId(), usuarioActorId);
  }

  public VisitaResponse finalizar(Long id, VisitaFinalizarRequest request, Long usuarioActorId) {
    Visita visita = buscarVisita(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, visita.getCuadrilla().getId());
    validarAbierta(visita);

    if (request.resultado() == ResultadoVisita.OTRO && normalizar(request.observaciones()) == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe explicar el resultado cuando selecciona OTRO");
    }

    if (visita.getJornada() != null
        && visita.getJornada().getTipo() == TipoJornada.RELEVAMIENTO
        && request.resultado() != ResultadoVisita.CONTACTO
        && request.resultado() != ResultadoVisita.SIN_RESPUESTA
        && request.resultado() != ResultadoVisita.RECHAZADA) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "En un relevamiento inicial los resultados permitidos son CONTACTO (positiva), SIN_RESPUESTA (ausente) o RECHAZADA (rechazo)");
    }

    visita.setResultado(request.resultado());
    visita.setFechaHoraFin(OffsetDateTime.now());
    visita.setEstado(EstadoVisita.FINALIZADA);

    String observacion = normalizar(request.observaciones());
    if (observacion != null) {
      visita.setObservaciones(agregarObservacion(visita.getObservaciones(), "Cierre", observacion));
    }

    visitaRepository.saveAndFlush(visita);
    return obtenerPorId(id, usuarioActorId);
  }

  public VisitaResponse cancelar(Long id, VisitaCancelarRequest request, Long usuarioActorId) {
    Visita visita = buscarVisita(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioActorId, visita.getCuadrilla().getId());
    validarAbierta(visita);

    visita.setFechaHoraFin(OffsetDateTime.now());
    visita.setEstado(EstadoVisita.CANCELADA);
    visita.setObservaciones(agregarObservacion(visita.getObservaciones(), "Cancelación", request.motivo().trim()));

    visitaRepository.saveAndFlush(visita);
    return obtenerPorId(id, usuarioActorId);
  }

  private void validarCasaEnJornada(Jornada jornada, Casa casa, Barrio barrioCasa) {
    Barrio barrioJornada = jornada.getAsignacionTerritorial().getBarrio();
    if (!barrioJornada.getId().equals(barrioCasa.getId())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La casa seleccionada no pertenece al barrio asignado a esta jornada");
    }

    List<JornadaSector> sectores = jornadaSectorRepository.findByJornada_IdOrderByIdAsc(jornada.getId());
    if (sectores.isEmpty()) {
      return;
    }

    Long manzanaId = casa.getFrente().getCuadra().getManzana().getId();
    Long frenteId = casa.getFrente().getId();

    boolean incluida =
        sectores.stream()
            .anyMatch(sector ->
                (sector.getManzana() != null && sector.getManzana().getId().equals(manzanaId))
                    || (sector.getFrente() != null && sector.getFrente().getId().equals(frenteId)));

    if (!incluida) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La casa seleccionada está fuera del sector asignado a esta jornada");
    }
  }

  private Visita buscarVisita(Long id) {
    if (id == null || id <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID de la visita debe ser positivo");
    }
    return visitaRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una visita con ese ID"));
  }

  private void validarAbierta(Visita visita) {
    if (visita.getEstado() != EstadoVisita.ABIERTA) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solamente se puede finalizar o cancelar una visita que esté abierta");
    }
  }

  private void validarIntegranteVigente(IntegranteCuadrilla membresia) {
    if (membresia.getFechaDesde().isAfter(LocalDate.now())) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La asignación del integrante a la cuadrilla todavía no comenzó");
    }
    Integrante integrante = membresia.getIntegrante();
    if (!integrante.isActivo() || !integrante.getUsuario().isActivo()) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Todos los participantes deben tener su integrante y usuario activos");
    }
  }

  private void validarFiltroPositivo(Long id, String nombre) {
    if (id != null && id <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, nombre + " debe ser positivo");
    }
  }

  private Map<Long, IntegranteCuadrilla> cargarMembresias(
      List<VisitaParticipante> registros, Collection<Visita> visitas) {
    Set<Long> ids =
        registros.stream()
            .map(VisitaParticipante::getIntegranteCuadrillaId)
            .collect(Collectors.toCollection(LinkedHashSet::new));

    visitas.stream()
        .map(Visita::getResponsableOperativoIntegranteCuadrillaId)
        .filter(id -> id != null)
        .forEach(ids::add);

    if (ids.isEmpty()) return Map.of();

    Map<Long, IntegranteCuadrilla> resultado = new HashMap<>();
    integranteCuadrillaRepository.findAllById(ids).forEach(m -> resultado.put(m.getId(), m));
    return resultado;
  }

  private VisitaResponse convertirAResponse(
      Visita visita, List<VisitaParticipante> registros, Map<Long, IntegranteCuadrilla> membresias) {
    Casa casa = visita.getCasa();
    Barrio barrio = casa.getFrente().getCuadra().getManzana().getBarrio();

    IntegranteCuadrilla responsable = membresias.get(visita.getResponsableOperativoIntegranteCuadrillaId());

    List<VisitaParticipanteResponse> participantes =
        registros.stream()
            .map(registro -> {
              IntegranteCuadrilla membresia = membresias.get(registro.getIntegranteCuadrillaId());
              if (membresia == null) {
                throw new IllegalStateException("No se pudo recuperar la membresía histórica de un participante");
              }
              Integrante integrante = membresia.getIntegrante();
              Usuario usuario = integrante.getUsuario();

              return new VisitaParticipanteResponse(
                  registro.getId(),
                  membresia.getId(),
                  integrante.getId(),
                  usuario.getNombreUsuario(),
                  integrante.getNombres(),
                  integrante.getApellidos(),
                  membresia.getRol(),
                  registro.getFuncionEnVisita());
            })
            .toList();

    Long responsableIntegranteId = null;
    String nombreResponsable = null;
    if (responsable != null) {
      Integrante integrante = responsable.getIntegrante();
      responsableIntegranteId = integrante.getId();
      nombreResponsable = (integrante.getNombres() + " " + integrante.getApellidos()).trim();
    }

    Usuario registradaPor = visita.getRegistradaPor();
    Cuadrilla cuadrilla = visita.getCuadrilla();

    return new VisitaResponse(
        visita.getId(),
        visita.getJornada() == null ? null : visita.getJornada().getId(),
        cuadrilla.getId(),
        cuadrilla.getCodigo(),
        cuadrilla.getNombre(),
        barrio.getId(),
        barrio.getCodigo(),
        barrio.getNombre(),
        casa.getId(),
        casa.getNumeroEnFrente(),
        casa.getAlturaDomiciliaria(),
        casa.getDetalleDomicilio(),
        visita.getFechaHoraInicio(),
        visita.getFechaHoraFin(),
        visita.getResultado(),
        visita.getEstado(),
        visita.getObservaciones(),
        registradaPor.getId(),
        registradaPor.getNombreUsuario(),
        visita.getResponsableOperativoIntegranteCuadrillaId(),
        responsableIntegranteId,
        nombreResponsable,
        visita.getMotivoDelegacion(),
        participantes);
  }

  private String normalizar(String valor) {
    return valor == null || valor.isBlank() ? null : valor.trim();
  }

  private String agregarObservacion(String existentes, String etiqueta, String nueva) {
    String linea = etiqueta + ": " + nueva;
    if (existentes == null || existentes.isBlank()) return linea;
    return existentes.trim() + System.lineSeparator() + linea;
  }
}
