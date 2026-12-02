package com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence;

import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CuadrillaRepository extends JpaRepository<Cuadrilla, Long> {

    List<Cuadrilla> findByActivaTrueOrderByNombreAsc();

    Optional<Cuadrilla> findByIdAndActivaTrue(Long id);

    boolean existsByCodigoIgnoreCase(String codigo);
}