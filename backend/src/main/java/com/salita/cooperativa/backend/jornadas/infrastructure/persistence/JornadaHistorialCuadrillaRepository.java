package com.salita.cooperativa.backend.jornadas.infrastructure.persistence;

import com.salita.cooperativa.backend.jornadas.domain.JornadaHistorialCuadrilla;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JornadaHistorialCuadrillaRepository extends JpaRepository<JornadaHistorialCuadrilla, Long> {

  List<JornadaHistorialCuadrilla> findByJornada_IdOrderByFechaHoraAscIdAsc(Long jornadaId);
}
