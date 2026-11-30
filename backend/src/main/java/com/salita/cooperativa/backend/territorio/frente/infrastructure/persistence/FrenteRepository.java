package com.salita.cooperativa.backend.territorio.frente.infrastructure.persistence;

import com.salita.cooperativa.backend.territorio.frente.domain.Frente;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FrenteRepository extends JpaRepository<Frente, Long> {

    @Query("""
            SELECT f
            FROM Frente f
            JOIN f.cuadra c
            JOIN c.manzana m
            JOIN m.barrio b
            JOIN m.cuadricula q
            WHERE f.activo = true
              AND c.activo = true
              AND m.activo = true
              AND b.activo = true
              AND q.activo = true
              AND (:barrioId IS NULL OR b.id = :barrioId)
              AND (:cuadriculaId IS NULL OR q.id = :cuadriculaId)
              AND (:manzanaId IS NULL OR m.id = :manzanaId)
              AND (:cuadraId IS NULL OR c.id = :cuadraId)
            ORDER BY b.nombre ASC, m.numero ASC, c.lado ASC, f.numero ASC
            """)
    List<Frente> listarActivos(
            @Param("barrioId") Long barrioId,
            @Param("cuadriculaId") Long cuadriculaId,
            @Param("manzanaId") Long manzanaId,
            @Param("cuadraId") Long cuadraId
    );

    Optional<Frente> findByIdAndActivoTrueAndCuadra_ActivoTrueAndCuadra_Manzana_ActivoTrueAndCuadra_Manzana_Barrio_ActivoTrueAndCuadra_Manzana_Cuadricula_ActivoTrue(
            Long id
    );

    boolean existsByCuadra_IdAndNumero(Long cuadraId, Integer numero);

    boolean existsByCuadra_IdAndActivoTrue(Long cuadraId);
}