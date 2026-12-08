package com.salita.cooperativa.backend.respuestas.infrastructure.persistence;

import com.salita.cooperativa.backend.respuestas.domain.RespuestaOpcion;
import com.salita.cooperativa.backend.respuestas.domain.RespuestaOpcionId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaOpcionRepository extends JpaRepository<RespuestaOpcion, RespuestaOpcionId> {
  List<RespuestaOpcion> findByRespuestaIdOrderByPreguntaOpcionIdAsc(Long respuestaId);

  long countByRespuestaId(Long respuestaId);

  void deleteByRespuestaId(Long respuestaId);
}
