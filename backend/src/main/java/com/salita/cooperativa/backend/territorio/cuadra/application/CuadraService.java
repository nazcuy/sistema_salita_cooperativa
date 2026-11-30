package com.salita.cooperativa.backend.territorio.cuadra.application;

import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;
import com.salita.cooperativa.backend.territorio.cuadra.application.dto.CuadraRequest;
import com.salita.cooperativa.backend.territorio.cuadra.application.dto.CuadraResponse;
import com.salita.cooperativa.backend.territorio.cuadra.domain.Cuadra;
import com.salita.cooperativa.backend.territorio.cuadra.infrastructure.persistence.CuadraRepository;
import com.salita.cooperativa.backend.territorio.cuadricula.domain.Cuadricula;
import com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.persistence.CuadriculaRepository;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence.ManzanaRepository;
import com.salita.cooperativa.backend.territorio.frente.infrastructure.persistence.FrenteRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class CuadraService {

    private final CuadraRepository cuadraRepository;
    private final ManzanaRepository manzanaRepository;
    private final BarrioRepository barrioRepository;
    private final CuadriculaRepository cuadriculaRepository;
    private final FrenteRepository frenteRepository;

    public CuadraService(
            CuadraRepository cuadraRepository,
            ManzanaRepository manzanaRepository,
            BarrioRepository barrioRepository,
            CuadriculaRepository cuadriculaRepository,
            FrenteRepository frenteRepository
    ) {
        this.cuadraRepository = cuadraRepository;
        this.manzanaRepository = manzanaRepository;
        this.barrioRepository = barrioRepository;
        this.cuadriculaRepository = cuadriculaRepository;
        this.frenteRepository = frenteRepository;
    }

    @Transactional(readOnly = true)
    public List<CuadraResponse> listarActivas(
            Long barrioId,
            Long cuadriculaId,
            Long manzanaId
    ) {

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

        return cuadraRepository.listarActivas(
                barrioId,
                cuadriculaId,
                manzanaId
        )
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CuadraResponse obtenerPorId(Long id) {

        Cuadra cuadra = buscarActiva(id);

        return convertirAResponse(cuadra);
    }

    public CuadraResponse crear(CuadraRequest request) {

        Manzana manzana = buscarManzanaActiva(request.manzanaId());

        String lado = request.lado()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (cuadraRepository.existsByManzana_IdAndLado(
                request.manzanaId(),
                lado
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuadra con ese lado en la manzana"
            );
        }

        Cuadra cuadra = new Cuadra();
        cuadra.setManzana(manzana);
        cuadra.setLado(lado);
        cuadra.setNombreOriginalCalle(
                normalizarNombreCalle(request.nombreOriginalCalle())
        );
        cuadra.setActivo(true);

        Cuadra guardada = cuadraRepository.saveAndFlush(cuadra);

        return convertirAResponse(guardada);
    }

    public CuadraResponse desactivar(Long id) {

        Cuadra cuadra = buscarActiva(id);

        if (frenteRepository.existsByCuadra_IdAndActivoTrue(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar la cuadra porque tiene frentes activos"
            );
        }

        cuadra.setActivo(false);

        Cuadra actualizada = cuadraRepository.saveAndFlush(cuadra);

        return convertirAResponse(actualizada);
    }

    private Cuadra buscarActiva(Long id) {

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

    private CuadraResponse convertirAResponse(Cuadra cuadra) {

        Manzana manzana = cuadra.getManzana();
        Cuadricula cuadricula = manzana.getCuadricula();
        Barrio barrio = manzana.getBarrio();

        return new CuadraResponse(
                cuadra.getId(),
                barrio.getId(),
                barrio.getCodigo(),
                barrio.getNombre(),
                cuadricula.getId(),
                cuadricula.getNumero(),
                manzana.getId(),
                manzana.getNumero(),
                cuadra.getLado(),
                cuadra.getNombreOriginalCalle(),
                cuadra.isActivo(),
                cuadra.getCreatedAt(),
                cuadra.getUpdatedAt()
        );
    }

    private String normalizarNombreCalle(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            return null;
        }

        return nombre.trim();
    }
}
