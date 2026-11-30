package com.salita.cooperativa.backend.formularios.infrastructure.persistence;

import com.salita.cooperativa.backend.formularios.domain.Pregunta;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    List<Pregunta> findByFormularioVersion_IdOrderByOrdenAsc(
            Long formularioVersionId
    );

    Optional<Pregunta> findByIdAndFormularioVersion_Id(
            Long id,
            Long formularioVersionId
    );

    boolean existsByFormularioVersion_IdAndCodigo(
            Long formularioVersionId,
            String codigo
    );
}