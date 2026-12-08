package com.salita.cooperativa.backend.cuadrillas.application;

import com.salita.cooperativa.backend.cuadrillas.application.dto.AsignacionTerritorialRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.AsignacionTerritorialResponse;
import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorial;
import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorialSector;
import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.AsignacionTerritorialRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.AsignacionTerritorialSectorRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.CuadrillaRepository;
import com.salita.cooperativa.backend.territorio.application.dto.SectorTerritorialRequest;
import com.salita.cooperativa.backend.territorio.application.dto.SectorTerritorialResponse;
import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;
import com.salita.cooperativa.backend.territorio.domain.TipoSectorTerritorial;
import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.frente.infrastructure.persistence.FrenteRepository;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence.ManzanaRepository;
import java.time.LocalDate;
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
public class AsignacionTerritorialService {

  private final AsignacionTerritorialRepository asignacionRepository;
  private final AsignacionTerritorialSectorRepository sectorRepository;
  private final CuadrillaRepository cuadrillaRepository;
  private final BarrioRepository barrioRepository;
  private final ManzanaRepository manzanaRepository;
  private final FrenteRepository frenteRepository;

  public AsignacionTerritorialService(
      AsignacionTerritorialRepository asignacionRepository,
      AsignacionTerritorialSectorRepository sectorRepository,
      CuadrillaRepository cuadrillaRepository,
      BarrioRepository barrioRepository,
      ManzanaRepository manzanaRepository,
      FrenteRepository frenteRepository) {
    this.asignacionRepository = asignacionRepository;
    this.sectorRepository = sectorRepository;
    this.cuadrillaRepository = cuadrillaRepository;
    this.barrioRepository = barrioRepository;
    this.manzanaRepository = manzanaRepository;
    this.frenteRepository = frenteRepository;
  }

  @Transactional(readOnly = true)
  public List<AsignacionTerritorialResponse> listar(Long cuadrillaId, boolean soloVigentes) {
    buscarCuadrillaActiva(cuadrillaId);

    List<AsignacionTerritorial> asignaciones =
        soloVigentes
            ? asignacionRepository.findByCuadrilla_IdAndFechaHastaIsNullOrderByFechaDesdeDesc(cuadrillaId)
            : asignacionRepository.findByCuadrilla_IdOrderByFechaDesdeDesc(cuadrillaId);

    return asignaciones.stream().map(this::convertirAResponse).toList();
  }

  public AsignacionTerritorialResponse asignar(Long cuadrillaId, AsignacionTerritorialRequest request) {
    Cuadrilla cuadrilla = buscarCuadrillaActiva(cuadrillaId);

    Barrio barrio =
        barrioRepository
            .findById(request.barrioId())
            .filter(Barrio::isActivo)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró un barrio activo con ese ID"));

    if (asignacionRepository
        .findByCuadrilla_IdAndBarrio_IdAndFechaHastaIsNull(cuadrillaId, barrio.getId())
        .isPresent()) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La cuadrilla ya tiene una asignación vigente en ese barrio");
    }

    LocalDate fechaDesde = request.fechaDesde() != null ? request.fechaDesde() : LocalDate.now();

    if (request.observaciones() != null && request.observaciones().length() > 2000) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Las observaciones no pueden superar los 2000 caracteres");
    }

    AsignacionTerritorial asignacion = new AsignacionTerritorial();
    asignacion.setCuadrilla(cuadrilla);
    asignacion.setBarrio(barrio);
    asignacion.setTipo(request.tipo());
    asignacion.setFechaDesde(fechaDesde);
    asignacion.setObservaciones(normalizarOpcional(request.observaciones()));

    List<AsignacionTerritorialSector> sectores = construirSectores(asignacion, barrio.getId(), request.sectores());
    validarSinSolapamiento(barrio.getId(), fechaDesde, sectores);

    AsignacionTerritorial guardada = asignacionRepository.saveAndFlush(asignacion);
    sectores.forEach(sector -> sector.setAsignacionTerritorial(guardada));
    if (!sectores.isEmpty()) {
      sectorRepository.saveAllAndFlush(sectores);
    }

    return convertirAResponse(guardada);
  }

  public AsignacionTerritorialResponse finalizar(Long cuadrillaId, Long asignacionId) {
    buscarCuadrillaActiva(cuadrillaId);

    AsignacionTerritorial asignacion =
        asignacionRepository
            .findByIdAndCuadrilla_IdAndFechaHastaIsNull(asignacionId, cuadrillaId)
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una asignación territorial vigente"));

    LocalDate hoy = LocalDate.now();
    if (asignacion.getFechaDesde().isAfter(hoy)) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "No se puede finalizar una asignación que todavía no comenzó");
    }

    asignacion.setFechaHasta(hoy);
    return convertirAResponse(asignacionRepository.saveAndFlush(asignacion));
  }

  private List<AsignacionTerritorialSector> construirSectores(
      AsignacionTerritorial asignacion, Long barrioId, List<SectorTerritorialRequest> solicitudes) {
    if (solicitudes == null || solicitudes.isEmpty()) {
      return List.of();
    }

    List<AsignacionTerritorialSector> resultado = new ArrayList<>();
    Set<String> claves = new HashSet<>();
    Set<Long> manzanasSeleccionadas = new HashSet<>();
    List<Frente> frentesSeleccionados = new ArrayList<>();

    for (SectorTerritorialRequest solicitud : solicitudes) {
      if (solicitud == null || solicitud.tipo() == null || solicitud.id() == null || solicitud.id() <= 0) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada sector debe tener un tipo y un ID válido");
      }

      String clave = solicitud.tipo().name() + ":" + solicitud.id();
      if (!claves.add(clave)) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se puede repetir un sector en la asignación");
      }

      AsignacionTerritorialSector fila = new AsignacionTerritorialSector();
      fila.setAsignacionTerritorial(asignacion);

      if (solicitud.tipo() == TipoSectorTerritorial.MANZANA) {
        Manzana manzana =
            manzanaRepository
                .findByIdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrue(solicitud.id())
                .filter(m -> m.getBarrio().getId().equals(barrioId))
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró una manzana activa de ese barrio"));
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
          "No se puede asignar una manzana completa y también frentes incluidos en esa misma manzana");
    }

    return resultado;
  }

  private void validarSinSolapamiento(
      Long barrioId, LocalDate nuevaFechaDesde, List<AsignacionTerritorialSector> sectoresNuevos) {
    List<AsignacionTerritorial> asignaciones = asignacionRepository.findByBarrio_IdOrderByFechaDesdeDesc(barrioId);

    for (AsignacionTerritorial existente : asignaciones) {
      if (existente.getFechaHasta() != null && existente.getFechaHasta().isBefore(nuevaFechaDesde)) {
        continue;
      }

      List<AsignacionTerritorialSector> sectoresExistentes =
          sectorRepository.findByAsignacionTerritorial_IdOrderByIdAsc(existente.getId());

      if (sectoresNuevos.isEmpty() || sectoresExistentes.isEmpty()) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "El territorio completo del barrio ya tiene una asignación vigente a la cuadrilla "
                + existente.getCuadrilla().getNombre());
      }

      for (AsignacionTerritorialSector nuevo : sectoresNuevos) {
        for (AsignacionTerritorialSector actual : sectoresExistentes) {
          if (seSolapan(nuevo, actual)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El sector seleccionado ya está asignado a la cuadrilla " + existente.getCuadrilla().getNombre());
          }
        }
      }
    }
  }

  private boolean seSolapan(AsignacionTerritorialSector primero, AsignacionTerritorialSector segundo) {
    if (primero.getManzana() != null) {
      Long manzanaPrimera = primero.getManzana().getId();

      if (segundo.getManzana() != null) {
        return manzanaPrimera.equals(segundo.getManzana().getId());
      }

      return manzanaPrimera.equals(segundo.getFrente().getCuadra().getManzana().getId());
    }

    Long frentePrimero = primero.getFrente().getId();
    Long manzanaPrimera = primero.getFrente().getCuadra().getManzana().getId();

    if (segundo.getManzana() != null) {
      return manzanaPrimera.equals(segundo.getManzana().getId());
    }

    return frentePrimero.equals(segundo.getFrente().getId());
  }

  private Cuadrilla buscarCuadrillaActiva(Long id) {
    return cuadrillaRepository
        .findByIdAndActivaTrue(id)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró una cuadrilla activa con ese ID"));
  }

  private AsignacionTerritorialResponse convertirAResponse(AsignacionTerritorial asignacion) {
    Cuadrilla cuadrilla = asignacion.getCuadrilla();
    Barrio barrio = asignacion.getBarrio();

    List<AsignacionTerritorialSector> filas =
        sectorRepository.findByAsignacionTerritorial_IdOrderByIdAsc(asignacion.getId());
    List<SectorTerritorialResponse> sectores = filas.stream().map(this::convertirSector).toList();

    return new AsignacionTerritorialResponse(
        asignacion.getId(),
        cuadrilla.getId(),
        cuadrilla.getCodigo(),
        cuadrilla.getNombre(),
        barrio.getId(),
        barrio.getCodigo(),
        barrio.getNombre(),
        asignacion.getTipo(),
        asignacion.getFechaDesde(),
        asignacion.getFechaHasta(),
        asignacion.getObservaciones(),
        asignacion.isVigente(),
        sectores.isEmpty(),
        sectores);
  }

  private SectorTerritorialResponse convertirSector(AsignacionTerritorialSector sector) {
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

  private String normalizarOpcional(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    return valor.trim();
  }
}
