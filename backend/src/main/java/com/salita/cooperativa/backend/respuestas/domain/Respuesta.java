package com.salita.cooperativa.backend.respuestas.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "respuesta", schema = "app")
public class Respuesta {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "relevamiento_id")
  private Long relevamientoId;

  @Column(name = "relevamiento_hogar_id")
  private Long relevamientoHogarId;

  @Column(name = "hogar_id", nullable = false)
  private Long hogarId;

  @Column(name = "formulario_version_id", nullable = false)
  private Long formularioVersionId;

  @Column(name = "pregunta_id", nullable = false)
  private Long preguntaId;

  @Column(name = "integrante_hogar_id")
  private Long integranteHogarId;

  @Column(name = "valor_texto", columnDefinition = "text")
  private String valorTexto;

  @Column(name = "valor_numero", precision = 18, scale = 4)
  private BigDecimal valorNumero;

  @Column(name = "valor_fecha")
  private LocalDate valorFecha;

  @Column(name = "valor_booleano")
  private Boolean valorBooleano;

  @Column(name = "opcion_unica_id")
  private Long opcionUnicaId;

  @Column(name = "observaciones", columnDefinition = "text")
  private String observaciones;

  public Respuesta() {}

  public Long getId() {
    return id;
  }

  public Long getRelevamientoId() {
    return relevamientoId;
  }

  public void setRelevamientoId(Long v) {
    relevamientoId = v;
  }

  public Long getRelevamientoHogarId() {
    return relevamientoHogarId;
  }

  public void setRelevamientoHogarId(Long v) {
    relevamientoHogarId = v;
  }

  public Long getHogarId() {
    return hogarId;
  }

  public void setHogarId(Long v) {
    hogarId = v;
  }

  public Long getFormularioVersionId() {
    return formularioVersionId;
  }

  public void setFormularioVersionId(Long v) {
    formularioVersionId = v;
  }

  public Long getPreguntaId() {
    return preguntaId;
  }

  public void setPreguntaId(Long v) {
    preguntaId = v;
  }

  public Long getIntegranteHogarId() {
    return integranteHogarId;
  }

  public void setIntegranteHogarId(Long v) {
    integranteHogarId = v;
  }

  public String getValorTexto() {
    return valorTexto;
  }

  public void setValorTexto(String v) {
    valorTexto = v;
  }

  public BigDecimal getValorNumero() {
    return valorNumero;
  }

  public void setValorNumero(BigDecimal v) {
    valorNumero = v;
  }

  public LocalDate getValorFecha() {
    return valorFecha;
  }

  public void setValorFecha(LocalDate v) {
    valorFecha = v;
  }

  public Boolean getValorBooleano() {
    return valorBooleano;
  }

  public void setValorBooleano(Boolean v) {
    valorBooleano = v;
  }

  public Long getOpcionUnicaId() {
    return opcionUnicaId;
  }

  public void setOpcionUnicaId(Long v) {
    opcionUnicaId = v;
  }

  public String getObservaciones() {
    return observaciones;
  }

  public void setObservaciones(String observaciones) {
    this.observaciones = observaciones;
  }

  public void limpiarValores() {
    valorTexto = null;
    valorNumero = null;
    valorFecha = null;
    valorBooleano = null;
    opcionUnicaId = null;
  }
}
