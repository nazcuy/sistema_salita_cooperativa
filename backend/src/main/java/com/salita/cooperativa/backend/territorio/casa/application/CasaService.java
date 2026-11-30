package com.salita.cooperativa.backend.territorio.casa.application;

import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;
import com.salita.cooperativa.backend.territorio.cuadra.domain.Cuadra;
import com.salita.cooperativa.backend.territorio.cuadra.infrastructure.persistence.CuadraRepository;
import com.salita.cooperativa.backend.territorio.cuadricula.domain.Cuadricula;
import com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.persistence.CuadriculaRepository;
import com.salita.cooperativa.backend.territorio.casa.application.dto.CasaRequest;
import com.salita.cooperativa.backend.territorio.casa.application.dto.CasaResponse;
import com.salita.cooperativa.backend.territorio.casa.domain.Casa;
import com.salita.cooperativa.backend.territorio.casa.infrastructure.persistence.CasaRepository;
import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.frente.infrastructure.persistence.FrenteRepository;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence.ManzanaRepository;
import com.salita.cooperativa.backend.territorio.hogar.infrastructure.persistence.HogarRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CasaService {

    private final CasaRepository casaRepository;
    private final HogarRepository hogarRepository;
    private final FrenteRepository frenteRepository;
    private final CuadraRepository cuadraRepository;
    private final ManzanaRepository manzanaRepository;
    private final CuadriculaRepository cuadriculaRepository;
    private final BarrioRepository barrioRepository;

    public CasaService(
            CasaRepository casaRepository,
            HogarRepository hogarRepository,
            FrenteRepository frenteRepository,
            CuadraRepository cuadraRepository,
            ManzanaRepository manzanaRepository,
            CuadriculaRepository cuadriculaRepository,
            BarrioRepository barrioRepository
    ) {
        this.casaRepository = casaRepository;
        this.hogarRepository = hogarRepository;
        this.frenteRepository = frenteRepository;
        this.cuadraRepository = cuadraRepository;
        this.manzanaRepository = manzanaRepository;
        this.cuadriculaRepository = cuadriculaRepository;
        this.barrioRepository = barrioRepository;
    }

    @Transactional(readOnly = true)
    public List<CasaResponse> listarActivas(
            Long barrioId,
            Long cuadriculaId,
            Long manzanaId,
            Long cuadraId,
            Long frenteId
    ) {

        Barrio barrio = barrioId == null
                ? null : buscarBarrioActivo(barrioId);

        Cuadricula cuadricula = cuadriculaId == null
                ? null : buscarCuadriculaActiva(cuadriculaId);

        Manzana manzana = manzanaId == null
                ? null : buscarManzanaActiva(manzanaId);

        Cuadra cuadra = cuadraId == null
                ? null : buscarCuadraActiva(cuadraId);

        Frente frente = frenteId == null
                ? null : buscarFrenteActivo(frenteId);

        if (cuadricula != null && barrio != null
                && !cuadricula.getBarrio().getId().equals(barrioId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cuadrícula no pertenece al barrio indicado"
            );
        }

        if (manzana != null) {
            if (barrio != null
                    && !manzana.getBarrio().getId().equals(barrioId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La manzana no pertenece al barrio indicado"
                );
            }

            if (cuadricula != null
                    && !manzana.getCuadricula().getId().equals(cuadriculaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La manzana no pertenece a la cuadrícula indicada"
                );
            }
        }

        if (cuadra != null) {
            Manzana manzanaDeCuadra = cuadra.getManzana();

            if (barrio != null
                    && !manzanaDeCuadra.getBarrio().getId().equals(barrioId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cuadra no pertenece al barrio indicado"
                );
            }

            if (cuadricula != null
                    && !manzanaDeCuadra.getCuadricula().getId().equals(cuadriculaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cuadra no pertenece a la cuadrícula indicada"
                );
            }

            if (manzana != null
                    && !manzanaDeCuadra.getId().equals(manzanaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La cuadra no pertenece a la manzana indicada"
                );
            }
        }

        if (frente != null) {
            Cuadra cuadraDeFrente = frente.getCuadra();
            Manzana manzanaDeFrente = cuadraDeFrente.getManzana();

            if (barrio != null
                    && !manzanaDeFrente.getBarrio().getId().equals(barrioId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El frente no pertenece al barrio indicado"
                );
            }

            if (cuadricula != null
                    && !manzanaDeFrente.getCuadricula().getId().equals(cuadriculaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El frente no pertenece a la cuadrícula indicada"
                );
            }

            if (manzana != null
                    && !manzanaDeFrente.getId().equals(manzanaId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El frente no pertenece a la manzana indicada"
                );
            }

            if (cuadra != null
                    && !cuadraDeFrente.getId().equals(cuadraId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El frente no pertenece a la cuadra indicada"
                );
            }
        }

        return casaRepository.listarActivas(
                barrioId,
                cuadriculaId,
                manzanaId,
                cuadraId,
                frenteId
        )
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CasaResponse obtenerPorId(Long id) {

        Casa casa = buscarActiva(id);

        return convertirAResponse(casa);
    }

    public CasaResponse crear(CasaRequest request) {

        Frente frente = buscarFrenteActivo(request.frenteId());

        if (casaRepository.existsByFrente_IdAndNumeroEnFrente(
                request.frenteId(),
                request.numeroEnFrente()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una casa con ese número interno en el frente"
            );
        }

        Casa casa = new Casa();
        casa.setFrente(frente);
        casa.setNumeroEnFrente(request.numeroEnFrente());
        casa.setAlturaDomiciliaria(
                normalizarTexto(request.alturaDomiciliaria())
        );
        casa.setDetalleDomicilio(
                normalizarTexto(request.detalleDomicilio())
        );
        casa.setActivo(true);

        Casa guardada = casaRepository.saveAndFlush(casa);

        return convertirAResponse(guardada);
    }

    public CasaResponse desactivar(Long id) {

        Casa casa = buscarActiva(id);

        if (hogarRepository.existsByCasa_IdAndActivoTrue(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar la casa porque tiene hogares activos"
            );
        }

        casa.setActivo(false);

        Casa actualizada = casaRepository.saveAndFlush(casa);

        return convertirAResponse(actualizada);
    }

    private Casa buscarActiva(Long id) {

        return casaRepository.buscarActivaPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una casa activa con ese ID"
                ));
    }

    private Frente buscarFrenteActivo(Long id) {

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

    private CasaResponse convertirAResponse(Casa casa) {

        Frente frente = casa.getFrente();
        Cuadra cuadra = frente.getCuadra();
        Manzana manzana = cuadra.getManzana();
        Cuadricula cuadricula = manzana.getCuadricula();
        Barrio barrio = manzana.getBarrio();

        return new CasaResponse(
                casa.getId(),
                barrio.getId(),
                barrio.getCodigo(),
                barrio.getNombre(),
                cuadricula.getId(),
                cuadricula.getNumero(),
                manzana.getId(),
                manzana.getNumero(),
                cuadra.getId(),
                cuadra.getLado(),
                frente.getId(),
                frente.getNumero(),
                casa.getNumeroEnFrente(),
                casa.getAlturaDomiciliaria(),
                casa.getDetalleDomicilio(),
                casa.isActivo(),
                casa.getCreatedAt(),
                casa.getUpdatedAt()
        );
    }

    private String normalizarTexto(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }
}
