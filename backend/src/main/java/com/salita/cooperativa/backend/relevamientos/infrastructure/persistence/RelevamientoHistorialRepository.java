package com.salita.cooperativa.backend.relevamientos.infrastructure.persistence;

import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoHistorialEstado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RelevamientoHistorialRepository extends JpaRepository<RelevamientoHistorialEstado, Long> {

  List<RelevamientoHistorialEstado> findByRelevamiento_IdOrderByFechaHoraAscIdAsc(Long relevamientoId);
}
