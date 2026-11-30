package com.salita.cooperativa.backend.formularios.infrastructure.persistence;

import com.salita.cooperativa.backend.formularios.domain.PreguntaOpcion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PreguntaOpcionRepository
        extends JpaRepository<PreguntaOpcion, Long> {

    List<PreguntaOpcion> findByPregunta_IdOrderByOrdenAsc(Long preguntaId);

    Optional<PreguntaOpcion> findByIdAndPregunta_Id(
            Long id,
            Long preguntaId
    );

    boolean existsByPregunta_IdAndCodigo(
            Long preguntaId,
            String codigo
    );
}