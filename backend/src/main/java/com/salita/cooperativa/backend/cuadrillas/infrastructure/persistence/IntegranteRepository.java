package com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence;

import com.salita.cooperativa.backend.cuadrillas.domain.Integrante;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IntegranteRepository extends JpaRepository<Integrante, Long> {

  List<Integrante> findByActivoTrueOrderByApellidosAscNombresAsc();

  Optional<Integrante> findByIdAndActivoTrue(Long id);

  boolean existsByUsuario_Id(Long usuarioId);
}
