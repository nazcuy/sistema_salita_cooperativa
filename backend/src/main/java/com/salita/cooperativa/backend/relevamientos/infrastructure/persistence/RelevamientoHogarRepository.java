package com.salita.cooperativa.backend.relevamientos.infrastructure.persistence;

import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoHogar;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RelevamientoHogarRepository extends JpaRepository<RelevamientoHogar, Long> {

  Optional<RelevamientoHogar> findByVisita_IdAndHogar_Id(Long visitaId, Long hogarId);

  boolean existsByIdAndVisita_IdAndHogar_Id(Long id, Long visitaId, Long hogarId);
}
