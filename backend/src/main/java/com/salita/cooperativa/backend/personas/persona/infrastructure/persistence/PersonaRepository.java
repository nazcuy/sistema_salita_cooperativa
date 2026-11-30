package com.salita.cooperativa.backend.personas.persona.infrastructure.persistence;

import com.salita.cooperativa.backend.personas.persona.domain.Persona;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

    @Query("""
            SELECT p
            FROM Persona p
            WHERE p.activo = true
              AND (
                    :busqueda IS NULL
                    OR LOWER(p.nombres) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                    OR LOWER(p.apellidos) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                  )
            ORDER BY p.apellidos ASC, p.nombres ASC
            """)
    List<Persona> listarActivas(@Param("busqueda") String busqueda);

    @Query("""
            SELECT p
            FROM Persona p
            WHERE p.id = :id
              AND p.activo = true
            """)
    Optional<Persona> buscarActivaPorId(@Param("id") Long id);
}