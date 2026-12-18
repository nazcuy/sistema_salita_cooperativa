package com.salita.cooperativa.backend.relevamientos.domain;

import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;
import com.salita.cooperativa.backend.personas.integrantehogar.domain.IntegranteHogar;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "relevamiento", schema = "app")
public class Relevamiento {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "visita_id", nullable = false)
  private Visita visita;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "casa_id", nullable = false)
  private com.salita.cooperativa.backend.territorio.casa.domain.Casa casa;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "hogar_id", nullable = false)
  private Hogar hogar;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "formulario_version_id", nullable = false)
  private FormularioVersion formularioVersion;

  // Nullable only for historical fichas created before V14. New fichas
  // must identify the person interviewed in this household.
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "integrante_hogar_id")
  private IntegranteHogar integranteHogar;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "relevamiento_hogar_id", nullable = false)
  private RelevamientoHogar relevamientoHogar;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "relevamiento_inicial_id")
  private Relevamiento relevamientoInicial;

  @Column(name = "fecha_hora_inicio", nullable = false)
  private OffsetDateTime fechaHoraInicio;

  @Column(name = "fecha_hora_fin")
  private OffsetDateTime fechaHoraFin;

  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false, length = 20)
  private EstadoRelevamiento estado = EstadoRelevamiento.BORRADOR;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "registrado_por_usuario_id", nullable = false)
  private Usuario registradoPor;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "revisado_por_usuario_id")
  private Usuario revisadoPor;

  @Column(name = "fecha_revision")
  private OffsetDateTime fechaRevision;

  @Column(name = "observaciones", columnDefinition = "text")
  private String observaciones;

  @Enumerated(EnumType.STRING)
  @Column(name = "consentimiento_revisita", nullable = false, length = 20)
  private ConsentimientoRevisita consentimientoRevisita = ConsentimientoRevisita.PENDIENTE;

  @Column(name = "fecha_hora_consentimiento_revisita")
  private OffsetDateTime fechaHoraConsentimientoRevisita;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "consentimiento_revisita_registrado_por_usuario_id")
  private Usuario consentimientoRevisitaRegistradoPor;

  @Column(name = "observaciones_consentimiento_revisita", columnDefinition = "text")
  private String observacionesConsentimientoRevisita;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  public Relevamiento() {}

  @PrePersist
  protected void alCrear() {
    OffsetDateTime ahora = OffsetDateTime.now();

    if (fechaHoraInicio == null) {
      fechaHoraInicio = ahora;
    }
    if (estado == null) {
      estado = EstadoRelevamiento.BORRADOR;
    }
    if (consentimientoRevisita == null) {
      consentimientoRevisita = ConsentimientoRevisita.PENDIENTE;
    }
    if (createdAt == null) {
      createdAt = ahora;
    }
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

  public com.salita.cooperativa.backend.territorio.casa.domain.Casa getCasa() {
    return casa;
  }

  public void setCasa(com.salita.cooperativa.backend.territorio.casa.domain.Casa casa) {
    this.casa = casa;
  }

  public Hogar getHogar() {
    return hogar;
  }

  public void setHogar(Hogar hogar) {
    this.hogar = hogar;
  }

  public IntegranteHogar getIntegranteHogar() {
    return integranteHogar;
  }

  public void setIntegranteHogar(IntegranteHogar integranteHogar) {
    this.integranteHogar = integranteHogar;
  }

  public RelevamientoHogar getRelevamientoHogar() {
    return relevamientoHogar;
  }

  public void setRelevamientoHogar(RelevamientoHogar relevamientoHogar) {
    this.relevamientoHogar = relevamientoHogar;
  }

  public FormularioVersion getFormularioVersion() {
    return formularioVersion;
  }

  public void setFormularioVersion(FormularioVersion formularioVersion) {
    this.formularioVersion = formularioVersion;
  }

  public Relevamiento getRelevamientoInicial() {
    return relevamientoInicial;
  }

  public void setRelevamientoInicial(Relevamiento relevamientoInicial) {
    this.relevamientoInicial = relevamientoInicial;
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

  public EstadoRelevamiento getEstado() {
    return estado;
  }

  public void setEstado(EstadoRelevamiento estado) {
    this.estado = estado;
  }

  public Usuario getRegistradoPor() {
    return registradoPor;
  }

  public void setRegistradoPor(Usuario registradoPor) {
    this.registradoPor = registradoPor;
  }

  public Usuario getRevisadoPor() {
    return revisadoPor;
  }

  public void setRevisadoPor(Usuario revisadoPor) {
    this.revisadoPor = revisadoPor;
  }

  public OffsetDateTime getFechaRevision() {
    return fechaRevision;
  }

  public void setFechaRevision(OffsetDateTime fechaRevision) {
    this.fechaRevision = fechaRevision;
  }

  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }

  public ConsentimientoRevisita getConsentimientoRevisita() {
    return consentimientoRevisita;
  }

  public void setConsentimientoRevisita(ConsentimientoRevisita consentimientoRevisita) {
    this.consentimientoRevisita = consentimientoRevisita;
  }

  public OffsetDateTime getFechaHoraConsentimientoRevisita() {
    return fechaHoraConsentimientoRevisita;
  }

  public void setFechaHoraConsentimientoRevisita(OffsetDateTime fechaHoraConsentimientoRevisita) {
    this.fechaHoraConsentimientoRevisita = fechaHoraConsentimientoRevisita;
  }

  public Usuario getConsentimientoRevisitaRegistradoPor() {
    return consentimientoRevisitaRegistradoPor;
  }

  public void setConsentimientoRevisitaRegistradoPor(Usuario consentimientoRevisitaRegistradoPor) {
    this.consentimientoRevisitaRegistradoPor = consentimientoRevisitaRegistradoPor;
  }

  public String getObservacionesConsentimientoRevisita() {
    return observacionesConsentimientoRevisita;
  }

  public void setObservacionesConsentimientoRevisita(String observacionesConsentimientoRevisita) {
    this.observacionesConsentimientoRevisita = observacionesConsentimientoRevisita;
  }

  public OffsetDateTime getCreatedAt() {
    return createdAt;
  }

  public OffsetDateTime getUpdatedAt() {
    return updatedAt;
  }
}
