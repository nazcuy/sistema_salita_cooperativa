package com.salita.cooperativa.backend.territorio.frente.application;

import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;
import com.salita.cooperativa.backend.territorio.cuadra.domain.Cuadra;
import com.salita.cooperativa.backend.territorio.cuadra.infrastructure.persistence.CuadraRepository;
import com.salita.cooperativa.backend.territorio.cuadricula.domain.Cuadricula;
import com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.persistence.CuadriculaRepository;
import com.salita.cooperativa.backend.territorio.frente.application.dto.FrenteRequest;
import com.salita.cooperativa.backend.territorio.frente.application.dto.FrenteResponse;
import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.frente.infrastructure.persistence.FrenteRepository;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence.ManzanaRepository;
import com.salita.cooperativa.backend.territorio.casa.infrastructure.persistence.CasaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class FrenteService {

    private final FrenteRepository frenteRepository;
    private final CasaRepository casaRepository;
    private final CuadraRepository cuadraRepository;
    private final ManzanaRepository manzanaRepository;
    private final CuadriculaRepository cuadriculaRepository;
    private final BarrioRepository barrioRepository;

    public FrenteService(
            FrenteRepository frenteRepository,
            CasaRepository casaRepository,
            CuadraRepository cuadraRepository,
            ManzanaRepository manzanaRepository,
            CuadriculaRepository cuadriculaRepository,
            BarrioRepository barrioRepository
    ) {
        this.frenteRepository = frenteRepository;
        this.casaRepository = casaRepository;
        this.cuadraRepository = cuadraRepository;
        this.manzanaRepository = manzanaRepository;
        this.cuadriculaRepository = cuadriculaRepository;
        this.barrioRepository = barrioRepository;
    }

    @Transactional(readOnly = true)
    public List<FrenteResponse> listarActivos(
            Long barrioId,
            Long cuadriculaId,
            Long manzanaId,
            Long cuadraId
    ) {

        if (barrioId != null) {
            buscarBarrioActivo(barrioId);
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

        if (manzanaId != null) {
            Manzana manzana = buscarManzanaActiva(manzanaId);

            if (barrioId != null
                    && !manzana.getBarrio().getId().equals(barrioId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La manzana no pertenece al barrio indicado"
                );
            }

            if (cuadriculaId != null
                    && !manzana.getCuadricula().getId().equals(cuadriculaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La manzana no pertenece a la cuadrícula indicada"
                );
            }
        }

        if (cuadraId != null) {
            Cuadra cuadra = buscarCuadraActiva(cuadraId);
            Manzana manzana = cuadra.getManzana();

            if (barrioId != null
                    && !manzana.getBarrio().getId().equals(barrioId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cuadra no pertenece al barrio indicado"
                );
            }

            if (cuadriculaId != null
                    && !manzana.getCuadricula().getId().equals(cuadriculaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cuadra no pertenece a la cuadrícula indicada"
                );
            }

            if (manzanaId != null
                    && !manzana.getId().equals(manzanaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cuadra no pertenece a la manzana indicada"
                );
            }
        }

        return frenteRepository.listarActivos(
                barrioId,
                cuadriculaId,
                manzanaId,
                cuadraId
        )
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FrenteResponse obtenerPorId(Long id) {

        Frente frente = buscarActivo(id);

        return convertirAResponse(frente);
    }

    public FrenteResponse crear(FrenteRequest request) {

        Cuadra cuadra = buscarCuadraActiva(request.cuadraId());

        if (frenteRepository.existsByCuadra_IdAndNumero(
                request.cuadraId(),
                request.numero()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un frente con ese número en la cuadra"
            );
        }

        Frente frente = new Frente();
        frente.setCuadra(cuadra);
        frente.setNumero(request.numero());
        frente.setReferencia(normalizarReferencia(request.referencia()));
        frente.setActivo(true);

        Frente guardado = frenteRepository.saveAndFlush(frente);

        return convertirAResponse(guardado);
    }

    public FrenteResponse desactivar(Long id) {

        Frente frente = buscarActivo(id);

        if (casaRepository.existsByFrente_IdAndActivoTrue(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar el frente porque tiene casas activas"
            );
        }

        frente.setActivo(false);

        Frente actualizado = frenteRepository.saveAndFlush(frente);

        return convertirAResponse(actualizado);
    }

    private Frente buscarActivo(Long id) {

        return frenteRepository
                .findByIdAndActivoTrueAndCuadra_ActivoTrueAndCuadra_Manzana_ActivoTrueAndCuadra_Manzana_Barrio_ActivoTrueAndCuadra_Manzana_Cuadricula_ActivoTrue(
                        id
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un frente activo con ese ID"
                ));
    }

    private Cuadra buscarCuadraActiva(Long id) {

        return cuadraRepository
                .findByIdAndActivoTrueAndManzana_ActivoTrueAndManzana_Barrio_ActivoTrueAndManzana_Cuadricula_ActivoTrue(
                        id
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una cuadra activa con ese ID"
                ));
    }

    private Manzana buscarManzanaActiva(Long id) {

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

    private Barrio buscarBarrioActivo(Long id) {

        return barrioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un barrio activo con ese ID"
                ));
    }

    private FrenteResponse convertirAResponse(Frente frente) {

        Cuadra cuadra = frente.getCuadra();
        Manzana manzana = cuadra.getManzana();
        Cuadricula cuadricula = manzana.getCuadricula();
        Barrio barrio = manzana.getBarrio();

        return new FrenteResponse(
                frente.getId(),
                barrio.getId(),
                barrio.getCodigo(),
                barrio.getNombre(),
                cuadricula.getId(),
                cuadricula.getNumero(),
                manzana.getId(),
                manzana.getNumero(),
                cuadra.getId(),
                cuadra.getLado(),
                frente.getNumero(),
                frente.getReferencia(),
                frente.isActivo(),
                frente.getCreatedAt(),
                frente.getUpdatedAt()
        );
    }

    private String normalizarReferencia(String referencia) {

        if (referencia == null || referencia.isBlank()) {
            return null;
        }

        return referencia.trim();
    }
}
