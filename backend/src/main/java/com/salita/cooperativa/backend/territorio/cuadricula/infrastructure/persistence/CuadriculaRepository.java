package com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.persistence;

import com.salita.cooperativa.backend.territorio.cuadricula.domain.Cuadricula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CuadriculaRepository extends JpaRepository<Cuadricula, Long> {

    List<Cuadricula> findAllByActivoTrueAndBarrio_ActivoTrueOrderByBarrio_NombreAscNumeroAsc();

    List<Cuadricula> findAllByBarrio_IdAndActivoTrueAndBarrio_ActivoTrueOrderByNumeroAsc(
            Long barrioId
    );

    Optional<Cuadricula> findByIdAndActivoTrueAndBarrio_ActivoTrue(Long id);

    boolean existsByBarrio_IdAndNumero(Long barrioId, Integer numero);

    boolean existsByBarrio_IdAndActivoTrue(Long barrioId);
}