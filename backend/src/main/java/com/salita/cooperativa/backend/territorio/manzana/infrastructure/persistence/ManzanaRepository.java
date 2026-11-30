package com.salita.cooperativa.backend.territorio.manzana.infrastructure.persistence;

import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ManzanaRepository extends JpaRepository<Manzana, Long> {

    List<Manzana> findAllByActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByBarrio_NombreAscNumeroAsc();

    List<Manzana> findAllByBarrio_IdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByNumeroAsc(
            Long barrioId
    );

    List<Manzana> findAllByCuadricula_IdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByNumeroAsc(
            Long cuadriculaId
    );

    List<Manzana> findAllByBarrio_IdAndCuadricula_IdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrueOrderByNumeroAsc(
            Long barrioId,
            Long cuadriculaId
    );

    Optional<Manzana> findByIdAndActivoTrueAndBarrio_ActivoTrueAndCuadricula_ActivoTrue(
            Long id
    );

    boolean existsByBarrio_IdAndNumero(Long barrioId, Integer numero);

    boolean existsByCuadricula_IdAndActivoTrue(Long cuadriculaId);
}