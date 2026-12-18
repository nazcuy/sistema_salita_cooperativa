package com.salita.cooperativa.backend.relevamientos.infrastructure.persistence;

import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoConsentimientoHistorial;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RelevamientoConsentimientoHistorialRepository
    extends JpaRepository<RelevamientoConsentimientoHistorial, Long> {

  List<RelevamientoConsentimientoHistorial> findByRelevamiento_IdOrderByFechaHoraAscIdAsc(Long relevamientoId);
}
