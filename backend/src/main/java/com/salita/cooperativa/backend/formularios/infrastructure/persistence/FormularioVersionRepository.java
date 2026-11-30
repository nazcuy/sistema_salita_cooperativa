package com.salita.cooperativa.backend.formularios.infrastructure.persistence;

import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FormularioVersionRepository
        extends JpaRepository<FormularioVersion, Long> {

    List<FormularioVersion> findByFormulario_IdOrderByNumeroVersionDesc(
            Long formularioId
    );

    Optional<FormularioVersion> findByIdAndFormulario_Id(
            Long id,
            Long formularioId
    );

    @Query("""
            SELECT COALESCE(MAX(v.numeroVersion), 0)
            FROM FormularioVersion v
            WHERE v.formulario.id = :formularioId
            """)
    Integer obtenerUltimoNumeroVersion(
            @Param("formularioId") Long formularioId
    );
}