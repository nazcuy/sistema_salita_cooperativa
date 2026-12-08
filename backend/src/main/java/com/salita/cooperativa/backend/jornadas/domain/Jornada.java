package com.salita.cooperativa.backend.jornadas.domain;

import com.salita.cooperativa.backend.cuadrillas.domain.AsignacionTerritorial;
import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "jornada", schema = "app")
public class Jornada {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo", nullable = false, length = 20)
  private TipoJornada tipo;

  @Column(name = "fecha", nullable = false)
  private LocalDate fecha;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "asignacion_territorial_id", nullable = false)
  private AsignacionTerritorial asignacionTerritorial;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "cuadrilla_asignada_id", nullable = false)
  private Cuadrilla cuadrillaAsignada;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false, length = 20)
  private EstadoJornada estado = EstadoJornada.PLANIFICADA;

  @Column(name = "fecha_hora_salida")
  private OffsetDateTime fechaHoraSalida;

  @Column(name = "fecha_hora_llegada")
  private OffsetDateTime fechaHoraLlegada;

  @Column(name = "observaciones", columnDefinition = "text")
  private String observaciones;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "creada_por_usuario_id", nullable = false)
  private Usuario creadaPor;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  public Jornada() {}

  @PrePersist
  protected void alCrear() {
    OffsetDateTime ahora = OffsetDateTime.now();
    if (estado == null) estado = EstadoJornada.PLANIFICADA;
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

  public TipoJornada getTipo() {
    return tipo;
  }

  public void setTipo(TipoJornada tipo) {
    this.tipo = tipo;
  }

  public LocalDate getFecha() {
    return fecha;
  }

  public void setFecha(LocalDate fecha) {
    this.fecha = fecha;
  }

  public AsignacionTerritorial getAsignacionTerritorial() {
    return asignacionTerritorial;
  }

  public void setAsignacionTerritorial(AsignacionTerritorial asignacionTerritorial) {
    this.asignacionTerritorial = asignacionTerritorial;
  }

  public Cuadrilla getCuadrillaAsignada() {
    return cuadrillaAsignada;
  }

  public void setCuadrillaAsignada(Cuadrilla cuadrillaAsignada) {
    this.cuadrillaAsignada = cuadrillaAsignada;
  }

  public EstadoJornada getEstado() {
    return estado;
  }

  public void setEstado(EstadoJornada estado) {
    this.estado = estado;
  }

  public OffsetDateTime getFechaHoraSalida() {
    return fechaHoraSalida;
  }

  public void setFechaHoraSalida(OffsetDateTime fechaHoraSalida) {
    this.fechaHoraSalida = fechaHoraSalida;
  }

  public OffsetDateTime getFechaHoraLlegada() {
    return fechaHoraLlegada;
  }

  public void setFechaHoraLlegada(OffsetDateTime fechaHoraLlegada) {
    this.fechaHoraLlegada = fechaHoraLlegada;
  }

  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }

  public Usuario getCreadaPor() {
    return creadaPor;
  }

  public void setCreadaPor(Usuario creadaPor) {
    this.creadaPor = creadaPor;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public OffsetDateTime getUpdatedAt() {
    return updatedAt;
  }
}
