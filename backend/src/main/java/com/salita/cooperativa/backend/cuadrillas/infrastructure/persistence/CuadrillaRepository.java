package com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence;

import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuadrillaRepository extends JpaRepository<Cuadrilla, Long> {

  List<Cuadrilla> findByActivaTrueOrderByNombreAsc();

  Optional<Cuadrilla> findByIdAndActivaTrue(Long id);

  boolean existsByCodigoIgnoreCase(String codigo);
}
