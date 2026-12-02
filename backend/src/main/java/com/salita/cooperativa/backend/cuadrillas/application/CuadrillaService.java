package com.salita.cooperativa.backend.cuadrillas.application;

import com.salita.cooperativa.backend.cuadrillas.application.dto.CuadrillaRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.CuadrillaResponse;
import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.AsignacionTerritorialRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.CuadrillaRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.IntegranteCuadrillaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class CuadrillaService {

    private final CuadrillaRepository cuadrillaRepository;
    private final IntegranteCuadrillaRepository integranteCuadrillaRepository;
    private final AsignacionTerritorialRepository asignacionRepository;

    public CuadrillaService(
            CuadrillaRepository cuadrillaRepository,
            IntegranteCuadrillaRepository integranteCuadrillaRepository,
            AsignacionTerritorialRepository asignacionRepository
    ) {
        this.cuadrillaRepository = cuadrillaRepository;
        this.integranteCuadrillaRepository = integranteCuadrillaRepository;
        this.asignacionRepository = asignacionRepository;
    }

    @Transactional(readOnly = true)
    public List<CuadrillaResponse> listarActivas() {
        return cuadrillaRepository.findByActivaTrueOrderByNombreAsc()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CuadrillaResponse obtener(Long id) {
        return convertirAResponse(buscarActiva(id));
    }

    public CuadrillaResponse crear(CuadrillaRequest request) {

        String codigo = normalizarCodigo(request.codigo());

        if (cuadrillaRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuadrilla con ese codigo"
            );
        }

        Cuadrilla cuadrilla = new Cuadrilla();
        cuadrilla.setCodigo(codigo);
        cuadrilla.setNombre(request.nombre().trim());
        cuadrilla.setActiva(true);

        return convertirAResponse(
                cuadrillaRepository.saveAndFlush(cuadrilla)
        );
    }

    public CuadrillaResponse actualizar(Long id, CuadrillaRequest request) {

        Cuadrilla cuadrilla = buscarActiva(id);
        String codigo = normalizarCodigo(request.codigo());

        if (!codigo.equalsIgnoreCase(cuadrilla.getCodigo())
                && cuadrillaRepository.existsByCodigoIgnoreCase(codigo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otra cuadrilla con ese codigo"
            );
        }

        cuadrilla.setCodigo(codigo);
        cuadrilla.setNombre(request.nombre().trim());

        return convertirAResponse(
                cuadrillaRepository.saveAndFlush(cuadrilla)
        );
    }

    public CuadrillaResponse desactivar(Long id) {

        Cuadrilla cuadrilla = buscarActiva(id);

        if (integranteCuadrillaRepository
                .existsByCuadrilla_IdAndFechaHastaIsNull(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar una cuadrilla con integrantes activos"
            );
        }

        if (asignacionRepository.existsByCuadrilla_IdAndFechaHastaIsNull(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar una cuadrilla con asignaciones territoriales vigentes"
            );
        }

        cuadrilla.setActiva(false);

        return convertirAResponse(
                cuadrillaRepository.saveAndFlush(cuadrilla)
        );
    }

    private Cuadrilla buscarActiva(Long id) {
        return cuadrillaRepository.findByIdAndActivaTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una cuadrilla activa con ese ID"
                ));
    }

    private CuadrillaResponse convertirAResponse(Cuadrilla cuadrilla) {
        return new CuadrillaResponse(
                cuadrilla.getId(),
                cuadrilla.getCodigo(),
                cuadrilla.getNombre(),
                cuadrilla.isActiva(),
                cuadrilla.getCreatedAt(),
                cuadrilla.getUpdatedAt()
        );
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }
}