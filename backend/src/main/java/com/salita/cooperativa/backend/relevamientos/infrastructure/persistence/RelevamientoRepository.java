package com.salita.cooperativa.backend.relevamientos.infrastructure.persistence;

import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.Relevamiento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RelevamientoRepository extends JpaRepository<Relevamiento, Long> {

    @Query("""
            SELECT r
            FROM Relevamiento r
            WHERE (:visitaId IS NULL OR r.visita.id = :visitaId)
              AND (:hogarId IS NULL OR r.hogar.id = :hogarId)
              AND (:estado IS NULL OR r.estado = :estado)
            ORDER BY r.fechaHoraInicio DESC, r.id DESC
            """)
    List<Relevamiento> buscar(
            @Param("visitaId") Long visitaId,
            @Param("hogarId") Long hogarId,
            @Param("estado") EstadoRelevamiento estado
    );

    boolean existsByVisita_IdAndHogar_IdAndFormularioVersion_Id(
            Long visitaId,
            Long hogarId,
            Long formularioVersionId
    );
}
