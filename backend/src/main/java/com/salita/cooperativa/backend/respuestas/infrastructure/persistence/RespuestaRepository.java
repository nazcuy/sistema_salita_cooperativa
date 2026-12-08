package com.salita.cooperativa.backend.respuestas.infrastructure.persistence;

import com.salita.cooperativa.backend.respuestas.domain.Respuesta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
  List<Respuesta> findByRelevamientoIdOrderByIdAsc(Long relevamientoId);

  Optional<Respuesta> findByRelevamientoIdAndPreguntaIdAndIntegranteHogarIdIsNull(Long relevamientoId, Long preguntaId);

  Optional<Respuesta> findByRelevamientoIdAndPreguntaIdAndIntegranteHogarId(
      Long relevamientoId, Long preguntaId, Long integranteHogarId);
}
