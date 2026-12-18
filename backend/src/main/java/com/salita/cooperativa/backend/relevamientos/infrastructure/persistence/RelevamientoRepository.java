package com.salita.cooperativa.backend.relevamientos.infrastructure.persistence;

import com.salita.cooperativa.backend.formularios.domain.TipoFormulario;
import com.salita.cooperativa.backend.relevamientos.domain.ConsentimientoRevisita;
import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.Relevamiento;
import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.ResultadoVisita;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RelevamientoRepository extends JpaRepository<Relevamiento, Long> {

  @Query(
      """
      SELECT r
      FROM Relevamiento r
      WHERE (:visitaId IS NULL OR r.visita.id = :visitaId)
        AND (:hogarId IS NULL OR r.hogar.id = :hogarId)
        AND (:estado IS NULL OR r.estado = :estado)
      ORDER BY r.fechaHoraInicio DESC, r.id DESC
      """)
  List<Relevamiento> buscar(
      @Param("visitaId") Long visitaId, @Param("hogarId") Long hogarId, @Param("estado") EstadoRelevamiento estado);

  boolean existsByVisita_IdAndIntegranteHogar_IdAndFormularioVersion_Id(
      Long visitaId, Long integranteHogarId, Long formularioVersionId);

  boolean existsByRelevamientoHogar_IdAndEstadoNot(Long relevamientoHogarId, EstadoRelevamiento estado);

  boolean existsByRelevamientoHogar_IdAndFormularioVersion_IdNot(Long relevamientoHogarId, Long formularioVersionId);

  @Query(
      """
      SELECT CASE WHEN COUNT(r2.id) > 0 THEN true ELSE false END
      FROM Relevamiento r2
      JOIN r2.formularioVersion fv2
      JOIN fv2.formulario f2
      WHERE r2.integranteHogar.id = :integranteHogarId
        AND r2.relevamientoInicial IS NULL
        AND f2.tipo = :tipoFormulario
        AND (r2.fechaHoraInicio > :fechaHoraInicio
             OR (r2.fechaHoraInicio = :fechaHoraInicio AND r2.id > :relevamientoId))
      """)
  boolean existeRelevamientoInicialMasReciente(
      @Param("integranteHogarId") Long integranteHogarId,
      @Param("fechaHoraInicio") OffsetDateTime fechaHoraInicio,
      @Param("relevamientoId") Long relevamientoId,
      @Param("tipoFormulario") TipoFormulario tipoFormulario);

  @Query(
      """
      SELECT r
      FROM Relevamiento r
      JOIN FETCH r.hogar h
      JOIN FETCH r.casa c
      JOIN FETCH c.frente f
      JOIN FETCH f.cuadra q
      JOIN FETCH q.manzana m
      JOIN FETCH m.barrio b
      JOIN FETCH m.cuadricula g
      JOIN FETCH r.visita v
      JOIN FETCH r.integranteHogar ih
      JOIN FETCH ih.persona persona
      JOIN FETCH r.formularioVersion fv
      JOIN FETCH fv.formulario fo
      WHERE b.id = :barrioId
        AND r.relevamientoInicial IS NULL
        AND fo.tipo = :tipoFormulario
        AND r.estado = :estadoRelevamiento
        AND r.consentimientoRevisita = :consentimiento
        AND h.activo = true
        AND c.activo = true
        AND f.activo = true
        AND q.activo = true
        AND m.activo = true
        AND b.activo = true
        AND g.activo = true
        AND v.estado = :estadoVisita
        AND v.resultado = :resultadoVisita
        AND NOT EXISTS (
            SELECT r2.id
            FROM Relevamiento r2
            JOIN r2.formularioVersion fv2
            JOIN fv2.formulario fo2
            WHERE r2.integranteHogar.id = ih.id
              AND r2.relevamientoInicial IS NULL
              AND fo2.tipo = :tipoFormulario
              AND (r2.fechaHoraInicio > r.fechaHoraInicio
                   OR (r2.fechaHoraInicio = r.fechaHoraInicio AND r2.id > r.id))
        )
      ORDER BY r.fechaRevision DESC, r.id DESC
      """)
  List<Relevamiento> buscarInicialesHabilitadosParaRevisita(
      @Param("barrioId") Long barrioId,
      @Param("tipoFormulario") TipoFormulario tipoFormulario,
      @Param("estadoRelevamiento") EstadoRelevamiento estadoRelevamiento,
      @Param("consentimiento") ConsentimientoRevisita consentimiento,
      @Param("estadoVisita") EstadoVisita estadoVisita,
      @Param("resultadoVisita") ResultadoVisita resultadoVisita);
}
