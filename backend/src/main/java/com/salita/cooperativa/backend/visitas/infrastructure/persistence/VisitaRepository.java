package com.salita.cooperativa.backend.visitas.infrastructure.persistence;

import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface VisitaRepository extends JpaRepository<Visita, Long> {
    @Query("""
            SELECT v
            FROM Visita v
            WHERE (:cuadrillaId IS NULL OR v.cuadrilla.id = :cuadrillaId)
              AND (:casaId IS NULL OR v.casa.id = :casaId)
              AND (:estado IS NULL OR v.estado = :estado)
            ORDER BY v.fechaHoraInicio DESC, v.id DESC
            """)
    List<Visita> buscar(
            @Param("cuadrillaId") Long cuadrillaId,
            @Param("casaId") Long casaId,
            @Param("estado") EstadoVisita estado
    );
}
