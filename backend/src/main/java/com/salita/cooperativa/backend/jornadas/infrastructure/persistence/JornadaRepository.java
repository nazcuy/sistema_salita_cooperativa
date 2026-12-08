package com.salita.cooperativa.backend.jornadas.infrastructure.persistence;

import com.salita.cooperativa.backend.jornadas.domain.EstadoJornada;
import com.salita.cooperativa.backend.jornadas.domain.Jornada;
import com.salita.cooperativa.backend.jornadas.domain.TipoJornada;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JornadaRepository extends JpaRepository<Jornada, Long> {

  @Query(
      """
      SELECT j
      FROM Jornada j
      WHERE (:cuadrillaId IS NULL OR j.cuadrillaAsignada.id = :cuadrillaId)
        AND (:tipo IS NULL OR j.tipo = :tipo)
        AND (:fecha IS NULL OR j.fecha = :fecha)
        AND (:estado IS NULL OR j.estado = :estado)
      ORDER BY j.fecha DESC, j.id DESC
      """)
  List<Jornada> buscar(
      @Param("cuadrillaId") Long cuadrillaId,
      @Param("tipo") TipoJornada tipo,
      @Param("fecha") LocalDate fecha,
      @Param("estado") EstadoJornada estado);
}
