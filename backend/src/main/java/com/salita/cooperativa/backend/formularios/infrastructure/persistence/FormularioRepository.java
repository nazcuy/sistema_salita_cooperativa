package com.salita.cooperativa.backend.formularios.infrastructure.persistence;

import com.salita.cooperativa.backend.formularios.domain.Formulario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface FormularioRepository extends JpaRepository<Formulario, Long> {

    List<Formulario> findByActivoTrueOrderByNombreAsc();

    Optional<Formulario> findByIdAndActivoTrue(Long id);

    boolean existsByCodigo(String codigo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT f
            FROM Formulario f
            WHERE f.id = :id
              AND f.activo = true
            """)
    Optional<Formulario> buscarActivoConBloqueo(@Param("id") Long id);
}