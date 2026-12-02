package com.salita.cooperativa.backend.relevamientos.infrastructure.persistence;

import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoHistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RelevamientoHistorialRepository
        extends JpaRepository<RelevamientoHistorialEstado, Long> {

    List<RelevamientoHistorialEstado>
    findByRelevamiento_IdOrderByFechaHoraAscIdAsc(Long relevamientoId);
}