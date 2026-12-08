package com.salita.cooperativa.backend.visitas.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "visita_participante", schema = "app")
public class VisitaParticipante {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "visita_id", nullable = false)
  private Long visitaId;

  @Column(name = "cuadrilla_id", nullable = false)
  private Long cuadrillaId;

  @Column(name = "integrante_cuadrilla_id", nullable = false)
  private Long integranteCuadrillaId;

  @Enumerated(EnumType.STRING)
  @Column(name = "funcion_en_visita", nullable = false, length = 20)
  private FuncionVisita funcionEnVisita;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  public VisitaParticipante() {}

  @PrePersist
  protected void alCrear() {
    if (createdAt == null) createdAt = OffsetDateTime.now();
  }

  public Long getId() {
    return id;
  }

  public Long getVisitaId() {
    return visitaId;
  }

  public void setVisitaId(Long visitaId) {
    this.visitaId = visitaId;
  }

  public Long getCuadrillaId() {
    return cuadrillaId;
  }

  public void setCuadrillaId(Long cuadrillaId) {
    this.cuadrillaId = cuadrillaId;
  }

  public Long getIntegranteCuadrillaId() {
    return integranteCuadrillaId;
  }

  public void setIntegranteCuadrillaId(Long id) {
    this.integranteCuadrillaId = id;
  }

  public FuncionVisita getFuncionEnVisita() {
    return funcionEnVisita;
  }

  public void setFuncionEnVisita(FuncionVisita funcion) {
    this.funcionEnVisita = funcion;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }
}
