package com.salita.cooperativa.backend.jornadas.application;

import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorial;
import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorialSector;
import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.AsignacionTerritorialRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.AsignacionTerritorialSectorRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.CuadrillaRepository;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaCambiarCuadrillaRequest;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaCancelarRequest;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaCrearRequest;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaHistorialCuadrillaResponse;
import com.salita.cooperativa.backend.jornadas.application.dto.JornadaResponse;
import com.salita.cooperativa.backend.jornadas.domain.EstadoJornada;
import com.salita.cooperativa.backend.jornadas.domain.Jornada;
import com.salita.cooperativa.backend.jornadas.domain.JornadaHistorialCuadrilla;
import com.salita.cooperativa.backend.jornadas.domain.JornadaSector;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.jornadas.infrastructure.persistence.JornadaHistorialCuadrillaRepository;
import com.salita.cooperativa.backend.jornadas.infrastructure.persistence.JornadaRepository;
import com.salita.cooperativa.backend.jornadas.infrastructure.persistence.JornadaSectorRepository;
import com.salita.cooperativa.backend.revisitas.application.RevisitaService;
import com.salita.cooperativa.backend.revisitas.application.dto.HogarHabilitadoRevisitaResponse;
import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;
import com.salita.cooperativa.backend.territorio.application.dto.SectorTerritorialRequest;
import com.salita.cooperativa.backend.territorio.application.dto.SectorTerritorialResponse;
import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.domain.TipoSectorTerritorial;
import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.frente.infrastructure.persistence.FrenteRepository;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence.ManzanaRepository;
import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.infrastructure.persistence.VisitaRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class JornadaService {

  private final JornadaRepository jornadaRepository;
  private final JornadaSectorRepository jornadaSectorRepository;
  private final JornadaHistorialCuadrillaRepository historialRepository;
  private final AsignacionTerritorialRepository asignacionRepository;
  private final AsignacionTerritorialSectorRepository asignacionSectorRepository;
  private final CuadrillaRepository cuadrillaRepository;
  private final UsuarioRepository usuarioRepository;
  private final ManzanaRepository manzanaRepository;
  private final FrenteRepository frenteRepository;
  private final VisitaRepository visitaRepository;
  private final AutorizacionService autorizacionService;
  private final RevisitaService revisitaService;

  public JornadaService(
      JornadaRepository jornadaRepository,
      JornadaSectorRepository jornadaSectorRepository,
      JornadaHistorialCuadrillaRepository historialRepository,
      AsignacionTerritorialRepository asignacionRepository,
      AsignacionTerritorialSectorRepository asignacionSectorRepository,
      CuadrillaRepository cuadrillaRepository,
      UsuarioRepository usuarioRepository,
      ManzanaRepository manzanaRepository,
      FrenteRepository frenteRepository,
      VisitaRepository visitaRepository,
      AutorizacionService autorizacionService,
      RevisitaService revisitaService) {
    this.jornadaRepository = jornadaRepository;
    this.jornadaSectorRepository = jornadaSectorRepository;
    this.historialRepository = historialRepository;
    this.asignacionRepository = asignacionRepository;
    this.asignacionSectorRepository = asignacionSectorRepository;
    this.cuadrillaRepository = cuadrillaRepository;
    this.usuarioRepository = usuarioRepository;
    this.manzanaRepository = manzanaRepository;
    this.frenteRepository = frenteRepository;
    this.visitaRepository = visitaRepository;
    this.autorizacionService = autorizacionService;
    this.revisitaService = revisitaService;
  }

  @Transactional(readOnly = true)
  public List<JornadaResponse> listar(
      Long cuadrillaId, TipoJornada tipo, LocalDate fecha, EstadoJornada estado, Long usuarioId) {
    if (cuadrillaId != null && cuadrillaId <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID de la cuadrilla debe ser positivo");
    }

    Long filtroCuadrilla = cuadrillaId;
    if (!autorizacionService.esAdministrador(usuarioId)) {
      Long cuadrillaPropia = autorizacionService.exigirCuadrillaOperativa(usuarioId);
      if (cuadrillaId != null && !cuadrillaId.equals(cuadrillaPropia)) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede consultar jornadas de otra cuadrilla");
      }
      filtroCuadrilla = cuadrillaPropia;
    }

    return jornadaRepository.buscar(filtroCuadrilla, tipo, fecha, estado).stream()
        .map(this::convertirAResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public JornadaResponse obtenerPorId(Long id, Long usuarioId) {
    Jornada jornada = buscarJornada(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioId, jornada.getCuadrillaAsignada().getId());
    return convertirAResponse(jornada);
  }

  @Transactional(readOnly = true)
  public List<HogarHabilitadoRevisitaResponse> listarHogaresHabilitados(Long id, Long usuarioId) {
    return revisitaService.listarHogaresHabilitados(id, usuarioId);
  }

  public JornadaResponse crear(JornadaCrearRequest request, Long usuarioId) {
    AsignacionTerritorial asignacion =
        asignacionRepository
            .findById(request.asignacionTerritorialId())
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la asignación territorial indicada"));

    if (request.fecha().isBefore(asignacion.getFechaDesde())
        || (asignacion.getFechaHasta() != null && request.fecha().isAfter(asignacion.getFechaHasta()))) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La asignación territorial no estaba vigente en la fecha de la jornada");
    }

    Cuadrilla cuadrilla =
        cuadrillaRepository
            .findByIdAndActivaTrue(asignacion.getCuadrilla().getId())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.CONFLICT, "La cuadrilla asignada se encuentra inactiva"));

    autorizacionService.exigirAccesoCuadrilla(usuarioId, cuadrilla.getId());

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .filter(Usuario::isActivo)
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El usuario autenticado no está disponible"));

    Jornada jornada = new Jornada();
    jornada.setTipo(request.tipo());
    jornada.setFecha(request.fecha());
    jornada.setAsignacionTerritorial(asignacion);
    jornada.setCuadrillaAsignada(cuadrilla);
    jornada.setEstado(EstadoJornada.PLANIFICADA);
    jornada.setObservaciones(normalizar(request.observaciones()));
    jornada.setCreadaPor(usuario);

    Jornada guardada = jornadaRepository.saveAndFlush(jornada);

    List<AsignacionTerritorialSector> alcanceAsignado =
        asignacionSectorRepository.findByAsignacionTerritorial_IdOrderByIdAsc(asignacion.getId());
    List<SectorTerritorialRequest> solicitados = request.sectores() == null ? List.of() : request.sectores();

    List<JornadaSector> sectores = construirSectores(guardada, asignacion, alcanceAsignado, solicitados);
    if (!sectores.isEmpty()) {
      jornadaSectorRepository.saveAllAndFlush(sectores);
    }

    registrarCambioCuadrilla(guardada, null, cuadrilla, usuario, "Asignación inicial desde el territorio asignado");

    if (guardada.getTipo() == TipoJornada.REVISITA) {
      revisitaService.exigirHogaresDisponibles(guardada);
    }

    return convertirAResponse(guardada);
  }

  public JornadaResponse iniciar(Long id, Long usuarioId) {
    Jornada jornada = buscarJornada(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioId, jornada.getCuadrillaAsignada().getId());

    if (jornada.getEstado() != EstadoJornada.PLANIFICADA) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solamente se puede iniciar una jornada que esté planificada");
    }

    if (jornada.getTipo() == TipoJornada.REVISITA) {
      revisitaService.exigirHogaresDisponibles(jornada);
      revisitaService.exigirHogaresDisponiblesParaIniciar(jornada);
      revisitaService.exigirFormularioAmpliadoPublicado();
    }

    jornada.setEstado(EstadoJornada.EN_CURSO);
    jornada.setFechaHoraSalida(OffsetDateTime.now());
    jornadaRepository.saveAndFlush(jornada);
    return convertirAResponse(jornada);
  }

  public JornadaResponse finalizar(Long id, Long usuarioId) {
    Jornada jornada = buscarJornada(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioId, jornada.getCuadrillaAsignada().getId());

    if (jornada.getEstado() != EstadoJornada.EN_CURSO) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solamente se puede finalizar una jornada que esté en curso");
    }

    if (visitaRepository.existsByJornada_IdAndEstado(id, EstadoVisita.ABIERTA)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "No se puede finalizar la jornada mientras haya visitas abiertas");
    }

    jornada.setEstado(EstadoJornada.FINALIZADA);
    jornada.setFechaHoraLlegada(OffsetDateTime.now());
    jornadaRepository.saveAndFlush(jornada);
    return convertirAResponse(jornada);
  }

  public JornadaResponse cancelar(Long id, JornadaCancelarRequest request, Long usuarioId) {
    Jornada jornada = buscarJornada(id);
    autorizacionService.exigirAccesoCuadrilla(usuarioId, jornada.getCuadrillaAsignada().getId());

    if (jornada.getEstado() != EstadoJornada.PLANIFICADA) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solamente se puede cancelar una jornada que todavía no comenzó");
    }

    jornada.setEstado(EstadoJornada.CANCELADA);
    jornada.setObservaciones(agregarObservacion(jornada.getObservaciones(), "Cancelación", request.motivo().trim()));
    jornadaRepository.saveAndFlush(jornada);
    return convertirAResponse(jornada);
  }

  public JornadaResponse cambiarCuadrilla(Long id, JornadaCambiarCuadrillaRequest request, Long usuarioId) {
    autorizacionService.exigirAdministrador(usuarioId);

    Jornada jornada = buscarJornada(id);
    if (jornada.getEstado() == EstadoJornada.FINALIZADA || jornada.getEstado() == EstadoJornada.CANCELADA) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede cambiar la cuadrilla de una jornada cerrada");
    }

    if (visitaRepository.existsByJornada_IdAndEstado(id, EstadoVisita.ABIERTA)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Cierre las visitas abiertas antes de cambiar la cuadrilla de la jornada");
    }

    Cuadrilla nueva =
        cuadrillaRepository
            .findByIdAndActivaTrue(request.cuadrillaId())
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una cuadrilla activa con ese ID"));

    Cuadrilla anterior = jornada.getCuadrillaAsignada();
    if (anterior.getId().equals(nueva.getId())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "La jornada ya está asignada a esa cuadrilla");
    }

    Usuario usuario =
        usuarioRepository
            .findById(usuarioId)
            .filter(Usuario::isActivo)
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El usuario autenticado no está disponible"));

    jornada.setCuadrillaAsignada(nueva);
    jornadaRepository.saveAndFlush(jornada);
    registrarCambioCuadrilla(jornada, anterior, nueva, usuario, request.motivo().trim());
    return convertirAResponse(jornada);
  }

  private List<JornadaSector> construirSectores(
      Jornada jornada,
      AsignacionTerritorial asignacion,
      List<AsignacionTerritorialSector> alcanceAsignado,
      List<SectorTerritorialRequest> solicitados) {

    List<SectorTerritorialRequest> alcanceSolicitado = solicitados;
    if (alcanceSolicitado.isEmpty() && !alcanceAsignado.isEmpty()) {
      alcanceSolicitado =
          alcanceAsignado.stream()
              .map(s ->
                  s.getManzana() != null
                      ? new SectorTerritorialRequest(TipoSectorTerritorial.MANZANA, s.getManzana().getId())
                      : new SectorTerritorialRequest(TipoSectorTerritorial.FRENTE, s.getFrente().getId()))
              .toList();
    }

    if (alcanceSolicitado.isEmpty()) {
      // La asignación completa de barrio se representa sin filas de sector.
      return List.of();
    }

    List<JornadaSector> resultado = new ArrayList<>();
    Set<String> claves = new HashSet<>();
    Set<Long> manzanasSeleccionadas = new HashSet<>();
    List<Frente> frentesSeleccionados = new ArrayList<>();

    Long barrioId = asignacion.getBarrio().getId();
    boolean asignacionCompleta = alcanceAsignado.isEmpty();

    for (SectorTerritorialRequest solicitud : alcanceSolicitado) {
      if (solicitud == null || solicitud.tipo() == null || solicitud.id() == null || solicitud.id() <= 0) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada sector debe tener un tipo y un ID válido");
      }

      String clave = solicitud.tipo().name() + ":" + solicitud.id();
      if (!claves.add(clave)) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede repetir un sector en la jornada");
      }

      JornadaSector fila = new JornadaSector();
      fila.setJornada(jornada);

      if (solicitud.tipo() == TipoSectorTerritorial.MANZANA) {
        Manzana manzana =
            manzanaRepository
                .findByIdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrue(solicitud.id())
                .filter(m -> m.getBarrio().getId().equals(barrioId))
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró una manzana activa de ese barrio"));

        if (!asignacionCompleta && !asignacionContieneManzana(alcanceAsignado, manzana.getId())) {
          throw new ResponseStatusException(
              HttpStatus.CONFLICT, "La manzana seleccionada excede el alcance de la cuadrilla asignada");
        }

        fila.setManzana(manzana);
        manzanasSeleccionadas.add(manzana.getId());
      } else if (solicitud.tipo() == TipoSectorTerritorial.FRENTE) {
        Frente frente =
            frenteRepository
                .findByIdAndActivoTrueAndCuadra_ActivoTrueAndCuadra_Manzana_ActivoTrueAndCuadra_Manzana_Barrio_ActivoTrueAndCuadra_Manzana_Cuadricula_ActivoTrue(
                    solicitud.id())
                .filter(f -> f.getCuadra().getManzana().getBarrio().getId().equals(barrioId))
                .orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró un frente activo de ese barrio"));

        if (!asignacionCompleta && !asignacionContieneFrente(alcanceAsignado, frente)) {
          throw new ResponseStatusException(
              HttpStatus.CONFLICT, "El frente seleccionado excede el alcance de la cuadrilla asignada");
        }

        fila.setFrente(frente);
        frentesSeleccionados.add(frente);
      } else {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tipo de sector no es válido");
      }

      resultado.add(fila);
    }

    boolean contieneSolapamientos =
        frentesSeleccionados.stream().anyMatch(f -> manzanasSeleccionadas.contains(f.getCuadra().getManzana().getId()));
    if (contieneSolapamientos) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "No se puede seleccionar una manzana completa y frentes incluidos en esa misma manzana");
    }

    return resultado;
  }

  private boolean asignacionContieneManzana(List<AsignacionTerritorialSector> alcance, Long manzanaId) {
    return alcance.stream().anyMatch(s -> s.getManzana() != null && s.getManzana().getId().equals(manzanaId));
  }

  private boolean asignacionContieneFrente(List<AsignacionTerritorialSector> alcance, Frente frente) {
    Long manzanaId = frente.getCuadra().getManzana().getId();
    return alcance.stream()
        .anyMatch(s ->
            (s.getManzana() != null && s.getManzana().getId().equals(manzanaId))
                || (s.getFrente() != null && s.getFrente().getId().equals(frente.getId())));
  }

  private void registrarCambioCuadrilla(
      Jornada jornada, Cuadrilla anterior, Cuadrilla nueva, Usuario usuario, String motivo) {
    JornadaHistorialCuadrilla historial = new JornadaHistorialCuadrilla();
    historial.setJornada(jornada);
    historial.setCuadrillaAnterior(anterior);
    historial.setCuadrillaNueva(nueva);
    historial.setUsuario(usuario);
    historial.setFechaHora(OffsetDateTime.now());
    historial.setMotivo(motivo);
    historialRepository.save(historial);
  }

  private Jornada buscarJornada(Long id) {
    if (id == null || id <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID de la jornada debe ser positivo");
    }
    return jornadaRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una jornada con ese ID"));
  }

  private JornadaResponse convertirAResponse(Jornada jornada) {
    AsignacionTerritorial asignacion = jornada.getAsignacionTerritorial();
    Barrio barrio = asignacion.getBarrio();
    Cuadrilla cuadrilla = jornada.getCuadrillaAsignada();
    Usuario creador = jornada.getCreadaPor();

    List<JornadaSector> filasSectores = jornadaSectorRepository.findByJornada_IdOrderByIdAsc(jornada.getId());
    List<SectorTerritorialResponse> sectores = filasSectores.stream().map(this::convertirSector).toList();

    List<JornadaHistorialCuadrillaResponse> historial =
        historialRepository.findByJornada_IdOrderByFechaHoraAscIdAsc(jornada.getId()).stream()
            .map(h ->
                new JornadaHistorialCuadrillaResponse(
                    h.getId(),
                    h.getCuadrillaAnterior() == null ? null : h.getCuadrillaAnterior().getId(),
                    h.getCuadrillaAnterior() == null ? null : h.getCuadrillaAnterior().getNombre(),
                    h.getCuadrillaNueva().getId(),
                    h.getCuadrillaNueva().getNombre(),
                    h.getUsuario().getId(),
                    h.getUsuario().getNombreUsuario(),
                    h.getFechaHora(),
                    h.getMotivo()))
            .toList();

    return new JornadaResponse(
        jornada.getId(),
        jornada.getTipo(),
        jornada.getFecha(),
        jornada.getEstado(),
        asignacion.getId(),
        barrio.getId(),
        barrio.getCodigo(),
        barrio.getNombre(),
        cuadrilla.getId(),
        cuadrilla.getCodigo(),
        cuadrilla.getNombre(),
        sectores.isEmpty(),
        sectores,
        jornada.getFechaHoraSalida(),
        jornada.getFechaHoraLlegada(),
        jornada.getObservaciones(),
        creador.getId(),
        creador.getNombreUsuario(),
        historial);
  }

  private SectorTerritorialResponse convertirSector(JornadaSector sector) {
    if (sector.getManzana() != null) {
      Manzana manzana = sector.getManzana();
      return new SectorTerritorialResponse(
          TipoSectorTerritorial.MANZANA, manzana.getId(), "Manzana " + manzana.getNumero());
    }

    Frente frente = sector.getFrente();
    return new SectorTerritorialResponse(
        TipoSectorTerritorial.FRENTE,
        frente.getId(),
        "Frente " + frente.getNumero() + " - Cuadra " + frente.getCuadra().getLado());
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
