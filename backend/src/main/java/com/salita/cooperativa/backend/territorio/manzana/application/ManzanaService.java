package com.salita.cooperativa.backend.territorio.manzana.application;

import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;
import com.salita.cooperativa.backend.territorio.cuadricula.domain.Cuadricula;
import com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.persistence.CuadriculaRepository;
import com.salita.cooperativa.backend.territorio.manzana.application.dto.ManzanaRequest;
import com.salita.cooperativa.backend.territorio.manzana.application.dto.ManzanaResponse;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence.ManzanaRepository;
import com.salita.cooperativa.backend.territorio.cuadra.infrastructure.persistence.CuadraRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ManzanaService {

    private final ManzanaRepository manzanaRepository;
    private final BarrioRepository barrioRepository;
    private final CuadriculaRepository cuadriculaRepository;
    private final CuadraRepository cuadraRepository;

    public ManzanaService(
            ManzanaRepository manzanaRepository,
            BarrioRepository barrioRepository,
            CuadriculaRepository cuadriculaRepository,
            CuadraRepository cuadraRepository
    ) {
        this.manzanaRepository = manzanaRepository;
        this.barrioRepository = barrioRepository;
        this.cuadriculaRepository = cuadriculaRepository;
        this.cuadraRepository = cuadraRepository;
    }

    @Transactional(readOnly = true)
    public List<ManzanaResponse> listarActivas(Long barrioId, Long cuadriculaId) {

        List<Manzana> manzanas;

        if (barrioId != null) {
            barrioRepository.findByIdAndActivoTrue(barrioId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No se encontro un barrio activo con ese ID"
                    ));
        }

        if (cuadriculaId != null) {
            Cuadricula cuadricula = buscarCuadriculaActiva(cuadriculaId);

            if (barrioId != null
                    && !cuadricula.getBarrio().getId().equals(barrioId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cuadrícula no pertenece al barrio indicado"
                );
            }
        }

        if (barrioId != null && cuadriculaId != null) {
            manzanas = manzanaRepository
                    .findAllByBarrio_IdAndCuadricula_IdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByNumeroAsc(
                            barrioId,
                            cuadriculaId
                    );

        } else if (barrioId != null) {
            manzanas = manzanaRepository
                    .findAllByBarrio_IdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByNumeroAsc(
                            barrioId
                    );

        } else if (cuadriculaId != null) {
            manzanas = manzanaRepository
                    .findAllByCuadricula_IdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByNumeroAsc(
                            cuadriculaId
                    );

        } else {
            manzanas = manzanaRepository
                    .findAllByActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByBarrio_NombreAscNumeroAsc();
        }

        return manzanas.stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ManzanaResponse obtenerPorId(Long id) {

        Manzana manzana = buscarActiva(id);

        return convertirAResponse(manzana);
    }

    public ManzanaResponse crear(ManzanaRequest request) {

        Cuadricula cuadricula = buscarCuadriculaActiva(request.cuadriculaId());

        Long barrioId = cuadricula.getBarrio().getId();

        if (manzanaRepository.existsByBarrio_IdAndNumero(
                barrioId,
                request.numero()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una manzana con ese número en el barrio"
            );
        }

        Manzana manzana = new Manzana();
        manzana.setBarrio(cuadricula.getBarrio());
        manzana.setCuadricula(cuadricula);
        manzana.setNumero(request.numero());
        manzana.setActivo(true);

        Manzana guardada = manzanaRepository.saveAndFlush(manzana);

        return convertirAResponse(guardada);
    }

    public ManzanaResponse desactivar(Long id) {

        Manzana manzana = buscarActiva(id);

        if (cuadraRepository.existsByManzana_IdAndActivoTrue(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar la manzana porque tiene cuadras activas"
            );
        }

        manzana.setActivo(false);

        Manzana actualizada = manzanaRepository.saveAndFlush(manzana);

        return convertirAResponse(actualizada);
    }

    private Manzana buscarActiva(Long id) {

        return manzanaRepository
                .findByIdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una manzana activa con ese ID"
                ));
    }

    private Cuadricula buscarCuadriculaActiva(Long id) {

        return cuadriculaRepository
                .findByIdAndActivoTrueAndBarrio_ActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una cuadrícula activa con ese ID"
                ));
    }

    private ManzanaResponse convertirAResponse(Manzana manzana) {

        Cuadricula cuadricula = manzana.getCuadricula();

        return new ManzanaResponse(
                manzana.getId(),
                manzana.getBarrio().getId(),
                manzana.getBarrio().getCodigo(),
                manzana.getBarrio().getNombre(),
                cuadricula.getId(),
                cuadricula.getNumero(),
                manzana.getNumero(),
                manzana.isActivo(),
                manzana.getCreatedAt(),
                manzana.getUpdatedAt()
        );
    }
}
