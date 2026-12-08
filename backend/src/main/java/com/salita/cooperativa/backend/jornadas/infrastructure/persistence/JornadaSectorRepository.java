package com.salita.cooperativa.backend.jornadas.infrastructure.persistence;

import com.salita.cooperativa.backend.jornadas.domain.JornadaSector;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JornadaSectorRepository extends JpaRepository<JornadaSector, Long> {

  List<JornadaSector> findByJornada_IdOrderByIdAsc(Long jornadaId);
}
