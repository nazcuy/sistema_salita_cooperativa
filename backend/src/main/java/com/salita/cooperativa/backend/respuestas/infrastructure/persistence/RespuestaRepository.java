package com.salita.cooperativa.backend.respuestas.infrastructure.persistence;

import com.salita.cooperativa.backend.respuestas.domain.Respuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
    List<Respuesta> findByRelevamientoIdOrderByIdAsc(Long relevamientoId);
    Optional<Respuesta> findByRelevamientoIdAndPreguntaIdAndIntegranteHogarIdIsNull(
        Long relevamientoId, Long preguntaId
    );
    Optional<Respuesta> findByRelevamientoIdAndPreguntaIdAndIntegranteHogarId(
        Long relevamientoId, Long preguntaId, Long integranteHogarId
    );
}
