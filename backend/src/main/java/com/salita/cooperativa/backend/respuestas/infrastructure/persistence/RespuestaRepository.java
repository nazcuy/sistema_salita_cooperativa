package com.salita.cooperativa.backend.respuestas.infrastructure.persistence;

import com.salita.cooperativa.backend.respuestas.domain.Respuesta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
  List<Respuesta> findByRelevamientoIdOrderByIdAsc(Long relevamientoId);

  List<Respuesta> findByRelevamientoHogarIdAndFormularioVersionIdOrderByIdAsc(
      Long relevamientoHogarId, Long formularioVersionId);

  Optional<Respuesta> findByRelevamientoIdAndPreguntaIdAndIntegranteHogarIdIsNull(Long relevamientoId, Long preguntaId);

  Optional<Respuesta> findByRelevamientoIdAndPreguntaIdAndIntegranteHogarId(
      Long relevamientoId, Long preguntaId, Long integranteHogarId);

  Optional<Respuesta> findByRelevamientoHogarIdAndFormularioVersionIdAndPreguntaId(
      Long relevamientoHogarId, Long formularioVersionId, Long preguntaId);
}
