package com.salita.cooperativa.backend.formularios.infrastructure.persistence;

import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;
import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;
import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FormularioVersionRepository extends JpaRepository<FormularioVersion, Long> {

  List<FormularioVersion> findByFormulario_IdOrderByNumeroVersionDesc(Long formularioId);

  Optional<FormularioVersion> findByIdAndFormulario_Id(Long id, Long formularioId);

  @Query(
      """
      SELECT v
      FROM FormularioVersion v
      JOIN v.formulario f
      WHERE v.estado = :estado
        AND f.activo = true
        AND f.tipo = :tipo
        AND NOT EXISTS (
            SELECT v2.id
            FROM FormularioVersion v2
            WHERE v2.formulario.id = f.id
              AND v2.estado = :estado
              AND (v2.numeroVersion > v.numeroVersion OR (v2.numeroVersion = v.numeroVersion AND v2.id > v.id))
        )
      ORDER BY f.nombre ASC, v.numeroVersion DESC, v.id DESC
      """)
  List<FormularioVersion> buscarPublicadasDeFormulariosActivos(
      @Param("estado") EstadoVersionFormulario estado, @Param("tipo") TipoFormulario tipo);

  @Query(
      """
      SELECT COALESCE(MAX(v.numeroVersion), 0)
      FROM FormularioVersion v
      WHERE v.formulario.id = :formularioId
      """)
  Integer obtenerUltimoNumeroVersion(@Param("formularioId") Long formularioId);
}
