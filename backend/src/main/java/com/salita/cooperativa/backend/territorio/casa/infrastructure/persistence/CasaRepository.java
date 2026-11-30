package com.salita.cooperativa.backend.territorio.casa.infrastructure.persistence;

import com.salita.cooperativa.backend.territorio.casa.domain.Casa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CasaRepository extends JpaRepository<Casa, Long> {

    @Query("""
            SELECT c
            FROM Casa c
            JOIN c.frente f
            JOIN f.cuadra q
            JOIN q.manzana m
            JOIN m.barrio b
            JOIN m.cuadricula g
            WHERE c.activo = true
              AND f.activo = true
              AND q.activo = true
              AND m.activo = true
              AND b.activo = true
              AND g.activo = true
              AND (:barrioId IS NULL OR b.id = :barrioId)
              AND (:cuadriculaId IS NULL OR g.id = :cuadriculaId)
              AND (:manzanaId IS NULL OR m.id = :manzanaId)
              AND (:cuadraId IS NULL OR q.id = :cuadraId)
              AND (:frenteId IS NULL OR f.id = :frenteId)
            ORDER BY b.nombre ASC, m.numero ASC, q.lado ASC,
                     f.numero ASC, c.numeroEnFrente ASC
            """)
    List<Casa> listarActivas(
            @Param("barrioId") Long barrioId,
            @Param("cuadriculaId") Long cuadriculaId,
            @Param("manzanaId") Long manzanaId,
            @Param("cuadraId") Long cuadraId,
            @Param("frenteId") Long frenteId
    );

    @Query("""
            SELECT c
            FROM Casa c
            JOIN c.frente f
            JOIN f.cuadra q
            JOIN q.manzana m
            JOIN m.barrio b
            JOIN m.cuadricula g
            WHERE c.id = :id
              AND c.activo = true
              AND f.activo = true
              AND q.activo = true
              AND m.activo = true
              AND b.activo = true
              AND g.activo = true
            """)
    Optional<Casa> buscarActivaPorId(@Param("id") Long id);

    boolean existsByFrente_IdAndNumeroEnFrente(
            Long frenteId,
            Integer numeroEnFrente
    );

    boolean existsByFrente_IdAndActivoTrue(Long frenteId);
}