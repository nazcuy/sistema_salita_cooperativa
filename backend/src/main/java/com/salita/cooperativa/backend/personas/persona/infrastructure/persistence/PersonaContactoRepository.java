package com.salita.cooperativa.backend.personas.persona.infrastructure.persistence;

import com.salita.cooperativa.backend.personas.persona.domain.PersonaContacto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PersonaContactoRepository
        extends JpaRepository<PersonaContacto, Long> {

    @Query("""
            SELECT pc
            FROM PersonaContacto pc
            WHERE pc.persona.id = :personaId
            ORDER BY pc.fechaDesde DESC, pc.id DESC
            """)
    List<PersonaContacto> listarPorPersona(
            @Param("personaId") Long personaId
    );

    @Query("""
            SELECT pc
            FROM PersonaContacto pc
            WHERE pc.persona.id = :personaId
              AND pc.fechaHasta IS NULL
            ORDER BY pc.principal DESC, pc.fechaDesde DESC, pc.id DESC
            """)
    List<PersonaContacto> listarVigentesPorPersona(
            @Param("personaId") Long personaId
    );

    @Query("""
            SELECT pc
            FROM PersonaContacto pc
            WHERE pc.id = :contactoId
              AND pc.persona.id = :personaId
              AND pc.fechaHasta IS NULL
            """)
    Optional<PersonaContacto> buscarVigentePorIdYPersona(
            @Param("contactoId") Long contactoId,
            @Param("personaId") Long personaId
    );
}