package com.salita.cooperativa.backend.cuadrillas.application;

import com.salita.cooperativa.backend.cuadrillas.application.dto.AsignacionTerritorialRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.AsignacionTerritorialResponse;
import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorial;
import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.AsignacionTerritorialRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.CuadrillaRepository;
import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AsignacionTerritorialService {

    private final AsignacionTerritorialRepository asignacionRepository;
    private final CuadrillaRepository cuadrillaRepository;
    private final BarrioRepository barrioRepository;

    public AsignacionTerritorialService(
            AsignacionTerritorialRepository asignacionRepository,
            CuadrillaRepository cuadrillaRepository,
            BarrioRepository barrioRepository
    ) {
        this.asignacionRepository = asignacionRepository;
        this.cuadrillaRepository = cuadrillaRepository;
        this.barrioRepository = barrioRepository;
    }

    @Transactional(readOnly = true)
    public List<AsignacionTerritorialResponse> listar(
            Long cuadrillaId,
            boolean soloVigentes
    ) {

        buscarCuadrillaActiva(cuadrillaId);

        List<AsignacionTerritorial> asignaciones = soloVigentes
                ? asignacionRepository
                    .findByCuadrilla_IdAndFechaHastaIsNullOrderByFechaDesdeDesc(cuadrillaId)
                : asignacionRepository
                    .findByCuadrilla_IdOrderByFechaDesdeDesc(cuadrillaId);

        return asignaciones.stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public AsignacionTerritorialResponse asignar(
            Long cuadrillaId,
            AsignacionTerritorialRequest request
    ) {

        Cuadrilla cuadrilla = buscarCuadrillaActiva(cuadrillaId);

        Barrio barrio = barrioRepository.findById(request.barrioId())
                .filter(Barrio::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un barrio activo con ese ID"
                ));

        if (asignacionRepository
                .findByCuadrilla_IdAndBarrio_IdAndFechaHastaIsNull(
                        cuadrillaId,
                        barrio.getId()
                ).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La cuadrilla ya tiene una asignacion vigente en ese barrio"
            );
        }

        LocalDate fechaDesde = request.fechaDesde() != null
                ? request.fechaDesde()
                : LocalDate.now();

        if (request.observaciones() != null
                && request.observaciones().length() > 2000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las observaciones no pueden superar los 2000 caracteres"
            );
        }

        AsignacionTerritorial asignacion = new AsignacionTerritorial();

        asignacion.setCuadrilla(cuadrilla);
        asignacion.setBarrio(barrio);
        asignacion.setTipo(request.tipo());
        asignacion.setFechaDesde(fechaDesde);
        asignacion.setObservaciones(normalizarOpcional(request.observaciones()));

        return convertirAResponse(
                asignacionRepository.saveAndFlush(asignacion)
        );
    }

    public AsignacionTerritorialResponse finalizar(
            Long cuadrillaId,
            Long asignacionId
    ) {

        buscarCuadrillaActiva(cuadrillaId);

        AsignacionTerritorial asignacion = asignacionRepository
                .findByIdAndCuadrilla_IdAndFechaHastaIsNull(
                        asignacionId,
                        cuadrillaId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una asignacion territorial vigente"
                ));

        LocalDate hoy = LocalDate.now();

        if (asignacion.getFechaDesde().isAfter(hoy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede finalizar una asignacion que todavia no comenzo"
            );
        }

        asignacion.setFechaHasta(hoy);

        return convertirAResponse(
                asignacionRepository.saveAndFlush(asignacion)
        );
    }

    private Cuadrilla buscarCuadrillaActiva(Long id) {
        return cuadrillaRepository.findByIdAndActivaTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una cuadrilla activa con ese ID"
                ));
    }

    private AsignacionTerritorialResponse convertirAResponse(
            AsignacionTerritorial asignacion
    ) {

        Cuadrilla cuadrilla = asignacion.getCuadrilla();
        Barrio barrio = asignacion.getBarrio();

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
                asignacion.isVigente()
        );
    }

    private String normalizarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}