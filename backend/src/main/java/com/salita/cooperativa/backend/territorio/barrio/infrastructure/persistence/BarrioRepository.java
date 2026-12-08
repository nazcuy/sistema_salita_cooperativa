package com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence;

import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BarrioRepository extends JpaRepository<Barrio, Long> {

  List<Barrio> findAllByActivoTrueOrderByNombreAsc();

  Optional<Barrio> findByIdAndActivoTrue(Long id);

  boolean existsByCodigo(String codigo);
}
