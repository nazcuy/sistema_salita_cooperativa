package com.salita.cooperativa.backend.territorio.hogar.infrastructure.persistence;

import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HogarRepository extends JpaRepository<Hogar, Long> {

    @Query("""
            SELECT h
            FROM Hogar h
            JOIN h.casa c
            JOIN c.frente f
            JOIN f.cuadra q
            JOIN q.manzana m
            JOIN m.barrio b
            JOIN m.cuadricula g
            WHERE h.activo = true
              AND c.activo = true
              AND f.activo = true
              AND q.activo = true
              AND m.activo = true
              AND b.activo = true
              AND g.activo = true
              AND (:casaId IS NULL OR c.id = :casaId)
            ORDER BY b.nombre ASC, m.numero ASC,
                     q.lado ASC, f.numero ASC,
                     c.numeroEnFrente ASC, h.codigo ASC
            """)
    List<Hogar> listarActivos(@Param("casaId") Long casaId);

    @Query("""
            SELECT h
            FROM Hogar h
            JOIN h.casa c
            JOIN c.frente f
            JOIN f.cuadra q
            JOIN q.manzana m
            JOIN m.barrio b
            JOIN m.cuadricula g
            WHERE h.id = :id
              AND h.activo = true
              AND c.activo = true
              AND f.activo = true
              AND q.activo = true
              AND m.activo = true
              AND b.activo = true
              AND g.activo = true
            """)
    Optional<Hogar> buscarActivoPorId(@Param("id") Long id);

    boolean existsByCasa_IdAndCodigo(Long casaId, String codigo);

    boolean existsByCasa_IdAndActivoTrue(Long casaId);
}