package com.salita.cooperativa.backend.revisitas.application;

import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;
import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioVersionRepository;
import com.salita.cooperativa.backend.jornadas.domain.Jornada;
import com.salita.cooperativa.backend.jornadas.domain.JornadaSector;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import com.salita.cooperativa.backend.jornadas.infrastructure.persistence.JornadaRepository;
import com.salita.cooperativa.backend.jornadas.infrastructure.persistence.JornadaSectorRepository;
import com.salita.cooperativa.backend.relevamientos.domain.ConsentimientoRevisita;
import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.Relevamiento;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoRepository;
import com.salita.cooperativa.backend.revisitas.application.dto.HogarHabilitadoRevisitaResponse;
import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import com.salita.cooperativa.backend.territorio.casa.domain.Casa;
import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.ResultadoVisita;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import com.salita.cooperativa.backend.visitas.infrastructure.persistence.VisitaRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class RevisitaService {

  private final JornadaRepository jornadaRepository;
  private final JornadaSectorRepository jornadaSectorRepository;
  private final RelevamientoRepository relevamientoRepository;
  private final FormularioVersionRepository formularioVersionRepository;
  private final VisitaRepository visitaRepository;
  private final AutorizacionService autorizacionService;

  public RevisitaService(
      JornadaRepository jornadaRepository,
      JornadaSectorRepository jornadaSectorRepository,
      RelevamientoRepository relevamientoRepository,
      FormularioVersionRepository formularioVersionRepository,
      VisitaRepository visitaRepository,
      AutorizacionService autorizacionService) {
    this.jornadaRepository = jornadaRepository;
    this.jornadaSectorRepository = jornadaSectorRepository;
    this.relevamientoRepository = relevamientoRepository;
    this.formularioVersionRepository = formularioVersionRepository;
    this.visitaRepository = visitaRepository;
    this.autorizacionService = autorizacionService;
  }

  public List<HogarHabilitadoRevisitaResponse> listarHogaresHabilitados(Long jornadaId, Long usuarioId) {
    Jornada jornada = buscarJornada(jornadaId);
    autorizacionService.exigirAccesoCuadrilla(usuarioId, jornada.getCuadrillaAsignada().getId());
    exigirJornadaRevisita(jornada);
    return listarHogaresHabilitados(jornada);
  }

  public boolean existeHogarHabilitadoEnCasa(Jornada jornada, Long casaId) {
    return listarHogaresHabilitados(jornada).stream().anyMatch(h -> h.casaId().equals(casaId));
  }

  public void exigirCasaHabilitada(Jornada jornada, Long casaId) {
    if (!existeHogarHabilitadoEnCasa(jornada, casaId)) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "La casa no tiene personas con ficha inicial VALIDADA y consentimiento ACEPTA dentro del sector de esta revisita");
    }
  }

  public void exigirHogaresDisponibles(Jornada jornada) {
    if (listarHogaresHabilitados(jornada).isEmpty()) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "No se puede crear una jornada de REVISITA sin personas con ficha inicial VALIDADA y consentimiento ACEPTA en el sector asignado");
    }
  }

  public void exigirHogaresDisponiblesParaIniciar(Jornada jornada) {
    boolean hayHogarOperativo =
        listarHogaresHabilitados(jornada).stream().anyMatch(hogar -> hogar.visitaAbiertaId() == null);
    if (!hayHogarOperativo) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "No se puede iniciar la revisita: todos los hogares habilitados tienen una visita abierta. Finalice o cancele esa visita antes de iniciar la jornada");
    }
  }

  public void exigirRelevamientoInicialHabilitado(Jornada jornada, Relevamiento relevamientoInicial) {
    boolean habilitado =
        listarHogaresHabilitados(jornada).stream()
            .anyMatch(hogar -> hogar.relevamientoInicialId().equals(relevamientoInicial.getId()));
    if (!habilitado) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "La ficha inicial indicada ya no es la habilitada para revisita o no pertenece al sector asignado a esta jornada");
    }
  }

  public void exigirFormularioAmpliadoPublicado() {
    if (formularioVersionRepository
        .buscarPublicadasDeFormulariosActivos(EstadoVersionFormulario.PUBLICADA, TipoFormulario.AMPLIADO)
        .isEmpty()) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT,
          "Antes de iniciar una jornada de REVISITA debe existir al menos un formulario AMPLIADO publicado y activo");
    }
  }

  private List<HogarHabilitadoRevisitaResponse> listarHogaresHabilitados(Jornada jornada) {
    List<Relevamiento> candidatos =
        relevamientoRepository.buscarInicialesHabilitadosParaRevisita(
            jornada.getAsignacionTerritorial().getBarrio().getId(),
            TipoFormulario.INICIAL,
            EstadoRelevamiento.VALIDADO,
            ConsentimientoRevisita.ACEPTA,
            EstadoVisita.FINALIZADA,
            ResultadoVisita.CONTACTO);

    List<JornadaSector> sectores = jornadaSectorRepository.findByJornada_IdOrderByIdAsc(jornada.getId());
    List<HogarHabilitadoRevisitaResponse> resultado = new ArrayList<>();
    for (Relevamiento inicial : candidatos) {
      if (!perteneceAlAlcance(inicial.getCasa(), sectores)) {
        continue;
      }
      Casa casa = inicial.getCasa();
      Visita visitaAbierta =
          visitaRepository
              .findFirstByCasa_IdAndEstadoOrderByFechaHoraInicioDescIdDesc(casa.getId(), EstadoVisita.ABIERTA)
              .orElse(null);
      var frente = casa.getFrente();
      var cuadra = frente.getCuadra();
      var manzana = cuadra.getManzana();
      var barrio = manzana.getBarrio();
      var integrante = inicial.getIntegranteHogar();
      var persona = integrante.getPersona();

      resultado.add(
          new HogarHabilitadoRevisitaResponse(
              inicial.getId(),
              integrante.getId(),
              persona.getId(),
              persona.getNombres(),
              persona.getApellidos(),
              inicial.getVisita().getId(),
              inicial.getFormularioVersion().getId(),
              inicial.getHogar().getId(),
              inicial.getHogar().getCodigo(),
              casa.getId(),
              casa.getNumeroEnFrente(),
              casa.getAlturaDomiciliaria(),
              frente.getId(),
              frente.getNumero(),
              cuadra.getId(),
              cuadra.getLado(),
              manzana.getId(),
              manzana.getNumero(),
              barrio.getId(),
              barrio.getNombre(),
              inicial.getFechaRevision(),
              inicial.getFechaHoraConsentimientoRevisita(),
              visitaAbierta != null ? visitaAbierta.getId() : null));
    }

    return List.copyOf(resultado);
  }

  private boolean perteneceAlAlcance(Casa casa, List<JornadaSector> sectores) {
    if (sectores.isEmpty()) {
      return true;
    }
    Long manzanaId = casa.getFrente().getCuadra().getManzana().getId();
    Long frenteId = casa.getFrente().getId();
    return sectores.stream()
        .anyMatch(sector ->
            (sector.getManzana() != null && sector.getManzana().getId().equals(manzanaId))
                || (sector.getFrente() != null && sector.getFrente().getId().equals(frenteId)));
  }

  private void exigirJornadaRevisita(Jornada jornada) {
    if (jornada.getTipo() != TipoJornada.REVISITA) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La lista de hogares habilitados solamente corresponde a jornadas REVISITA");
    }
  }

  private Jornada buscarJornada(Long id) {
    if (id == null || id <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID de la jornada debe ser positivo");
    }
    return jornadaRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una jornada con ese ID"));
  }
}
