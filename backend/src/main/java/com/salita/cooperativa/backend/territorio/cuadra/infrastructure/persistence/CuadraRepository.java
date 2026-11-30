package com.salita.cooperativa.backend.territorio.cuadra.infrastructure.persistence;

import com.salita.cooperativa.backend.territorio.cuadra.domain.Cuadra;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CuadraRepository extends JpaRepository<Cuadra, Long> {

    @Query("""
            SELECT c
            FROM Cuadra c
            JOIN c.manzana m
            JOIN m.barrio b
            JOIN m.cuadricula q
            WHERE c.activo = true
              AND m.activo = true
              AND b.activo = true
              AND q.activo = true
              AND (:barrioId IS NULL OR b.id = :barrioId)
              AND (:cuadriculaId IS NULL OR q.id = :cuadriculaId)
              AND (:manzanaId IS NULL OR m.id = :manzanaId)
            ORDER BY b.nombre ASC, m.numero ASC, c.lado ASC
            """)
    List<Cuadra> listarActivas(
            @Param("barrioId") Long barrioId,
            @Param("cuadriculaId") Long cuadriculaId,
            @Param("manzanaId") Long manzanaId
    );

    Optional<Cuadra> findByIdAndActivoTrueAndManzana_ActivoTrueAndManzana_Barrio_ActivoTrueAndManzana_Cuadricula_ActivoTrue(
            Long id
    );

    boolean existsByManzana_IdAndLado(Long manzanaId, String lado);

    boolean existsByManzana_IdAndActivoTrue(Long manzanaId);
}