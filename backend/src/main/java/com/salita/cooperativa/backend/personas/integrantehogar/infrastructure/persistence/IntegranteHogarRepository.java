package com.salita.cooperativa.backend.personas.integrantehogar.infrastructure.persistence;

import com.salita.cooperativa.backend.personas.integrantehogar.domain.IntegranteHogar;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IntegranteHogarRepository extends JpaRepository<IntegranteHogar, Long> {

  List<IntegranteHogar> findByPersona_IdOrderByFechaDesdeDescIdDesc(Long personaId);

  List<IntegranteHogar> findByPersona_IdAndFechaHastaIsNullOrderByFechaDesdeDescIdDesc(Long personaId);

  Optional<IntegranteHogar> findByPersona_IdAndHogar_IdAndFechaHastaIsNull(Long personaId, Long hogarId);

  Optional<IntegranteHogar> findByIdAndHogar_IdAndFechaHastaIsNull(Long id, Long hogarId);

  List<IntegranteHogar> findByPersona_IdAndFechaHastaIsNullAndHogar_IdNot(Long personaId, Long hogarId);

  Optional<IntegranteHogar> findByIdAndPersona_IdAndFechaHastaIsNull(Long id, Long personaId);

  List<IntegranteHogar> findByHogar_IdAndFechaHastaIsNullOrderByIdAsc(Long hogarId);

  @Query(
      """
      SELECT ih
      FROM IntegranteHogar ih
      JOIN FETCH ih.persona p
      WHERE ih.hogar.id = :hogarId
        AND ih.fechaHasta IS NULL
        AND p.activo = true
      ORDER BY p.apellidos ASC, p.nombres ASC, ih.id ASC
      """)
  List<IntegranteHogar> findVigentesPorHogar(@Param("hogarId") Long hogarId);
}
