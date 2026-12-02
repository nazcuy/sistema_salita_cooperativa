package com.salita.cooperativa.backend.personas.integrantehogar.infrastructure.persistence;

import com.salita.cooperativa.backend.personas.integrantehogar.domain.IntegranteHogar;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IntegranteHogarRepository
        extends JpaRepository<IntegranteHogar, Long> {

    List<IntegranteHogar> findByPersona_IdOrderByFechaDesdeDescIdDesc(
            Long personaId
    );

    List<IntegranteHogar> findByPersona_IdAndFechaHastaIsNullOrderByFechaDesdeDescIdDesc(
            Long personaId
    );

    Optional<IntegranteHogar> findByPersona_IdAndHogar_IdAndFechaHastaIsNull(
            Long personaId,
            Long hogarId
    );

    List<IntegranteHogar> findByPersona_IdAndFechaHastaIsNullAndHogar_IdNot(
            Long personaId,
            Long hogarId
    );

    Optional<IntegranteHogar> findByIdAndPersona_IdAndFechaHastaIsNull(
            Long id,
            Long personaId
    );

    List<IntegranteHogar> findByHogar_IdAndFechaHastaIsNullOrderByIdAsc(
            Long hogarId
    );
}
