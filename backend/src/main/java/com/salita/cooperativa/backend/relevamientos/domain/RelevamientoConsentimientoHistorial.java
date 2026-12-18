package com.salita.cooperativa.backend.relevamientos.domain;

import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "relevamiento_consentimiento_revisita_historial", schema = "app")
public class RelevamientoConsentimientoHistorial {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "relevamiento_id", nullable = false)
  private Relevamiento relevamiento;

  @Enumerated(EnumType.STRING)
  @Column(name = "consentimiento", nullable = false, length = 20)
  private ConsentimientoRevisita consentimiento;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Column(name = "fecha_hora", nullable = false)
  private OffsetDateTime fechaHora;

  @Column(name = "observaciones", columnDefinition = "text")
  private String observaciones;

  public RelevamientoConsentimientoHistorial() {}

  @PrePersist
  protected void alCrear() {
    if (fechaHora == null) {
      fechaHora = OffsetDateTime.now();
    }
  }

  public Long getId() {
    return id;
  }

  public Relevamiento getRelevamiento() {
    return relevamiento;
  }

  public void setRelevamiento(Relevamiento relevamiento) {
    this.relevamiento = relevamiento;
  }

  public ConsentimientoRevisita getConsentimiento() {
    return consentimiento;
  }

  public void setConsentimiento(ConsentimientoRevisita consentimiento) {
    this.consentimiento = consentimiento;
  }

  public Usuario getUsuario() {
    return usuario;
  }

  public void setUsuario(Usuario usuario) {
    this.usuario = usuario;
  }

  public OffsetDateTime getFechaHora() {
    return fechaHora;
  }

  public void setFechaHora(OffsetDateTime fechaHora) {
    this.fechaHora = fechaHora;
  }

  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }
}
