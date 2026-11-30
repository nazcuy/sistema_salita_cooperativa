package com.salita.cooperativa.backend.territorio.cuadricula.application;

import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;
import com.salita.cooperativa.backend.territorio.cuadricula.application.dto.CuadriculaRequest;
import com.salita.cooperativa.backend.territorio.cuadricula.application.dto.CuadriculaResponse;
import com.salita.cooperativa.backend.territorio.cuadricula.domain.Cuadricula;
import com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.persistence.CuadriculaRepository;
import com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence.ManzanaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CuadriculaService {

    private final CuadriculaRepository cuadriculaRepository;
    private final BarrioRepository barrioRepository;
    private final ManzanaRepository manzanaRepository;

    public CuadriculaService(
            CuadriculaRepository cuadriculaRepository,
            BarrioRepository barrioRepository,
            ManzanaRepository manzanaRepository
    ) {
        this.cuadriculaRepository = cuadriculaRepository;
        this.barrioRepository = barrioRepository;
        this.manzanaRepository = manzanaRepository;
    }

    @Transactional(readOnly = true)
    public List<CuadriculaResponse> listarActivas(Long barrioId) {

        List<Cuadricula> cuadriculas;

        if (barrioId == null) {
            cuadriculas = cuadriculaRepository
                    .findAllByActivoTrueAndBarrio_ActivoTrueOrderByBarrio_NombreAscNumeroAsc();
        } else {
            barrioRepository.findByIdAndActivoTrue(barrioId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No se encontro un barrio activo con ese ID"
                    ));

            cuadriculas = cuadriculaRepository
                    .findAllByBarrio_IdAndActivoTrueAndBarrio_ActivoTrueOrderByNumeroAsc(
                            barrioId
                    );
        }

        return cuadriculas.stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CuadriculaResponse obtenerPorId(Long id) {

        Cuadricula cuadricula = buscarActiva(id);

        return convertirAResponse(cuadricula);
    }

    public CuadriculaResponse crear(CuadriculaRequest request) {

        Barrio barrio = barrioRepository.findByIdAndActivoTrue(request.barrioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un barrio activo con ese ID"
                ));

        if (cuadriculaRepository.existsByBarrio_IdAndNumero(
                request.barrioId(),
                request.numero()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuadrícula con ese número en el barrio"
            );
        }

        Cuadricula cuadricula = new Cuadricula();
        cuadricula.setBarrio(barrio);
        cuadricula.setNumero(request.numero());
        cuadricula.setActivo(true);

        Cuadricula guardada = cuadriculaRepository.saveAndFlush(cuadricula);

        return convertirAResponse(guardada);
    }

    public CuadriculaResponse desactivar(Long id) {

        Cuadricula cuadricula = buscarActiva(id);

        if (manzanaRepository.existsByCuadricula_IdAndActivoTrue(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar la cuadrícula porque tiene manzanas activas"
            );
        }

        cuadricula.setActivo(false);

        Cuadricula actualizada = cuadriculaRepository.saveAndFlush(cuadricula);

        return convertirAResponse(actualizada);
    }

    private Cuadricula buscarActiva(Long id) {

        return cuadriculaRepository.findByIdAndActivoTrueAndBarrio_ActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una cuadrícula activa con ese ID"
                ));
    }

    private CuadriculaResponse convertirAResponse(Cuadricula cuadricula) {

        Barrio barrio = cuadricula.getBarrio();

        return new CuadriculaResponse(
                cuadricula.getId(),
                barrio.getId(),
                barrio.getCodigo(),
                barrio.getNombre(),
                cuadricula.getNumero(),
                cuadricula.isActivo(),
                cuadricula.getCreatedAt(),
                cuadricula.getUpdatedAt()
        );
    }
}