package com.salita.cooperativa.backend.visitas.domain;

import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.jornadas.domain.Jornada;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.territorio.casa.domain.Casa;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "visita", schema = "app")
public class Visita {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "cuadrilla_id", nullable = false)
  private Cuadrilla cuadrilla;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "casa_id", nullable = false)
  private Casa casa;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "jornada_id")
  private Jornada jornada;

  @Column(name = "fecha_hora_inicio", nullable = false)
  private OffsetDateTime fechaHoraInicio;

  @Column(name = "fecha_hora_fin")
  private OffsetDateTime fechaHoraFin;

  @Enumerated(EnumType.STRING)
  @Column(name = "resultado", length = 30)
  private ResultadoVisita resultado;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false, length = 20)
  private EstadoVisita estado = EstadoVisita.ABIERTA;

  @Column(name = "observaciones", columnDefinition = "text")
  private String observaciones;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "registrada_por_usuario_id", nullable = false)
  private Usuario registradaPor;

  // La FK compuesta con cuadrilla_id se valida antes de persistir.
  @Column(name = "responsable_operativo_integrante_cuadrilla_id")
  private Long responsableOperativoIntegranteCuadrillaId;

  @Column(name = "motivo_delegacion", columnDefinition = "text")
  private String motivoDelegacion;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  public Visita() {}

  @PrePersist
  protected void alCrear() {
    OffsetDateTime ahora = OffsetDateTime.now();
    if (fechaHoraInicio == null) fechaHoraInicio = ahora;
    if (estado == null) estado = EstadoVisita.ABIERTA;
    if (createdAt == null) createdAt = ahora;
    updatedAt = ahora;
  }

  @PreUpdate
  protected void alActualizar() {
    updatedAt = OffsetDateTime.now();
  }

  public Long getId() {
    return id;
  }

  public Cuadrilla getCuadrilla() {
    return cuadrilla;
  }

  public void setCuadrilla(Cuadrilla cuadrilla) {
    this.cuadrilla = cuadrilla;
  }

  public Casa getCasa() {
    return casa;
  }

  public void setCasa(Casa casa) {
    this.casa = casa;
  }

  public Jornada getJornada() {
    return jornada;
  }

  public void setJornada(Jornada jornada) {
    this.jornada = jornada;
  }

  public OffsetDateTime getFechaHoraInicio() {
    return fechaHoraInicio;
  }

  public void setFechaHoraInicio(OffsetDateTime fechaHoraInicio) {
    this.fechaHoraInicio = fechaHoraInicio;
  }

  public OffsetDateTime getFechaHoraFin() {
    return fechaHoraFin;
  }

  public void setFechaHoraFin(OffsetDateTime fechaHoraFin) {
    this.fechaHoraFin = fechaHoraFin;
  }

  public ResultadoVisita getResultado() {
    return resultado;
  }

  public void setResultado(ResultadoVisita resultado) {
    this.resultado = resultado;
  }

  public EstadoVisita getEstado() {
    return estado;
  }

  public void setEstado(EstadoVisita estado) {
    this.estado = estado;
  }

  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }

  public Usuario getRegistradaPor() {
    return registradaPor;
  }

  public void setRegistradaPor(Usuario registradaPor) {
    this.registradaPor = registradaPor;
  }

  public Long getResponsableOperativoIntegranteCuadrillaId() {
    return responsableOperativoIntegranteCuadrillaId;
  }

  public void setResponsableOperativoIntegranteCuadrillaId(Long id) {
    this.responsableOperativoIntegranteCuadrillaId = id;
  }

  public String getMotivoDelegacion() {
    return motivoDelegacion;
  }

  public void setMotivoDelegacion(String motivoDelegacion) {
    this.motivoDelegacion = motivoDelegacion;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public OffsetDateTime getUpdatedAt() {
    return updatedAt;
  }
}
