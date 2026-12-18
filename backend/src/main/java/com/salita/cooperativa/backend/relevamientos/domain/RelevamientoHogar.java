package com.salita.cooperativa.backend.relevamientos.domain;

import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.territorio.casa.domain.Casa;
import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.OffsetDateTime;

@Entity
@Table(
    name = "relevamiento_hogar",
    schema = "app",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_relevamiento_hogar_visita_hogar",
            columnNames = {"visita_id", "hogar_id"}))
public class RelevamientoHogar {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "visita_id", nullable = false)
  private Visita visita;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "casa_id", nullable = false)
  private Casa casa;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "hogar_id", nullable = false)
  private Hogar hogar;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "formulario_version_id")
  private FormularioVersion formularioVersion;

  @Column(name = "cantidad_habitantes_mayores")
  private Integer cantidadHabitantesMayores;

  @Column(name = "cantidad_habitantes_menores")
  private Integer cantidadHabitantesMenores;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "registrado_por_usuario_id", nullable = false)
  private Usuario registradoPor;

  @Column(name = "observaciones", columnDefinition = "text")
  private String observaciones;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  public RelevamientoHogar() {}

  @PrePersist
  protected void alCrear() {
    OffsetDateTime ahora = OffsetDateTime.now();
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

  public Visita getVisita() {
    return visita;
  }

  public void setVisita(Visita visita) {
    this.visita = visita;
  }

  public Casa getCasa() {
    return casa;
  }

  public void setCasa(Casa casa) {
    this.casa = casa;
  }

  public Hogar getHogar() {
    return hogar;
  }

  public void setHogar(Hogar hogar) {
    this.hogar = hogar;
  }

  public FormularioVersion getFormularioVersion() {
    return formularioVersion;
  }

  public void setFormularioVersion(FormularioVersion formularioVersion) {
    this.formularioVersion = formularioVersion;
  }

  public Integer getCantidadHabitantesMayores() {
    return cantidadHabitantesMayores;
  }

  public void setCantidadHabitantesMayores(Integer valor) {
    this.cantidadHabitantesMayores = valor;
  }

  public Integer getCantidadHabitantesMenores() {
    return cantidadHabitantesMenores;
  }

  public void setCantidadHabitantesMenores(Integer valor) {
    this.cantidadHabitantesMenores = valor;
  }

  public Usuario getRegistradoPor() {
    return registradoPor;
  }

  public void setRegistradoPor(Usuario registradoPor) {
    this.registradoPor = registradoPor;
  }

  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public OffsetDateTime getUpdatedAt() {
    return updatedAt;
  }
}
